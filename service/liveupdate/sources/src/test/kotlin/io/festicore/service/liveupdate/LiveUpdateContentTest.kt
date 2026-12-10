package io.festicore.service.liveupdate

import io.festicore.domain.festival.entity.FestivalWidgetSnapshot
import io.festicore.domain.festival.widget.FestivalWidgetRead
import io.festicore.service.liveupdate.content.LiveUpdateDecision
import io.festicore.service.liveupdate.content.LiveUpdateEndReason
import io.festicore.service.liveupdate.content.decideLiveUpdate
import io.festicore.service.liveupdate.content.liveUpdateKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveUpdateContentTest {
    private fun decide(
        now: String,
        snapshot: FestivalWidgetSnapshot? = festivalSnapshot(),
        autoStart: Boolean = true,
        allowed: Boolean = true,
        dismissed: String? = null,
    ) = decideLiveUpdate(autoStart, allowed, FestivalWidgetRead(snapshot, 1), dismissed, time(now))

    private fun shown(decision: LiveUpdateDecision) = (decision as LiveUpdateDecision.Show).content

    private fun ended(decision: LiveUpdateDecision) = (decision as LiveUpdateDecision.End).reason

    @Test
    fun `설정이 꺼져 있으면 아무것도 예약하지 않고 내린다`() {
        val decision = decide("2026-12-12T07:30:00Z", autoStart = false)
        assertEquals(LiveUpdateEndReason.Disabled, ended(decision))
        assertNull(decision.nextRefreshAt)
    }

    @Test
    fun `알림 권한이 없으면 올리지 않는다`() {
        assertEquals(LiveUpdateEndReason.NotificationsBlocked, ended(decide("2026-12-12T07:30:00Z", allowed = false)))
    }

    @Test
    fun `팩이 없거나 읽기에 실패하면 내린다`() {
        assertEquals(LiveUpdateEndReason.NoFestival, ended(decide("2026-12-12T07:30:00Z", snapshot = null)))
        val failed =
            decideLiveUpdate(true, true, FestivalWidgetRead(festivalSnapshot(), 1, unavailable = true), null, time("2026-12-12T07:30:00Z"))
        assertEquals(LiveUpdateEndReason.NoFestival, ended(failed))
    }

    @Test
    fun `개장 2시간 전보다 이르면 기다렸다가 개장 2시간 전에 다시 본다`() {
        val decision = decide("2026-12-12T01:00:00Z")
        assertEquals(LiveUpdateEndReason.NotYet, ended(decision))
        assertEquals(time("2026-12-12T04:00:00Z"), decision.nextRefreshAt)
    }

    @Test
    fun `개장 2시간 안은 iOS처럼 개장 시각과 첫 내 일정 카운트다운을 보인다`() {
        val decision = decide("2026-12-12T04:30:00Z")
        val content = shown(decision)
        assertEquals("15:00 개장", content.title)
        assertEquals("곧 시작해요!", content.text)
        assertEquals("축제", content.subText)
        assertEquals("첫 내 일정 · 아티스트B · 메인 17:00", content.lines[1])
        assertEquals(time("2026-12-12T08:00:00Z"), content.countdownTo)
        assertNull(content.shortCriticalText)
        assertEquals("festival@2026-12-12", content.key)
        assertEquals(time("2026-12-12T06:00:00Z"), decision.nextRefreshAt)
    }

    @Test
    fun `공연 중이면 지금 공연 · 다음 내 일정 · 깃발과 크루 줄을 보인다`() {
        val decision = decide("2026-12-12T07:30:00Z")
        val content = shown(decision)
        assertEquals("아티스트A", content.title)
        assertEquals("16:00–17:00 · 메인", content.text)
        assertEquals(
            listOf("16:00–17:00 · 메인", "다음 내 일정 · 아티스트B · 메인 17:00", "호락호락 · 슬램 · 크루 4명 · 3명 현장"),
            content.lines,
        )
        assertEquals(time("2026-12-12T08:00:00Z"), content.countdownTo)
        assertEquals(time("2026-12-12T08:00:00Z"), decision.nextRefreshAt)
    }

    @Test
    fun `마지막 공연 종료 1시간 전은 귀가 준비이고 남은 내 일정이 없으면 칩에 짧은 문구를 둔다`() {
        val content = shown(decide("2026-12-12T11:30:00Z"))
        assertEquals("귀가 준비!", content.title)
        assertTrue(content.text.startsWith("21:00 공연 종료"))
        assertNull(content.countdownTo)
        assertEquals("귀가", content.shortCriticalText)
    }

    @Test
    fun `종료 시각 미정 공연은 미정 문구로 보이고 칩은 진행이다`() {
        val snapshot = festivalSnapshot(
            performances = listOf(
                FestivalWidgetSnapshot.Performance("x", "긴 아티스트", "main", "메인", time("2026-11-26T14:30:00Z"), null),
            ),
            days = listOf(
                FestivalWidgetSnapshot.Day("2026-11-26", time("2026-11-26T06:00:00Z")),
                FestivalWidgetSnapshot.Day("2026-11-27", time("2026-11-27T06:00:00Z")),
            ),
        )
        val content = shown(decide("2026-11-26T15:30:00Z", snapshot = snapshot))
        assertTrue(content.title.contains("미정"))
        assertEquals("진행", content.shortCriticalText)
    }

    @Test
    fun `그날 공연이 끝나면 내린다`() {
        val decision = decide("2026-12-12T12:30:00Z")
        assertEquals(LiveUpdateEndReason.DayOver, ended(decision))
        assertNull(decision.nextRefreshAt)
    }

    @Test
    fun `지금 공연도 2시간 안의 공연도 없으면 보일 것이 없다`() {
        val snapshot = festivalSnapshot(
            performances = listOf(
                FestivalWidgetSnapshot.Performance("c", "아티스트C", "sub", "서브", time("2026-12-12T10:00:00Z"), time("2026-12-12T12:00:00Z")),
            ),
            days = emptyList(),
        )
        assertEquals(LiveUpdateEndReason.NothingToShow, ended(decide("2026-12-12T01:00:00Z", snapshot = snapshot)))
    }

    /** 리뷰 지적: 자정을 넘기는 공연 중 지운 알림은 달력 날짜가 바뀌어도 같은 축제일로 본다. */
    @Test
    fun `지운 알림 키는 달력 날짜가 아니라 지금 축제일을 따른다`() {
        val snapshot = festivalSnapshot(
            days = listOf(
                FestivalWidgetSnapshot.Day("2026-11-26", time("2026-11-26T06:00:00Z")),
                FestivalWidgetSnapshot.Day("2026-11-27", time("2026-11-27T06:00:00Z")),
            ),
        )
        // 23:50 KST(14:50Z)와 다음 날 00:30 KST(15:30Z)는 같은 11/26 축제일이다.
        assertEquals("festival@2026-11-26", liveUpdateKey(snapshot, time("2026-11-26T14:50:00Z")))
        assertEquals("festival@2026-11-26", liveUpdateKey(snapshot, time("2026-11-26T15:30:00Z")))
        // 다음 개장 2시간 전부터는 다음 축제일이다.
        assertEquals("festival@2026-11-27", liveUpdateKey(snapshot, time("2026-11-27T04:00:00Z")))
        // 개장 정보가 없으면 지금 날짜(KST)를 쓴다.
        assertEquals("festival@2026-11-27", liveUpdateKey(festivalSnapshot(days = emptyList()), time("2026-11-26T15:30:00Z")))
    }

    @Test
    fun `사용자가 오늘 지웠으면 다시 올리지 않는다`() {
        assertEquals(
            LiveUpdateEndReason.Dismissed,
            ended(decide("2026-12-12T07:30:00Z", dismissed = "festival@2026-12-12")),
        )
        // 다른 날 지운 기록은 막지 않는다.
        shown(decide("2026-12-12T07:30:00Z", dismissed = "festival@2026-12-11"))
    }

    @Test
    fun `12시간보다 먼 내 일정은 카운트다운하지 않는다`() {
        val snapshot = festivalSnapshot(
            performances = festivalSnapshot().performances.map { it.copy(isSaved = false) } +
                FestivalWidgetSnapshot.Performance("d", "내일 공연", "main", "메인", time("2026-12-13T08:00:00Z"), null, isSaved = true),
        )
        val content = shown(decide("2026-12-12T07:30:00Z", snapshot = snapshot))
        assertNull(content.countdownTo)
        assertEquals("진행", content.shortCriticalText)
    }
}
