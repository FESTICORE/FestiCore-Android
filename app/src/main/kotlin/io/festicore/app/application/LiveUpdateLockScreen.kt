package io.festicore.app.application

import io.festicore.feature.festival.liveboard.LiveBoardLockScreen
import io.festicore.service.liveupdate.LiveUpdateController

internal class LiveUpdateLockScreen(
    private val controller: () -> LiveUpdateController,
    private val areNotificationsEnabled: () -> Boolean,
) : LiveBoardLockScreen {
    override suspend fun isShowing(): Boolean = controller().refreshShown() != null

    override fun notificationsAllowed(): Boolean = areNotificationsEnabled()

    override suspend fun turnOn(): Boolean = controller().turnOn()
}
