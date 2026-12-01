package io.festicore.service.apiendpoint.common

import io.festicore.core.network.endpoint.festiCoreExchange
import io.festicore.core.network.error.NetworkError
import io.festicore.core.network.response.ErrorBody
import io.festicore.service.api.base.AuthSessionError
import io.festicore.service.api.base.bearerAuthorization
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.url
import io.ktor.http.HttpMethod
import io.ktor.http.isSuccess
import kotlin.coroutines.cancellation.CancellationException

internal suspend fun HttpClient.deleteWithSession(path: String, sessionId: String) {
    try {
        festiCoreExchange(
            block = {
                method = HttpMethod.Delete
                url(path)
                bearerAuthorization(sessionId)
            },
        ) { response ->
            if (!response.status.isSuccess()) {
                val error = try {
                    response.body<ErrorBody>()
                } catch (failure: CancellationException) {
                    throw failure
                } catch (_: Exception) {
                    null
                }
                throw NetworkError.Http(response.status.value, error?.code, error?.message)
            }
        }
    } catch (error: NetworkError.Unknown) {
        throw error.cause as? AuthSessionError ?: error
    }
}
