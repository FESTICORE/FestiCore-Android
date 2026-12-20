package io.festicore.service.analytics.usecase

import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsEvent
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.metrics.MetricEvent
import io.festicore.service.metrics.MetricName
import io.festicore.service.metrics.MetricProperty
import io.festicore.service.metrics.MetricsRecorder
import org.junit.Assert.assertEquals
import org.junit.Test

/** 서버 운영 지표 screen.open은 분석 수집 동의와 무관하게, 정해진 주요 화면 진입만 보낸다. */
class ScreenOpenMetricTest {
    private val recorded = mutableListOf<MetricEvent>()
    private val recorder = object : MetricsRecorder {
        override fun record(event: MetricEvent) {
            recorded += event
        }

        override suspend fun flush() = Unit
    }

    private fun useCase(collectionEnabled: Boolean) =
        AnalyticsUseCaseImpl({ null }, emptyMap(), collectionEnabled = { collectionEnabled }, metrics = recorder)

    @Test
    fun `주요 화면 진입은 수집 동의가 꺼져 있어도 screen open으로 남긴다`() {
        useCase(collectionEnabled = false).track(AnalyticsEvent.ScreenView(AnalyticsScreen.LiveBoard))

        assertEquals(
            listOf(
                MetricEvent(MetricName.ScreenOpen, at = recorded.single().at, props = mapOf("screen" to MetricProperty.Text("live_board"))),
            ),
            recorded,
        )
    }

    @Test
    fun `목록에 없는 화면과 화면이 아닌 이벤트는 남기지 않는다`() {
        val useCase = useCase(collectionEnabled = true)

        useCase.track(AnalyticsEvent.ScreenView(AnalyticsScreen.Login))
        useCase.track(AnalyticsEvent.UiAction(AnalyticsButton.FlagSort, AnalyticsScreen.FestivalFlag))

        assertEquals(emptyList<MetricEvent>(), recorded)
    }
}
