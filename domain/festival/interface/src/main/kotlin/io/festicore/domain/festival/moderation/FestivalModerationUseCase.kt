package io.festicore.domain.festival.moderation

interface FestivalModerationUseCase {
    suspend fun reportCrewMember(
        crewId: String,
        userId: String,
        reason: CrewReportReason,
    )

    suspend fun blockCrewMember(crewId: String, userId: String)

    suspend fun blockedList(): FestivalBlockedList

    suspend fun unblock(entry: FestivalBlockedEntry)
}

enum class CrewReportReason(val value: String) {
    Nickname("nickname"),
    Harassment("harassment"),
    Other("other"),
}

data class FestivalBlockedList(
    val flags: List<FestivalBlockedEntry.Flag>,
    val crewMembers: List<FestivalBlockedEntry.CrewMember>,
)

sealed interface FestivalBlockedEntry {
    val id: String
    val name: String

    data class Flag(
        override val id: String,
        override val name: String,
    ) : FestivalBlockedEntry

    data class CrewMember(
        override val id: String,
        override val name: String,
    ) : FestivalBlockedEntry
}

sealed class FestivalModerationError : Exception() {
    class LoginRequired : FestivalModerationError()
    class AlreadyReported : FestivalModerationError()
    class CannotBlock : FestivalModerationError()
    class Unavailable : FestivalModerationError()
}
