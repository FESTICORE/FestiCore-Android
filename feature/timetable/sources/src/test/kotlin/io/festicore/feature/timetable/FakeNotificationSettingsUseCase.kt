package io.festicore.feature.timetable

import io.festicore.domain.festival.notificationsettings.FestivalNotificationSettingsUseCase
import io.festicore.domain.festival.notificationsettings.NotificationSetting

/** 저장한 변경을 기록하는 가짜 알림 설정. [failure]가 있으면 읽기에서 던진다. */
internal class FakeNotificationSettingsUseCase(
    var settings: Map<NotificationSetting, Boolean> = mapOf(NotificationSetting.PackUpdates to false),
    var failure: Exception? = null,
) : FestivalNotificationSettingsUseCase {
    val saved = mutableListOf<Map<NotificationSetting, Boolean>>()

    override suspend fun load(): Map<NotificationSetting, Boolean> {
        failure?.let { throw it }
        return settings
    }

    override suspend fun save(changes: Map<NotificationSetting, Boolean>): Map<NotificationSetting, Boolean> {
        saved += changes
        settings = settings + changes
        return settings
    }
}
