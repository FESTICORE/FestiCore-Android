package io.festicore.service.device
import io.festicore.core.network.client.createFestiCoreHttpClient
import io.festicore.core.storage.secure.SecureStorage
import io.festicore.service.api.base.BearerAuthorizationKey
import io.festicore.service.apiendpoint.device.DeviceRequest
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** 기기-계정 연결(iOS `NetworkDeviceRegistrationService` link · unbind · recover)과 연결 중 인증 방식. */
class DeviceAccountBindingServiceTest {
    private val requests = mutableListOf<HttpRequestData>()
    private val storage = object : SecureStorage {
        val values = mutableMapOf<String, String>()
        override suspend fun read(key: String) = values[key]
        var failingKey: String? = null
        override suspend fun write(key: String, value: String) {
            if (key == failingKey) throw IllegalStateException("write")
            values[key] = value
        }
        override suspend fun remove(key: String) {
            values.remove(key)
        }
    }
    private val installation = object : DeviceInstallationService {
        override suspend fun installationDeviceId() = "device-id"
    }
    private var session: DeviceUserSession? = DeviceUserSession("session-1", "user-1")

    private fun MockRequestHandleScope.ok(data: String): HttpResponseData = respond(
        """{"code":"SUCCESS","message":"OK","data":$data}""",
        headers = headersOf(HttpHeaders.ContentType, "application/json"),
    )

    private fun service(
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ): Pair<DeviceNotificationSettingsServiceImpl, () -> Unit> {
        val client = createFestiCoreHttpClient(
            "https://festicore.test/",
            engine = MockEngine {
                requests += it
                handler(it)
            },
        )
        val service =
            DeviceNotificationSettingsServiceImpl(DeviceRequest(client), installation, storage, { session }) { JsonObject(emptyMap()) }
        return service to { client.close() }
    }

    private fun bound(token: String = "old-token") {
        storage.values[CREDENTIAL_KEY] = """{"deviceId":"device-id","token":"$token"}"""
        storage.values[BOUND_KEY] = "user-1"
    }

    private fun HttpRequestData.sessionAuthorization() = attributes.getOrNull(BearerAuthorizationKey)?.expectedSessionId

    @Test fun bindSwitchesRegistrationAndSettingsToAccountAuthorization() = runTest {
        val (service, close) = service {
            when {
                it.url.encodedPath.endsWith("bind-user") -> ok("""{"deviceId":"device-id","userId":"user-1","deviceAccessToken":null}""")
                it.url.encodedPath.endsWith("notification-settings") -> ok(SETTINGS)
                else -> ok("""{"deviceId":"device-id","deviceAccessToken":"device-token"}""")
            }
        }
        try {
            service.load()
            service.link()
            val bind = requests.last()
            assertEquals(HttpMethod.Put, bind.method)
            assertEquals("/api/v1/devices/bind-user", bind.url.encodedPath)
            assertEquals("device-token", bind.headers["X-Device-Access-Token"])
            assertEquals("device-id", bind.headers["X-Device-Id"])
            assertEquals("session-1", bind.sessionAuthorization())
            assertEquals("user-1", storage.values[BOUND_KEY])

            requests.clear()
            service.load()
            service.updatePushToken("fcm-1")
            assertEquals(listOf("/api/v1/devices/notification-settings", "/api/v1/devices"), requests.map { it.url.encodedPath })
            requests.forEach {
                assertEquals("session-1", it.sessionAuthorization())
                assertNull(it.headers[HttpHeaders.Authorization])
                assertEquals("device-id", it.headers["X-Device-Id"])
            }
        } finally {
            close()
        }
    }

    @Test fun unbindStoresNewDeviceTokenAndReturnsToDeviceAuthorization() = runTest {
        bound()
        val (service, close) = service {
            if (it.url.encodedPath.endsWith("bind-user")) {
                ok("""{"deviceId":"device-id","userId":null,"deviceAccessToken":"new-token"}""")
            } else {
                ok(SETTINGS)
            }
        }
        try {
            service.unbind()
            val unbind = requests.single()
            assertEquals(HttpMethod.Delete, unbind.method)
            assertEquals("/api/v1/devices/bind-user", unbind.url.encodedPath)
            assertEquals("session-1", unbind.sessionAuthorization())
            assertNotNull(unbind.headers["X-Device-Unbind-Key"])
            assertTrue(storage.values[CREDENTIAL_KEY]!!.contains("new-token"))
            assertNull(storage.values[BOUND_KEY])
            assertNull(storage.values[UNBIND_KEY])

            service.load()
            val settings = requests.last()
            assertEquals("Bearer new-token", settings.headers[HttpHeaders.Authorization])
            assertNull(settings.sessionAuthorization())
        } finally {
            close()
        }
    }

