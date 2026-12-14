package io.festicore.ui.sharedui.sheet

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import io.festicore.ui.designkit.component.label.FCTagTone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** iOS `FCSetSheet`(Figma S03 A~F): 상태별 태그, 토글해도 시트 높이 유지, 끝난 공연 문구. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class FCSetSheetTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `기본 · 겹침은 내 일정 칸을 늘 두고 넣었을 때만 보인다`() {
        assertEquals(listOf(FCSetSheetTag("내 일정", FCTagTone.Lime, false)), setSheetTags(FCSetSheetState.Default, isScheduled = false))
        assertEquals(listOf(FCSetSheetTag("내 일정", FCTagTone.Lime, true)), setSheetTags(FCSetSheetState.Default, isScheduled = true))
        assertEquals(
            listOf(FCSetSheetTag("내 일정", FCTagTone.Lime, true), FCSetSheetTag("겹침", FCTagTone.Warning, true)),
            setSheetTags(FCSetSheetState.Overlap("크라잉버드와 35분 겹쳐요"), isScheduled = true),
        )
    }

    @Test
    fun `시간 변경은 변경 문구 태그 하나만 두고 끝난 공연은 태그가 없다`() {
        assertEquals(
            listOf(FCSetSheetTag("20분 미뤄짐", FCTagTone.Warning, true)),
            setSheetTags(FCSetSheetState.Changed("16:40", "20분 미뤄짐"), isScheduled = true),
        )
        assertTrue(setSheetTags(FCSetSheetState.Ended, isScheduled = false).isEmpty())
    }

    @Test
    fun `내 일정 토글로 태그가 나타나고 사라져도 시트 높이가 같다`() {
        var state: FCSetSheetState by mutableStateOf(FCSetSheetState.Default)
        var isScheduled by mutableStateOf(false)
        composeRule.setContent { sheet(state = state, isScheduled = isScheduled) }
        listOf(FCSetSheetState.Default, FCSetSheetState.Overlap("달담과 35분 겹쳐요")).forEach { next ->
            state = next
            val heights =
                listOf(false, true).map {
                    isScheduled = it
                    composeRule.waitForIdle()
                    composeRule.onRoot().fetchSemanticsNode().size.height
                }
            assertTrue(heights[0] > 0)
            assertEquals(heights[0], heights[1])
        }
    }

    @Test
    fun `끝난 공연은 공연 종료 배지와 종료 안내를 보인다`() {
        composeRule.setContent { sheet(state = FCSetSheetState.Ended, isScheduled = false) }
        composeRule.onNodeWithText("공연 종료").assertExists()
        composeRule.onNodeWithText("이미 종료된 공연이에요").assertExists()
        composeRule.onNodeWithText("공연 10분 전에 알려 드려요").assertDoesNotExist()
    }

    @Composable
    private fun sheet(state: FCSetSheetState, isScheduled: Boolean) {
        FCSetSheet(
            artist = "윤마치",
            stage = "리벳 스테이지",
            time = "17:00–17:50 · 50분",
            relativeTime = "1시간 후",
            isScheduled = isScheduled,
            onIsScheduledChange = {},
            state = state,
        )
    }
}
