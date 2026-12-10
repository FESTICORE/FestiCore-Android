package io.festicore.service.liveupdate

import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import androidx.core.app.NotificationCompat
import io.festicore.service.liveupdate.content.LiveUpdateContent
import io.festicore.service.liveupdate.notification.LiveUpdateNotifications
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** 승격 조건(설계 1장)과 카운트다운 크로노미터 필드. 실제 승격 여부(FLAG_PROMOTED_ONGOING)는 시스템 판단이라 실기기에서만 확인한다. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class LiveUpdateNotificationTest {
    private val context get() = RuntimeEnvironment.getApplication()

    private fun content(countdownTo: Long? = 1_800_000_000_000L) = LiveUpdateContent(
        key = "festival@2026-12-12",
        festivalId = "festival",
        title = "아티스트A",
        text = "16:00–17:00 · 메인",
        subText = "축제",
        lines = listOf("16:00–17:00 · 메인", "다음 내 일정 · 아티스트B · 메인 17:00"),
        countdownTo = countdownTo,
        shortCriticalText = if (countdownTo == null) "진행" else null,
    )

    private fun build(content: LiveUpdateContent): Notification {
        LiveUpdateNotifications.ensureChannel(context)
        return LiveUpdateNotifications.build(context, content, null, null)
    }

    @Test
    @Config(sdk = [36])
    fun `API 36은 승격을 요청하고 승격 구조 조건을 모두 갖춘다`() {
        val notification = build(content())

        assertEquals("festicore_live_update", notification.channelId)
        assertTrue(notification.flags and Notification.FLAG_ONGOING_EVENT != 0)
        assertTrue(NotificationCompat.isRequestPromotedOngoing(notification))
        // Notification.hasPromotableCharacteristics()는 Robolectric에서 시스템 플래그 때문에 false라 구조 조건을 직접 본다.
        assertEquals(Notification.BigTextStyle::class.java.name, notification.extras.getString(Notification.EXTRA_TEMPLATE))
        assertEquals(0, notification.flags and Notification.FLAG_GROUP_SUMMARY)
        assertEquals("아티스트A", notification.extras.getCharSequence(Notification.EXTRA_TITLE).toString())
        assertFalse(notification.extras.getBoolean(Notification.EXTRA_COLORIZED))
        assertNull(notification.contentView)
        assertNull(notification.bigContentView)
    }

    @Test
    @Config(sdk = [36])
    fun `다음 내 일정은 시스템 카운트다운 크로노미터로 그린다`() {
        val notification = build(content())

        assertEquals(1_800_000_000_000L, notification.`when`)
        assertTrue(notification.extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER))
        assertTrue(notification.extras.getBoolean(Notification.EXTRA_CHRONOMETER_COUNT_DOWN))
        assertNull(NotificationCompat.getShortCriticalText(notification))
    }

    @Test
    @Config(sdk = [36])
    fun `카운트다운이 없으면 상태바 칩에 짧은 문구를 둔다`() {
        val notification = build(content(countdownTo = null))

        assertEquals("진행", NotificationCompat.getShortCriticalText(notification))
        assertFalse(notification.extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER))
        assertFalse(notification.extras.getBoolean(Notification.EXTRA_SHOW_WHEN))
    }

    @Test
    @Config(sdk = [36])
    fun `채널은 IMPORTANCE_MIN이 아니고 소리 없이 기존 기본 채널과 분리한다`() {
        LiveUpdateNotifications.ensureChannel(context)
        val channel = context.getSystemService(NotificationManager::class.java).getNotificationChannel("festicore_live_update")

        assertEquals(NotificationManager.IMPORTANCE_DEFAULT, channel.importance)
        assertNull(channel.sound)
        assertFalse(channel.shouldVibrate())
    }

    @Test
    @Config(sdk = [35])
    fun `API 35 이하는 같은 내용의 일반 ongoing 알림이다`() {
        val notification = build(content())

        assertTrue(notification.flags and Notification.FLAG_ONGOING_EVENT != 0)
        assertFalse(NotificationCompat.isRequestPromotedOngoing(notification))
        assertTrue(notification.extras.getBoolean(Notification.EXTRA_CHRONOMETER_COUNT_DOWN))
    }
}
