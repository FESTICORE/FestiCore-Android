package io.festicore.feature.profile.lockscreen

import io.festicore.feature.profile.RecordingAnalyticsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.orbitmvi.orbit.test.test

/** iOS `LockScreenSettingsFeatureTests` 중 `autoStartToggleSavesSharedValue` · `settingsButtonOpensAppSettingsAndBackRequestsDismissal`. */
class LockScreenSettingsViewModelTest {
    private class FakeLiveUpdateSettings(initial: Boolean = false) : LiveUpdateSettings {
        override val autoStart = MutableStateFlow(initial)
        val saved = mutableListOf<Boolean>()

        override suspend fun saveAutoStart(enabled: Boolean) {
            saved += enabled
            autoStart.value = enabled
        }
    }

    private val allowed = LockScreenSystemStatus(notificationsEnabled = true, promotion = LiveUpdatePromotion.Allowed)
    private val blocked = LockScreenSystemStatus(notificationsEnabled = false, promotion = LiveUpdatePromotion.Unsupported)

    @Test
    fun `자동 시작 토글은 저장 값을 바꾸고 저장 값 변화를 따른다`() = runTest {
        val settings = FakeLiveUpdateSettings()
        LockScreenSettingsViewModel(settings).test(this, initialState = LockScreenSettingsState(system = allowed)) {
            val subscription = runOnCreate()
            containerHost.onAutoStartToggled(true)
            expectState { copy(isAutoStartOn = true) }
            settings.autoStart.value = false
            expectState { copy(isAutoStartOn = false) }
            subscription.cancel()
        }
        assertEquals(listOf(true), settings.saved)
    }

    @Test
    fun `기본값은 꺼짐이다`() {
        assertFalse(LockScreenSettingsState().isAutoStartOn)
        assertFalse(LockScreenSettingsState().canTurnOn)
    }

    @Test
    fun `기기 알림이 꺼져 있으면 켤 수 없고 끄기는 된다`() = runTest {
        val settings = FakeLiveUpdateSettings()
        LockScreenSettingsViewModel(settings).test(this, initialState = LockScreenSettingsState(isAutoStartOn = true)) {
            containerHost.onSystemStatusChanged(blocked)
            expectState { copy(system = blocked) }
            containerHost.onAutoStartToggled(false)
            expectState { copy(isAutoStartOn = false) }
            containerHost.onAutoStartToggled(true).join()
        }
        assertEquals(listOf(false), settings.saved)
    }

    @Test
    fun `시스템 설정 열기와 뒤로는 화면에 요청하고 분석을 남긴다`() = runTest {
        val analytics = RecordingAnalyticsUseCase()
        LockScreenSettingsViewModel(FakeLiveUpdateSettings(), analytics).test(this) {
            containerHost.onOpenSystemSettingsTapped()
            expectSideEffect(LockScreenSettingsSideEffect.SystemSettingsRequested)
            containerHost.onBackTapped()
            expectSideEffect(LockScreenSettingsSideEffect.BackRequested)
        }
        assertEquals(2, analytics.events.size)
    }

    @Test
    fun `상태 문구는 알림 꺼짐 · 승격 허용 · 거부 · 미지원을 구분한다`() {
        assertTrue(lockScreenStatusText(blocked).startsWith("기기 알림이 꺼져"))
        assertTrue(lockScreenStatusText(allowed).contains("상태 표시줄"))
        assertTrue(lockScreenStatusText(allowed.copy(promotion = LiveUpdatePromotion.Blocked)).startsWith("지금은 일반 알림"))
        assertTrue(lockScreenStatusText(allowed.copy(promotion = LiveUpdatePromotion.Unsupported)).startsWith("이 기기에서는"))
    }
}
