package io.festicore.feature.festival.flagdetail

import android.content.Intent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.festicore.domain.bearer.entity.BearerFlagFestival
import io.festicore.domain.festival.entity.FestivalFlagDetail
import io.festicore.domain.festival.entity.FestivalFlagReportReason
import io.festicore.feature.festival.accessibility.FestivalAccessibilityId
import io.festicore.feature.festival.crew.withEulReul
import io.festicore.feature.festival.flag.FlagPresentation
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.view.TrackScreen
import io.festicore.ui.designkit.R
import io.festicore.ui.designkit.component.action.FCButton
import io.festicore.ui.designkit.component.action.FCButtonSize
import io.festicore.ui.designkit.component.action.FCButtonStyle
import io.festicore.ui.designkit.component.action.FCOverflowMenu
import io.festicore.ui.designkit.component.action.FCOverflowMenuItem
import io.festicore.ui.designkit.component.ad.FestiCoreAdPlacement
import io.festicore.ui.designkit.component.ad.FestiCoreAdSlot
import io.festicore.ui.designkit.component.card.FCEmptyCard
import io.festicore.ui.designkit.component.card.FCFlagHero
import io.festicore.ui.designkit.component.card.FCFlagNowCard
import io.festicore.ui.designkit.component.card.FCFlagNowCardState
import io.festicore.ui.designkit.component.card.FCPlanPrivate
import io.festicore.ui.designkit.component.label.FCOfflineBadge
import io.festicore.ui.designkit.component.label.FCStatusChipStatus
import io.festicore.ui.designkit.component.layout.fcScrollBottomInset
import io.festicore.ui.designkit.component.list.FCListRow
import io.festicore.ui.designkit.component.list.FCPlanRow
import io.festicore.ui.designkit.component.list.FCPlanRowState
import io.festicore.ui.designkit.component.list.FCSectionHeader
import io.festicore.ui.designkit.component.modal.FCSheet
import io.festicore.ui.designkit.component.navigation.FCTopBar
import io.festicore.ui.designkit.component.navigation.FCTopBarStyle
import io.festicore.ui.designkit.component.popup.FCDialog
import io.festicore.ui.designkit.component.popup.FCDialogItem
import io.festicore.ui.designkit.component.popup.FCDialogTextAlign
import io.festicore.ui.designkit.component.skeleton.FCSkeletonShape
import io.festicore.ui.designkit.component.skeleton.FCSkeletonView
import io.festicore.ui.designkit.component.toast.FCToast
import io.festicore.ui.designkit.component.toast.FCToastItem
import io.festicore.ui.designkit.component.toast.FCToastOverlay
import io.festicore.ui.designkit.tokens.FestiCoreRadius
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import io.festicore.ui.designkit.tokens.FestiCoreSpacing
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import io.festicore.ui.designkit.typography.textStyle
import io.festicore.ui.designkit.typography.textStyleWithoutLineBox
import io.festicore.ui.sharedui.remoteimage.FCRemoteImage
import io.festicore.ui.sharedui.sheet.FCReportSheet
import io.festicore.ui.sharedui.toast.FCToastItems
import java.text.NumberFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

/** iOS `FestivalFlagDetailView` · `FestivalFlagDetailSkeletonView.Metric`. 토큰에 없는 고유 크기만 둔다. */
private val PlaceholderIconSize = 36.dp
private val SkeletonHeroHeight = 360.dp
private val SkeletonNowCardHeight = 106.dp
private val SkeletonPlanListHeight = 286.dp

/** 신고 사유 순서(iOS `FestivalFlagReportReason.allCases`). */
private val ReportReasons = FestivalFlagReportReason.entries

/**
 * S05 깃발 상세(iOS `FestivalFlagDetailView`). 화면에 들어오고 나갈 때 [FlagDetailViewModel.onAppeared] · [FlagDetailViewModel.onDisappeared]를 보낸다.
 * 뒤로 · 로그인 · 약관 재동의 · 팔로우 변경은 경계 콜백으로만 알리고, 공유는 시스템 공유 시트로 연다.
 */
