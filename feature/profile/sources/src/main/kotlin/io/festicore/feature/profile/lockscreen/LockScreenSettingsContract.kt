package io.festicore.feature.profile.lockscreen

import kotlinx.coroutines.flow.Flow

/**
 * 잠금화면 Live Update 설정 저장소(iOS `@Shared(.liveActivityAutoStart)`). feature는 `core`를 의존하지 않으므로
 * app이 `core/storage` `LiveUpdateSettingsStore`를 감싸 등록한다(`AppearanceModeSettings`와 같은 방식).
 */
interface LiveUpdateSettings {
    /** 지금 값과 이후 바뀐 값. 저장된 값이 없으면 false(Android 기본 꺼짐)다. */
    val autoStart: Flow<Boolean>

    suspend fun saveAutoStart(enabled: Boolean)

    /** 지금 잠금화면에 떠 있는 페스티벌 이름. 떠 있지 않으면 null(저장한 설정이 아니라 실제 알림). */
    fun shownFestivalName(): String? = null

    /** 저장한 설정대로 갱신을 마친 뒤 떠 있어야 하는 페스티벌 이름. 없으면 null. */
    suspend fun refreshShown(): String? = shownFestivalName()

    /** 오늘은 다시 뜨지 않게 내린다. */
    suspend fun turnOffToday() = Unit
}

/** Android 16 승격(Live Update) 가능 여부. API 36 미만은 [Unsupported]로 일반 알림이다. */
enum class LiveUpdatePromotion { Allowed, Blocked, Unsupported }

/** 화면이 시스템에서 다시 읽는 사실(ON_RESUME). */
data class LockScreenSystemStatus(
    val notificationsEnabled: Boolean,
    val promotion: LiveUpdatePromotion,
)

/**
 * iOS `LockScreenSettingsFeature.State` 중 자동 시작만 옮긴다. 활동 목록 · 모두 끄기 · 깃발 선택은 2단계.
 *
 * @param isAutoStartOn `당일 자동 시작`. 켜야 Live Update가 시작된다.
 * @param system 시스템 알림 · 승격 상태. 읽기 전에는 null.
 */
data class LockScreenSettingsState(
    val isAutoStartOn: Boolean = false,
    val system: LockScreenSystemStatus? = null,
    /** 지금 떠 있는 페스티벌 이름. 없으면 null */
    val shownFestivalName: String? = null,
) {
    /** 알림 권한이 없으면 켤 수 없다. 끄기는 언제든 된다. */
    val canTurnOn: Boolean get() = system?.notificationsEnabled == true
}

sealed interface LockScreenSettingsSideEffect {
    data object BackRequested : LockScreenSettingsSideEffect

    /** API 36 이상은 승격 설정, 그 아래 · 알림 꺼짐은 앱 알림 설정을 연다(iOS `openSystemSettingsTapped`). */
    data object SystemSettingsRequested : LockScreenSettingsSideEffect
}
