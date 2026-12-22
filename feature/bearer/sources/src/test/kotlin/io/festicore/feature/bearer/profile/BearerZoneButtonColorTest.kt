package io.festicore.feature.bearer.profile

import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import org.junit.Assert.assertEquals
import org.junit.Test

class BearerZoneButtonColorTest {
    @Test
    fun selectedFestivalChipIsLimeInLightAndWhiteInDarkWhileZoneStaysInverse() {
        val ink = FestiCoreSemanticColor.staticInk
        assertEquals(ink to FestiCoreSemanticColor.accentPointLime, zoneButtonColors(isSelected = true, isFestival = true, isDark = false))
        assertEquals(ink to FestiCoreSemanticColor.staticWhite, zoneButtonColors(isSelected = true, isFestival = true, isDark = true))
        val zone = FestiCoreSemanticColor.inverseLabel to FestiCoreSemanticColor.inverseBackground
        assertEquals(zone, zoneButtonColors(isSelected = true, isFestival = false, isDark = false))
        assertEquals(zone, zoneButtonColors(isSelected = true, isFestival = false, isDark = true))
    }
}