@Composable
fun FlagDetailScreen(
    viewModel: FlagDetailViewModel,
    onBack: () -> Unit,
    onLoginRequested: () -> Unit,
    onReportLoginRequested: () -> Unit,
    onTermsAcceptanceRequested: () -> Unit,
    onFollowChanged: (FlagDetailSideEffect.FollowChanged) -> Unit,
    onPinChanged: () -> Unit = {},
    modifier: Modifier = Modifier,
    onFestivalTransferRequested: (flagId: String) -> Unit = {},
    onBearerBoardRequested: (festivalId: String, flagId: String, opensZonePicker: Boolean) -> Unit = { _, _, _ -> },
    onBlocked: (FlagDetailSideEffect.Blocked) -> Unit = { onBack() },
    onBlockedListRequested: () -> Unit = {},
    onFlagDeleted: () -> Unit = { onBack() },
    onProfileEditRequested: (festivalId: String, flagId: String) -> Unit = { _, _ -> },
) {
    TrackScreen(AnalyticsScreen.FlagDetail)
    val state by viewModel.collectAsState()
    val context = LocalContext.current
    viewModel.collectSideEffect { sideEffect ->
        when (sideEffect) {
            FlagDetailSideEffect.PinChanged -> onPinChanged()

            is FlagDetailSideEffect.Blocked -> onBlocked(sideEffect)

            FlagDetailSideEffect.LoginRequested -> onLoginRequested()

            FlagDetailSideEffect.ReportLoginRequested -> onReportLoginRequested()

            FlagDetailSideEffect.TermsAcceptanceRequested -> onTermsAcceptanceRequested()

            is FlagDetailSideEffect.FollowChanged -> onFollowChanged(sideEffect)

            is FlagDetailSideEffect.FestivalTransferRequested -> onFestivalTransferRequested(sideEffect.flagId)

            is FlagDetailSideEffect.BearerBoardRequested -> onBearerBoardRequested(
                sideEffect.festivalId,
                sideEffect.flagId,
                sideEffect.opensZonePicker,
            )

            FlagDetailSideEffect.BlockedListRequested -> onBlockedListRequested()

            FlagDetailSideEffect.FlagDeleted -> onFlagDeleted()

            is FlagDetailSideEffect.ProfileEditRequested -> onProfileEditRequested(sideEffect.festivalId, sideEffect.flagId)

            is FlagDetailSideEffect.ShareRequested -> {
                val send =
                    Intent(Intent.ACTION_SEND)
                        .setType("text/plain")
                        .putExtra(Intent.EXTRA_TEXT, sideEffect.url)
                        .putExtra(Intent.EXTRA_TITLE, sideEffect.title)
                context.startActivity(Intent.createChooser(send, sideEffect.title))
            }
        }
    }
    DisposableEffect(viewModel) {
        viewModel.onAppeared()
        onDispose { viewModel.onDisappeared() }
    }
    FlagDetailContent(
        state = state,
        modifier = modifier,
        onBack = {
            viewModel.onBackTapped()
            onBack()
        },
        onShareTapped = viewModel::onShareTapped,
        onRetryTapped = viewModel::onRetryTapped,
        onFollowTapped = viewModel::onFollowTapped,
        onWidgetPinChanged = viewModel::onWidgetPinChanged,
        onReportTapped = viewModel::onReportTapped,
        onBlockTapped = viewModel::onBlockTapped,
        onBlockConfirmed = viewModel::onBlockConfirmed,
        onModerationDialogDismissed = viewModel::onModerationDialogDismissed,
        onReportReasonSelected = viewModel::onReportReasonSelected,
        onReportSubmitTapped = viewModel::onReportSubmitTapped,
        onReportSheetDismissed = viewModel::onReportSheetDismissed,
        onTransferTapped = viewModel::onTransferTapped,
        onBlockedListRequested = viewModel::onBlockedListTapped,
        onDeleteFlagTapped = viewModel::onDeleteFlagTapped,
        onDeleteFlagConfirmed = viewModel::onDeleteFlagConfirmed,
        onInviteTapped = viewModel::onInviteTapped,
        onBearerBoardTapped = viewModel::onBearerBoardTapped,
        onPostLocationTapped = viewModel::onPostLocationTapped,
        onEditProfileTapped = viewModel::onEditProfileTapped,
        onMyFestivalTapped = viewModel::onMyFestivalTapped,
        onInviteAlertDismissed = viewModel::onInviteAlertDismissed,
    )
}

