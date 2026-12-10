package io.festicore.core.storage.shared

import kotlinx.coroutines.flow.Flow

/**
 * 마이 > 설정 > 잠금화면의 Live Update 설정(iOS `liveActivityAutoStart`). Android 기본값은 꺼짐이다(설계 사용자 결정 2026-12-10).
 * 사용자가 지운 Live Update의 축제 · 날짜 키도 둔다. 같은 날에는 다시 올리지 않는다.
 */
interface LiveUpdateSettingsStore {
    /** 지금 값과 이후 바뀐 값을 낸다. 저장된 값이 없으면 false다. */
    val autoStart: Flow<Boolean>

    /** 켜면 지운 기록도 지운다. 사용자가 다시 켠 것은 다시 보겠다는 뜻이다. */
    suspend fun saveAutoStart(enabled: Boolean)

    /** 사용자가 지운 Live Update의 `축제 ID@서울 날짜`. 없으면 null. */
    suspend fun dismissedKey(): String?

    suspend fun saveDismissedKey(key: String)
}
