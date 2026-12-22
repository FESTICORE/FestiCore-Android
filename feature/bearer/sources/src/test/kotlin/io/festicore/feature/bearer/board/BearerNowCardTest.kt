package io.festicore.feature.bearer.board

import io.festicore.domain.bearer.entity.BearerActivity
import io.festicore.domain.bearer.entity.BearerCoBearer
import io.festicore.domain.bearer.entity.BearerFlagLifecycle
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class BearerNowCardTest {
    private val at = Instant.parse("2026-08-07T10:00:00Z")
    private val now = at.plusSeconds(240)
    private val current =
        BearerBoardCurrent(
            lifecycle = BearerFlagLifecycle.Active,
            zoneId = null,
            activity = BearerActivity.Slam,
            updatedAt = at,
            updatedBy = null,
            zoneLabel = "2층 매점 앞",
        )
    private val state = BearerBoardState(festivalId = "fst", flagId = "flg", viewerUserId = "usr_me")

    private fun meta(state: BearerBoardState = this.state, current: BearerBoardCurrent = this.current) =
        nowCardText(state, current, followerCount = 1284, now = now).meta

    @Test
    fun `내가 올린 위치는 활동과 시각을 보인다`() {
        assertEquals("슬램 · 4분 전에 올렸어요", meta())
    }

    @Test
    fun `공동 기수가 올리면 누가 올렸는지 보인다`() {
        val changed = current.copy(updatedBy = BearerCoBearer(userId = "usr_other", nickname = "민지"))

        assertEquals("슬램 · 민지가 4분 전에 올렸어요", meta(state.copy(current = changed), changed))
    }

    @Test
    fun `쉬는 중과 시작 전과 종료 문구`() {
        assertEquals("쉬는 중 · 4분 전 · 팔로워에게 쉬는 중으로 보여요", meta(current = current.copy(lifecycle = BearerFlagLifecycle.Resting)))
        assertEquals(
            "아직 올리지 않았어요 · 팔로워 1,284명이 기다려요",
            meta(current = current.copy(lifecycle = BearerFlagLifecycle.Scheduled)),
        )
        assertEquals("마지막 위치 · 2층 매점 앞 · 4분 전", meta(current = current.copy(lifecycle = BearerFlagLifecycle.Ended)))
    }
}
