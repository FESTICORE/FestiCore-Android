package io.festicore.ui.sharedui.navigation

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class FCNavDisplayTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val stack = mutableStateListOf("A", "B")
    private var backCount = 0
    private var blocksBack = false
    private val settledChanges = mutableListOf<Boolean>()

    private fun setContent() {
        composeRule.setContent {
            val entries =
                rememberDecoratedNavEntries(
                    backStack = stack,
                    entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
                    entryProvider = { key -> NavEntry(key) { BasicText("화면 $key") } },
                )
            FCNavDisplay(
                entries = entries,
                onBack = {
                    backCount++
                    if (!blocksBack) stack.removeAt(stack.lastIndex)
                },
                onSettledChange = { settledChanges += it },
            )
        }
        composeRule.waitForIdle()
    }

    private fun pressBack() = composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }

    @Test
    fun `push 전환 중 뒤로 가기 연타는 전환이 끝난 뒤 한 화면만 뺀다`() {
        setContent()
        composeRule.mainClock.autoAdvance = false
        composeRule.runOnIdle {
            stack.add("C")
            Snapshot.sendApplyNotifications()
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(FCNavTransitions.DURATION_MILLIS / 3L)

        composeRule.onNode(hasText("화면 C")).assertExists()
        assertEquals(false, settledChanges.last())
        repeat(3) { pressBack() }
        assertEquals(0, backCount)

        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        assertEquals(1, backCount)
        assertEquals(listOf("A", "B"), stack.toList())
        composeRule.onNode(hasText("화면 B")).assertExists()
    }

    @Test
    fun `도착한 화면에서 뒤로 가기 연타는 pop 전환이 끝날 때까지 한 번만 처리한다`() {
        stack.add("C")
        setContent()
        composeRule.mainClock.autoAdvance = false

        repeat(3) { pressBack() }
        assertEquals(1, backCount)
        assertEquals(listOf("A", "B"), stack.toList())

        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        assertEquals(1, backCount)

        pressBack()
        composeRule.waitForIdle()
        assertEquals(2, backCount)
        assertEquals(listOf("A"), stack.toList())
        assertEquals(true, settledChanges.last())
    }

    /** 이동 차단처럼 onBack이 스택을 바꾸지 않아도 뒤로 가기가 영영 막히지 않는다(리뷰 지적). */
    @Test
    fun `onBack이 스택을 바꾸지 않으면 잠시 뒤 다음 뒤로 가기를 다시 받는다`() {
        blocksBack = true
        setContent()
        composeRule.mainClock.autoAdvance = false

        repeat(2) { pressBack() }
        assertEquals(1, backCount)
        assertEquals(listOf("A", "B"), stack.toList())

        composeRule.mainClock.advanceTimeBy(REOPEN_DELAY_MILLIS + 50L)
        blocksBack = false
        pressBack()
        assertEquals(2, backCount)
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        assertEquals(listOf("A"), stack.toList())
    }
}
