package io.festicore.feature.festival.flagdetail

import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import io.festicore.ui.designkit.theme.FestiCoreTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** iOS `FestivalFlagDetailView`: 신고하기 · 차단하기는 한 줄에 사이 16으로 가운데 둔다(Figma S16 A). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FlagDetailModerationLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `신고하기와 차단하기는 같은 줄에 16 떨어져 있다`() {
        composeRule.setContent {
            FestiCoreTheme { FlagDetailContent(state = FlagDetailFixtures.loaded()) }
        }

        // 스크롤 아래쪽 줄이라 화면 안으로 올린 뒤 잰다.
        composeRule.onNodeWithText("신고하기").performScrollTo()
        val report = composeRule.onNodeWithText("신고하기").getBoundsInRoot()
        val block = composeRule.onNodeWithText("차단하기").getBoundsInRoot()
        assertEquals(report.top.value, block.top.value, 0.5f)
        assertEquals(16f, (block.left - report.right).value, 0.5f)
    }
}
