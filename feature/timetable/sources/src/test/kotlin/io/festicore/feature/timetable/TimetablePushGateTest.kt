package io.festicore.feature.timetable

import io.festicore.domain.timetable.entity.TimetableInterval
import io.festicore.domain.timetable.entity.TimetableSetDetail
import io.festicore.feature.timetable.main.TimetableNotificationStatus
import io.festicore.feature.timetable.main.notifyAction
import io.festicore.feature.timetable.schedulepick.schedulePickGuide
import io.festicore.feature.timetable.setdetail.TimetableSetDetailContent
import io.festicore.feature.timetable.setdetail.scheduleHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 설계 "P0 전 임시 숨김": 푸시 · 팩 알림(P0 · A1) 전에는 알림 약속 문구와 "알림 받기" 버튼을 숨긴다. */
class TimetablePushGateTest {
    private val content =
        TimetableSetDetailContent(
            detail =
                TimetableSetDetail("라임", "리벳 스테이지", "17:00–17:50 · 50분", TimetableSetDetail.Status.Upcoming(30), false, null, null, null),
            interval = TimetableInterval(FIRST_DAY, FIRST_DAY.plusSeconds(3000)),
            source = "",
            isScheduleLoading = false,
            isScheduleLimitReached = false,
        )

    @Test
    fun `푸시와 팩 알림 켜기가 들어와 준비 플래그가 켜져 있다`() {
        assertTrue(TimetablePushGate.IS_PUSH_READY)
    }

    @Test
    fun `공연 시트는 기본으로 10분 전 알림을 안내하고 끄면 비운다`() {
        assertEquals("공연 10분 전에 알려 드려요", scheduleHelper(content))
        assertNull(scheduleHelper(content, isPushReady = false))
        // 읽는 중 · 한도 안내가 알림 안내보다 먼저다.
        assertEquals("내 일정을 불러오는 중이에요", scheduleHelper(content.copy(isScheduleLoading = true)))
    }

    @Test
    fun `내 일정 고르기 안내는 기본으로 알림 약속 줄을 넣는다`() {
        assertEquals("고른 무대는 시작 10분 전에 알려 드려요.\n나중에 타임테이블에서 언제든 바꿀 수 있어요.", schedulePickGuide())
        assertEquals("나중에 타임테이블에서 언제든 바꿀 수 있어요.", schedulePickGuide(isPushReady = false))
    }

    @Test
    fun `공개 전 알림 받기 버튼은 기본으로 보이고 저장 중에는 설정 중이다`() {
        assertEquals("알림 받기", notifyAction(TimetableNotificationStatus.Idle, onNotify = {})?.title)
        assertEquals("설정 중", notifyAction(TimetableNotificationStatus.Saving, onNotify = {})?.title)
        assertNull(notifyAction(TimetableNotificationStatus.Idle, onNotify = {}, isPushReady = false))
    }
}
