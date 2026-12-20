package io.festicore.service.metrics

import java.time.Duration
import java.time.Instant
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject

/** 전송 정책. 서버 제한(분당 30회 · 배치 100건 · 7일)을 넘지 않게 잡았다. iOS `NetworkMetricsRecorder.Policy`. */
data class MetricsPolicy(
    val batchSize: Int = 20,
    val capacity: Int = 100,
    val interval: Duration = Duration.ofSeconds(30),
    /** 분당 30회 제한 아래로 두는 자동 전송 간격. */
    val minimumSendInterval: Duration = Duration.ofMillis(2_500),
    /** 실패 뒤 자동 전송을 쉬는 시간. */
    val failureBackoff: Duration = Duration.ofSeconds(30),
    /** 서버가 받는 가장 오래된 시각(7일)보다 여유를 둔 값. */
    val maximumAge: Duration = Duration.ofDays(6),
)

/**
 * 이벤트를 메모리 버퍼에 모아 20건 · 30초 · 앱 백그라운드 진입 중 먼저 오는 때 한 번에 보낸다. iOS `NetworkMetricsRecorder`.
 * - 5xx · 429 · 네트워크 실패는 버퍼 앞에 되돌려 다시 보낸다(자동 전송은 [MetricsPolicy.failureBackoff] 동안 쉼). 400 · 404는 배치를 버린다.
 * - 버퍼는 [MetricsPolicy.capacity]까지, 넘치면 오래된 것부터 버린다. 앱이 죽으면 버퍼는 사라진다(shortcut: 디스크 저장 없음, 유실이 문제가 되면 저장소로 옮긴다).
 * - [transport]는 배치를 보내고 HTTP 상태 코드를 돌려준다. 던지면 전송 실패로 본다.
 */
class NetworkMetricsRecorder(
    private val scope: CoroutineScope,
    private val deviceId: suspend () -> String,
    private val currentFestivalId: suspend () -> String?,
    private val transport: suspend (deviceId: String, events: List<JsonObject>) -> Int,
    private val now: () -> Instant = Instant::now,
    private val policy: MetricsPolicy = MetricsPolicy(),
) : MetricsRecorder {
    private class Entry(
        val at: Instant,
        val json: JsonObject,
    )

    private enum class Outcome { Delivered, Discard, Retry }

    private val lock = Any()
    private val buffer = ArrayDeque<Entry>()
    private var timerStarted = false
    private var isSending = false
    private var lastSendAt: Instant? = null
    private var retryNotBefore: Instant? = null

    override fun record(event: MetricEvent) {
        if (event.name.usesSelectedFestival && !event.festivalId.isValidFestivalId()) {
            // 선택한 축제는 저장소에서 읽는다. 읽지 못해도 이벤트는 축제 없이 남긴다.
            scope.launch { append(event, runCatching { currentFestivalId() }.getOrNull()) }
        } else {
            append(event, null)
        }
    }

    override suspend fun flush() = sendBuffered(force = true)

    private fun append(event: MetricEvent, fallbackFestivalId: String?) {
        val json = event.toWire(fallbackFestivalId) ?: return
        var startTimer = false
        var sendNow = false
        synchronized(lock) {
            buffer.addLast(Entry(event.at, json))
            trim()
            startTimer = !timerStarted
            timerStarted = true
            sendNow = buffer.size >= policy.batchSize
        }
        if (startTimer) {
            scope.launch {
                while (true) {
                    delay(policy.interval.toMillis())
                    sendBuffered(force = false)
                }
            }
        }
        if (sendNow) scope.launch { sendBuffered(force = false) }
    }

    /** [lock] 안에서만 부른다. 넘치면 오래된 것부터 버린다. */
    private fun trim() {
        while (buffer.size > policy.capacity) buffer.removeFirst()
    }

    private suspend fun sendBuffered(force: Boolean) {
        val current = now()
        val batch = takeBatch(force, current) ?: return
        // 7일을 넘긴 이벤트가 하나라도 있으면 서버가 배치 전체를 거절하므로 미리 버린다.
        val oldest = current.minus(policy.maximumAge)
        val fresh = batch.filter { it.at >= oldest }
        if (fresh.isEmpty()) {
            synchronized(lock) { isSending = false }
            return
        }
        val outcome = try {
            deliver(fresh)
        } catch (e: CancellationException) {
            // 취소돼도 버퍼를 잃지 않게 되돌린다.
            requeue(fresh, current, backoff = false)
            throw e
        }
        if (outcome == Outcome.Retry) requeue(fresh, current, backoff = true) else synchronized(lock) { isSending = false }
    }

    private fun takeBatch(force: Boolean, current: Instant): List<Entry>? = synchronized(lock) {
        if (isSending || buffer.isEmpty()) return null
        if (!force) {
            lastSendAt?.let { if (Duration.between(it, current) < policy.minimumSendInterval) return null }
            retryNotBefore?.let { if (current < it) return null }
        }
        isSending = true
        lastSendAt = current
        List(minOf(policy.capacity, buffer.size)) { buffer.removeFirst() }
    }

    private fun requeue(
        batch: List<Entry>,
        current: Instant,
        backoff: Boolean,
    ) = synchronized(lock) {
        isSending = false
        if (backoff) retryNotBefore = current.plus(policy.failureBackoff)
        buffer.addAll(0, batch)
        trim()
    }

    private suspend fun deliver(batch: List<Entry>): Outcome = try {
        val status = transport(deviceId(), batch.map { it.json })
        when {
            status in 200..299 -> Outcome.Delivered

            // 400은 형식 오류, 404는 기기가 아직 서버에 등록되지 않았다. 같은 배치를 다시 보내도 같은 결과다.
            status == 400 || status == 404 -> Outcome.Discard

            else -> Outcome.Retry
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        Outcome.Retry
    }
}
