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
    FestivalListContent(state = AuditList.copy(isSearching = true, query = "원더"), now = AuditNow)
}

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun FestivalSearchEmptyPreview() {
    FestivalListContent(state = AuditList.copy(isSearching = true, query = "없는축제"), now = AuditNow)
}
