package io.festicore.feature.festival.liveboard

/** 잠금화면 Live Update의 실제 상태. feature는 `service`를 의존하지 않으므로 app이 `LiveUpdateController`를 감싸 등록한다. */
interface LiveBoardLockScreen {
    /** 지금 갱신한 뒤 알림이 실제로 떠 있는지 */
    suspend fun isShowing(): Boolean

    /** 휴대폰 설정에서 앱 알림이 켜져 있는지. 꺼져 있으면 앱에서 켤 수 없다. */
    fun notificationsAllowed(): Boolean

    /** 자동 시작을 켠다. 지금 떴으면 true */
    suspend fun turnOn(): Boolean
}
