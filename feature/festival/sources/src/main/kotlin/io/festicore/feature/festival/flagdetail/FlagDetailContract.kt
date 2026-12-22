package io.festicore.feature.festival.flagdetail

import io.festicore.domain.bearer.entity.BearerFestival
import io.festicore.domain.bearer.entity.BearerFlagFestival
import io.festicore.domain.festival.entity.FestivalFlagDetail
import io.festicore.domain.festival.entity.FestivalFlagReportReason
import java.time.Instant

/** 화면 본문 단계(iOS `FestivalFlagDetailFeature.State.Content`). */
sealed interface FlagDetailContent {
    data object Loading : FlagDetailContent

    data class Loaded(val detail: FestivalFlagDetail) : FlagDetailContent

    data class Failed(val failure: FlagDetailFailure) : FlagDetailContent
}

/** 첫 조회 실패 종류. */
enum class FlagDetailFailure { NotFound, Blocked, Unavailable }

/** 화면 아래 짧은 안내(iOS `State.Toast`). 홈 위젯 대표 변경 실패도 같은 하단 토스트를 쓴다. */
sealed interface FlagDetailToast {
    data class Followed(val name: String) : FlagDetailToast

    data object FollowLimit : FlagDetailToast

    data object FollowFailed : FlagDetailToast

    data object BlockFailed : FlagDetailToast

    data object AlreadyReported : FlagDetailToast

    /** 신고를 접수했다(차단 안내 팝업을 띄우지 않을 때). */
    data object Reported : FlagDetailToast

    data object PinFailed : FlagDetailToast

    data object ReportFailed : FlagDetailToast

    /** 깃발을 다른 페스티벌로 옮겼다(Android 먼저, 백엔드 #409). */
    data object FestivalTransferred : FlagDetailToast

    data object DeleteFailed : FlagDetailToast

    /** 공동 기수가 지우려 했다(403 `FLAG_NOT_OWNER`). */
    data object DeleteNotOwner : FlagDetailToast
}

/** 팔로우 응답으로 바뀐 값. 다음 조회 결과가 오면 비운다. */
data class FlagDetailFollowOverride(
    val isFollowing: Boolean,
    val followerCount: Int,
)

enum class FlagModerationDialog { ReportReceived, ConfirmBlock, ConfirmDeleteFlag }

/** 공동 기수 초대 결과 팝업(기수 프로필 `BearerProfileAlert`와 같은 문구). */
sealed interface FlagInviteAlert {
    data class Code(val code: String) : FlagInviteAlert

    data class Failed(val message: String) : FlagInviteAlert
}

/** 신고 사유 시트(iOS `FestivalFlagReportFeature.State`). */
data class FlagReportSheetState(val selectedReason: FestivalFlagReportReason? = null)

/**
 * S05 깃발 상세(iOS `FestivalFlagDetailFeature.State`). 대표 깃발은 Android 홈 위젯에서 사용한다.
 * 응답은 [loadGeneration]이 같을 때만 반영한다.
 */
