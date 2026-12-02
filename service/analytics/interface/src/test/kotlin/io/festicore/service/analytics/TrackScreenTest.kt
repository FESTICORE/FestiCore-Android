package io.festicore.service.analytics

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsEvent
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import io.festicore.service.analytics.usecase.action
import io.festicore.service.analytics.view.LocalAnalyticsUseCase
import io.festicore.service.analytics.view.TrackScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class RecordingAnalytics : AnalyticsUseCase {
    val events = mutableListOf<AnalyticsEvent>()
    override fun registerBaseProperties() = Unit
    override fun identify(userId: String, method: String?) = Unit
    override fun track(event: AnalyticsEvent) {
        events += event
    }
    override fun reset() = Unit
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TrackScreenTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun 재구성해도_화면_진입은_한_번만_보낸다() {
        val analytics = RecordingAnalytics()
        var tick by mutableIntStateOf(0)
        rule.setContent {
            CompositionLocalProvider(LocalAnalyticsUseCase provides analytics) {
                tick.let { TrackScreen(AnalyticsScreen.Onboarding) }
            }
        }
        rule.runOnIdle { tick += 1 }
        rule.waitForIdle()
        rule.runOnIdle { tick += 1 }
        rule.waitForIdle()
        assertEquals(listOf<AnalyticsEvent>(AnalyticsEvent.ScreenView(AnalyticsScreen.Onboarding)), analytics.events)
    }

    @Test
    fun 기본값은_아무것도_보내지_않고_예외도_없다() {
        rule.setContent { TrackScreen(AnalyticsScreen.Splash) }
        rule.waitForIdle()
    }

    @Test
    fun action은_ui_action_이벤트로_보낸다() {
        val analytics = RecordingAnalytics()
        analytics.action(AnalyticsButton.Back, AnalyticsScreen.NoticeList)
        assertEquals(
            listOf<AnalyticsEvent>(AnalyticsEvent.UiAction(AnalyticsButton.Back, AnalyticsScreen.NoticeList)),
            analytics.events,
        )
    }
}