/** State만 받는 깃발 상세 UI. Preview가 쓴다. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FlagDetailContent(
    state: FlagDetailState,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onShareTapped: () -> Unit = {},
    onRetryTapped: () -> Unit = {},
    onFollowTapped: () -> Unit = {},
    onReportTapped: () -> Unit = {},
    onReportReasonSelected: (FestivalFlagReportReason) -> Unit = {},
    onReportSubmitTapped: () -> Unit = {},
    onReportSheetDismissed: () -> Unit = {},
    onTransferTapped: () -> Unit = {},
    onWidgetPinChanged: (Boolean) -> Unit = {},
    onBlockTapped: () -> Unit = {},
    onBlockConfirmed: () -> Unit = {},
    onModerationDialogDismissed: (FlagModerationDialog) -> Unit = {},
    onBlockedListRequested: () -> Unit = {},
    onDeleteFlagTapped: () -> Unit = {},
    onDeleteFlagConfirmed: () -> Unit = {},
    onInviteTapped: () -> Unit = {},
    onBearerBoardTapped: () -> Unit = {},
    onPostLocationTapped: () -> Unit = {},
    onInviteAlertDismissed: () -> Unit = {},
    onEditProfileTapped: () -> Unit = {},
    onMyFestivalTapped: (BearerFlagFestival) -> Unit = {},
) {
    var isMenuOpen by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    var topBarHeight by remember { mutableIntStateOf(0) }
    var heroHeight by remember { mutableIntStateOf(0) }
    val offlineText = FlagDetailPresentation.offlineText(state)
    // 스크롤이 상단 바 높이 이상 · 히어로 높이 이하일 때만 사진 위 스타일. 오프라인 배지가 보이면 기본 스타일로 둔다.
    val isOnImage by remember(state.detail, offlineText) {
        derivedStateOf {
            state.detail != null && topBarHeight > 0 &&
                scrollState.value >= topBarHeight && scrollState.value <= heroHeight && offlineText == null
        }
    }
    Box(modifier = modifier.fillMaxSize().background(FestiCoreSemanticColor.backgroundNormal.color)) {
        HeaderOverlay(
            header = {
                Column(
                    modifier =
                        Modifier
                            .testTag(FestivalAccessibilityId.FLAG_DETAIL_HEADER)
                            .onSizeChanged { topBarHeight = it.height }
                            .then(if (isOnImage) Modifier else Modifier.background(FestiCoreSemanticColor.backgroundNormal.color))
                            .semantics {
                                isTraversalGroup = true
                                traversalIndex = -1f
                            }
                            .pointerInput(Unit) {
                                awaitPointerEventScope {
                                    while (true) {
                                        // Main pass reaches children first, so Back/Share retain their click handling.
                                        awaitPointerEvent().changes.forEach { it.consume() }
                                    }
                                }
                            },
                ) {
                    val detail = state.detail
                    FCTopBar(
                        style = if (isOnImage) FCTopBarStyle.BackOnImage else FCTopBarStyle.Back,
                        title = if (state.content == FlagDetailContent.Failed(FlagDetailFailure.Blocked)) "깃발" else detail?.name.orEmpty(),
                        trailingIcon = if (state.isMine) R.drawable.ic_ellipsis_24 else R.drawable.ic_share_nodes,
                        trailingAccessibilityLabel = if (state.isMine) "더보기" else "공유",
                        isTrailingActive = isMenuOpen,
                        onBack = onBack,
                        onTrailingAction = when {
                            detail == null -> null
                            state.isMine -> ({ isMenuOpen = true })
                            else -> onShareTapped
                        },
                    )
                    if (isMenuOpen) {
                        val canManage = state.canDeleteFlag && !state.isOffline
                        FCOverflowMenu(
                            items = listOfNotNull(
                                FCOverflowMenuItem("공유하기", icon = R.drawable.ic_share_nodes, onClick = onShareTapped),
                                FCOverflowMenuItem("깃발 프로필 수정", icon = R.drawable.ic_gear_24, onClick = onEditProfileTapped)
                                    .takeIf { state.bearerFestivalId != null && !state.isOffline },
                                FCOverflowMenuItem(
                                    "깃발 삭제",
                                    isDestructive = true,
                                    icon = R.drawable.ic_trash_can_20,
                                    onClick = onDeleteFlagTapped,
                                ).takeIf {
                                    canManage
                                },
                            ),
                            offset = IntOffset(
                                x = -with(LocalDensity.current) {
                                    FestiCoreSpacing.paddingP16.roundToPx()
                                },
                                y = topBarHeight,
                            ),
                            onDismiss = { isMenuOpen = false },
                        )
                    }
                    if (offlineText != null) FCOfflineBadge(offlineText)
                }
            },
        ) { headerHeight ->
            val headerPadding = with(LocalDensity.current) { headerHeight.toDp() }
            when (val content = state.content) {
                FlagDetailContent.Loading -> Box(Modifier.fillMaxSize().padding(top = headerPadding)) { Skeleton() }

                is FlagDetailContent.Failed -> Box(Modifier.fillMaxSize().padding(top = headerPadding)) {
                    when (content.failure) {
                        FlagDetailFailure.NotFound -> NotFound()
                        FlagDetailFailure.Blocked -> BlockedFlag(onBlockedListRequested)
                        FlagDetailFailure.Unavailable -> Retry(onRetryTapped)
                    }
                }

                is FlagDetailContent.Loaded -> {
                    val focusScroll = remember(headerHeight) {
                        object : BringIntoViewSpec {
                            override fun calculateScrollDistance(
                                offset: Float,
                                size: Float,
                                containerSize: Float,
                            ): Float =
                                super.calculateScrollDistance(offset - headerHeight, size, (containerSize - headerHeight).coerceAtLeast(0f))
                        }
                    }
                    CompositionLocalProvider(LocalBringIntoViewSpec provides focusScroll) {
                        Loaded(
                            state = state,
                            detail = content.detail,
                            scrollState = scrollState,
                            headerHeight = headerHeight,
                            isOnImage = isOnImage,
                            onHeroHeightChanged = { heroHeight = it },
                            onWidgetPinChanged = onWidgetPinChanged,
                            onFollowTapped = onFollowTapped,
                            onReportTapped = onReportTapped,
                            onBlockTapped = onBlockTapped,
                            onTransferTapped = onTransferTapped,
                            onDeleteFlagTapped = onDeleteFlagTapped,
                            onInviteTapped = onInviteTapped,
                            onBearerBoardTapped = onBearerBoardTapped,
                            onPostLocationTapped = onPostLocationTapped,
                            onMyFestivalTapped = onMyFestivalTapped,
                        )
                    }
                }
            }
        }
        Toast(toast = state.toast, modifier = Modifier.align(Alignment.BottomCenter))
    }
    state.inviteAlert?.let { alert ->
        FCDialog(
            item = when (alert) {
                is FlagInviteAlert.Code -> FCDialogItem(
                    title = "공동 기수 초대 코드",
                    message = "${alert.code}\n24시간 안에 함께할 기수가 기수 인증 코드에 입력하면 돼요.",
                    confirmTitle = "확인",
                    cancelTitle = "닫기",
                    onConfirm = {},
                )

                is FlagInviteAlert.Failed ->
                    FCDialogItem(title = "초대하지 못했어요", message = alert.message, confirmTitle = "확인", cancelTitle = "닫기", onConfirm = {})
            },
            onDismiss = onInviteAlertDismissed,
        )
    }
    val detail = state.detail
    if (detail != null) {
        when (val dialog = state.moderationDialog) {
            FlagModerationDialog.ReportReceived -> FCDialog(
                item = FCDialogItem(
                    title = "신고를 접수했어요",
                    message = if (state.canBlock) {
                        "운영팀이 확인할게요. 이 깃발을 더 보고 싶지 않다면 차단할 수 있어요."
                    } else {
                        "운영팀이 확인할게요."
                    },
                    confirmTitle = if (state.canBlock) "차단하기" else "닫기",
                    cancelTitle = "닫기".takeIf { state.canBlock },
                    onConfirm = if (state.canBlock) {
                        onBlockConfirmed
                    } else {
                        { onModerationDialogDismissed(dialog) }
                    },
                ),
                onDismiss = { onModerationDialogDismissed(dialog) },
                textAlign = FCDialogTextAlign.Center,
                confirmStyle = if (state.canBlock) FCButtonStyle.Negative else FCButtonStyle.Primary,
                dismissOnConfirm = false,
            )

            FlagModerationDialog.ConfirmBlock -> FCDialog(
                item = FCDialogItem(
                    title = "${detail.name.withEulReul()} 차단할까요?",
                    message = "이 기수의 깃발이 목록, 라이브 보드, 알림에서\n보이지 않고 팔로우도 끊겨요.",
                    confirmTitle = "차단하기",
                    onConfirm = onBlockConfirmed,
                ),
                onDismiss = { onModerationDialogDismissed(dialog) },
                textAlign = FCDialogTextAlign.Center,
                confirmStyle = FCButtonStyle.Negative,
                dismissOnConfirm = false,
            )

            FlagModerationDialog.ConfirmDeleteFlag -> FCDialog(
                item = FCDialogItem(
                    title = "${detail.name} 깃발을 삭제할까요?",
                    message = "팔로워 ${NumberFormat.getIntegerInstance(
                        Locale.KOREA,
                    ).format(state.myGroupFollowerCount ?: state.followerCount)}명과 오늘 계획이 함께 사라지고\n되돌릴 수 없어요.",
                    confirmTitle = "삭제",
                    onConfirm = onDeleteFlagConfirmed,
                ),
                onDismiss = { onModerationDialogDismissed(dialog) },
                textAlign = FCDialogTextAlign.Center,
                confirmStyle = FCButtonStyle.Negative,
                dismissOnConfirm = false,
            )

            null -> Unit
        }
    }
    ReportSheet(
        sheet = state.reportSheet,
        onReasonSelected = onReportReasonSelected,
        onSubmit = onReportSubmitTapped,
        onDismiss = onReportSheetDismissed,
    )
}

/** 헤더를 먼저 측정하되, 본문 아래가 아니라 본문 위에 그린다. */
@Composable
private fun HeaderOverlay(header: @Composable () -> Unit, content: @Composable (Int) -> Unit) {
    SubcomposeLayout(Modifier.fillMaxSize()) { constraints ->
        val headerPlaceable = subcompose("header", header).single().measure(constraints.copy(minHeight = 0))
        val contentPlaceable = subcompose("content") { content(headerPlaceable.height) }.single().measure(constraints)
        layout(constraints.maxWidth, constraints.maxHeight) {
            contentPlaceable.placeRelative(0, 0)
            headerPlaceable.placeRelative(0, 0)
        }
    }
}

