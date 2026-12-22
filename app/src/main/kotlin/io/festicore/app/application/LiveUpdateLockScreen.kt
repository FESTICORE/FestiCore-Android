package io.festicore.app.application

import io.festicore.feature.festival.liveboard.LiveBoardLockScreen
import io.festicore.service.liveupdate.LiveUpdateController

internal class LiveUpdateLockScreen(private val controller: () -> LiveUpdateController) : LiveBoardLockScreen {
    override suspend fun isShowing(): Boolean {
        controller().refresh()
        return controller().shownFestivalName() != null
    }

    override suspend fun turnOn(): Boolean = controller().turnOn()
}
