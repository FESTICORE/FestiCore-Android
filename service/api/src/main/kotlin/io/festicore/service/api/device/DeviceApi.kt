package io.festicore.service.api.device
object DeviceApi {
    const val REGISTER = "api/v1/devices"
    const val SETTINGS = "$REGISTER/notification-settings"

    /** 기기-계정 연결(`PUT`) · 해제(`DELETE`). iOS `DeviceUserBindingRequest`. */
    const val BIND = "$REGISTER/bind-user"

    /** 로그인을 잃은 기기의 연결 복구(`DELETE`, 계정 인증 없음). */
    const val BIND_RECOVER = "$BIND/recover"
}
