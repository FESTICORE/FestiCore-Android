package io.festicore.domain.festival.sources.repository

import io.festicore.core.network.error.NetworkError
import io.festicore.domain.festival.entity.FestivalFlagBlockError
import io.festicore.domain.festival.sources.model.dto.BlockedFlagsDto
import io.festicore.domain.festival.sources.model.dto.FlagBlockDto
import io.festicore.domain.festival.sources.service.isValidFlagId
import io.festicore.service.api.base.AuthSessionError
import io.festicore.service.apiendpoint.flag.FlagRequest
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** 공유 축제 응답에 계정의 차단만 적용한다. 원본 팩과 라이브 보드 캐시는 수정하지 않는다. */
internal class FlagBlockStore(
    private val api: FlagRequest,
    private val currentSessionId: suspend () -> String?,
) {
    private val mutex = Mutex()
    private var sessionId: String? = null
    private var ids: Set<String> = emptySet()
    private var crewIds: Set<String> = emptySet()

    suspend fun flagIds(refresh: Boolean): Set<String> = mutex.withLock {
        val session = session() ?: return@withLock emptySet()
        if (refresh) {
            try {
                val response = api.blockedFlags<BlockedFlagsDto>(session)
                if (session() != session) return@withLock emptySet()
                ids = response.flagIds.toSet()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                if (session() != session) return@withLock emptySet()
            }
        }
        ids
    }

    suspend fun block(flagId: String): Set<String> = mutex.withLock {
        val session = session() ?: throw FestivalFlagBlockError.LoginRequired()
        if (!flagId.isValidFlagId()) throw FestivalFlagBlockError.Unavailable()
        val result =
            try {
                api.block<FlagBlockDto>(flagId, session)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: AuthSessionError) {
                throw FestivalFlagBlockError.LoginRequired()
            } catch (failure: NetworkError.Http) {
                throw when {
                    failure.isUnauthorized -> FestivalFlagBlockError.LoginRequired()
                    failure.status == 403 && failure.code == "TERMS_REQUIRED" -> FestivalFlagBlockError.TermsRequired()
                    else -> FestivalFlagBlockError.Unavailable()
                }
            } catch (_: Exception) {
                throw FestivalFlagBlockError.Unavailable()
            }
        if (session() != session) throw FestivalFlagBlockError.LoginRequired()
        if (result.flagId != flagId || flagId !in result.blockedFlagIds) throw FestivalFlagBlockError.Unavailable()
        ids = result.blockedFlagIds.toSet()
        ids
    }

    suspend fun unblock(flagId: String, expectedSessionId: String) = mutex.withLock {
        if (session() != expectedSessionId) throw AuthSessionError.NotAuthenticated()
        api.unblock(flagId, expectedSessionId)
        if (session() == expectedSessionId) ids = ids - flagId
    }

    suspend fun knownCrewIds(): Set<String> = mutex.withLock {
        session()
        crewIds
    }

    suspend fun rememberCrewBlock(
        userId: String,
        expectedSessionId: String,
        isBlocked: Boolean,
    ) = mutex.withLock {
        if (session() == expectedSessionId) {
            crewIds = if (isBlocked) crewIds + userId else crewIds - userId
        }
    }

    private suspend fun session(): String? {
        val active = currentSessionId()
        if (sessionId != active) {
            sessionId = active
            ids = emptySet()
            crewIds = emptySet()
        }
        return active
    }
}
