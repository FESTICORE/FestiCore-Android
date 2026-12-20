package io.festicore.service.metrics

import java.time.Instant

/** 서버 운영 지표(`POST /api/v1/metrics/events`)가 받는 이벤트 이름. [wire]가 서버로 가는 값이다. iOS `MetricEvent.Name`. */
enum class MetricName(val wire: String) {
    AppColdStart("app.cold_start"),
    LivePoll("live.poll"),
    StatusUpdate("status.update"),
    OfflineOpen("offline.open"),
    ScreenOpen("screen.open"),
    PushReceived("push.received"),
    PackDownload("pack.download"),
}

/** props 값. 서버는 문자열 · 숫자 · 불리언만 받는다. */
sealed interface MetricProperty {
    data class Text(val value: String) : MetricProperty

    data class Number(val value: Long) : MetricProperty

    data class Flag(val value: Boolean) : MetricProperty
}

/**
 * 서버 운영 지표 이벤트 한 건. 개인정보 · 토큰은 담지 않는다.
 * [value]는 밀리초 같은 0 이상의 값이다(`app.cold_start` · `pack.download`는 필수).
 */
data class MetricEvent(
    val name: MetricName,
    val at: Instant = Instant.now(),
    val festivalId: String? = null,
    val value: Long? = null,
    val props: Map<String, MetricProperty> = emptyMap(),
)