    @Test fun recoverRetriesWithoutDeviceTokenAfter401() = runTest {
        bound()
        session = null
        var attempts = 0
        val (service, close) = service {
            attempts++
            if (attempts == 1) {
                respond(
                    """{"code":"UNAUTHORIZED","message":"no"}""",
                    HttpStatusCode.Unauthorized,
                    headersOf(HttpHeaders.ContentType, "application/json"),
                )
            } else {
                ok("""{"deviceId":"device-id","userId":null,"deviceAccessToken":"recovered-token"}""")
            }
        }
        try {
            service.recover()
            assertEquals(2, requests.size)
            requests.forEach {
                assertEquals(HttpMethod.Delete, it.method)
                assertEquals("/api/v1/devices/bind-user/recover", it.url.encodedPath)
                assertNull(it.attributes.getOrNull(BearerAuthorizationKey))
            }
            assertEquals("Bearer old-token", requests[0].headers[HttpHeaders.Authorization])
            assertNull(requests[1].headers[HttpHeaders.Authorization])
            assertEquals(requests[0].headers["X-Device-Unbind-Key"], requests[1].headers["X-Device-Unbind-Key"])
            assertTrue(storage.values[CREDENTIAL_KEY]!!.contains("recovered-token"))
            assertNull(storage.values[BOUND_KEY])
        } finally {
            close()
        }
    }

    @Test fun differentUserIsAccountMismatchWithoutRequests() = runTest {
        bound()
        session = DeviceUserSession("session-2", "user-2")
        val (service, close) = service { ok(SETTINGS) }
        try {
            for (action in listOf<suspend () -> Unit>({ service.load() }, { service.unbind() }, { service.updatePushToken("fcm-1") })) {
                try {
                    action()
                    fail("AccountMismatch가 나야 한다")
                } catch (_: DeviceBindingError.AccountMismatch) {
                }
            }
            assertTrue(requests.isEmpty())
            assertEquals("user-1", storage.values[BOUND_KEY])
        } finally {
            close()
        }
    }

    @Test fun bindSurvivesCancellationUntilBoundUserIsSaved() = runTest {
        storage.values[CREDENTIAL_KEY] = """{"deviceId":"device-id","token":"device-token"}"""
        val entered = CompletableDeferred<Unit>()
        val gate = CompletableDeferred<Unit>()
        val (service, close) = service {
            entered.complete(Unit)
            gate.await()
            ok("""{"deviceId":"device-id","userId":"user-1"}""")
        }
        try {
            val job = launch(Dispatchers.Default) { service.link() }
            entered.await()
            job.cancel()
            gate.complete(Unit)
            job.join()
            assertEquals("user-1", storage.values[BOUND_KEY])
        } finally {
            close()
        }
    }

    @Test fun failedBoundUserSaveUndoesServerBinding() = runTest {
        storage.values[CREDENTIAL_KEY] = """{"deviceId":"device-id","token":"device-token"}"""
        storage.failingKey = BOUND_KEY
        val (service, close) = service {
            if (it.url.encodedPath.endsWith("recover")) {
                ok("""{"deviceId":"device-id","userId":null,"deviceAccessToken":"recovered-token"}""")
            } else {
                ok("""{"deviceId":"device-id","userId":"user-1"}""")
            }
        }
        try {
            assertTrue(runCatching { service.link() }.isFailure)
            assertEquals(listOf("/api/v1/devices/bind-user", "/api/v1/devices/bind-user/recover"), requests.map { it.url.encodedPath })
            assertEquals("Bearer device-token", requests.last().headers[HttpHeaders.Authorization])
            assertNull(storage.values[BOUND_KEY])
            assertTrue(storage.values[CREDENTIAL_KEY]!!.contains("recovered-token"))
        } finally {
            close()
        }
    }

    @Test fun pushTokenIsKeptUntilSameUserLinks() = runTest {
        bound()
        session = null
        val (service, close) = service {
            if (it.url.encodedPath.endsWith("bind-user")) {
                ok("""{"deviceId":"device-id","userId":"user-1"}""")
            } else {
                ok("""{"deviceId":"device-id"}""")
            }
        }
        try {
            assertTrue(runCatching { service.updatePushToken("fcm-1") }.exceptionOrNull() is DeviceBindingError.AccountMismatch)
            assertTrue(requests.isEmpty())
            session = DeviceUserSession("session-1", "user-1")
            service.link()
            val registration = requests.single()
            assertEquals("/api/v1/devices", registration.url.encodedPath)
            assertEquals("session-1", registration.sessionAuthorization())
            assertTrue((registration.body as TextContent).text.contains(""""fcmToken":"fcm-1""""))
        } finally {
            close()
        }
    }

    private companion object {
        const val CREDENTIAL_KEY = "festicore.device.notification.authorization"
        const val BOUND_KEY = "festicore.device.boundUserId"
        const val UNBIND_KEY = "festicore.device.unbindKey"
        const val SETTINGS =
            """{"flagStatus":true,"crewStatus":true,"crewGather":true,"setReminders":true,"homecoming":false,"packUpdates":true}"""
    }
}
