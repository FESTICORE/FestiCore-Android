package io.festicore.feature.festival.festivallist

import io.festicore.domain.festival.entity.FestivalCatalogItem
import java.time.Instant

private val AuditNow = Instant.parse("2026-11-01T03:00:00Z")
private val AuditList = FestivalListState(
    viewState = FestivalListViewState.Loaded,
    hasFinishedFirstCatalogRefresh = true,
    catalog = listOf(
        FestivalCatalogItem("wonder", "원더리벳 2026", venue = "킨텍스", firstDate = "2026-11-07", lastDate = "2026-11-08", packVersion = 1),
        FestivalCatalogItem("pentaport", "펜타포트", venue = "송도", firstDate = "2027-08-07", lastDate = "2027-08-09", packVersion = 1),
    ),
)

private val AuditSearchNow = Instant.parse("2026-10-22T03:00:00Z")
private val AuditSearchList = AuditList.copy(
    isSearching = true,
    catalog = listOf(
        FestivalCatalogItem(
            id = "wonder",
            name = "원더리벳 2026",
            venue = "고양 킨텍스 제2전시장",
            firstDate = "2026-11-20",
            lastDate = "2026-11-22",
            packVersion = 1,
            artists = emptyList(),
        ),
    ),
)

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun FestivalAllPreview() {
    FestivalListContent(state = AuditList, now = AuditNow)
}

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun FestivalBookmarkedPreview() {
    FestivalListContent(state = AuditList.copy(bookedFestivalIds = setOf("wonder")), now = AuditNow)
}

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun FestivalBookedPreview() {
    FestivalListContent(state = AuditList.copy(bookedFestivalIds = setOf("wonder"), filter = FestivalListFilter.Booked), now = AuditNow)
}

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun FestivalSearchRecentPreview() {
    FestivalListContent(state = AuditList.copy(isSearching = true, recentSearches = listOf("원더리벳", "펜타포트")), now = AuditNow)
}

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun FestivalSearchResultsPreview() {
    FestivalListContent(state = AuditSearchList.copy(query = "원더"), now = AuditSearchNow)
}

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun FestivalSearchEmptyPreview() {
    FestivalListContent(state = AuditSearchList.copy(query = "락페"), now = AuditSearchNow)
}
