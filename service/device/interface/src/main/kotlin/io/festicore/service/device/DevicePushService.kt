package io.festicore.service.device

/**
 * 푸시 토큰을 기기 등록(`PUT api/v1/devices`)에 싣는다. iOS `AppDelegate+Push`의 토큰 수신 → `registerDevice`.
 * Firebase가 꺼져 있으면(설정 값 없음) 아무것도 하지 않는다.
 */
interface DevicePushService {
    /** 지금 FCM 토큰을 읽어 등록한다(앱 시작). */
    suspend fun registerCurrentToken()

    /** 새로 받은 [token]으로 다시 등록한다(`onNewToken`). */
    suspend fun registerToken(token: String)
}
