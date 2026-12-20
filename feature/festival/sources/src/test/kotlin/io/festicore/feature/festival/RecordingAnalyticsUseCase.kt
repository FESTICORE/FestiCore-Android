package io.festicore.feature.festival

import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsEvent
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.usecase.AnalyticsUseCase

/** 화면이 보낸 분석 호출을 기록하는 가짜 sink. */
class RecordingAnalyticsUseCase : AnalyticsUseCase {
    val events = mutableListOf<AnalyticsEvent>()
    val identified = mutableListOf<Pair<String, String?>>()
    var resetCount = 0

    /** 이 화면에서 나간 `ui_action` 버튼만 순서대로 돌려준다. */
    fun actions(screen: AnalyticsScreen): List<AnalyticsButton> =
        events.filterIsInstance<AnalyticsEvent.UiAction>().filter { it.screen == screen }.map { it.action }

    override fun registerBaseProperties() = Unit

    override fun identify(userId: String, method: String?) {
        identified += userId to method
    }

    override fun track(event: AnalyticsEvent) {
        events += event
    }

    override fun reset() {
        resetCount++
    }
}
