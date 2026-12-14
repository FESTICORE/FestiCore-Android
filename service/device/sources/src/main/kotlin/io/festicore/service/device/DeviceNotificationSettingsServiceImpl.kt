package io.festicore.service.device

import io.festicore.core.logger.FestiCoreLogCategory
import io.festicore.core.logger.FestiCoreLogger
import io.festicore.core.network.error.NetworkError
import io.festicore.core.storage.secure.SecureStorage
import io.festicore.service.apiendpoint.device.DeviceRequest
import java.util.UUID
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

/**
 * 기기 등록 · 알림 설정 · 계정 연결. iOS `NetworkDeviceRegistrationService`.
 * 계정에 연결된 동안(저장된 연결 사용자가 있으면) 등록 · 설정은 기기 토큰 대신 [userSession]의 계정 인증으로 보낸다.
 * 연결 사용자와 현재 사용자가 다르면 [DeviceBindingError.AccountMismatch].
 */
class DeviceNotificationSettingsServiceImpl(
    private val request: DeviceRequest,
    private val installation: DeviceInstallationService,
    private val storage: SecureStorage,
    private val userSession: suspend () -> DeviceUserSession? = { null },
    private val metadata: () -> JsonObject,
) : DeviceNotificationSettingsService,
    DeviceAccountBindingService {
    private val mutex = Mutex()
    private var registered: Credential? = null

    /** 이 프로세스에서 계정 인증으로 등록했는지. */
    private var boundRegistered = false

    /** 마지막으로 받은 FCM 토큰. 등록할 때마다 함께 보낸다. */
    private var pushToken: String? = null

    /** 서버가 받아 준(등록 성공) FCM 토큰. 실패하면 바뀌지 않아 같은 토큰으로 다시 시도한다. */
    private var registeredPushToken: String? = null

    /** 서버는 연결을 풀 때 푸시 토큰도 지운다. 다시 연결하면 마지막 FCM 토큰으로 한 번 다시 등록한다(iOS `needsTokenRestoration`). */
    private var needsTokenRestoration = false
    private var terminal: Exception? = null
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun load(): Map<String, Boolean> = perform { id, token, sessionId -> request.settings(id, token, sessionId) }
    override suspend fun save(changes: Map<String, Boolean>): Map<String, Boolean> = perform { id, token, sessionId ->
        require(changes.keys.all { key -> key in keys })
        val response = request.saveSettings(id, token, changes, sessionId)
        if (validSettings(response)) response else request.settings(id, token, sessionId)
    }

    /** FCM 토큰이 바뀌면 같은 기기로 다시 등록한다(iOS 토큰 변경 시 같은 PUT). 같은 토큰이면 보내지 않는다. */
    suspend fun updatePushToken(token: String) = mutex.withLock {
        if (token.isBlank()) return@withLock
        val id = installation.installationDeviceId()
        val bound = storage.read(BOUND_KEY)
        if (bound != null) {
            val session = userSession()?.takeIf { it.userId == bound }
            if (session == null) {
                // 현재 사용자가 아직 복원되지 않았거나 다르다. 토큰은 보관하고 전송만 미룬다. 같은 사용자로 link()되면 다시 등록한다.
                pushToken = token
                needsTokenRestoration = true
                throw DeviceBindingError.AccountMismatch()
            }
            if (token == registeredPushToken && boundRegistered) return@withLock
            pushToken = token
            registerBound(id, session)
            return@withLock
        }
        if (token == registeredPushToken && registered != null) return@withLock
        terminal?.let { throw it }
        pushToken = token
        if (registered?.deviceId != id) registered = null
        register(id, registered ?: savedCredential(id))
        Unit
    }

    override suspend fun link() = mutex.withLock {
        val session = userSession() ?: throw DeviceBindingError.NotAuthenticated()
        val id = installation.installationDeviceId()
        val bound = storage.read(BOUND_KEY)
        if (bound != null) {
            if (bound == session.userId) {
                restorePushTokenIfNeeded(id, session)
                return@withLock
            }
            recoverLocked(id)
        }
        // iOS는 앱 시작 등록이 토큰을 만들어 둔다. Android는 등록이 늦을 수 있어 토큰이 없으면 여기서 먼저 등록한다.
        val credential = registered?.takeIf { it.deviceId == id } ?: savedCredential(id) ?: register(id, null)
        // 서버가 연결한 뒤 로컬 저장까지는 취소되지 않게 묶는다. 취소되면 서버만 연결되고 로컬은 미연결로 남는다.
        kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
            val response = request.bindUser(id, credential.token, session.sessionId)
            if (response.string("deviceId") != id || response.string("userId") != session.userId) {
                throw DeviceBindingError.InvalidResponse()
            }
            try {
                storage.write(BOUND_KEY, session.userId)
            } catch (error: Exception) {
                undoServerBinding(id)
                throw error
            }
            boundRegistered = false
            try {
                storage.remove(UNBIND_KEY)
            } catch (error: Exception) {
                // 남은 해제 키는 다음 해제 · 복구가 그대로 다시 쓴다.
                FestiCoreLogger.error("기기 해제 키를 지우지 못함: ${error::class.simpleName}", FestiCoreLogCategory.APP)
            }
        }
        restorePushTokenIfNeeded(id, session)
    }

    /**
     * 서버는 연결했지만 로컬에 연결을 남기지 못했다. 계정 인증 없는 복구 요청으로 서버 연결을 되돌려 로컬(미연결)과 맞춘다.
     * 되돌리기도 실패하면 로컬은 미연결 그대로라 다음 link()가 같은 사용자로 다시 연결한다.
     */
    private suspend fun undoServerBinding(id: String) {
        try {
            recoverLocked(id)
        } catch (error: Exception) {
            FestiCoreLogger.error("기기 연결 되돌리기 실패: ${error::class.simpleName}", FestiCoreLogCategory.APP)
        }
    }

    override suspend fun unbind() = mutex.withLock {
        val bound = storage.read(BOUND_KEY) ?: return@withLock
        val session = userSession()
        if (session == null || session.userId != bound) throw DeviceBindingError.AccountMismatch()
        val id = installation.installationDeviceId()
        val response = request.unbindUser(id, pendingUnbindKey(), session.sessionId)
        released(id, response)
    }

    override suspend fun recover() = mutex.withLock {
        val bound = storage.read(BOUND_KEY) ?: return@withLock
        // 늦게 도착한 복구가 그 사이 다시 로그인해 연결한 같은 사용자를 풀지 않게 한다(Android 추가 보호).
        if (userSession()?.userId == bound) return@withLock
        recoverLocked(installation.installationDeviceId())
    }

    private suspend fun recoverLocked(id: String) {
        val oldToken = (registered?.takeIf { it.deviceId == id } ?: savedCredential(id))?.token
            ?: throw DeviceBindingError.DeviceNotRegistered()
        val key = pendingUnbindKey()
        val response = try {
            request.recoverUser(id, key, oldToken)
        } catch (error: NetworkError.Http) {
            // 옛 기기 토큰이 이미 바뀌었으면 해제 키만으로 한 번 더 보낸다.
            if (error.status != 401) throw error
            request.recoverUser(id, key, null)
        }
        released(id, response)
    }

    /** 해제 · 복구 응답: 연결이 풀렸고 새 기기 토큰을 받았는지 보고 저장한다. */
    private suspend fun released(id: String, response: JsonObject) {
        val token = response.string("deviceId")?.takeIf { it == id && response.string("userId") == null }
            ?.let { response.string("deviceAccessToken") }
            ?.takeIf { it.isNotBlank() }
            ?: throw DeviceBindingError.InvalidResponse()
        needsTokenRestoration = true
        val credential = Credential(id, token)
        storage.write(KEY, json.encodeToString(credential))
        registered = credential
        // 서버가 푸시 토큰을 지웠으므로 다음 토큰 갱신은 같은 토큰이라도 다시 보낸다.
        registeredPushToken = null
        boundRegistered = false
        storage.remove(BOUND_KEY)
        storage.remove(UNBIND_KEY)
    }

    private suspend fun restorePushTokenIfNeeded(id: String, session: DeviceUserSession) {
        if (!needsTokenRestoration || pushToken == null) return
        registerBound(id, session)
    }

    private suspend fun pendingUnbindKey(): String {
        storage.read(UNBIND_KEY)?.let { return it }
        val key = UUID.randomUUID().toString().lowercase()
        storage.write(UNBIND_KEY, key)
        return key
    }

    /** 연결 사용자와 같은 사용자의 세션. 로그인이 없거나 다르면 [DeviceBindingError.AccountMismatch]. */
    private suspend fun boundSession(bound: String): DeviceUserSession {
        val session = userSession()
        if (session == null || session.userId != bound) throw DeviceBindingError.AccountMismatch()
        return session
    }

    private suspend fun perform(
        action: suspend (deviceId: String, token: String?, sessionId: String?) -> JsonObject,
    ): Map<String, Boolean> = mutex.withLock {
        val id = installation.installationDeviceId()
        val bound = storage.read(BOUND_KEY)
        val response = if (bound != null) {
            // 계정 인증의 401 갱신 · 재요청은 인증 플러그인이 한다.
            action(id, null, boundSession(bound).sessionId)
        } else {
            terminal?.let { throw it }
            if (registered?.deviceId != id) registered = null
            val credential = registered ?: register(id, savedCredential(id))
            try {
                action(id, credential.token, null)
            } catch (error: NetworkError.Http) {
                if (error.status == 401) {
                    val refreshed = register(id, credential)
                    try {
                        action(id, refreshed.token, null)
                    } catch (again: NetworkError.Http) {
                        throw mapped(again)
                    }
                } else {
                    throw mapped(error)
                }
            }
        }
        if (!validSettings(response)) throw DeviceSettingsDecodingException()
        keys.mapNotNull { key -> (response[key] as? JsonPrimitive)?.booleanOrNull?.let { key to it } }.toMap()
    }

    private fun validSettings(response: JsonObject) = keys.take(6).all { (response[it] as? JsonPrimitive)?.booleanOrNull != null }

    private suspend fun savedCredential(id: String): Credential? {
        val value = storage.read(KEY) ?: return null
        val saved = try {
            json.decodeFromString<Credential>(value)
        } catch (_: IllegalArgumentException) {
            null
        }
        if (saved?.deviceId != id || saved.token.isBlank()) {
            storage.remove(KEY)
            return null
        }
        return saved
    }

    private suspend fun register(id: String, old: Credential?): Credential =
        kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable + kotlinx.coroutines.Dispatchers.IO) {
            val response = try {
                kotlinx.coroutines.withTimeout(60_000) { request.register(id, old?.token, metadata(), pushToken) }
            } catch (error: NetworkError.Http) {
                throw mapped(error, registration = true)
            }
            val token = response["deviceAccessToken"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
            if (response["deviceId"]?.jsonPrimitive?.contentOrNull != id || token == null) {
                terminal = DeviceRegistrationUnavailable()
                throw DeviceRegistrationUnavailable()
            }
            val value = Credential(id, token)
            storage.write(KEY, json.encodeToString(value))
            registered = value
            registeredPushToken = pushToken
            needsTokenRestoration = false
            value
        }

    /** 계정에 연결된 기기 등록. 기기 토큰을 보내지 않고 응답 토큰도 저장하지 않는다(iOS `register`의 연결 분기). */
    private suspend fun registerBound(id: String, session: DeviceUserSession) =
        kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable + kotlinx.coroutines.Dispatchers.IO) {
            val response = kotlinx.coroutines.withTimeout(60_000) {
                request.register(id, null, metadata(), pushToken, session.sessionId)
            }
            if (response.string("deviceId") != id) throw DeviceBindingError.InvalidResponse()
            boundRegistered = true
            registeredPushToken = pushToken
            needsTokenRestoration = false
        }

    private fun JsonObject.string(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull

    private fun mapped(error: NetworkError.Http, registration: Boolean = false): Exception = when {
        registration && error.status == 400 -> DeviceInvalidRegistration().also { terminal = it }
        error.status in listOf(401, 403) -> DeviceRegistrationUnavailable().also { terminal = it }
        else -> error
    }

    @Serializable private data class Credential(
        val deviceId: String,
        val token: String,
    ) {
        override fun toString() = "DeviceCredential(redacted)"
    }
    private companion object {
        const val KEY = "festicore.device.notification.authorization"

        /** 이 기기가 연결된 사용자 ID. iOS `deviceBoundUserID`. */
        const val BOUND_KEY = "festicore.device.boundUserId"

        /** 해제 · 복구가 끝날 때까지 같은 값으로 다시 보내는 해제 키. iOS `deviceUnbindKey`. */
        const val UNBIND_KEY = "festicore.device.unbindKey"
        val keys = listOf("flagStatus", "crewStatus", "crewGather", "setReminders", "homecoming", "packUpdates", "officialNews")
    }
}

private class DeviceSettingsDecodingException : Exception("Invalid notification settings response")
