package io.festicore.feature.timetable

/**
 * 푸시 준비 여부(설계 "P0 전 임시 숨김"). 푸시 수신 · 기기 토큰 등록(#263)과 공개 전 "알림 받기"(팩 알림 켜기, #265)가 들어와 켠다.
 * 켜면 알림을 약속하는 문구(공연 시트 "공연 10분 전에 알려 드려요" · 내 일정 고르기 "고른 무대는 시작 10분 전에 알려 드려요.")와
 * 공개 전 "알림 받기" 버튼이 보인다.
 */
internal object TimetablePushGate {
    const val IS_PUSH_READY: Boolean = true
}
