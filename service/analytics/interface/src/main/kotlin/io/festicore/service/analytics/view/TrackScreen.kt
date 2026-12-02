package io.festicore.service.analytics.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.festicore.service.analytics.event.AnalyticsEvent
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import io.festicore.service.analytics.usecase.PreviewAnalyticsUseCase

/** 화면이 분석을 보낼 곳. app이 루트에서 실제 구현을 넣고, 미리보기 · 테스트 기본값은 아무것도 보내지 않는다. */
val LocalAnalyticsUseCase = compositionLocalOf<AnalyticsUseCase> { PreviewAnalyticsUseCase }

/**
 * 화면 진입을 `screen_view`로 한 번만 남긴다(iOS `festiAnalyticsScreen`).
 * 재구성 · 화면 회전(상태 복원)에서는 다시 보내지 않는다.
 */
@Composable
fun TrackScreen(screen: AnalyticsScreen, referrer: AnalyticsScreen? = null) {
    val analytics = LocalAnalyticsUseCase.current
    var tracked by rememberSaveable(screen) { mutableStateOf(false) }
    LaunchedEffect(screen) {
        if (tracked) return@LaunchedEffect
        tracked = true
        analytics.track(AnalyticsEvent.ScreenView(screen = screen, referrer = referrer))
    }
}