data class FlagDetailState(
    val flagId: String,
    val context: FlagDetailContext,
    val now: Instant,
    val content: FlagDetailContent = FlagDetailContent.Loading,
    /** 마지막으로 상세를 받은 기기 시각. 오프라인 안내에 쓴다. */
    val lastLoadedAt: Instant? = null,
    /** 받은 상세가 있는데 다시 불러오지 못했다. 마지막 상세를 그대로 보인다. */
    val isOffline: Boolean = false,
    val isFollowPending: Boolean = false,
    val isReportPending: Boolean = false,
    val hasReported: Boolean = false,
    val isBlockPending: Boolean = false,
    val moderationDialog: FlagModerationDialog? = null,
    val isPinPending: Boolean = false,
    val pinOverride: Boolean? = null,
    val toast: FlagDetailToast? = null,
    val reportSheet: FlagReportSheetState? = null,
    /** 내 깃발 · 원래 기수 · 공동 기수 없음. 이때만 본문 아래에 '다른 페스티벌로 옮기기' 버튼을 둔다(iOS `showsTransferMenu`). */
    val canTransferFestival: Boolean = false,
    /** 내 깃발 · 원래 기수. 이때만 '깃발 삭제하기'를 둔다. 공동 기수에게는 숨긴다(백엔드 #531). */
    val canDeleteFlag: Boolean = false,
    /** 내가 원래 기수 또는 공동 기수인 깃발의 축제. 있으면 히어로 아래 '기수 보드 열기'를 둔다(iOS와 같다). */
    val bearerFestivalId: String? = null,
    /** 내 깃발이 보드와 다른 페스티벌이면 그 페스티벌 팩의 존 · 공연. 마이에서 열 때 쓴다. */
    val ownFestival: BearerFestival? = null,
    /** 내 깃발이 참여하는 페스티벌(Figma S05 J "참여 페스티벌") */
    val myFestivals: List<BearerFlagFestival> = emptyList(),
    /** 묶음 전체 팔로워 수. 서버가 주지 않으면 null */
    val myGroupFollowerCount: Int? = null,
    val isDeletePending: Boolean = false,
    /** 원래 기수만 '공동 기수 초대하기'를 쓴다(백엔드 invite는 원래 기수만 허용). 보임 여부는 [canDeleteFlag]를 따른다. */
    val isInvitePending: Boolean = false,
    val inviteAlert: FlagInviteAlert? = null,
    val followOverride: FlagDetailFollowOverride? = null,
    val loadGeneration: Int = 0,
) {
    /** 화면에 쓰는 문맥. 다른 페스티벌 깃발이면 존 · 공연을 그 페스티벌 것으로 바꾸고 보드의 내 일정은 섞지 않는다. */
    val displayContext: FlagDetailContext
        get() {
            val own = ownFestival?.takeIf { it.id != context.festivalId } ?: return context
            return context.copy(
                zoneNames = own.zones.associate { it.id to it.name },
                performances =
                    own.sets.associate {
                        it.id to FlagDetailContext.Performance(it.artist, it.stageName ?: "무대 미정", it.startsAt, it.endsAt)
                    },
                mySetIds = emptySet(),
                festivalId = own.id,
            )
        }

    val detail: FestivalFlagDetail? get() = (content as? FlagDetailContent.Loaded)?.detail

    val isFollowing: Boolean get() = followOverride?.isFollowing ?: detail?.isFollowing ?: false

    /** 내가 원래 기수 · 공동 기수인 깃발. 신고 · 차단 · 대표 위젯 토글을 숨기고 내 깃발 화면(Figma S05 J)으로 그린다. */
    val isMine: Boolean get() = detail?.isBearer == true

    val canBlock: Boolean get() = detail?.let { it.isBearer != true } == true

    val showsWidgetPin: Boolean get() = detail != null && context.hasSession && isFollowing

    val isPinned: Boolean get() = showsWidgetPin && (pinOverride ?: detail?.isPinned ?: (context.pinnedFlagId == flagId))

    val followerCount: Int get() = followOverride?.followerCount ?: detail?.followerCount ?: 0

    /** 공유 시트로 보내는 깃발 링크. 앱의 링크 처리가 깃발 상세로 연다. */
    val shareUrl: String get() = "festicore://flag/$flagId"
}

/** iOS `FestivalFlagDetailDelegate`(잠금화면 · 뒤로 제외). 로그인 · 약관은 경계로만 알린다. */
sealed interface FlagDetailSideEffect {
    data object PinChanged : FlagDetailSideEffect

    data class Blocked(
        val flagIds: Set<String>,
        val flagName: String,
    ) : FlagDetailSideEffect

    /** 비로그인 팔로우. 부모가 팔로우 로그인 시트를 띄운다(iOS `loginRequested`). */
    data object LoginRequested : FlagDetailSideEffect

    /** 비로그인 신고. 부모가 일반 로그인 시트를 띄운다(iOS `reportLoginRequested`). */
    data object ReportLoginRequested : FlagDetailSideEffect

    /** 약관 재동의가 필요한 팔로우 · 신고. */
    data object TermsAcceptanceRequested : FlagDetailSideEffect

    /** 상세에서 팔로우를 바꿨다. 부모가 깃발 목록 카드에 반영한다. */
    data class FollowChanged(
        val flagId: String,
        val isFollowing: Boolean,
        val followerCount: Int,
    ) : FlagDetailSideEffect

    /** 메뉴에서 '다른 페스티벌로 옮기기'를 눌렀다. 부모가 이동 화면을 연다. */
    data class FestivalTransferRequested(val flagId: String) : FlagDetailSideEffect

    /** '기수 보드 열기'를 눌렀다. 부모가 기수 보드를 연다. */
    data class BearerBoardRequested(
        val festivalId: String,
        val flagId: String,
        val opensZonePicker: Boolean = false,
    ) : FlagDetailSideEffect

    /** ⋯ 메뉴의 '깃발 프로필 수정'. 부모가 프로필 수정 화면을 연다. */
    data class ProfileEditRequested(
        val festivalId: String,
        val flagId: String,
    ) : FlagDetailSideEffect

    /** 깃발을 지웠다. 부모가 화면을 닫고 깃발 목록을 다시 불러온다. */
    data object FlagDeleted : FlagDetailSideEffect

    /** '차단 목록 보기'를 눌렀다. 부모가 마이 탭의 차단 목록을 연다(iOS `blockedListTapped`). */
    data object BlockedListRequested : FlagDetailSideEffect

    /** 깃발 링크 공유(iOS `ShareLink`). Screen이 시스템 공유 시트를 연다. */
    data class ShareRequested(
        val url: String,
        val title: String,
    ) : FlagDetailSideEffect
}
