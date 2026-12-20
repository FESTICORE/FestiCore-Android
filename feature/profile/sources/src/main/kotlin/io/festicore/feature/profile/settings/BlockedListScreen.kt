package io.festicore.feature.profile.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.festicore.domain.festival.moderation.FestivalBlockedEntry
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.view.TrackScreen
import io.festicore.ui.designkit.component.action.FCButton
import io.festicore.ui.designkit.component.action.FCButtonSize
import io.festicore.ui.designkit.component.action.FCButtonStyle
import io.festicore.ui.designkit.component.navigation.FCTopBar
import io.festicore.ui.designkit.component.navigation.FCTopBarStyle
import io.festicore.ui.designkit.component.popup.FCDialog
import io.festicore.ui.designkit.component.popup.FCDialogItem
import io.festicore.ui.designkit.component.popup.FCDialogTextAlign
import io.festicore.ui.designkit.component.skeleton.FCSkeletonShape
import io.festicore.ui.designkit.component.skeleton.FCSkeletonView
import io.festicore.ui.designkit.tokens.FestiCoreRadius
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import io.festicore.ui.designkit.tokens.FestiCoreSpacing
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import io.festicore.ui.designkit.typography.textStyle
import io.festicore.ui.designkit.typography.textStyleWithoutLineBox
import org.orbitmvi.orbit.compose.collectAsState

@Composable
fun BlockedListScreen(viewModel: BlockedListViewModel, onBack: () -> Unit) {
    TrackScreen(AnalyticsScreen.BlockedList)
    val state by viewModel.collectAsState()
    LaunchedEffect(viewModel) { viewModel.onAppear() }
    BlockedListContent(
        state,
        {
            viewModel.onBackTapped()
            onBack()
        },
        viewModel::onRetryTapped,
        viewModel::onUnblockTapped,
        viewModel::onCancel,
        viewModel::onConfirm,
    )
}

@Composable
internal fun BlockedListContent(
    state: BlockedListState,
    onBack: () -> Unit = {},
    onRetry: () -> Unit = {},
    onUnblock: (FestivalBlockedEntry) -> Unit = {},
    onCancel: () -> Unit = {},
    onConfirm: () -> Unit = {},
) {
    val list = state.list
    Column(Modifier.fillMaxSize().background(FestiCoreSemanticColor.backgroundNormal.color)) {
        FCTopBar(style = FCTopBarStyle.Back, title = "차단 목록", onBack = onBack)
        when {
            state.loadFailed -> BlockedLoadFailure(onRetry)

            list == null -> BlockedLoading()

            list.flags.isEmpty() && list.crewMembers.isEmpty() ->
                CenterMessage("차단한 깃발이나 크루원이 없어요", "차단하면 여기에서 다시 풀 수 있어요")

            else -> Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(FestiCoreSpacing.paddingP16),
                verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP24),
            ) {
                if (list.flags.isNotEmpty()) BlockedSection("깃발", list.flags, !state.unblocking, onUnblock)
                if (list.crewMembers.isNotEmpty()) BlockedSection("크루원", list.crewMembers, !state.unblocking, onUnblock)
                BlockedNote("차단을 풀면 다시 보여요. 끊긴 팔로우는 직접 다시 눌러야 해요.")
                if (state.unblockFailed) {
                    Text(
                        "차단을 풀지 못했어요. 다시 시도해 주세요.",
                        style = FestiCoreTextStyle.baseFootnoteRegular.textStyleWithoutLineBox,
                        color = FestiCoreSemanticColor.statusNegative.color,
                    )
                }
            }
        }
    }
    state.confirmation?.let { entry ->
        FCDialog(
            item = FCDialogItem(
                title = "${entry.name} 차단을 풀까요?",
                message = when {
                    entry is FestivalBlockedEntry.Flag -> "깃발 목록과 라이브 보드에서 다시 보여요. 팔로우는 다시 눌러야 해요."
                    else -> "크루에서 이 크루원의 상태와 모이기 응답이 다시 보여요."
                },
                confirmTitle = "차단 해제",
                onConfirm = onConfirm,
            ),
            onDismiss = onCancel,
            textAlign = FCDialogTextAlign.Center,
            dismissOnConfirm = false,
        )
    }
}

@Composable
private fun BlockedSection(
    title: String,
    entries: List<FestivalBlockedEntry>,
    unblockEnabled: Boolean,
    onUnblock: (FestivalBlockedEntry) -> Unit,
) {
    SettingsSection(title) {
        entries.forEachIndexed { index, entry ->
            if (index > 0) SettingsRowDivider()
            Row(
                Modifier.fillMaxWidth().padding(horizontal = FestiCoreSpacing.paddingP16, vertical = FestiCoreSpacing.paddingP12),
                horizontalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP12),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    entry.name,
                    modifier = Modifier.weight(1f),
                    style = FestiCoreTextStyle.baseCalloutBold.textStyle,
                    color = FestiCoreSemanticColor.labelNormal.color,
                )
                FCButton(
                    title = "차단 해제",
                    modifier = Modifier.semantics { contentDescription = "${entry.name} 차단 해제" },
                    style = FCButtonStyle.Secondary,
                    size = FCButtonSize.Medium,
                    isEnabled = unblockEnabled,
                    onClick = { onUnblock(entry) },
                )
            }
        }
    }
}

@Composable
private fun BlockedLoading() {
    FCSkeletonView(
        shape = FCSkeletonShape.Round(cornerRadius = FestiCoreRadius.r16),
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(FestiCoreSpacing.paddingP16)
                .height(SkeletonHeight)
                .clearAndSetSemantics { contentDescription = "차단 목록을 불러오는 중" },
    )
}

@Composable
private fun BlockedLoadFailure(onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(FestiCoreSpacing.paddingP16),
        verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP12, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "차단 목록을 불러오지 못했어요",
            style = FestiCoreTextStyle.baseBodyBold.textStyleWithoutLineBox,
            color = FestiCoreSemanticColor.labelNormal.color,
            textAlign = TextAlign.Center,
        )
        FCButton(title = "다시 시도", style = FCButtonStyle.Secondary, size = FCButtonSize.Medium, onClick = onRetry)
    }
}

@Composable
private fun CenterMessage(title: String, message: String) {
    Column(
        Modifier.fillMaxSize().padding(FestiCoreSpacing.paddingP16),
        verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP8, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            title,
            style = FestiCoreTextStyle.baseHeadlineBold.textStyle,
            color = FestiCoreSemanticColor.labelNormal.color,
            textAlign = TextAlign.Center,
        )
        BlockedNote(message)
    }
}

// iOS BlockedListView 스켈레톤 높이(리터럴).
private val SkeletonHeight = 64.dp

@Composable
private fun BlockedNote(message: String) {
    Text(
        message,
        style = FestiCoreTextStyle.baseFootnoteRegular.textStyle,
        color = FestiCoreSemanticColor.labelAssistive.color,
    )
}
