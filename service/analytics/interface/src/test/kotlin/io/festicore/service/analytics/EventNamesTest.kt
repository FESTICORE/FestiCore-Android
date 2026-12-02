package io.festicore.service.analytics

import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EventNamesTest {
    @Test
    fun rawValue는_소문자_snake_case이고_겹치지_않는다() {
        val pattern = Regex("[a-z]+(_[a-z]+)*")
        AnalyticsScreen.entries.forEach { assertTrue(it.rawValue, pattern.matches(it.rawValue)) }
        AnalyticsButton.entries.forEach { assertTrue(it.rawValue, pattern.matches(it.rawValue)) }
        assertEquals(AnalyticsScreen.entries.size, AnalyticsScreen.entries.map { it.rawValue }.toSet().size)
        assertEquals(AnalyticsButton.entries.size, AnalyticsButton.entries.map { it.rawValue }.toSet().size)
    }

    @Test
    fun iOS와_같은_rawValue를_쓴다() {
        assertEquals("notification_inbox", AnalyticsScreen.NotificationInbox.rawValue)
        assertEquals("bearer_zone_picker", AnalyticsScreen.BearerZonePicker.rawValue)
        assertEquals("tab_timetable", AnalyticsButton.TabTimetable.rawValue)
        assertEquals("notification_row_open", AnalyticsButton.NotificationRowOpen.rawValue)
        assertEquals("open_set", AnalyticsButton.OpenSet.rawValue)
    }
}
