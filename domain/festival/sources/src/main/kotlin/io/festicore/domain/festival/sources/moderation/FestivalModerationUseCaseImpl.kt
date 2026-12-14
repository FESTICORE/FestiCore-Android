package io.festicore.domain.festival.sources.moderation

import io.festicore.core.network.error.NetworkError
import io.festicore.domain.festival.moderation.CrewReportReason
import io.festicore.domain.festival.moderation.FestivalBlockedEntry
import io.festicore.domain.festival.moderation.FestivalBlockedList
import io.festicore.domain.festival.moderation.FestivalModerationError
import io.festicore.domain.festival.moderation.FestivalModerationUseCase
import io.festicore.domain.festival.sources.repository.FlagBlockStore
import io.festicore.service.api.base.AuthSessionError
import io.festicore.service.apiendpoint.crew.CrewMemberReportBody
import io.festicore.service.apiendpoint.crew.CrewRequest
import io.festicore.service.apiendpoint.flag.FlagRequest
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable

internal class FestivalModerationUseCaseImpl(
    private val crew: CrewRequest,
    private val flags: FlagRequest,
    private val flagBlocks: FlagBlockStore,
    private val currentSessionId: suspend () -> String?,
) : FestivalModerationUseCase {
    override suspend fun reportCrewMember(
        crewId: String,
        userId: String,
        reason: CrewReportReason,
    ) = request { session ->
        val result = crew.reportMember<CrewMemberReportResult>(crewId, userId, CrewMemberReportBody(reason.value), session)
        if (result.reportId.isBlank()) throw FestivalModerationError.Unavailable()
    }

    override suspend fun blockCrewMember(crewId: String, userId: String) = request { session ->
        val result = crew.blockMember<CrewMemberBlockResult>(crewId, userId, session)
        if (result.userId != userId) throw FestivalModerationError.Unavailable()
        flagBlocks.rememberCrewBlock(userId, session, isBlocked = true)
    }

    override suspend fun blockedList(): FestivalBlockedList = request { session ->
        val result = flags.blockedList<BlockedListResult>(session)
        FestivalBlockedList(
            flags = result.flags.map { FestivalBlockedEntry.Flag(it.flagId, it.name) },
            crewMembers = result.crewMembers.map { FestivalBlockedEntry.CrewMember(it.userId, it.nickname) },
        )
    }

    override suspend fun unblock(entry: FestivalBlockedEntry) = request { session ->
        when (entry) {
            is FestivalBlockedEntry.Flag -> flagBlocks.unblock(entry.id, session)

            is FestivalBlockedEntry.CrewMember -> {
                crew.unblockMember(entry.id, session)
                flagBlocks.rememberCrewBlock(entry.id, session, isBlocked = false)
            }
        }
    }

    private suspend fun <T> request(operation: suspend (String) -> T): T {
        val session = currentSessionId() ?: throw FestivalModerationError.LoginRequired()
        try {
            val result = operation(session)
            if (currentSessionId() != session) throw FestivalModerationError.LoginRequired()
            return result
        } catch (error: CancellationException) {
            throw error
        } catch (error: AuthSessionError) {
            throw FestivalModerationError.LoginRequired()
        } catch (error: NetworkError.Http) {
            throw when {
                error.isUnauthorized -> FestivalModerationError.LoginRequired()
                error.status == 409 && error.code == "ALREADY_REPORTED" -> FestivalModerationError.AlreadyReported()
                error.status == 400 && error.code == "CANNOT_BLOCK_CREW_OWNER" -> FestivalModerationError.CannotBlock()
                error.status == 400 && error.code == "CANNOT_BLOCK_SELF" -> FestivalModerationError.CannotBlockSelf()
                else -> FestivalModerationError.Unavailable()
            }
        } catch (error: FestivalModerationError) {
            throw error
        } catch (_: Exception) {
            throw FestivalModerationError.Unavailable()
        }
    }

    @Serializable
    private data class CrewMemberReportResult(val reportId: String)

    @Serializable
    private data class CrewMemberBlockResult(val userId: String)

    @Serializable
    private data class BlockedListResult(
        val flags: List<Flag>,
        val crewMembers: List<CrewMember>,
    ) {
        @Serializable
        data class Flag(
            val flagId: String,
            val name: String,
        )

        @Serializable
        data class CrewMember(
            val userId: String,
            val nickname: String,
        )
    }
}
