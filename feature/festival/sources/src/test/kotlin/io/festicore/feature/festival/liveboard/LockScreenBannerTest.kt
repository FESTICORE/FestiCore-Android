package io.festicore.feature.festival.liveboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LockScreenBannerTest {
    @Test
    fun turnOnBannerShowsOnlyWhenMySetIsNotOnLockScreen() {
        assertNull(lockScreenBannerKind(isOnLockScreen = true, hasSchedule = true, isMine = true))
        assertEquals(LockScreenBannerKind.TurnOn, lockScreenBannerKind(isOnLockScreen = false, hasSchedule = true, isMine = true))
        assertNull(lockScreenBannerKind(isOnLockScreen = false, hasSchedule = true, isMine = false))
        assertEquals(LockScreenBannerKind.AddSchedule, lockScreenBannerKind(isOnLockScreen = false, hasSchedule = false, isMine = false))
        assertNull(lockScreenBannerKind(isOnLockScreen = null, hasSchedule = false, isMine = false))
    }
}
