package io.festicore.feature.festival.liveboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.festicore.domain.festival.entity.CachedFestivalPack
import io.festicore.domain.festival.entity.FestivalCatalogItem
import io.festicore.domain.festival.entity.FestivalLiveBoardSnapshot
import io.festicore.domain.festival.entity.FestivalPackDocument
import io.festicore.ui.designkit.theme.FestiCoreTheme
import java.time.Instant

// 프리뷰 전용 가짜 값.
private val PreviewPack =
    FestivalPackDocument(
        id = "preview",
        name = "프리뷰 페스티벌",
        days = listOf(FestivalPackDocument.Day("2026-10-20", "2026-10-20T13:00:00+09:00", "2026-10-20T23:00:00+09:00")),
        stages = listOf(FestivalPackDocument.Stage("stg_a", "A 무대"), FestivalPackDocument.Stage("stg_b", "B 무대")),
        sets =
            listOf(
                FestivalPackDocument.Performance(
                    "s1",
                    "아티스트 1",
                    "stg_a",
                    startsAt = "2026-10-20T15:00:00+09:00",
                    endsAt = "2026-10-20T15:40:00+09:00",
                ),
                FestivalPackDocument.Performance(
                    "s2",
                    "아티스트 2",
                    "stg_a",
                    startsAt = "2026-10-20T16:00:00+09:00",
                    endsAt = "2026-10-20T16:40:00+09:00",
                ),
                FestivalPackDocument.Performance(
                    "s3",
                    "아티스트 3",
                    "stg_b",
                    startsAt = "2026-10-20T16:10:00+09:00",
                    endsAt = "2026-10-20T17:00:00+09:00",
                ),
            ),
        source = FestivalPackDocument.Source(name = "프리뷰 출처", url = null, verifiedAt = "2026-10-16T05:00:00Z"),
    )

private val PreviewState =
    LiveBoardState(
        festivalId = "preview",
        catalog = listOf(
            FestivalCatalogItem(id = "preview", name = "프리뷰 페스티벌", firstDate = "2026-10-20", lastDate = "2026-10-20", packVersion = 1),
        ),
        cachedPacks = mapOf("preview" to CachedFestivalPack("preview", 1, "v1", checkedAt = null, document = PreviewPack)),
        selectedPack = PreviewPack,
        connection = LiveBoardConnection.Live,
        snapshot =
            FestivalLiveBoardSnapshot(
                festivalId = "preview",
                activeFlags =
                    listOf(
                        FestivalLiveBoardSnapshot.Flag(
                            "f1",
                            "깃발 1",
                            "active",
                            null,
                            "slam",
                            null,
                            updatedAt = Instant.parse("2026-10-20T06:20:00Z"),
                        ),
                        FestivalLiveBoardSnapshot.Flag(
                            "f2",
                            "깃발 2",
                            "resting",
                            null,
                            null,
                            null,
                            updatedAt = Instant.parse("2026-10-20T06:10:00Z"),
                        ),
                    ),
                followedFlags = emptyList(),
                crew = null,
                serverAt = Instant.parse("2026-10-20T06:30:00Z"),
            ),
        receivedAt = Instant.parse("2026-10-20T06:30:00Z"),
        clockAnchorAt = Instant.parse("2026-10-20T06:30:00Z"),
    )

@Preview(heightDp = 1600)
@Composable
private fun LiveBoardContentPreview() {
    FestiCoreTheme { LiveBoardContent(state = PreviewState, deviceNow = Instant.parse("2026-10-20T06:31:00Z")) }
}

@Preview
@Composable
private fun LiveBoardLoadingPreview() {
    FestiCoreTheme {
        LiveBoardContent(
            state = LiveBoardState(festivalId = "preview", catalog = PreviewState.catalog, onlineDetailLoading = true),
            deviceNow = Instant.parse("2026-10-20T06:31:00Z"),
        )
    }
}

@Preview
@Composable
private fun LiveBoardNotFoundPreview() {
    FestiCoreTheme { LiveBoardContent(state = LiveBoardState(festivalId = "missing"), deviceNow = Instant.parse("2026-10-20T06:31:00Z")) }
}

// S01 상태별 실제 에뮬레이터 대조용. 서버 요청·저장 없이 같은 Content를 사용한다.
@Preview
@Composable
private fun LiveBoardOfflinePreview() {
    LiveBoardContent(state = PreviewState.copy(connection = LiveBoardConnection.Offline), deviceNow = Instant.parse("2026-10-20T06:31:00Z"))
}

