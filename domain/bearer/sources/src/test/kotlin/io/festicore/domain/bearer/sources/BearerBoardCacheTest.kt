package io.festicore.domain.bearer.sources

import io.festicore.core.network.FestiCoreJson
import io.festicore.domain.bearer.sources.model.dto.BearerBoardDataDto
import io.festicore.domain.bearer.sources.model.dto.BearerFlagStatusDto
import io.festicore.domain.bearer.sources.repository.BearerBoardCache
import java.io.File
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class BearerBoardCacheTest {
    @get:Rule
    val folder = TemporaryFolder()

    private var now = Instant.parse("2026-11-20T08:00:00Z")
    private var userId: String? = "usr_a"
    private val clock =
        object : Clock() {
            override fun getZone(): ZoneId = ZoneOffset.UTC

            override fun withZone(zone: ZoneId): Clock = this

            override fun instant(): Instant = now
        }

    private fun directory() = File(folder.root, "boards")

    private fun cache() = BearerBoardCache(directory(), { userId }, clock, Dispatchers.Unconfined)

    private val json =
        """{"flag":{"id":"flg_1","name":"호락호락"},"status":{"flagId":"flg_1","status":"ended","updatedAt":"2026-11-20T07:00:00Z"}"""

    private fun board(extra: String = "") = FestiCoreJson.decodeFromString(BearerBoardDataDto.serializer(), "$json$extra}")

    @Test
    fun lastPlaceIsOptional() {
        assertNull(board().lastPlace)
        assertNull(board(""","lastPlace":null""").lastPlace)
        assertEquals("2층 매점 앞", board(""","lastPlace":{"zoneId":null,"zoneLabel":"2층 매점 앞"}""").lastPlace?.zoneLabel)
    }

    @Test
    fun savedBoardIsReadOnlyBySameUserOnSameSeoulDay() = runTest {
        cache().save("flg_1", userId, board())
        assertNotNull(cache().load("flg_1"))
        userId = "usr_b"
        assertNull(cache().load("flg_1"))
        userId = "usr_a"
        // 서울 자정(UTC 15:00)을 넘기면 어제 상태다.
        now = Instant.parse("2026-11-20T15:00:00Z")
        assertNull(cache().load("flg_1"))
    }

    @Test
    fun logoutAccountSwitchAndDeleteRemoveSavedBoards() = runTest {
        cache().save("flg_1", userId, board())
        cache().remove("flg_1")
        assertNull(cache().load("flg_1"))
        listOf(listOf("usr_a", null), listOf("usr_a", "usr_b")).forEach { users ->
            cache().save("flg_1", userId, board())
            cache().clearOnUserChange(flowOf(*users.toTypedArray()))
            assertFalse(directory().exists())
        }
        // 앱 시작에 계정을 읽기 전 null → 로그인은 지우지 않는다.
        cache().save("flg_1", userId, board())
        cache().clearOnUserChange(flowOf(null, "usr_a"))
        assertNotNull(cache().load("flg_1"))
    }

    @Test
    fun lateResponseForPreviousUserDoesNotBringFileBack() = runTest {
        val cache = cache()
        val owner = cache.requester()
        userId = "usr_b"
        cache.save("flg_1", owner, board())
        assertFalse(File(directory(), "flg_1.json").exists())
    }

    @Test
    fun loginDeletesBoardsOfOtherUsers() = runTest {
        cache().save("flg_1", userId, board())
        userId = "usr_b"
        cache().save("flg_2", userId, board())
        cache().clearOnUserChange(flowOf(null, "usr_b"))
        assertFalse(File(directory(), "flg_1.json").exists())
        assertNotNull(cache().load("flg_2"))
    }

    @Test
    fun sentStatusReplacesSavedStatusAndKeepsLastPlace() = runTest {
        val json = """{"flagId":"flg_1","status":"active","zoneId":"zone_a","updatedAt":"2026-11-20T07:00:00Z"}"""
        val active = FestiCoreJson.decodeFromString(BearerFlagStatusDto.serializer(), json)
        cache().save("flg_1", userId, board())
        cache().updateStatus("flg_1", active)
        assertEquals("zone_a", cache().load("flg_1")?.board?.status?.zoneId)
        // 처음 저장본이 내린 상태라 이 반영이 다시 시작이다.
        assertEquals(true, cache().load("flg_1")?.board?.restartUsedToday)
        cache().updateStatus("flg_1", active.copy(status = "ended", zoneId = null))
        val ended = cache().load("flg_1")?.board
        assertEquals("ended", ended?.status?.status)
        assertEquals("zone_a", ended?.lastPlace?.zoneId)
    }

    @Test
    fun lateResponseAfterFlagDeletionDoesNotBringFileBack() = runTest {
        val cache = cache()
        val owner = cache.requester()
        cache.remove("flg_1")
        cache.save("flg_1", owner, board())
        assertFalse(File(directory(), "flg_1.json").exists())
    }
}
