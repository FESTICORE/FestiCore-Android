package io.festicore.feature.auth.signup

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import io.festicore.domain.auth.entity.AuthNicknameRule
import io.festicore.domain.auth.entity.AuthProfile
import io.festicore.feature.auth.AuthRoute
import io.festicore.feature.web.LegalDocumentUrls
import io.festicore.feature.web.WebPage
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.view.TrackScreen
import io.festicore.ui.designkit.component.button.FCPrimaryButton
import io.festicore.ui.designkit.component.divider.FCDivider
import io.festicore.ui.designkit.component.navigation.FCTopBar
import io.festicore.ui.designkit.component.navigation.FCTopBarStyle
import io.festicore.ui.designkit.component.selection.FCConsentAll
import io.festicore.ui.designkit.component.selection.FCConsentRow
import io.festicore.ui.designkit.component.selection.FCTextField
import io.festicore.ui.designkit.tokens.FestiCoreRadius
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import io.festicore.ui.designkit.tokens.FestiCoreSpacing
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import io.festicore.ui.designkit.typography.textStyle
import io.festicore.ui.designkit.typography.textStyleWithoutLineBox
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

private val ConsentBorderWidth = 1.dp

/**
 * iOS `SignUpView`(S14 B). 뒤로(시스템 뒤로 포함)와 로그인을 잃었을 때는 [onClosed]로 흐름에 맡긴다(세션은 지우지 않는다).
 * 약관 상세는 [onLegalDocumentRequested]로 흐름에 맡겨 앱 안 웹 화면으로 연다(iOS `legalDocumentRequested(url:title:)`).
 * [handlesSystemBack]이 거짓이면 시스템 뒤로는 흐름의 `NavDisplay`가 받아 pop한다(predictive back 애니메이션이 붙는다).
 */
@Composable
fun SignUpScreen(
    route: AuthRoute.SignUp,
    onCompleted: (AuthProfile?) -> Unit,
    onClosed: () -> Unit,
    onLegalDocumentRequested: (WebPage) -> Unit,
    handlesSystemBack: Boolean = true,
    profile: AuthRoute.SignUp = route,
    viewModel: SignUpViewModel = koinViewModel { parametersOf(route) },
    legalDocumentUrls: LegalDocumentUrls = koinInject(),
) {
    TrackScreen(AnalyticsScreen.SignUp)
    val state by viewModel.collectAsState()

    BackHandler(enabled = handlesSystemBack, onBack = viewModel::onCloseTapped)
    LaunchedEffect(profile) { viewModel.onProfileRefreshed(profile) }

    viewModel.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is SignUpSideEffect.Completed -> onCompleted(sideEffect.profile)

            SignUpSideEffect.Closed, SignUpSideEffect.SessionLost -> onClosed()

            is SignUpSideEffect.OpenLegalDocument -> {
                val document = sideEffect.document
                // 기준 주소를 쓸 수 없으면 iOS처럼 '보기'를 무시한다(iOS `SignUpFeature` `LegalDocumentURL.baseURL == nil`).
                legalDocumentUrls.url(document.path)?.let { url -> onLegalDocumentRequested(WebPage(url = url, title = document.title)) }
            }
        }
    }

    SignUpContent(
        state = state,
        onNicknameChanged = viewModel::onNicknameChanged,
        onServiceTermsChanged = viewModel::onServiceTermsChanged,
        onPrivacyTermsChanged = viewModel::onPrivacyTermsChanged,
        onLocationTermsChanged = viewModel::onLocationTermsChanged,
        onAllConsentToggled = viewModel::onAllConsentToggled,
        onLegalDocumentTapped = viewModel::onLegalDocumentTapped,
        // iOS `SignUpFeature.canOpenLegal`: 기준 주소를 쓸 수 없으면 약관 상세 화살표를 숨긴다.
        canOpenLegal = remember(legalDocumentUrls) { legalDocumentUrls.url("terms") != null },
        onSubmitTapped = viewModel::onSubmitTapped,
        onCloseTapped = viewModel::onCloseTapped,
    )
}