@Preview
@Composable
private fun LiveBoardReconnectingPreview() {
    LiveBoardContent(
        state = PreviewState.copy(connection = LiveBoardConnection.Reconnecting),
        deviceNow = Instant.parse("2026-10-20T06:31:00Z"),
    )
}

@Preview
@Composable
private fun LiveBoardSignedInEmptyPreview() {
    LiveBoardContent(state = PreviewState.copy(hasSession = true), deviceNow = Instant.parse("2026-10-20T06:31:00Z"))
}

@Preview
@Composable
private fun LiveBoardBeforeOpeningPreview() {
    val now = Instant.parse("2026-10-20T02:00:00Z")
    LiveBoardContent(
        state = PreviewState.copy(clockAnchorAt = now, snapshot = PreviewState.snapshot?.copy(serverAt = now)),
        deviceNow = now,
    )
}

@Preview
@Composable
private fun LiveBoardEndedPreview() {
    val now = Instant.parse("2026-10-20T14:30:00Z")
    LiveBoardContent(
        state = PreviewState.copy(
            hasSession = true,
            mySchedule = LiveBoardMySchedule("preview", setOf("s1", "s2")),
            clockAnchorAt = now,
            snapshot = PreviewState.snapshot?.copy(serverAt = now),
        ),
        deviceNow = now,
    )
}

@Preview
@Composable
private fun LiveBoardSwitcherPreview() {
    LiveBoardContent(
        state = PreviewState.copy(
            switcher = listOf(
                LiveBoardSwitcherItem("preview", "원더리벳 2026", "11.07 (토)–11.08 (일)", null),
                LiveBoardSwitcherItem("other", "펜타포트", "08.07 (금)–08.09 (일)", null),
            ),
        ),
        deviceNow = Instant.parse("2026-10-20T06:31:00Z"),
    )
}

@Preview
@Composable
private fun LiveBoardHideGuidePreview() {
    LiveBoardContent(
        state = PreviewState.copy(hasSession = true, isFollowGuideDialogPresented = true),
        deviceNow = Instant.parse("2026-10-20T06:31:00Z"),
    )
}

@Preview
@Composable
private fun LiveBoardFlagsDisabledPreview() {
    LiveBoardContent(
        state = PreviewState.copy(hasSession = true, selectedPack = PreviewPack.copy(flagsEnabled = false)),
        deviceNow = Instant.parse("2026-10-20T06:31:00Z"),
    )
}

@Preview
@Composable
private fun LiveBoardBearerPreview() {
    LiveBoardContent(
        state = PreviewState.copy(hasSession = true, snapshot = PreviewState.snapshot?.copy(bearerFlagIds = listOf("f1"))),
        deviceNow = Instant.parse("2026-10-20T06:31:00Z"),
    )
}

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun LiveBoardHomecomingPreview() {
    val now = Instant.parse("2026-10-20T13:15:00Z")
    LiveBoardContent(
        state = PreviewState.copy(
            hasSession = true,
            clockAnchorAt = now,
            snapshot = PreviewState.snapshot?.copy(serverAt = now),
            selectedPack = PreviewPack.copy(
                directions = FestivalPackDocument.Directions(
                    lastShuttleAt = "22:40",
                    lastTrainAt = "23:30",
                    transitStationName = "킨텍스역",
                    transitWalkMinutes = 15,
                ),
            ),
        ),
        deviceNow = now,
    )
}

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun LiveBoardNotificationPreview() {
    LiveBoardContent(
        state = PreviewState.copy(
            hasSession = true,
            notificationUnreadCount = 3,
            notificationBanner = io.festicore.domain.usernotification.entity.UserNotificationItem(
                "preview",
                "crew.gather",
                "preview",
                "모여!",
                "민지가 메인 무대에서 기다려요",
                Instant.parse("2026-10-20T06:30:00Z"),
                null,
                null,
            ),
        ),
        deviceNow = Instant.parse("2026-10-20T06:31:00Z"),
    )
}

@Preview
@Composable
private fun LiveBoardPopulatedPreview() {
    val now = Instant.parse("2026-10-20T06:31:00Z")
    LiveBoardContent(
        state = PreviewState.copy(
            hasSession = true,
            snapshot = requireNotNull(PreviewState.snapshot).copy(
                followedFlags = requireNotNull(PreviewState.snapshot).activeFlags,
                crew = FestivalLiveBoardSnapshot.Crew(
                    id = "preview_crew",
                    name = "락린이들",
                    members = listOf(FestivalLiveBoardSnapshot.Crew.Member("preview_me", "민지", "watching", null, now)),
                ),
            ),
        ),
        deviceNow = now,
    )
}