@Composable
private fun Loaded(
    state: FlagDetailState,
    detail: FestivalFlagDetail,
    scrollState: ScrollState,
    headerHeight: Int,
    isOnImage: Boolean,
    onWidgetPinChanged: (Boolean) -> Unit,
    onHeroHeightChanged: (Int) -> Unit,
    onFollowTapped: () -> Unit,
    onReportTapped: () -> Unit,
    onBlockTapped: () -> Unit,
    onTransferTapped: () -> Unit,
    onDeleteFlagTapped: () -> Unit,
    onInviteTapped: () -> Unit,
    onBearerBoardTapped: () -> Unit,
    onPostLocationTapped: () -> Unit,
    onMyFestivalTapped: (BearerFlagFestival) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().testTag(
            FestivalAccessibilityId.FLAG_DETAIL_SCROLL,
        ).verticalScroll(scrollState).fcScrollBottomInset(),
    ) {
        Spacer(Modifier.height(with(LocalDensity.current) { headerHeight.toDp() }))
        FCFlagHero(
            name = detail.name,
            followers = FlagPresentation.followersText(state.followerCount),
            tags = FlagDetailPresentation.tagTitles(state),
            status = chipStatus(detail.status),
            intro = detail.bio?.let { "“$it”" }.orEmpty(),
            isFollowing = state.isFollowing,
            modifier = Modifier.testTag(FestivalAccessibilityId.FLAG_DETAIL_HERO).onSizeChanged { onHeroHeightChanged(it.height) },
            isFollowEnabled = !state.isOffline && (state.isMine || !state.isFollowPending),
            isMine = state.isMine,
            actionTitle = if (state.isMine) "기수 보드" else "팔로우",
            // 내 깃발인데 기수 축제를 아직 못 읽었으면 누를 곳이 없어 숨긴다.
            showsAction = !state.isMine || state.bearerFestivalId != null,
            onFollow = if (state.isMine) onBearerBoardTapped else onFollowTapped,
        ) {
            HeroBackground(
                detail,
                imageModifier = if (isOnImage) flagHeroHeaderBlur(scrollState, headerHeight) else Modifier,
            )
        }
        Column(
            modifier =
                Modifier.padding(
                    start = FestiCoreSpacing.paddingP16,
                    end = FestiCoreSpacing.paddingP16,
                    top = FestiCoreSpacing.paddingP20,
                    bottom = FestiCoreSpacing.paddingP4,
                ),
            verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP20),
        ) {
            if (state.isMine) {
                MyNowCard(state, onPostLocationTapped)
            } else {
                NowCard(FlagDetailPresentation.nowCard(state))
            }
            if (state.showsWidgetPin && !state.isMine) {
                val enabled = !state.isPinPending && !state.isFollowPending && !state.isOffline
                val label = "홈 위젯 대표 깃발"
                FCListRow(
                    label = label,
                    isOn = state.isPinned,
                    modifier = Modifier.clip(RoundedCornerShape(FestiCoreRadius.r16)).clickable(enabled = enabled, role = Role.Switch) {
                        onWidgetPinChanged(!state.isPinned)
                    }.clearAndSetSemantics {
                        contentDescription = label
                        role = Role.Switch
                        toggleableState = ToggleableState(state.isPinned)
                        if (enabled) {
                            onClick {
                                onWidgetPinChanged(!state.isPinned)
                                true
                            }
                        } else {
                            disabled()
                        }
                    },
                    onIsOnChange = { if (enabled) onWidgetPinChanged(it) },
                )
            }
            PlanSection(detail, FlagDetailPresentation.planRows(state))
            if (state.myFestivals.isNotEmpty()) MyFestivalSection(state, onMyFestivalTapped)
            if (!state.isOffline && !state.isMine) FestiCoreAdSlot(FestiCoreAdPlacement.FlagDetail)
            // iOS: 옮기기 · 신고 줄을 간격 12로 쌓고 위 패딩 8을 둔다(Figma 신고 줄 위 패딩 8).
            // iOS는 광고가 그려지면 이 8을 빼지만, Android 광고 칸은 비어 있는지 알 수 없어 늘 둔다(오프라인 전환 때 본문 높이가 튀지 않게).
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = FestiCoreSpacing.paddingP8),
                verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP12),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (state.canTransferFestival && !state.isOffline) {
                    ModerationAction("다른 페스티벌로 옮기기", enabled = true, onClick = onTransferTapped)
                }
                if (state.canDeleteFlag && !state.isOffline) {
                    ModerationAction("공동 기수 초대하기", enabled = !state.isInvitePending, onClick = onInviteTapped)
                }
                if (!state.isMine) {
                    Row(horizontalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP16)) {
                        ModerationAction("신고하기", enabled = !state.isReportPending, onClick = onReportTapped)
                        if (state.canBlock) {
                            ModerationAction("차단하기", enabled = !state.isBlockPending, onClick = onBlockTapped)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModerationAction(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        modifier = Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        style = FestiCoreTextStyle.baseFootnoteMedium.textStyle,
        color = FestiCoreSemanticColor.labelAssistive.color,
    )
}

@Composable
private fun HeroBackground(detail: FestivalFlagDetail, imageModifier: Modifier) {
    val url = detail.photoUrl ?: detail.thumbnailUrl
    if (url != null) {
        FCRemoteImage(
            url = url,
            modifier = Modifier.fillMaxSize(),
            placeholderIcon = R.drawable.ic_flag,
            placeholderIconSize = PlaceholderIconSize,
            imageModifier = imageModifier,
        )
    } else {
        Box(modifier = Modifier.fillMaxSize().background(FestiCoreSemanticColor.backgroundElevated.color))
    }
}

@Composable
private fun NowCard(now: FlagDetailNow?) {
    when (now) {
        is FlagDetailNow.Located ->
            FCFlagNowCard(
                if (now.isMuted) {
                    FCFlagNowCardState.Muted(zone = now.zone, activity = now.activity, source = now.source)
                } else {
                    FCFlagNowCardState.Active(zone = now.zone, activity = now.activity, source = now.source)
                },
            )

        FlagDetailNow.Ended -> FCFlagNowCard(FCFlagNowCardState.Ended())

        null -> Unit
    }
}

/** 내 깃발의 지금 카드(Figma S05 J). 올리기는 기수 보드에서 한다. */
@Composable
private fun MyNowCard(state: FlagDetailState, onPostTapped: () -> Unit) {
    val (zone, meta) = FlagDetailPresentation.myNowTexts(state) ?: return
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(FestiCoreSemanticColor.backgroundElevated.color, RoundedCornerShape(FestiCoreRadius.r20))
                .padding(FestiCoreSpacing.paddingP20),
        verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP12),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP4)) {
            Text(
                text = "지금 위치",
                style = FestiCoreTextStyle.baseFootnoteMedium.textStyle,
                color = FestiCoreSemanticColor.labelNeutral.color,
            )
            Text(text = zone, style = FestiCoreTextStyle.baseTitle2Bold.textStyle, color = FestiCoreSemanticColor.labelStrong.color)
            Text(
                text = meta,
                style = FestiCoreTextStyle.baseFootnoteRegular.textStyle,
                color = FestiCoreSemanticColor.labelAssistive.color,
            )
        }
        if (state.bearerFestivalId != null && !state.isOffline) {
            FCButton(title = "지금 위치 올리기", isFullWidth = true, onClick = onPostTapped)
        }
    }
}

