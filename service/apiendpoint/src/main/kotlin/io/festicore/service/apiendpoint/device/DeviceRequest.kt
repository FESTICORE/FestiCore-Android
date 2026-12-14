package io.festicore.service.apiendpoint.device

import io.festicore.core.network.endpoint.festiCoreRequest
import io.festicore.core.network.error.NetworkError
import io.festicore.service.api.base.AuthSessionError
import io.festicore.service.api.base.bearerAuthorization
import io.festicore.service.api.device.DeviceApi
import io.ktor.client.HttpClient
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 기기 요청. 기본은 기기 Bearer([token])만 쓰고 계정 인증 플러그인 · 자동 재시도를 요청하지 않는다.
 * [sessionId]를 넘기면(계정에 연결된 기기) 기기 토큰 대신 그 세션의 계정 인증(`bearerAuthorization`)으로 보낸다.
 * iOS `DeviceRegistrationRequest` · `DeviceUserBindingRequest`.
 */
class DeviceRequest(private val client: HttpClient) {
    suspend fun register(
        deviceId: String,
        token: String?,
        metadata: JsonObject,
        fcmToken: String? = null,
        sessionId: String? = null,
    ): JsonObject = send {
        method = HttpMethod.Put
        url(DeviceApi.REGISTER)
        deviceAuthorization(deviceId, token, sessionId)
        contentType(ContentType.Application.Json)
        setBody(
            buildJsonObject {
                metadata.forEach { (key, value) -> put(key, value) }
                put("platform", "android")
                put("fcmToken", fcmToken?.let(::JsonPrimitive) ?: JsonNull)
            },
        )
    }

    suspend fun settings(
        deviceId: String,
        token: String?,
        sessionId: String? = null,
    ): JsonObject = send {
        method = HttpMethod.Get
        url(DeviceApi.SETTINGS)
        deviceAuthorization(deviceId, token, sessionId)
    }

    suspend fun saveSettings(
        deviceId: String,
        token: String?,
        changes: Map<String, Boolean>,
        sessionId: String? = null,
    ): JsonObject = send {
        method = HttpMethod.Put
        url(DeviceApi.SETTINGS)
        deviceAuthorization(deviceId, token, sessionId)
        contentType(ContentType.Application.Json)
        setBody(buildJsonObject { changes.forEach { (key, value) -> put(key, value) } })
    }

    /** `PUT api/v1/devices/bind-user`. 계정 인증 + 지금 기기 토큰으로 이 기기를 [sessionId]의 사용자에 연결한다. */
    suspend fun bindUser(
        deviceId: String,
        deviceToken: String,
        sessionId: String,
    ): JsonObject = send {
        method = HttpMethod.Put
        url(DeviceApi.BIND)
        header("X-Device-Id", deviceId)
        header("X-Device-Access-Token", deviceToken)
        bearerAuthorization(sessionId)
    }

    /** `DELETE api/v1/devices/bind-user`. 계정 인증 + 해제 키. 응답의 새 기기 토큰을 받는다. */
    suspend fun unbindUser(
        deviceId: String,
        unbindKey: String,
        sessionId: String,
    ): JsonObject = send {
        method = HttpMethod.Delete
        url(DeviceApi.BIND)
        header("X-Device-Id", deviceId)
        header("X-Device-Unbind-Key", unbindKey)
        bearerAuthorization(sessionId)
    }

    /** `DELETE api/v1/devices/bind-user/recover`. 계정 인증 없이 해제 키와(있으면) 옛 기기 토큰으로 연결을 푼다. */
    suspend fun recoverUser(
        deviceId: String,
        unbindKey: String,
        deviceToken: String?,
    ): JsonObject = send {
        method = HttpMethod.Delete
        url(DeviceApi.BIND_RECOVER)
        header("X-Device-Id", deviceId)
        header("X-Device-Unbind-Key", unbindKey)
        deviceToken?.let { header(HttpHeaders.Authorization, "Bearer $it") }
    }

    private fun HttpRequestBuilder.deviceAuthorization(
        deviceId: String,
        token: String?,
        sessionId: String?,
    ) {
        header("X-Device-Id", deviceId)
        if (sessionId != null) {
            bearerAuthorization(sessionId)
        } else {
            token?.let { header(HttpHeaders.Authorization, "Bearer $it") }
        }
    }

    // 인증 플러그인이 던진 AuthSessionError는 요청 함수가 Unknown으로 감싸므로 풀어서 던진다(AuthRequest와 같다).
    private suspend fun send(block: HttpRequestBuilder.() -> Unit): JsonObject = try {
        client.festiCoreRequest<JsonObject>(block)
    } catch (e: NetworkError.Unknown) {
        throw e.cause as? AuthSessionError ?: e
    }
}
