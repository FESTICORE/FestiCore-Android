package io.festicore.service.metrics

import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NetworkMetricsRecorderTest {
    private val base = Instant.parse("2026-12-20T00:00:00Z")

    private class Transport(var status: Int = 202) {
        val calls = mutableListOf<Pair<String, List<JsonObject>>>()
        var failure: Exception? = null

        suspend fun send(deviceId: String, events: List<JsonObject>): Int {
            calls += deviceId to events
            failure?.let { throw it }
            return status
        }
    }

    private fun TestScope.recorder(
        transport: Transport,
        festival: String? = "fst_sel",
        policy: MetricsPolicy = MetricsPolicy(),
    ) = NetworkMetricsRecorder(
        scope = backgroundScope,
        deviceId = { "device-1" },
        currentFestivalId = { festival },
        transport = transport::send,
        now = { base.plusMillis(testScheduler.currentTime) },
        policy = policy,
    )

    private fun event(index: Int = 0, at: Instant = base) = MetricEvent(
        MetricName.PushReceived,
        at = at,
        props = mapOf("type" to MetricProperty.Text("t$index")),
    )

    private fun JsonObject.type() = getValue("props").let { (it as JsonObject).getValue("type").jsonPrimitive.content }

    @Test
    fun `20건이 쌓이면 바로 한 번에 보낸다`() = runTest {
        val transport = Transport()
        val recorder = recorder(transport)

        repeat(19) { recorder.record(event(it)) }
        runCurrent()
        assertEquals(0, transport.calls.size)

        recorder.record(event(19))
        runCurrent()

        assertEquals(1, transport.calls.size)
        assertEquals("device-1", transport.calls[0].first)
        assertEquals(20, transport.calls[0].second.size)
    }

    @Test
    fun `30초가 지나면 쌓인 것을 보낸다`() = runTest {
        val transport = Transport()
        val recorder = recorder(transport)

        recorder.record(event(1))
        advanceTimeBy(29_999)
        runCurrent()
        assertEquals(0, transport.calls.size)

        advanceTimeBy(1)
        runCurrent()
        assertEquals(1, transport.calls.size)
    }

    @Test
    fun `flush는 간격과 상관없이 바로 보내고 비어 있으면 보내지 않는다`() = runTest {
        val transport = Transport()
        val recorder = recorder(transport)

        recorder.flush()
        assertEquals(0, transport.calls.size)

        recorder.record(event(1))
        recorder.flush()
        recorder.record(event(2))
        recorder.flush()

        assertEquals(2, transport.calls.size)
        assertEquals("t2", transport.calls[1].second.single().type())
    }

    @Test
    fun `자동 전송은 2점5초보다 자주 하지 않는다`() = runTest {
        val transport = Transport()
        val recorder = recorder(transport, policy = MetricsPolicy(batchSize = 1))

        recorder.record(event(1))
        runCurrent()
        recorder.record(event(2))
        runCurrent()
        assertEquals(1, transport.calls.size)

        advanceTimeBy(2_500)
        recorder.record(event(3))
        runCurrent()

        assertEquals(2, transport.calls.size)
        assertEquals(listOf("t2", "t3"), transport.calls[1].second.map { it.type() })
    }

    @Test
    fun `5xx와 429와 네트워크 실패는 버퍼 앞에 되돌리고 30초 쉰다`() = runTest {
        for (failure in listOf<
            (
                Transport,
            ) -> Unit,
            >({ it.status = 503 }, { it.status = 429 }, { it.failure = java.io.IOException("offline") })) {
            val transport = Transport().also(failure)
            val recorder = recorder(transport, policy = MetricsPolicy(batchSize = 1))

            recorder.record(event(1))
            runCurrent()
            recorder.record(event(2))
            advanceTimeBy(29_000)
            runCurrent()
            assertEquals(1, transport.calls.size)

            transport.status = 202
            transport.failure = null
            advanceTimeBy(1_000)
            recorder.record(event(3))
            runCurrent()

            assertEquals(2, transport.calls.size)
            assertEquals(listOf("t1", "t2", "t3"), transport.calls[1].second.map { it.type() })
        }
    }

    @Test
    fun `400과 404는 배치를 버린다`() = runTest {
        for (status in listOf(400, 404)) {
            val transport = Transport(status)
            val recorder = recorder(transport)

            recorder.record(event(1))
            recorder.flush()
            transport.status = 202
            recorder.flush()

            assertEquals(1, transport.calls.size)
        }
    }

    @Test
    fun `버퍼는 100건까지이고 넘치면 오래된 것부터 버린다`() = runTest {
        val transport = Transport()
        val recorder = recorder(transport, policy = MetricsPolicy(batchSize = 1_000))

        repeat(130) { recorder.record(event(it)) }
        recorder.flush()

        val sent = transport.calls.single().second
        assertEquals(100, sent.size)
        assertEquals("t30", sent.first().type())
        assertEquals("t129", sent.last().type())
    }

    @Test
    fun `6일을 넘긴 이벤트는 보내지 않는다`() = runTest {
        val transport = Transport()
        val recorder = recorder(transport)

        recorder.record(event(1, at = base.minus(Duration.ofDays(6)).minusSeconds(1)))
        recorder.flush()
        assertEquals(0, transport.calls.size)

        recorder.record(event(2, at = base.minus(Duration.ofDays(5))))
        recorder.flush()
        assertEquals("t2", transport.calls.single().second.single().type())
    }

    @Test
    fun `서버가 받지 않을 이벤트는 버퍼에 넣지 않는다`() = runTest {
        val transport = Transport()
        val recorder = recorder(transport)

        recorder.record(MetricEvent(MetricName.LivePoll, at = base))
        recorder.flush()

        assertEquals(0, transport.calls.size)
    }

    @Test
    fun `화면 이벤트는 선택한 축제 ID를 채워 보낸다`() = runTest {
        val transport = Transport()
        val recorder = recorder(transport)

        recorder.record(MetricEvent(MetricName.ScreenOpen, at = base, props = mapOf("screen" to MetricProperty.Text("live_board"))))
        runCurrent()
        recorder.flush()

        assertEquals("fst_sel", transport.calls.single().second.single().getValue("festivalId").jsonPrimitive.content)
    }

    @Test
    fun `기기 ID를 못 읽으면 전송하지 않고 버퍼에 남긴다`() = runTest {
        val transport = Transport()
        var fail = true
        val recorder = NetworkMetricsRecorder(
            scope = backgroundScope,
            deviceId = { if (fail) error("no id") else "device-1" },
            currentFestivalId = { null },
            transport = transport::send,
            now = { base.plusMillis(testScheduler.currentTime) },
        )

        recorder.record(event(1))
        recorder.flush()
        assertTrue(transport.calls.isEmpty())

        fail = false
        recorder.flush()
        assertEquals(1, transport.calls.single().second.size)
    }
}
