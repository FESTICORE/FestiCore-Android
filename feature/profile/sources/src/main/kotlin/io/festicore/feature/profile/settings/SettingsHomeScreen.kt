package io.festicore.feature.profile.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.core.net.toUri
import io.festicore.feature.profile.AccountState
import io.festicore.feature.web.WebPage
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.view.TrackScreen
import io.festicore.ui.designkit.component.ad.LocalFestiCoreAdPrivacyAction
import io.festicore.ui.designkit.component.layout.fcScrollBottomInset
import io.festicore.ui.designkit.component.list.FCListRow
import io.festicore.ui.designkit.component.navigation.FCTopBar
import io.festicore.ui.designkit.component.navigation.FCTopBarStyle
import io.festicore.ui.designkit.component.popup.FCDialog
import io.festicore.ui.designkit.component.popup.FCDialogItem
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import io.festicore.ui.designkit.tokens.FestiCoreSpacing
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import io.festicore.ui.designkit.typography.textStyleWithoutLineBox
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

/**
 * 설정 홈(iOS `SettingsHomeView`, Figma S13-0). ViewModel을 잇고 [account]가 바뀌면 ViewModel에 알린다.
 * 이동은 콜백으로만 알리고 Coordinator가 정한다(T1).
 */
@Composable
fun SettingsHomeScreen(
    viewModel: SettingsHomeViewModel,
    account: AccountState,
    onBackRequested: () -> Unit,
    onAppearanceRequested: () -> Unit,
    onHomeWidgetRequested: () -> Unit,
    onLockScreenRequested: () -> Unit = {},
    onNotificationsRequested: () -> Unit = {},
    onAccountRequested: () -> Unit,
    onNoticeListRequested: () -> Unit,
    onLegalDocumentRequested: (WebPage) -> Unit,
    onSessionLost: () -> Unit,
    onBlockedListRequested: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    TrackScreen(AnalyticsScreen.SettingsHome)
    val state by viewModel.collectAsState()
    val context = LocalContext.current
    viewModel.collectSideEffect { sideEffect ->
        when (sideEffect) {
            SettingsHomeSideEffect.BackRequested -> onBackRequested()

            SettingsHomeSideEffect.AppearanceRequested -> onAppearanceRequested()

            SettingsHomeSideEffect.NotificationsRequested -> onNotificationsRequested()

            SettingsHomeSideEffect.LockScreenRequested -> onLockScreenRequested()

            SettingsHomeSideEffect.HomeWidgetRequested -> onHomeWidgetRequested()

            SettingsHomeSideEffect.AccountRequested -> onAccountRequested()

            SettingsHomeSideEffect.NoticeListRequested -> onNoticeListRequested()

            SettingsHomeSideEffect.BlockedListRequested -> onBlockedListRequested()

            is SettingsHomeSideEffect.ContactRequested -> {
                try {
                    context.startActivity(Intent(Intent.ACTION_SENDTO, sideEffect.mailto.toUri()))
                } catch (_: ActivityNotFoundException) {
                    viewModel.onContactUnavailable()
                }
            }

            is SettingsHomeSideEffect.LegalDocumentRequested -> onLegalDocumentRequested(sideEffect.page)

            SettingsHomeSideEffect.SessionLost -> onSessionLost()
        }
    }
    LaunchedEffect(viewModel, account) { viewModel.onAccountChanged(account) }
    // iOS `CFBundleShortVersionString`. Android는 설치된 앱의 versionName을 읽는다.
    val appVersion =
        remember(context) {
            runCatching {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0).versionName
            }.getOrNull()
        }
    SettingsHomeContent(
        state = state,
        appVersion = appVersion,
        modifier = modifier,
        onBackTapped = viewModel::onBackTapped,
        onAppearanceTapped = viewModel::onAppearanceTapped,
        onAnalyticsTapped = viewModel::onAnalyticsTapped,
        onHomeWidgetTapped = viewModel::onHomeWidgetTapped,
        onLockScreenTapped = viewModel::onLockScreenTapped,
        onNotificationsTapped = viewModel::onNotificationsTapped,
        onAccountTapped = viewModel::onAccountTapped,
        onBlockedListTapped = viewModel::onBlockedListTapped,
        onNoticeTapped = viewModel::onNoticeTapped,
        onContactTapped = viewModel::onContactTapped,
        onLegalDocumentTapped = viewModel::onLegalDocumentTapped,
    )
    state.alert?.let { alert ->
        FCDialog(
            // FCDialog는 버튼 두 개를 그린다. 둘 다 팝업만 닫는다(iOS 확인 하나).
            item = FCDialogItem(title = alert.title, message = alert.message, cancelTitle = null, onConfirm = {}),
            onDismiss = viewModel::onAlertDismissed,
        )
    }
}

