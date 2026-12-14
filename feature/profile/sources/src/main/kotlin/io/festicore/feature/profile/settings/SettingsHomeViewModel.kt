package io.festicore.feature.profile.settings

import androidx.lifecycle.ViewModel
import io.festicore.feature.profile.AccountState
import io.festicore.feature.profile.appearance.AppearanceMode
import io.festicore.feature.profile.appearance.AppearanceModeSettings
import io.festicore.feature.web.LegalDocumentUrls
import io.festicore.feature.web.WebPage
import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import io.festicore.service.analytics.usecase.PreviewAnalyticsUseCase
import io.festicore.service.analytics.usecase.action
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

/**
 * 설정 홈(Figma S13-0). iOS `SettingsHomeFeature`(잠금화면은 Live Update 설정, 알림 저장 보내기는 S6).
 * 하위 화면은 SideEffect로 요청하고 Coordinator가 연다. 계정 화면의 요청(로그아웃 · 탈퇴 등)은 Coordinator가 앱으로 넘긴다(S3 · T1).
 *
 * @param initialAccount 화면을 만들 때의 계정 상태.
 */
class SettingsHomeViewModel(
    initialAccount: AccountState,
    private val legalDocumentUrls: LegalDocumentUrls,
    private val appearanceModeSettings: AppearanceModeSettings,
    private val analytics: AnalyticsUseCase = PreviewAnalyticsUseCase,
) : ViewModel(),
    OrbitContainerHost<SettingsHomeState, SettingsHomeState, SettingsHomeSideEffect> {
    override val container =
        orbitContainer<SettingsHomeState, SettingsHomeSideEffect>(
            SettingsHomeState(account = initialAccount, analyticsEnabled = analytics.isCollectionEnabled),
        ) {
            appearanceModeSettings.appearanceMode.collect { onAppearanceModeChanged(it) }
        }

    // view

    /** 앱 코디네이터가 계정 상태가 바뀔 때 보내는 입력. */
    fun onAccountChanged(account: AccountState) = intent {
        val lostSession = state.account.hasSession && !account.hasSession
        reduce { state.copy(account = account) }
        if (lostSession) postSideEffect(SettingsHomeSideEffect.SessionLost)
    }

    fun onAnalyticsTapped() = intent {
        analytics.action(AnalyticsButton.ChangePreference, AnalyticsScreen.SettingsHome)
        val saved = analytics.setCollectionEnabled(!state.analyticsEnabled)
        reduce {
            state.copy(analyticsEnabled = analytics.isCollectionEnabled, alert = if (saved) null else SettingsHomeAlert.AnalyticsSaveFailed)
        }
    }

    fun onBackTapped() = intent {
        analytics.action(AnalyticsButton.Back, AnalyticsScreen.SettingsHome)
        postSideEffect(SettingsHomeSideEffect.BackRequested)
    }

    fun onNotificationsTapped() = intent {
        analytics.action(AnalyticsButton.OpenNotifications, AnalyticsScreen.SettingsHome)
        postSideEffect(SettingsHomeSideEffect.NotificationsRequested)
    }

    fun onLockScreenTapped() = intent {
        analytics.action(AnalyticsButton.OpenLockScreen, AnalyticsScreen.SettingsHome)
        postSideEffect(SettingsHomeSideEffect.LockScreenRequested)
    }

    fun onHomeWidgetTapped() = intent {
        analytics.action(AnalyticsButton.OpenHomeWidget, AnalyticsScreen.SettingsHome)
        postSideEffect(SettingsHomeSideEffect.HomeWidgetRequested)
    }

    fun onAppearanceTapped() = intent {
        analytics.action(AnalyticsButton.OpenAppearance, AnalyticsScreen.SettingsHome)
        postSideEffect(SettingsHomeSideEffect.AppearanceRequested)
    }

    fun onAccountTapped() = intent {
        analytics.action(AnalyticsButton.OpenAccount, AnalyticsScreen.SettingsHome)
        if (!state.showsAccount) return@intent
        postSideEffect(SettingsHomeSideEffect.AccountRequested)
    }

    /** 차단 목록(iOS `SettingsHomeView` `trackAction(.openBlockedList)` → `blockedListTapped`). */
    fun onBlockedListTapped() = intent {
        analytics.action(AnalyticsButton.OpenBlockedList, AnalyticsScreen.SettingsHome)
        postSideEffect(SettingsHomeSideEffect.BlockedListRequested)
    }

    fun onNoticeTapped() = intent {
        analytics.action(AnalyticsButton.OpenNotice, AnalyticsScreen.SettingsHome)
        postSideEffect(SettingsHomeSideEffect.NoticeListRequested)
    }

    /** '정보 출처' · '이용약관' · '개인정보 처리방침' · '위치기반서비스 이용약관'. iOS `sourcesTapped` · `termsTapped` · `privacyTapped` · `locationTermsTapped`. */
    fun onLegalDocumentTapped(document: SettingsLegalDocument) = intent {
        // iOS `SettingsHomeView`는 문서마다 다른 버튼 값을 남긴다.
        val button = when (document) {
            SettingsLegalDocument.Sources -> AnalyticsButton.OpenSources
            SettingsLegalDocument.Terms -> AnalyticsButton.OpenTerms
            SettingsLegalDocument.Privacy -> AnalyticsButton.OpenPrivacy
            SettingsLegalDocument.LocationTerms -> AnalyticsButton.OpenLocationTerms
        }
        analytics.action(button, AnalyticsScreen.SettingsHome)
        openLegalDocument(document.path, document.title)
    }

    fun onContactTapped() = intent {
        analytics.action(AnalyticsButton.OpenLink, AnalyticsScreen.SettingsHome)
        postSideEffect(SettingsHomeSideEffect.ContactRequested("mailto:suhwj81@gmail.com"))
    }

    fun onContactUnavailable() = intent {
        openLegalDocument(SettingsLegalDocument.Terms.path, "문의하기")
    }

    private suspend fun openLegalDocument(path: String, title: String) = subIntent {
        val url = legalDocumentUrls.url(path)
        if (url == null) {
            // 이미 떠 있으면 다시 띄우지 않는다.
            if (state.alert == null) reduce { state.copy(alert = SettingsHomeAlert.LegalLinkUnavailable) }
            return@subIntent
        }
        postSideEffect(SettingsHomeSideEffect.LegalDocumentRequested(WebPage(url = url, title = title)))
    }

    /** 팝업의 확인 · 딤 · 뒤로. */
    fun onAlertDismissed() = intent {
        analytics.action(AnalyticsButton.Close, AnalyticsScreen.SettingsHome)
        if (state.alert != null) reduce { state.copy(alert = null) }
    }

    // inner

    private suspend fun onAppearanceModeChanged(mode: AppearanceMode) = subIntent {
        if (state.appearanceMode != mode) reduce { state.copy(appearanceMode = mode) }
    }
}
