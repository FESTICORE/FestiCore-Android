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
                    stack.removeAt(stack.lastIndex)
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
}
