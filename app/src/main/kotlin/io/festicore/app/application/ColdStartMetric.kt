package io.festicore.app.application

import android.os.Process
import android.os.SystemClock
import io.festicore.service.metrics.MetricEvent
import io.festicore.service.metrics.MetricName
import io.festicore.service.metrics.MetricsRecorder
import java.util.concurrent.atomic.AtomicBoolean

/** 프로세스 시작부터 첫 화면을 그릴 수 있기까지의 시간을 서버 운영 지표(app.cold_start)로 한 번만 보낸다. iOS `ColdStartMetric`. */
internal object ColdStartMetric {
    private val recorded = AtomicBoolean(false)

    /** 프로세스가 오래 살아 있다가 다시 연 것은 콜드 스타트가 아니므로 버린다. */
    private const val MAXIMUM_MILLISECONDS = 120_000L

    fun recordOnce(
        recorder: MetricsRecorder,
        processStartElapsedMillis: Long = Process.getStartElapsedRealtime(),
        nowElapsedMillis: Long = SystemClock.elapsedRealtime(),
    ) {
        if (!recorded.compareAndSet(false, true)) return
        val milliseconds = coldStartMilliseconds(processStartElapsedMillis, nowElapsedMillis) ?: return
        recorder.record(MetricEvent(MetricName.AppColdStart, value = milliseconds))
    }

    /** 범위(0~[MAXIMUM_MILLISECONDS])를 벗어나면 null. */
    internal fun coldStartMilliseconds(processStartElapsedMillis: Long, nowElapsedMillis: Long): Long? =
        (nowElapsedMillis - processStartElapsedMillis).takeIf { it in 0..MAXIMUM_MILLISECONDS }
}
