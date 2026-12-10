package io.festicore.ui.sharedui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

/**
 * 탭 안 기능 흐름의 `NavDisplay`. 스택 항목([entries])은 탭을 바꿔도 남는 범위에서 `rememberDecoratedNavEntries`로 만들어 넘긴다(이슈 #200).
 * - 뒤로 가기 게이트: 전환 중 연속 뒤로 가기는 하나로 모아 맨 위 화면이 도착한 뒤(Navigation 3 항목 lifecycle `RESUMED`) 한 번만 [onBack]을 부른다.
 *   [onBack]이 스택을 바꾸지 않으면(예: 라이브 준비 화면의 이동 차단) 전환 시간이 지난 뒤 게이트를 다시 열어 다음 뒤로 가기를 받는다.
 *   예측 뒤로 가기를 전환 중에 끝까지 당기면 스택은 전환이 끝난 뒤 줄어 화면이 한 번 튈 수 있다(Navigation 3 `onBack`이 제스처 완료 뒤 불리는 한계).
 * - 공통 전환: [FCNavTransitions](350ms `FastOutSlowInEasing`, 아래 화면 1/3 이동).
 * - [onSettledChange]: 스택이 바뀌면 `false`, 맨 위 화면이 도착하면 `true`. 탭 첫 화면 뒤로 가기처럼 흐름 밖 처리를 전환 뒤로 미룰 때 쓴다.
 */
@Composable
fun <T : Any> FCNavDisplay(
    entries: List<NavEntry<T>>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onSettledChange: (Boolean) -> Unit = {},
) {
    val lifecycles = remember { mutableStateMapOf<Any, Lifecycle>() }
    val trackedEntries =
        remember(entries) {
            entries.map { entry ->
                NavEntry<T>(
                    navEntry = entry,
                    content = { _: T ->
                        TrackLifecycle(entry.contentKey, lifecycles)
                        entry.Content()
                    },
                )
            }
        }
    var dispatchCount by remember { mutableIntStateOf(0) }
    val gate = remember(entries.map { it.contentKey }) { NavBackGate(onDispatched = { dispatchCount++ }) }
    // 보낸 뒤로 가기가 전환 시간 안에 스택을 바꾸지 않으면 게이트를 다시 연다. 스택이 바뀌면 게이트가 새로 생겨 이 효과는 취소된다.
    LaunchedEffect(gate, dispatchCount) {
        if (dispatchCount == 0) return@LaunchedEffect
        delay(REOPEN_DELAY_MILLIS)
        gate.reopen()
    }
    val latestOnBack by rememberUpdatedState(onBack)
    val latestOnSettledChange by rememberUpdatedState(onSettledChange)
    val topLifecycle = entries.lastOrNull()?.let { lifecycles[it.contentKey] }
    LaunchedEffect(gate) { latestOnSettledChange(false) }
    LaunchedEffect(gate, topLifecycle) {
        topLifecycle?.currentStateFlow?.first { it == Lifecycle.State.RESUMED } ?: return@LaunchedEffect
        latestOnSettledChange(true)
        gate.settle { latestOnBack() }
    }
    NavDisplay(
        entries = trackedEntries,
        modifier = modifier,
        onBack = { gate.request { latestOnBack() } },
        transitionSpec = FCNavTransitions.push(),
        popTransitionSpec = FCNavTransitions.pop(),
        predictivePopTransitionSpec = FCNavTransitions.predictivePop(),
    )
}

@Composable
private fun TrackLifecycle(contentKey: Any, lifecycles: SnapshotStateMap<Any, Lifecycle>) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(contentKey, lifecycle) {
        lifecycles[contentKey] = lifecycle
        onDispose {
            if (lifecycles[contentKey] === lifecycle) lifecycles.remove(contentKey)
        }
    }
}

/** 보낸 뒤로 가기가 스택을 바꾸지 않았다고 볼 때까지 기다리는 시간. 전환 한 번(350ms)과 여유. */
internal const val REOPEN_DELAY_MILLIS = FCNavTransitions.DURATION_MILLIS + 150L