@Composable
internal fun SignUpContent(
    state: SignUpState,
    onNicknameChanged: (String) -> Unit,
    onServiceTermsChanged: (Boolean) -> Unit,
    onPrivacyTermsChanged: (Boolean) -> Unit,
    onLocationTermsChanged: (Boolean) -> Unit,
    onAllConsentToggled: () -> Unit,
    onLegalDocumentTapped: (LegalDocument) -> Unit,
    onSubmitTapped: () -> Unit,
    onCloseTapped: () -> Unit,
    canOpenLegal: Boolean = true,
) {
    // iOS `.scrollDismissesKeyboard(.interactively)`. Android에는 손가락을 따라 내려가는 방식이 없어 사용자가 끌기 시작하면 숨긴다.
    val keyboardController = LocalSoftwareKeyboardController.current
    val hidesKeyboardOnDrag =
        remember(keyboardController) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (source == NestedScrollSource.UserInput) keyboardController?.hide()
                    return Offset.Zero
                }
            }
        }
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(FestiCoreSemanticColor.backgroundNormal.color)
                .navigationBarsPadding()
                .imePadding(),
    ) {
        FCTopBar(style = FCTopBarStyle.Back, onBack = onCloseTapped)
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .nestedScroll(hidesKeyboardOnDrag)
                    .verticalScroll(rememberScrollState())
                    .padding(FestiCoreSpacing.paddingP16),
            verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP24),
        ) {
            BasicText(
                text = "반가워요!\n어떻게 불러 드릴까요?",
                style = FestiCoreTextStyle.baseTitle2Bold.textStyle.copy(color = FestiCoreSemanticColor.labelNormal.color),
                modifier = Modifier.fillMaxWidth(),
            )
            FCTextField(
                text = state.nickname,
                onTextChange = onNicknameChanged,
                placeholder = "닉네임",
                label = "닉네임",
                counter = AuthNicknameRule.counterText(state.nickname),
                helper = "크루원과 깃발에 보이는 이름이에요. 나중에 마이에서 바꿀 수 있어요.",
            )
            ConsentBox(
                state = state,
                onServiceTermsChanged = onServiceTermsChanged,
                onPrivacyTermsChanged = onPrivacyTermsChanged,
                onLocationTermsChanged = onLocationTermsChanged,
                onAllConsentToggled = onAllConsentToggled,
                onLegalDocumentTapped = onLegalDocumentTapped,
                canOpenLegal = canOpenLegal,
            )
            state.message?.let { message ->
                BasicText(
                    text = message,
                    style = FestiCoreTextStyle.baseCaption1Regular.textStyleWithoutLineBox.copy(
                        color = FestiCoreSemanticColor.statusNegative.color,
                    ),
                )
            }
        }
        FCPrimaryButton(
            title = "다음",
            isEnabled = state.canSubmit,
            onClick = onSubmitTapped,
            modifier =
                Modifier
                    .padding(horizontal = FestiCoreSpacing.paddingP16)
                    .padding(top = FestiCoreSpacing.paddingP12, bottom = FestiCoreSpacing.paddingP8),
        )
    }
}

/** 전체 동의 + 구분선 + 필수 3행(위아래 8). 테두리 1 · 반경 16. */
@Composable
private fun ConsentBox(
    state: SignUpState,
    onServiceTermsChanged: (Boolean) -> Unit,
    onPrivacyTermsChanged: (Boolean) -> Unit,
    onLocationTermsChanged: (Boolean) -> Unit,
    onAllConsentToggled: () -> Unit,
    onLegalDocumentTapped: (LegalDocument) -> Unit,
    canOpenLegal: Boolean,
) {
    val shape = RoundedCornerShape(FestiCoreRadius.r16)
    Column(
        modifier =
            Modifier
                .clip(shape)
                .border(ConsentBorderWidth, FestiCoreSemanticColor.lineNormal.color, shape),
    ) {
        FCConsentAll(isChecked = state.isAllConsented, onClick = onAllConsentToggled)
        FCDivider()
        Column(modifier = Modifier.padding(vertical = FestiCoreSpacing.paddingP8)) {
            FCConsentRow(
                label = LegalDocument.Terms.title,
                isChecked = state.acceptedServiceTerms,
                tag = "필수",
                onDetail = if (canOpenLegal) ({ onLegalDocumentTapped(LegalDocument.Terms) }) else null,
                onClick = { onServiceTermsChanged(!state.acceptedServiceTerms) },
            )
            FCConsentRow(
                label = LegalDocument.Privacy.title,
                isChecked = state.acceptedPrivacyTerms,
                tag = "필수",
                onDetail = if (canOpenLegal) ({ onLegalDocumentTapped(LegalDocument.Privacy) }) else null,
                onClick = { onPrivacyTermsChanged(!state.acceptedPrivacyTerms) },
            )
            FCConsentRow(
                label = LegalDocument.Location.title,
                isChecked = state.acceptedLocationTerms,
                tag = "필수",
                onDetail = if (canOpenLegal) ({ onLegalDocumentTapped(LegalDocument.Location) }) else null,
                onClick = { onLocationTermsChanged(!state.acceptedLocationTerms) },
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun SignUpReadyPreview() {
    SignUpContent(
        state = SignUpState(
            currentTermsVersion = "preview",
            nickname = "민지",
            acceptedServiceTerms = true,
            acceptedPrivacyTerms = true,
            acceptedLocationTerms = true,
            termsDraftVersion = "preview",
        ),
        onNicknameChanged = {
        }, onServiceTermsChanged = {
        }, onPrivacyTermsChanged = {
        }, onLocationTermsChanged = {
        }, onAllConsentToggled = {}, onLegalDocumentTapped = {}, onSubmitTapped = {}, onCloseTapped = {},
    )
}
