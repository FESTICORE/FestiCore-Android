package io.festicore.feature.bearer.transfer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.festicore.feature.bearer.profile.ActionBar
import io.festicore.feature.bearer.profile.Helper
import io.festicore.feature.bearer.register.BearerFestivalPicker
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.view.TrackScreen
import io.festicore.ui.designkit.component.button.FCPrimaryButton
import io.festicore.ui.designkit.component.navigation.FCTopBar
import io.festicore.ui.designkit.component.navigation.FCTopBarStyle
import io.festicore.ui.designkit.component.popup.FCDialog
import io.festicore.ui.designkit.component.popup.FCDialogItem
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import io.festicore.ui.designkit.tokens.FestiCoreSpacing
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import io.festicore.ui.designkit.typography.textStyle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

// 깃발 등록(Figma S14 D) 페스티벌 목록과 같은 간격 12
private val GroupSpacing = 12.dp

/**
 * 깃발 축제 이동(Android 먼저, 백엔드 #409). 깃발 상세의 기수 메뉴에서 연다. 새 모양 없이 깃발 등록(S14 D)의 상단 바 · 페스티벌 고르기 ·
 * 아래 버튼과 확인 팝업([FCDialog])을 쓴다. 옮기면 [onTransferred], 뒤로는 [onClose].
 */
@Composable
fun BearerFestivalTransferScreen(
    flagId: String,
    onTransferred: (festivalId: String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BearerFestivalTransferViewModel = koinViewModel(key = "festivalTransfer-$flagId") { parametersOf(flagId) },
) {
    TrackScreen(AnalyticsScreen.BearerFestivalTransfer)
    val state by viewModel.collectAsState()
    viewModel.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is BearerFestivalTransferSideEffect.Transferred -> onTransferred(sideEffect.festivalId)
            BearerFestivalTransferSideEffect.CloseRequested -> onClose()
        }
    }
    BackHandler(onBack = viewModel::onBackTapped)
    LaunchedEffect(viewModel) { viewModel.onAppear() }
    BearerFestivalTransferContent(
        state = state,
        modifier = modifier,
        callbacks =
            BearerFestivalTransferCallbacks(
                onBackTapped = viewModel::onBackTapped,
                onRetryTapped = viewModel::onRetryTapped,
                onFestivalTapped = viewModel::onFestivalTapped,
                onShowMoreTapped = viewModel::onShowMoreTapped,
                onTransferTapped = viewModel::onTransferTapped,
                onConfirmTapped = viewModel::onConfirmTapped,
                onConfirmDismissed = viewModel::onConfirmDismissed,
            ),
    )
}

/** 순수 UI가 부르는 동작. */
data class BearerFestivalTransferCallbacks(
    val onBackTapped: () -> Unit = {},
    val onRetryTapped: () -> Unit = {},
    val onFestivalTapped: (String) -> Unit = {},
    val onShowMoreTapped: () -> Unit = {},
    val onTransferTapped: () -> Unit = {},
    val onConfirmTapped: () -> Unit = {},
    val onConfirmDismissed: () -> Unit = {},
)

/** State만 받는 이동 화면. Preview · 화면 테스트가 쓴다. */
@Composable
fun BearerFestivalTransferContent(
    state: BearerFestivalTransferState,
    modifier: Modifier = Modifier,
    callbacks: BearerFestivalTransferCallbacks = BearerFestivalTransferCallbacks(),
) {
    Column(modifier = modifier.fillMaxSize().background(FestiCoreSemanticColor.backgroundNormal.color)) {
        FCTopBar(style = FCTopBarStyle.Back, title = "다른 페스티벌로 옮기기", onBack = callbacks.onBackTapped)
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(FestiCoreSpacing.paddingP16),
            verticalArrangement = Arrangement.spacedBy(GroupSpacing),
        ) {
            Helper("고른 페스티벌로 깃발을 옮겨요. 이름·사진·팔로워는 그대로이고 계획·주로 있는 존·현장 상태는 초기화돼요.")
            BearerFestivalPicker(
                title = null,
                festivals = state.festivals,
                selectedFestivalIds = setOfNotNull(state.selectedFestivalId),
                failedMessage = "옮길 수 있는 다른 페스티벌이 없어요.",
                helper = null,
                onFestivalTapped = callbacks.onFestivalTapped,
                onRetryTapped = callbacks.onRetryTapped,
                onShowMoreTapped = callbacks.onShowMoreTapped,
            )
            state.errorMessage?.let { message ->
                BasicText(
                    text = message,
                    style = FestiCoreTextStyle.baseFootnoteRegular.textStyle.copy(color = FestiCoreSemanticColor.statusNegative.color),
                )
            }
        }
        ActionBar {
            FCPrimaryButton(
                title = if (state.isTransferring) "옮기는 중이에요" else "이 페스티벌로 옮기기",
                isEnabled = state.canTransfer,
                onClick = callbacks.onTransferTapped,
            )
        }
    }
    val festival = state.selectedFestival
    if (state.isConfirming && festival != null) {
        FCDialog(
            item =
                FCDialogItem(
                    title = "다른 페스티벌로 옮길까요?",
                    message = "${festival.name}\n계획·주로 있는 존·현장 상태가 초기화돼요. 이름·사진·팔로워는 그대로예요.",
                    confirmTitle = "옮기기",
                    cancelTitle = "취소",
                    onConfirm = callbacks.onConfirmTapped,
                ),
            onDismiss = callbacks.onConfirmDismissed,
        )
    }
}
