package io.festicore.feature.festival.prepguide

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.festicore.feature.festival.flag.FilterChips
import io.festicore.feature.festival.flag.FlagCard
import io.festicore.feature.festival.flag.FlagPresentation
import io.festicore.feature.festival.flag.FlagSideEffect
import io.festicore.feature.festival.flag.FlagState
import io.festicore.feature.festival.flag.FlagTag
import io.festicore.feature.festival.flag.FlagToast
import io.festicore.feature.festival.flag.FlagViewModel
import io.festicore.feature.festival.flag.FlagViewState
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.view.TrackScreen
import io.festicore.ui.designkit.component.action.FCButton
import io.festicore.ui.designkit.component.action.FCButtonStyle
import io.festicore.ui.designkit.component.card.FCEmptyCard
import io.festicore.ui.designkit.component.navigation.FCStepHeader
import io.festicore.ui.designkit.component.skeleton.FCSkeletonShape
import io.festicore.ui.designkit.component.skeleton.FCSkeletonView
import io.festicore.ui.designkit.tokens.FestiCoreRadius
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import io.festicore.ui.designkit.tokens.FestiCoreSpacing
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import io.festicore.ui.designkit.typography.textStyle
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

private val SkeletonHeight = 136.dp
private val DividerHeight = 1.dp

@Composable
fun FestivalPrepFlagsScreen(
    viewModel: FlagViewModel,
    zoneNames: Map<String, String>,
    onNext: () -> Unit,
    onLater: () -> Unit,
    onNavigationBlocked: (Boolean) -> Unit,
    onLogin: () -> Unit,
    onTerms: () -> Unit,
    onBack: () -> Unit = {},
) {
    TrackScreen(AnalyticsScreen.PrepGuide)
    val state by viewModel.collectAsState()
    BackHandler { if (!viewModel.hasPendingFollows) onBack() }
    val pending = state.directory.pendingFollows.isNotEmpty()
    LaunchedEffect(pending) { onNavigationBlocked(pending) }
    LaunchedEffect(zoneNames) { viewModel.onZoneNamesChanged(zoneNames) }
    DisposableEffect(viewModel) {
        viewModel.onAppeared()
        onDispose { viewModel.onDisappeared() }
    }
    viewModel.collectSideEffect {
        when (it) {
            FlagSideEffect.LoginRequested -> onLogin()
            FlagSideEffect.TermsAcceptanceRequested -> onTerms()
            is FlagSideEffect.DetailRequested, is FlagSideEffect.BearerBoardRequested -> Unit
        }
    }
    FestivalPrepFlagsContent(
        state = state,
        onTag = viewModel::onTagSelected,
        onFollow = viewModel::onFollowTapped,
        onNext = {
            viewModel.onPrepNextTapped()
            if (!viewModel.hasPendingFollows) onNext()
        },
        onSkip = {
            viewModel.onPrepSkipTapped()
            if (!viewModel.hasPendingFollows) onNext()
        },
        onLater = {
            viewModel.onPrepSkipTapped()
            if (!viewModel.hasPendingFollows) onLater()
        },
    )
}

@Composable
fun FestivalPrepFlagsContent(
    state: FlagState,
    onTag: (FlagTag?) -> Unit,
    onFollow: (String, Boolean, Int?) -> Unit,
    onNext: () -> Unit,
    onLater: () -> Unit,
    onSkip: () -> Unit = onNext,
) {
    val pending = state.directory.pendingFollows.isNotEmpty()
    val snapshot = state.snapshot
    val count =
        snapshot?.let {
            FlagPresentation.rows(state.directory.copy(tag = null), it, state.isRefreshFailed).count { row -> row.isFollowing }
        }
            ?: 0
    Box(Modifier.fillMaxSize().background(FestiCoreSemanticColor.backgroundElevated.color).windowInsetsPadding(WindowInsets.statusBars)) {
        Column {
            FCStepHeader(step = 2, laterTitle = if (pending) "저장 중…" else "나중에 할게요", onLater = { if (!pending) onLater() })
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(FestiCoreSpacing.paddingP16),
                verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP20),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP8)) {
                    Text(
                        "Step 2. 깃발 팔로우 하기",
                        style = FestiCoreTextStyle.baseCaption1Medium.textStyle,
                        color = FestiCoreSemanticColor.labelAssistive.color,
                    )
                    Text(
                        "만나보고 싶은 깃발이 있나요?",
                        modifier = Modifier.semantics {
                            heading()
                        },
                        style = FestiCoreTextStyle.baseTitle2Bold.textStyle,
                        color = FestiCoreSemanticColor.labelNormal.color,
                    )
                    Text(
                        "팔로우 하면 깃발이 움직일 때 조용히 알려 드려요.\n없어도 공연은 그대로 즐길 수 있어요.",
                        style = FestiCoreTextStyle.baseSubheadlineRegular.textStyle,
                        color = FestiCoreSemanticColor.labelNeutral.color,
                    )
                }
                FilterChips(state.directory.tag, onTag)
                if (snapshot != null) {
                    Text(
                        "${count}개 팔로우",
                        modifier = Modifier.align(Alignment.End),
                        style = FestiCoreTextStyle.baseFootnoteBold.textStyle,
                        color = FestiCoreSemanticColor.labelNormal.color,
                    )
                    val rows = FlagPresentation.rows(state.directory, snapshot, state.isRefreshFailed)
                    if (rows.isEmpty()) {
                        val noFlags = snapshot.directoryFlags.isEmpty()
                        FCEmptyCard(
                            title = if (noFlags) "아직 깃발이 없어요" else "이 성향의 깃발이 아직 없어요",
                            message = if (noFlags) "깃발이 생기면 깃발 탭에서 팔로우할 수 있어요." else "다른 성향을 골라 보세요.",
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP12)) {
                            rows.forEach { row -> FlagCard(row, state.isOffline, onFollow, {}) }
                        }
                    }
                } else if (state.viewState == FlagViewState.Loading || state.viewState == FlagViewState.Idle) {
                    FCSkeletonView(
                        shape = FCSkeletonShape.Round(FestiCoreRadius.r16),
                        modifier = Modifier.fillMaxWidth().height(SkeletonHeight).clearAndSetSemantics {
                            contentDescription = "깃발을 불러오는 중"
                        },
                    )
                } else {
                    FCEmptyCard(title = "깃발을 불러오지 못했어요", message = "건너뛰고 나중에 깃발 탭에서 팔로우할 수 있어요.")
                }
            }
            Box(Modifier.fillMaxWidth().height(DividerHeight).background(FestiCoreSemanticColor.lineNormal.color))
            Row(
                Modifier.fillMaxWidth().background(
                    FestiCoreSemanticColor.materialGlass.color,
                ).navigationBarsPadding().padding(FestiCoreSpacing.paddingP16),
                horizontalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP8),
            ) {
                FCButton("건너뛰기", style = FCButtonStyle.Ghost, isEnabled = !pending, onClick = onSkip)
                FCButton(
                    if (pending) {
                        "저장 중…"
                    } else if (count > 0) {
                        "다음 · ${count}개 팔로우"
                    } else {
                        "다음"
                    },
                    modifier = Modifier.weight(1f),
                    isEnabled = !pending,
                    isFullWidth = true,
                    onClick = onNext,
                )
            }
        }
        FlagToast(state.directory.toast, Modifier.align(Alignment.BottomCenter))
    }
}