@Composable
private fun MyFestivalSection(state: FlagDetailState, onTapped: (BearerFlagFestival) -> Unit) {
    val today = LocalDate.ofInstant(state.now, ZoneId.of("Asia/Seoul"))
    Column(verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP12)) {
        FCSectionHeader(title = "참여 페스티벌")
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(FestiCoreRadius.r16))
                    .background(FestiCoreSemanticColor.backgroundElevated.color),
        ) {
            state.myFestivals.forEach { festival ->
                val isCurrent = festival.festivalId == state.displayContext.festivalId
                FCListRow(
                    label = festival.displayTitle(today),
                    isSelected = true.takeIf { isCurrent },
                    onClick = { onTapped(festival) }.takeUnless { isCurrent },
                )
            }
        }
    }
}

@Composable
private fun PlanSection(detail: FestivalFlagDetail, rows: List<FlagDetailPlanRow>) {
    Column(verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP8)) {
        FCSectionHeader(title = "오늘 계획", actionTitle = if (detail.isPlanVisible) "기수가 정한 순서예요" else null)
        when {
            !detail.isPlanVisible -> FCPlanPrivate()

            detail.planSetIds.isEmpty() -> FCPlanPrivate(title = "오늘 계획이 아직 없어요", message = "기수가 계획을 올리면 여기에서 볼 수 있어요")

            rows.isEmpty() -> FCPlanPrivate(title = "공연 정보를 아직 받지 못했어요", message = "축제 팩을 받으면 계획을 볼 수 있어요")

            else ->
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(FestiCoreSemanticColor.backgroundElevated.color, RoundedCornerShape(FestiCoreRadius.r16))
                            .padding(vertical = FestiCoreSpacing.paddingP4),
                ) {
                    rows.forEach { row ->
                        FCPlanRow(
                            time = row.time,
                            artist = row.artist,
                            stage = row.stage,
                            state = planState(row.timing),
                            isMine = row.isMine,
                        )
                    }
                }
        }
    }
}

