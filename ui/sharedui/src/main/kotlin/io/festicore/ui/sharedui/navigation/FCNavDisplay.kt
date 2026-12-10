package io.festicore.ui.sharedui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.flow.first

/**
 * 탭 안 기능 흐름의 `NavDisplay`. 스택 항목([entries])은 탭을 바꿔도 남는 범위에서 `rememberDecoratedNavEntries`로 만들어 넘긴다(이슈 #200).
 * - 뒤로 가기 게이트: 전환 중 연속 뒤로 가기는 하나로 모아 맨 위 화면이 도착한 뒤(Navigation 3 항목 lifecycle `RESUMED`) 한 번만 [onBack]을 부른다.
 *   한 스택에서는 한 번만 부르므로 [onBack]은 스택을 바꿔야 한다. 바꾸지 않으면 스택이 바뀔 때까지 다음 뒤로 가기를 받지 않는다.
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
    val gate = remember(entries.map { it.contentKey }) { NavBackGate() }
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
