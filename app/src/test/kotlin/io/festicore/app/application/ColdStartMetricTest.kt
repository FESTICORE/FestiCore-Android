package io.festicore.app.application

import io.festicore.service.metrics.MetricEvent
import io.festicore.service.metrics.MetricName
import io.festicore.service.metrics.MetricsRecorder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ColdStartMetricTest {
    @Test
    fun `프로세스 시작부터 지금까지의 밀리초를 돌려준다`() {
        assertEquals(1_800L, ColdStartMetric.coldStartMilliseconds(10_000, 11_800))
        assertEquals(0L, ColdStartMetric.coldStartMilliseconds(10_000, 10_000))
        assertEquals(120_000L, ColdStartMetric.coldStartMilliseconds(0, 120_000))
    }

    @Test
    fun `음수이거나 2분을 넘으면 콜드 스타트가 아니므로 버린다`() {
        assertNull(ColdStartMetric.coldStartMilliseconds(10_000, 9_999))
        assertNull(ColdStartMetric.coldStartMilliseconds(0, 120_001))
    }

    @Test
    fun `한 프로세스에서 한 번만 기록한다`() {
        val events = mutableListOf<MetricEvent>()
        val recorder = object : MetricsRecorder {
            override fun record(event: MetricEvent) {
                events += event
            }

            override suspend fun flush() = Unit
        }

        ColdStartMetric.recordOnce(recorder, processStartElapsedMillis = 100, nowElapsedMillis = 1_300)
        ColdStartMetric.recordOnce(recorder, processStartElapsedMillis = 100, nowElapsedMillis = 5_000)

        assertEquals(1, events.size)
        assertEquals(MetricName.AppColdStart, events.single().name)
        assertEquals(1_200L, events.single().value)
    }
}
