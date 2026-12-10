package io.festicore.ui.sharedui.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.SceneStrategyScope
import androidx.navigation3.scene.SinglePaneSceneStrategy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FCNavTransitionsTest {
    @Test
    fun `push · pop은 탭 스택 공통 값 350ms FastOutSlowIn · 아래 화면 3분의 1이다`() {
        assertEquals(350, FCNavTransitions.DURATION_MILLIS)
        assertEquals(FastOutSlowInEasing, FCNavTransitions.easing)
        assertEquals(3, FCNavTransitions.BEHIND_FRACTION)
    }

    @Test
    fun `한 화면 장면도 이전 스택을 포함해 스택 축소를 판단한다`() {
        val scope = SceneStrategyScope<String>()
        val strategy = SinglePaneSceneStrategy<String>()
        val list = NavEntry("list") {}
        val board = NavEntry("board") {}
        val detail = NavEntry("detail") {}
        val shallow = with(strategy) { scope.calculateScene(listOf(list)) }
        val deep = with(strategy) { scope.calculateScene(listOf(list, board, detail)) }

        assertTrue(FCNavTransitions.isStackShrinking(deep, shallow))
        assertFalse(FCNavTransitions.isStackShrinking(shallow, deep))
        assertFalse(FCNavTransitions.isStackShrinking(shallow, shallow))
    }
}
