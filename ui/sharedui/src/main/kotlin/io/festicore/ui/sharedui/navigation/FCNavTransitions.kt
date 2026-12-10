package io.festicore.ui.sharedui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import androidx.navigation3.scene.Scene

/**
 * 탭 안 스택 push · pop(iOS 시스템 push). iOS 시스템 값은 코드에 없어 설계 D8 제안값(350ms `FastOutSlowInEasing`, 아래 화면 1/3 이동)을 쓴다.
 * push는 새 화면이 오른쪽에서 들어오고, pop · 시스템 뒤로 · 예측 뒤로는 위 화면이 오른쪽으로 나간다.
 */
internal object FCNavTransitions {
    const val DURATION_MILLIS = 350
    const val BEHIND_FRACTION = 3

    val easing: Easing = FastOutSlowInEasing

    private fun slideSpec(): FiniteAnimationSpec<IntOffset> = tween(DURATION_MILLIS, easing = easing)

    /** 스택이 줄었는데 Navigation 3가 일반 전환으로 분류하면(앞부분이 바뀐 축소) 뒤로 가는 방향을 쓴다. */
    fun <T : Any> push(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform = {
        if (isStackShrinking(initialState, targetState)) {
            popTransform()
        } else {
            slideInHorizontally(slideSpec()) { it } togetherWith slideOutHorizontally(slideSpec()) { -it / BEHIND_FRACTION }
        }
    }

    fun <T : Any> pop(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform = { popTransform() }

    fun <T : Any> predictivePop(): AnimatedContentTransitionScope<Scene<T>>.(Int) -> ContentTransform = { popTransform() }

    private fun popTransform(): ContentTransform =
        slideInHorizontally(slideSpec()) { -it / BEHIND_FRACTION } togetherWith slideOutHorizontally(slideSpec()) { it }

    // 한 화면 장면(SinglePaneScene)의 entries는 맨 위 화면 하나뿐이고 그 아래 스택은 previousEntries에 있다.
    fun isStackShrinking(initial: Scene<*>, target: Scene<*>): Boolean =
        target.previousEntries.size + target.entries.size < initial.previousEntries.size + initial.entries.size
}
