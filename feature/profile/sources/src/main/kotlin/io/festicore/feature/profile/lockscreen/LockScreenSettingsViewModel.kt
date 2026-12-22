package io.festicore.feature.profile.lockscreen

import androidx.lifecycle.ViewModel
import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import io.festicore.service.analytics.usecase.PreviewAnalyticsUseCase
import io.festicore.service.analytics.usecase.action
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

/** 마이 > 설정 > 잠금화면(Figma S13-C). iOS `LockScreenSettingsFeature`의 자동 시작 · 시스템 설정 열기. */
class LockScreenSettingsViewModel(
    private val settings: LiveUpdateSettings,
    private val analyticsUseCase: AnalyticsUseCase = PreviewAnalyticsUseCase,
) : ViewModel(),
    OrbitContainerHost<LockScreenSettingsState, LockScreenSettingsState, LockScreenSettingsSideEffect> {
    override val container =
        orbitContainer<LockScreenSettingsState, LockScreenSettingsSideEffect>(LockScreenSettingsState()) {
            settings.autoStart.collect { onAutoStartChanged(it) }
        }

    // view

    /** 최초 표시와 foreground 복귀 때 시스템 알림 · 승격 상태를 다시 읽는다(iOS scenePhase active). */
    fun onSystemStatusChanged(status: LockScreenSystemStatus) = intent {
        reduce { state.copy(system = status, shownFestivalName = settings.shownFestivalName()) }
    }

    /** "잠금화면에서 끄기" */
    fun onTurnOffTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.ChangePreference, AnalyticsScreen.LockScreenSettings)
        settings.turnOffToday()
        // 취소 직후의 알림 목록은 아직 남아 있을 수 있어 다시 읽지 않는다.
        reduce { state.copy(shownFestivalName = null) }
    }

    fun onBackTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Back, AnalyticsScreen.LockScreenSettings)
        postSideEffect(LockScreenSettingsSideEffect.BackRequested)
    }

    fun onAutoStartToggled(isOn: Boolean) = intent {
        analyticsUseCase.action(AnalyticsButton.ChangePreference, AnalyticsScreen.LockScreenSettings)
        if (isOn && !state.canTurnOn) return@intent
        reduce { state.copy(isAutoStartOn = isOn) }
        settings.saveAutoStart(isOn)
        val shown = settings.refreshShown()
        reduce { state.copy(shownFestivalName = shown) }
    }

    fun onOpenSystemSettingsTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.OpenSystemSettings, AnalyticsScreen.LockScreenSettings)
        postSideEffect(LockScreenSettingsSideEffect.SystemSettingsRequested)
    }

    // inner

    private suspend fun onAutoStartChanged(isOn: Boolean) = subIntent {
        if (state.isAutoStartOn != isOn) reduce { state.copy(isAutoStartOn = isOn) }
    }
}
