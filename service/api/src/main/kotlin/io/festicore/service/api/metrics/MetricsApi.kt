package io.festicore.service.api.metrics

object MetricsApi {
    /** 서버 운영 지표 수집. 인증 없이 `X-Device-Id`(등록된 기기 UUID)만 쓴다. */
    const val EVENTS = "api/v1/metrics/events"
}