/**
 * 설정 홈(순수 UI). 앱 · 계정(로그인했을 때만) · 정보 · 개인정보 선택 그룹과 버전(iOS 순서).
 * 알림은 서버 설정 편집을 제공한다. 잠금화면은 Live Update 설정을 연다.
 *
 * @param appVersion 앱 버전 이름. 없으면 버전 줄을 숨긴다.
 */
@Composable
fun SettingsHomeContent(
    state: SettingsHomeState,
    appVersion: String?,
    modifier: Modifier = Modifier,
    onBackTapped: () -> Unit = {},
    onAppearanceTapped: () -> Unit = {},
    onAnalyticsTapped: () -> Unit = {},
    onHomeWidgetTapped: () -> Unit = {},
    onLockScreenTapped: () -> Unit = {},
    onNotificationsTapped: () -> Unit = {},
    onAccountTapped: () -> Unit = {},
    onBlockedListTapped: () -> Unit = {},
    onNoticeTapped: () -> Unit = {},
    onContactTapped: () -> Unit = {},
    onLegalDocumentTapped: (SettingsLegalDocument) -> Unit = {},
) {
    Column(modifier = modifier.fillMaxSize().background(FestiCoreSemanticColor.backgroundNormal.color)) {
        FCTopBar(style = FCTopBarStyle.Back, title = "설정", onBack = onBackTapped)
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = FestiCoreSpacing.paddingP16)
                    .padding(top = FestiCoreSpacing.paddingP16)
                    .fcScrollBottomInset(),
            verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP24),
        ) {
            SettingsSection(title = "앱") {
                FCListRow(label = "알림", onClick = onNotificationsTapped)
                SettingsRowDivider()
                FCListRow(label = "잠금화면", onClick = onLockScreenTapped)
                SettingsRowDivider()
                FCListRow(label = "홈 화면 위젯", onClick = onHomeWidgetTapped)
                SettingsRowDivider()
                FCListRow(label = "화면 모드", value = state.appearanceMode.summary, onClick = onAppearanceTapped)
            }
            if (state.showsAccount) {
                SettingsSection(title = "계정") {
                    FCListRow(label = "계정", value = state.account.profile?.user?.nickname, onClick = onAccountTapped)
                    SettingsRowDivider()
                    FCListRow(label = "차단 목록", onClick = onBlockedListTapped)
                }
            }
            SettingsSection(title = "정보") {
                FCListRow(label = "공지사항", onClick = onNoticeTapped)
                SettingsRowDivider()
                FCListRow(label = "문의하기", onClick = onContactTapped)
                val adPrivacyAction = LocalFestiCoreAdPrivacyAction.current
                SettingsLegalDocument.entries.forEach { document ->
                    // iOS는 광고 개인정보 설정 행을 개인정보 처리방침과 위치기반서비스 이용약관 사이에 둔다.
                    if (document == SettingsLegalDocument.LocationTerms && adPrivacyAction != null) {
                        SettingsRowDivider()
                        FCListRow(label = "광고 개인정보 설정", onClick = adPrivacyAction)
                    }
                    SettingsRowDivider()
                    FCListRow(label = document.title, onClick = { onLegalDocumentTapped(document) })
                }
            }
            SettingsSection(
                title = "개인정보 선택",
                footnote = "앱 이용 기록과 오류 정보를 서비스 개선에 사용해요. 선택 사항이며 언제든 끌 수 있어요. " +
                    "수집 항목과 처리 방법은 개인정보 처리방침에서 확인해 주세요.",
            ) {
                FCListRow(
                    label = "분석 및 진단 정보 공유",
                    isOn = state.analyticsEnabled,
                    onIsOnChange = { onAnalyticsTapped() },
                )
            }
            appVersion?.let { version ->
                Text(
                    text = "FESTICORE v$version",
                    style = FestiCoreTextStyle.baseCaption1Regular.textStyleWithoutLineBox,
                    color = FestiCoreSemanticColor.labelAssistive.color,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
