package io.festicore.feature.festival.crew

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.festicore.domain.festival.entity.FestivalCrew
import io.festicore.domain.festival.entity.FestivalCrewInvite
import io.festicore.domain.festival.entity.FestivalLiveBoardSnapshot
import io.festicore.domain.festival.entity.FestivalPackDocument
import io.festicore.feature.festival.crew.CrewJoinContent
import io.festicore.feature.festival.crew.CrewJoinLoad
import io.festicore.feature.festival.crew.CrewJoinState
import io.festicore.feature.festival.liveboard.crewcreate.CrewCreateContent
import io.festicore.feature.festival.liveboard.crewcreate.CrewCreateState
import io.festicore.feature.festival.liveboard.crewcreate.CrewCreateStep
import io.festicore.feature.festival.liveboard.crewgather.CrewGatherContent
import io.festicore.feature.festival.liveboard.crewgather.CrewGatherState
import io.festicore.ui.designkit.component.modal.FCSheet
import java.time.Instant

// 프리뷰 전용 가짜 값.
private val PreviewNow = Instant.parse("2026-11-07T12:00:00Z")
private val PreviewZones = listOf(FestivalPackDocument.Zone("zone_a", "슬램 존"), FestivalPackDocument.Zone("zone_b", "메인 홀"))

private val PreviewLive =
    FestivalLiveBoardSnapshot.Crew(
        id = "crew_preview",
        name = "락린이들",
        members =
            listOf(
                FestivalLiveBoardSnapshot.Crew.Member("user_me", "민지", "here", "zone_a", PreviewNow.minusSeconds(120)),
                FestivalLiveBoardSnapshot.Crew.Member("user_b", "준호", "eating", "zone_b", PreviewNow.minusSeconds(600)),
                FestivalLiveBoardSnapshot.Crew.Member("user_c", "서연", "leaving", null, PreviewNow.minusSeconds(4_000)),
            ),
        ownerId = "user_me",
        gatherRequest =
            FestivalLiveBoardSnapshot.Crew.GatherRequest(
                id = "gth_preview",
                zoneId = "zone_a",
                byUserId = "user_b",
                at = PreviewNow.minusSeconds(60),
                expiresAt = PreviewNow.plusSeconds(540),
            ),
    )

private val PreviewCrew =
    FestivalCrew(
        id = "crew_preview",
        festivalId = "fst_preview",
        name = "락린이들",
        ownerId = "user_me",
        members = emptyList(),
        inviteCode = "K7P2QX",
        inviteExpiresAt = PreviewNow.plusSeconds(172_800),
        live = PreviewLive,
    )

private val PreviewState =
    CrewState(
        festivalId = "fst_preview",
        crewId = "crew_preview",
        zones = PreviewZones,
        archivesAt = PreviewNow.plusSeconds(86_400),
        festivalName = "원더리벳 2026",
        sessionUserId = "user_me",
        crew = PreviewCrew,
        live = PreviewLive,
        load = CrewLoad.Loaded,
        now = PreviewNow,
    )

@Preview(name = "Crew · 모여 받음", heightDp = 1000)
@Composable
private fun CrewGatherReceivedPreview() {
    CrewContent(state = PreviewState)
}

@Preview(name = "Crew · 끝난 크루")
@Composable
private fun CrewArchivedPreview() {
    CrewContent(state = PreviewState.copy(crew = PreviewCrew.copy(archivedAt = PreviewNow)))
}

@Preview(name = "Crew · 불러오는 중")
@Composable
private fun CrewLoadingPreview() {
    CrewContent(state = PreviewState.copy(crew = null, live = null, load = CrewLoad.Loading))
}

@Preview(name = "Crew · 크루장 메뉴")
@Composable
private fun CrewMenuPreview() {
    CrewContent(state = PreviewState)
    FCSheet(
        item = CrewMenuState(crewName = "락린이들", members = listOf(CrewMenuState.Member("user_b", "준호"))),
        onDismissRequest = {},
    ) { menu ->
        CrewMenuContent(menu = menu)
    }
}

@Preview(name = "CrewCreate · 이름")
@Composable
private fun CrewCreateNamingPreview() {
    CrewCreateContent(state = CrewCreateState(festivalId = "fst_preview", festivalName = "원더리벳 2026", name = "락린이들"))
}

@Preview(name = "CrewCreate · 만든 뒤")
@Composable
private fun CrewCreateCreatedPreview() {
    CrewCreateContent(state = CrewCreateState(festivalId = "fst_preview", step = CrewCreateStep.Created(PreviewCrew)))
}

@Preview(name = "CrewGather · 존")
@Composable
private fun CrewGatherPreview() {
    CrewGatherContent(state = CrewGatherState(crewId = "crew_preview", zones = PreviewZones, recipientCount = 2))
}

private val PreviewInvite =
    FestivalCrewInvite(
        code = "K7P2QX",
        crewName = "펜타 크루",
        festivalId = "fst_preview",
        festivalName = "펜타포트",
        inviterNickname = "민지",
        memberCount = 5,
        expiresAt = PreviewNow.plusSeconds(172_800),
        memberPreview =
            listOf(
                FestivalCrewInvite.Member("민지", null),
                FestivalCrewInvite.Member("준호", null),
                FestivalCrewInvite.Member("서연", null),
            ),
    )

