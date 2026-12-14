package io.festicore.service.device

/**
 * 이 기기와 로그인한 계정의 연결(`api/v1/devices/bind-user`). iOS `DeviceRegistrationService`의
 * `linkDeviceToCurrentUser` · `unbindCurrentUser` · `recoverBoundDevice`.
 * 연결된 동안 기기 등록 · 알림 설정은 기기 토큰 대신 계정 인증으로 보낸다.
 */
interface DeviceAccountBindingService {
    /** 이 기기를 현재 사용자에 연결한다. 다른 사용자에 연결돼 있으면 먼저 [recover]한다. */
    suspend fun link()

    /** 현재 사용자와의 연결을 푼다(로그아웃 · 탈퇴 전). 연결이 없으면 아무것도 하지 않는다. */
    suspend fun unbind()

    /** 로그인을 잃은 기기의 연결을 계정 인증 없이 푼다. 연결이 없으면 아무것도 하지 않는다. */
    suspend fun recover()
}

/** iOS `DeviceRegistrationError`. 메시지에 토큰 · ID를 넣지 않는다. */
sealed class DeviceBindingError(message: String) : Exception(message) {
    /** 기기가 연결된 사용자와 지금 로그인한 사용자가 다르다(또는 로그인이 없다). */
    class AccountMismatch : DeviceBindingError("기기가 다른 계정에 연결돼 있습니다")

    /** 연결할 로그인 세션이 없다. */
    class NotAuthenticated : DeviceBindingError("로그인 세션이 없습니다")

    /** 연결 · 해제 응답이 요청한 기기 · 사용자와 맞지 않는다. */
    class InvalidResponse : DeviceBindingError("기기 연결 응답이 올바르지 않습니다")

    /** 복구에 필요한 기기 토큰이 없다. */
    class DeviceNotRegistered : DeviceBindingError("기기가 등록되지 않았습니다")
}

/** 기기 요청에 쓸 현재 로그인 세션. iOS `DeviceUserSession`. */
data class DeviceUserSession(
    val sessionId: String,
    val userId: String,
) {
    override fun toString() = "DeviceUserSession(redacted)"
}
