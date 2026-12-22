package io.festicore.service.liveupdate

import io.festicore.core.storage.shared.LiveUpdateSettingsStore
import io.festicore.domain.festival.widget.FestivalWidgetRead
import io.festicore.domain.festival.widget.FestivalWidgetUseCase
import io.festicore.service.liveupdate.content.LiveUpdateContent
import io.festicore.service.liveupdate.notification.LiveUpdateSurface
import io.festicore.service.liveupdate.work.LiveUpdateScheduler
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.plus
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveUpdateControllerTest {
    private class FakeSettings(enabled: Boolean) : LiveUpdateSettingsStore {
        override val autoStart = MutableStateFlow(enabled)
        var dismissed: String? = null

        override suspend fun saveAutoStart(enabled: Boolean) {
            if (enabled) dismissed = null
            autoStart.value = enabled
        }

        override suspend fun dismissedKey() = dismissed

        override suspend fun saveDismissedKey(key: String) {
            dismissed = key
        }
    }

    private class FakeWidget(var read: FestivalWidgetRead) : FestivalWidgetUseCase {
        override val changes = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

        override suspend fun read() = read

        override suspend fun observeSessions() = Unit
    }

    private class FakeSurface(var allowed: Boolean = true) : LiveUpdateSurface {
        var shown: String? = null

        override fun shownFestivalName(): String? = shown

        val events = mutableListOf<String>()
        var posted: LiveUpdateContent? = null

        override fun notificationsAllowed() = allowed

        override fun post(content: LiveUpdateContent) {
            posted = content
            events += "post:${content.title}"
        }

        override fun cancel() {
            posted = null
            events += "cancel"
        }
    }

    private class FakeScheduler : LiveUpdateScheduler {
        val events = mutableListOf<String>()

        override fun schedule(at: Long?, now: Long) {
            events += "schedule:$at"
        }

        override fun cancel() {
            events += "cancel"
        }
    }

    private val now = time("2026-12-12T07:30:00Z")
    private val settings = FakeSettings(enabled = true)
    private val widget = FakeWidget(FestivalWidgetRead(festivalSnapshot(), 1))
    private val surface = FakeSurface()
    private val scheduler = FakeScheduler()

    private fun controller(scope: kotlinx.coroutines.CoroutineScope) =
        LiveUpdateControllerImpl(widget, settings, surface, scheduler, scope) {
            now
        }

    @Test
    fun `켜져 있으면 지금 공연을 올리고 다음 경계에 보정을 예약한다`() = runTest {
        controller(backgroundScope).refresh()

        assertEquals(listOf("post:아티스트A"), surface.events)
        assertEquals(listOf("schedule:${time("2026-12-12T08:00:00Z")}"), scheduler.events)
    }

    @Test
    fun `꺼져 있으면 알림과 보정 예약을 모두 지운다`() = runTest {
        settings.autoStart.value = false
        controller(backgroundScope).refresh()

        assertEquals(listOf("cancel"), surface.events)
        assertEquals(listOf("cancel"), scheduler.events)
    }

    @Test
    fun `알림 권한이 없으면 올리지 않고 권한이 생길 때를 위해 예약은 남긴다`() = runTest {
        surface.allowed = false
        controller(backgroundScope).refresh()

        assertEquals(listOf("cancel"), surface.events)
        assertEquals(1, scheduler.events.count { it.startsWith("schedule:") })
    }

    @Test
    fun `사용자가 지우면 같은 날에는 다시 올리지 않는다`() = runTest {
        val controller = controller(backgroundScope)
        controller.refresh()
        controller.onDismissed("festival@2026-12-12")

        assertEquals("festival@2026-12-12", settings.dismissed)
        assertNull(surface.posted)
        controller.refresh()
        assertNull(surface.posted)
    }

    @Test
    fun `시작하면 설정 · 위젯 변경마다 갱신하고 끄면 내린다`() = runTest {
        val controller = controller(backgroundScope + UnconfinedTestDispatcher(testScheduler))
        controller.start()
        controller.start()
        assertEquals(listOf("post:아티스트A"), surface.events)

        widget.read = FestivalWidgetRead(festivalSnapshot(), 2)
        widget.changes.emit(Unit)
        assertEquals(listOf("post:아티스트A", "post:아티스트A"), surface.events)

        settings.saveAutoStart(false)
        assertEquals("cancel", surface.events.last())
        assertNull(surface.posted)
    }

    @Test
    fun `위젯 스냅숏을 읽지 못하면 내린다`() = runTest {
        val failing = object : FestivalWidgetUseCase by widget {
            override suspend fun read(): FestivalWidgetRead = error("disk")
        }
        LiveUpdateControllerImpl(failing, settings, surface, scheduler, backgroundScope) { now }.refresh()

        assertEquals(listOf("cancel"), surface.events)
    }

    @Test
    fun `오늘 끄면 내리고 다시 켜면 같은 날에도 올린다`() = runTest {
        val controller = controller(backgroundScope)
        controller.turnOffToday()
        assertNull(surface.posted)

        assertTrue(controller.turnOn())
        assertEquals("아티스트A", surface.posted?.title)
    }
}
