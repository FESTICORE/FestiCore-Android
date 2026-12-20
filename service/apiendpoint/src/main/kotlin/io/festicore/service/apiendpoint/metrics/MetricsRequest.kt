package io.festicore.service.apiendpoint.metrics

import io.festicore.core.network.endpoint.festiCoreExchange
import io.festicore.service.api.metrics.MetricsApi
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject

/**
 * 운영 지표 전송(iOS `MetricEventsRequest`). 인증 없이 `X-Device-Id`만 보낸다.
 * 재시도는 하지 않는다(기록기가 버퍼로 한다). 같은 배치를 두 번 보내 중복 집계하지 않게 한다.
 */
class MetricsRequest(private val client: HttpClient) {
    /** 응답 상태 코드를 그대로 돌려준다. 전송 실패는 [io.festicore.core.network.error.NetworkError]로 던진다. */
    suspend fun send(deviceId: String, events: List<JsonObject>): Int = client.festiCoreExchange(
        block = {
            method = HttpMethod.Post
            url(MetricsApi.EVENTS)
            header("X-Device-Id", deviceId)
            contentType(ContentType.Application.Json)
            setBody(JsonObject(mapOf("events" to JsonArray(events))))
        },
        handle = { it.status.value },
    )
}
