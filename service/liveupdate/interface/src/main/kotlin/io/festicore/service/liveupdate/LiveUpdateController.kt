package io.festicore.service.liveupdate

/**
 * 잠금화면 Live Update(iOS Live Activity 대응)의 시작 · 갱신 · 종료. 1단계는 앱 단독이다.
 * 앱이 살아 있으면 위젯과 같은 변경 흐름으로, 꺼져 있으면 WorkManager 보정 작업(정확하지 않음)으로 갱신한다.
 * 포그라운드 서비스 · 정확 알람은 쓰지 않는다. 규칙은 `service/liveupdate/.spec/live-update.md`.
 */
interface LiveUpdateController {
    /** 앱 시작 때 부른다. 설정 · 위젯 변경을 구독한다. 여러 번 불러도 한 번만 구독한다. */
    fun start()

    /** 지금 상태를 읽어 알림을 올리거나 내리고 다음 보정 시각을 예약한다. */
    suspend fun refresh()

    /** 사용자가 알림을 지웠다. 같은 축제 · 날짜에는 다시 올리지 않는다. */
    suspend fun onDismissed(key: String)

    /** 지금 실제로 떠 있는 알림의 페스티벌 이름. 떠 있지 않으면 null. */
    fun shownFestivalName(): String?

    /**
     * 갱신하고, 이번 갱신으로 올라가 있어야 하는 페스티벌 이름을 돌려준다. 게시 · 취소 직후에는 알림 목록이 아직 바뀌지 않을 수 있어
     * 목록 대신 갱신 결과로 판단한다. 올리지 않았으면 null.
     */
    suspend fun refreshShown(): String?

    /** 자동 시작을 켜고 바로 갱신한다. 지금 떴으면 true(당일이 아니거나 알림이 꺼져 있으면 false). */
    suspend fun turnOn(): Boolean

    /** 떠 있는 알림을 내리고 같은 축제 · 날짜에는 다시 올리지 않는다. */
    suspend fun turnOffToday()
}

/** Application이 구현한다. 수신기 · Worker가 서비스 로케이터 없이 컨트롤러를 찾는다(홈 위젯 `FestivalWidgetHost`와 같은 방식). */
interface LiveUpdateHost {
    val liveUpdateController: LiveUpdateController
}
