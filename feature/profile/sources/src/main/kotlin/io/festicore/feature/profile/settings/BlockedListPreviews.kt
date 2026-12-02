package io.festicore.feature.profile.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.festicore.domain.festival.moderation.FestivalBlockedEntry
import io.festicore.domain.festival.moderation.FestivalBlockedList

private val PreviewFlag = FestivalBlockedEntry.Flag("flg_a", "호락호락")
private val PreviewState = BlockedListState(
    list = FestivalBlockedList(
        flags = listOf(PreviewFlag),
        crewMembers = listOf(FestivalBlockedEntry.CrewMember("1", "민지"), FestivalBlockedEntry.CrewMember("2", "준호")),
    ),
)

@Preview(name = "S17-F · 차단 목록")
@Composable
private fun BlockedListPreview() {
    BlockedListContent(state = PreviewState)
}

@Preview(name = "S17-G · 차단 해제 확인")
@Composable
private fun BlockedListConfirmPreview() {
    BlockedListContent(state = PreviewState.copy(confirmation = PreviewFlag))
}

@Preview(name = "S17-H · 빈 차단 목록")
@Composable
private fun BlockedListEmptyPreview() {
    BlockedListContent(state = BlockedListState(list = FestivalBlockedList(emptyList(), emptyList())))
}
