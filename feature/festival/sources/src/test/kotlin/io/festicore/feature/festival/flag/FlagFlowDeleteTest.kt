package io.festicore.feature.festival.flag

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import io.festicore.feature.festival.FlagRoute
import io.festicore.feature.festival.FlagTabInput
import io.festicore.feature.festival.RecordingAnalyticsUseCase
import io.festicore.feature.festival.flagdetail.FlagDetailContext
import io.festicore.feature.festival.liveboard.FakeFlagUseCase
import io.festicore.feature.festival.liveboard.FakeLiveBoardUseCase
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class FlagFlowDeleteTest {
    @get:Rule val composeRule = createComposeRule()

    /** 상세 → 프로필 수정에서 지우면 지운 깃발의 상세로 돌아가지 않고 목록까지 내린 뒤 마이로 보낸다. */
    @Test
    fun `프로필 수정에서 깃발을 지우면 상세까지 내리고 마이로 알린다`() {
        val coordinator = FlagCoordinator()
        val flagViewModel =
            FlagViewModel(
                liveBoardUseCase = FakeLiveBoardUseCase(liveBoard = { awaitCancellation() }),
                flagUseCase = FakeFlagUseCase(),
                analyticsUseCase = RecordingAnalyticsUseCase(),
                festivalId = "festival",
                sleep = { awaitCancellation() },
            )
        coordinator.openDetail("flg_1")
        coordinator.openBearerProfile("festival", "flg_1")
        var deleted: (() -> Unit)? = null
        var myRequests = 0
        composeRule.setContent {
            val entries =
                rememberFlagFlowEntries(
                    input = FlagTabInput("festival", "user", emptyMap()),
                    detailContext = MutableStateFlow(FlagDetailContext()),
                    onLoginRequested = {},
                    onTermsAcceptanceRequested = {},
                    onFlagDeleted = { myRequests++ },
                    coordinator = coordinator,
                    flagViewModel = flagViewModel,
                    bearerProfileContent = { _, _, _, onDeleted -> deleted = onDeleted },
                )
            entries.last().Content()
        }
        composeRule.waitUntil { deleted != null }

        composeRule.runOnIdle { deleted?.invoke() }

        composeRule.waitUntil { coordinator.container.stateFlow.value.routes == listOf(FlagRoute.Directory) }
        assertEquals(1, myRequests)
    }
}
