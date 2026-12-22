package io.festicore.app.application

import io.festicore.core.storage.shared.LiveUpdateSettingsStore
import io.festicore.feature.profile.lockscreen.LiveUpdateSettings
import io.festicore.service.liveupdate.LiveUpdateController
import kotlinx.coroutines.flow.Flow

/** 마이 > 설정 > 잠금화면이 쓰는 저장소. feature는 `core`를 의존하지 않으므로 app이 [LiveUpdateSettingsStore]를 잇는다. */
internal class StoredLiveUpdateSettings(
    private val store: LiveUpdateSettingsStore,
    private val controller: () -> LiveUpdateController,
) : LiveUpdateSettings {
    override fun shownFestivalName(): String? = controller().shownFestivalName()

    override suspend fun refreshShown(): String? = controller().refreshShown()

    override suspend fun turnOffToday() = controller().turnOffToday()

    override val autoStart: Flow<Boolean> = store.autoStart

    override suspend fun saveAutoStart(enabled: Boolean) = store.saveAutoStart(enabled)
}
