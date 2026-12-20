package io.festicore.service.metrics

/** 운영 지표를 모아 서버로 보낸다. [record]는 즉시 돌아오고, 전송 실패는 앱 동작에 영향을 주지 않는다. iOS `MetricsRecorder`. */
interface MetricsRecorder {
    fun record(event: MetricEvent)

    /** 쌓인 이벤트를 지금 보낸다. 앱이 백그라운드로 갈 때 쓴다. */
    suspend fun flush()
}

/** 아무것도 하지 않는 기록기. 테스트 · 프리뷰 기본값이다. */
object NoopMetricsRecorder : MetricsRecorder {
    override fun record(event: MetricEvent) = Unit

    override suspend fun flush() = Unit
}
