package io.festicore.feature.festival.zonemap

import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import io.festicore.ui.designkit.component.media.FCAvatarTint
import io.festicore.ui.designkit.theme.FestiCoreTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * iOS `FestivalZoneMapMarker`(#651 · #659): 테두리 2는 원 바깥에 그려 레이아웃에 넣지 않고,
 * 이름표(22)는 40 칸이 아니라 원 바로 아래 8에 둔다. 원 중심은 40 칸 가운데라 위 여백은 (40 − 원) ÷ 2다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ZoneMapMarkerLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `크루 마커는 28 원 아래 8에 이름표를 둔다`() {
        val height = markerHeight(ZoneMapModel.MarkerKind.Crew("민", FCAvatarTint.Purple))
        // 6 + 28 + 8 + 22
        assertEquals(64f, height, 0.5f)
    }

    @Test
    fun `팔로우 깃발 마커는 36 원 아래 8에 이름표를 둔다`() {
        val height = markerHeight(ZoneMapModel.MarkerKind.FollowedFlag)
        // 2 + 36 + 8 + 22
        assertEquals(68f, height, 0.5f)
    }

    @Test
    fun `다른 깃발 마커는 이름표 없이 40 칸만 차지한다`() {
        assertEquals(40f, markerHeight(ZoneMapModel.MarkerKind.OtherFlag), 0.5f)
    }

    private fun markerHeight(kind: ZoneMapModel.MarkerKind): Float {
        composeRule.setContent {
            FestiCoreTheme { ZoneMapMarker(ZoneMapModel.Marker(id = "m", name = "마커", kind = kind, isStale = false)) }
        }
        val bounds = composeRule.onNodeWithContentDescription("마커").getBoundsInRoot()
        return (bounds.bottom - bounds.top).value
    }
}