@Composable
private fun NotFound() {
    FCEmptyCard(
        title = "깃발을 찾을 수 없어요",
        message = "숨겨졌거나 더 이상 공개하지 않는 깃발이에요.",
        modifier = Modifier.fillMaxWidth().padding(FestiCoreSpacing.paddingP16),
    )
}

@Composable
private fun BlockedFlag(onBlockedListRequested: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(FestiCoreSpacing.paddingP16),
        verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP16, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP8)) {
            Text(
                "차단한 기수의 깃발이에요",
                style = FestiCoreTextStyle.baseHeadlineBold.textStyleWithoutLineBox,
                color = FestiCoreSemanticColor.labelNormal.color,
            )
            Text(
                "차단 목록에서 차단을 풀면 볼 수 있어요",
                style = FestiCoreTextStyle.baseFootnoteRegular.textStyleWithoutLineBox,
                color = FestiCoreSemanticColor.labelAssistive.color,
            )
        }
        FCButton(title = "차단 목록 보기", style = FCButtonStyle.Secondary, size = FCButtonSize.Medium, onClick = onBlockedListRequested)
    }
}

@Composable
private fun Retry(onRetryTapped: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP12, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "깃발 정보를 불러오지 못했어요",
            style = FestiCoreTextStyle.baseBodyMedium.textStyleWithoutLineBox,
            color = FestiCoreSemanticColor.labelNeutral.color,
        )
        FCButton(title = "다시 시도", style = FCButtonStyle.Secondary, size = FCButtonSize.Medium, onClick = onRetryTapped)
    }
}

