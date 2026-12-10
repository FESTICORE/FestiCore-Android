package io.festicore.service.ads

import io.festicore.ui.designkit.component.ad.FestiCoreAdPlacement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NativeAdConfigTest {
    @Test
    fun disabledAndReleaseStageNeverUseSample() {
        assertNull(nativeAdUnit(GOOGLE_SAMPLE_APP_ID, "", optIn = false, stage = true, debug = true))
        assertNull(nativeAdUnit(GOOGLE_SAMPLE_APP_ID, "", optIn = true, stage = true, debug = false))
        assertEquals(GOOGLE_SAMPLE_NATIVE_UNIT, nativeAdUnit(GOOGLE_SAMPLE_APP_ID, "", optIn = true, stage = true, debug = true))
    }

    @Test
    fun prodRejectsSampleMalformedAndCrossPublisherIds() {
        val app = "ca-app-pub-1234567890123456~1234567890"
        val unit = "ca-app-pub-1234567890123456/1234567890"
        assertNull(nativeAdUnit(GOOGLE_SAMPLE_APP_ID, GOOGLE_SAMPLE_NATIVE_UNIT, optIn = true, stage = false, debug = false))
        assertNull(nativeAdUnit(app, GOOGLE_SAMPLE_NATIVE_UNIT, optIn = true, stage = false, debug = false))
        assertNull(nativeAdUnit(app, "missing", optIn = true, stage = false, debug = false))
        assertNull(nativeAdUnit(app, "ca-app-pub-0987654321000000/1234567890", optIn = true, stage = false, debug = false))
        assertNull(nativeAdUnit(app, unit, optIn = true, stage = false, debug = true))
        assertEquals(unit, nativeAdUnit(app, unit, optIn = true, stage = false, debug = false))
    }

    @Test
    fun validatesProviderAndEveryPlacement() {
        assertTrue(NativeAdPolicy("admob", false, listOf("liveBoard")).enabledPlacements().isEmpty())
        assertTrue(NativeAdPolicy("unknown", true, listOf("liveBoard")).enabledPlacements().isEmpty())
        assertTrue(NativeAdPolicy("admob", true, listOf("liveBoard", "unknown")).enabledPlacements().isEmpty())
        assertEquals(
            setOf(FestiCoreAdPlacement.LiveBoard, FestiCoreAdPlacement.Profile),
            NativeAdPolicy("admob", true, listOf("liveBoard", "profile", "liveBoard")).enabledPlacements(),
        )
    }
}