private val PreviewJoinState = CrewJoinState(code = "K7P2QX", hasSession = true, invite = PreviewInvite, load = CrewJoinLoad.Loaded)

@Preview(name = "CrewJoin · 초대", heightDp = 800)
@Composable
private fun CrewJoinPreview() {
    CrewJoinContent(state = PreviewJoinState, now = PreviewNow)
}

@Preview(name = "CrewJoin · 만료", heightDp = 800)
@Composable
private fun CrewJoinExpiredPreview() {
    CrewJoinContent(state = PreviewJoinState, now = PreviewInvite.expiresAt)
}

@Preview(name = "CrewJoin · 정원 초과", heightDp = 800)
@Composable
private fun CrewJoinFullPreview() {
    CrewJoinContent(state = PreviewJoinState.copy(invite = PreviewInvite.copy(memberCount = FestivalCrew.MAX_MEMBERS)), now = PreviewNow)
}

@Preview(name = "CrewJoin · 불러오지 못함")
@Composable
private fun CrewJoinFailedPreview() {
    CrewJoinContent(state = CrewJoinState(code = "K7P2QX", hasSession = false, load = CrewJoinLoad.Failed), now = PreviewNow)
}

@Preview(name = "CrewJoin · 로그인 필요", heightDp = 800)
@Composable
private fun CrewJoinGuestPreview() {
    CrewJoinContent(state = PreviewJoinState.copy(hasSession = false), now = PreviewNow)
}

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun CrewBasicPreview() {
    CrewContent(state = PreviewState.copy(live = PreviewLive.copy(gatherRequest = null)))
}

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun CrewSoloPreview() {
    CrewContent(state = PreviewState.copy(live = PreviewLive.copy(members = PreviewLive.members.take(1), gatherRequest = null)))
}

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun CrewStalePreview() {
    CrewContent(state = PreviewState.copy(now = PreviewNow.plusSeconds(3600), live = PreviewLive.copy(gatherRequest = null)))
}

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun CrewCooldownPreview() {
    CrewContent(state = PreviewState.copy(live = PreviewLive.copy(gatherRequest = null, gatherAvailableAt = PreviewNow.plusSeconds(600))))
}

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun CrewJoinOtherCrewPreview() {
    CrewJoinContent(state = PreviewJoinState, now = PreviewNow)
    io.festicore.ui.designkit.component.popup.FCDialog(
        item = io.festicore.ui.designkit.component.popup.FCDialogItem(
            title = "기존 크루에서 나갈까요?",
            message = "지금 \"기존 크루\"에 있어요. 페스티벌마다 크루는 하나만 들 수 있어서, 나가야 펜타 크루에 들어갈 수 있어요.",
            confirmTitle = "나가고 참여하기",
            onConfirm = {},
        ),
        onDismiss = {},
    )
}

private val ModerationPreviewState = PreviewState.copy(
    live = PreviewLive.copy(
        ownerId = "user_b",
        members = PreviewLive.members.map {
            when (it.id) {
                "user_me" -> it.copy(nickname = "준호")
                "user_b" -> it.copy(nickname = "한솔")
                else -> it.copy(nickname = "민지")
            }
        },
        gatherRequest = null,
    ),
    crew = PreviewCrew.copy(ownerId = "user_b"),
)
private val ModerationPreviewMembers = CrewPresentation.of(ModerationPreviewState, PreviewNow).members

@Preview(name = "S16-E · 크루원 메뉴")
@Composable
private fun CrewMemberMenuPreview() {
    CrewContent(state = ModerationPreviewState)
    CrewModerationOverlay(CrewDestination.Moderation.MemberMenu(ModerationPreviewMembers.last()))
}

@Preview(name = "S16-G · 크루장 메뉴")
@Composable
private fun CrewLeaderReportMenuPreview() {
    CrewContent(state = ModerationPreviewState)
    CrewModerationOverlay(CrewDestination.Moderation.MemberMenu(ModerationPreviewMembers.first { it.isLeader }))
}

@Preview(name = "S16-F · 크루원 신고")
@Composable
private fun CrewMemberReportPreview() {
    CrewContent(state = ModerationPreviewState)
    CrewModerationOverlay(
        CrewDestination.Moderation.Report(
            ModerationPreviewMembers.last(),
            io.festicore.domain.festival.moderation.CrewReportReason.Nickname,
        ),
    )
}

@Preview(name = "S17-C · 크루원 차단 확인")
@Composable
private fun CrewMemberBlockConfirmPreview() {
    CrewContent(state = ModerationPreviewState)
    CrewModerationOverlay(CrewDestination.Moderation.ConfirmBlock(ModerationPreviewMembers.last()))
}

@Preview(name = "S17-D · 크루원 차단 완료")
@Composable
private fun CrewMemberBlockedPreview() {
    CrewContent(
        state = ModerationPreviewState.copy(
            live = ModerationPreviewState.live?.hidingBlockedMembers(setOf("user_c")),
            toast = CrewToast.Blocked("민지"),
        ),
    )
}