/** Figma S05 실측: 히어로 360 → P20 → 지금 카드 106 → P24 → 계획 286. */
@Composable
private fun Skeleton() {
    Column(modifier = Modifier.fillMaxSize().testTag(FestivalAccessibilityId.FLAG_DETAIL_SKELETON)) {
        FCSkeletonView(FCSkeletonShape.Rect, Modifier.fillMaxWidth().height(SkeletonHeroHeight))
        Column(
            modifier = Modifier.padding(
                start = FestiCoreSpacing.paddingP16,
                end = FestiCoreSpacing.paddingP16,
                top = FestiCoreSpacing.paddingP20,
            ),
            verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP24),
        ) {
            FCSkeletonView(FCSkeletonShape.Round(), Modifier.fillMaxWidth().height(SkeletonNowCardHeight))
            FCSkeletonView(FCSkeletonShape.Round(), Modifier.fillMaxWidth().height(SkeletonPlanListHeight))
        }
    }
}

@Composable
private fun ReportSheet(
    sheet: FlagReportSheetState?,
    onReasonSelected: (FestivalFlagReportReason) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    FCSheet(isPresented = sheet != null, onDismissRequest = onDismiss) {
        TrackScreen(AnalyticsScreen.FlagReport)
        FCReportSheet(
            selection = sheet?.selectedReason?.let(ReportReasons::indexOf),
            options = ReportReasons.map(::reportTitle),
            onSelect = { onReasonSelected(ReportReasons[it]) },
            onSubmit = { onSubmit() },
        )
    }
}

/** 아래에서 나타나는 토스트. 만료(2초)는 ViewModel이 맡는다. 사라지는 동안 마지막 문구를 둔다. */
@Composable
private fun Toast(toast: FlagDetailToast?, modifier: Modifier) {
    var last by remember { mutableStateOf(toast) }
    if (toast != null) last = toast
    FCToastOverlay(visible = toast != null, modifier = modifier) {
        last?.let { item ->
            val iconColor = if (item is FlagDetailToast.Followed) FestiCoreSemanticColor.staticLime else FestiCoreSemanticColor.staticWhite
            FCToast(toastItem(item), iconColor = iconColor.color)
        }
    }
}

private fun toastItem(toast: FlagDetailToast): FCToastItem = when (toast) {
    is FlagDetailToast.Followed -> FCToastItems.followed(toast.name)
    FlagDetailToast.FollowLimit -> info("팔로우는 100개까지 할 수 있어요")
    FlagDetailToast.FollowFailed -> info("팔로우를 바꾸지 못했어요. 잠시 후 다시 시도해 주세요")
    FlagDetailToast.BlockFailed -> info("차단하지 못했어요. 잠시 후 다시 시도해 주세요")
    FlagDetailToast.Reported -> FCToastItem(icon = R.drawable.ic_check, message = "신고를 접수했어요")
    FlagDetailToast.AlreadyReported -> FCToastItem(icon = null, message = "이미 신고한 깃발이에요")
    FlagDetailToast.PinFailed -> info("홈 위젯 대표 깃발을 바꾸지 못했어요")
    FlagDetailToast.ReportFailed -> info("신고하지 못했어요. 잠시 후 다시 시도해 주세요")
    FlagDetailToast.FestivalTransferred -> FCToastItem(icon = R.drawable.ic_check, message = "다른 페스티벌로 옮겼어요")
    FlagDetailToast.DeleteFailed -> info("깃발을 삭제하지 못했어요. 잠시 후 다시 시도해 주세요")
    FlagDetailToast.DeleteNotOwner -> info("원래 기수만 깃발을 지울 수 있어요")
}

private fun info(message: String) = FCToastItem(icon = R.drawable.ic_circle_info_16, message = message)

private fun reportTitle(reason: FestivalFlagReportReason): String = when (reason) {
    FestivalFlagReportReason.Fake -> "가짜 깃발이에요"
    FestivalFlagReportReason.Inappropriate -> "부적절한 사진이나 소개예요"
    FestivalFlagReportReason.Other -> "기타"
}

private fun chipStatus(status: FestivalFlagDetail.Status): FCStatusChipStatus = when (status) {
    FestivalFlagDetail.Status.Active -> FCStatusChipStatus.Active
    FestivalFlagDetail.Status.Resting -> FCStatusChipStatus.Resting
    FestivalFlagDetail.Status.Scheduled -> FCStatusChipStatus.Scheduled
    FestivalFlagDetail.Status.Ended -> FCStatusChipStatus.EndedToday
}

private fun planState(timing: FlagDetailPlanRow.Timing): FCPlanRowState = when (timing) {
    FlagDetailPlanRow.Timing.Upcoming -> FCPlanRowState.Upcoming
    FlagDetailPlanRow.Timing.Now -> FCPlanRowState.Now
    FlagDetailPlanRow.Timing.Past -> FCPlanRowState.Past
}
