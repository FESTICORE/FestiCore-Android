package io.festicore.service.analytics.testing

import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsEvent
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import java.util.concurrent.CopyOnWriteArrayList

/** 보낸 이벤트를 모아 두는 테스트용 구현. 화면 · ViewModel 테스트가 어떤 `screen_view` · `ui_action`이 나갔는지 확인한다. */
class RecordingAnalyticsUseCase : AnalyticsUseCase {
    val events: MutableList<AnalyticsEvent> = CopyOnWriteArrayList()

    /** 이 화면에서 나간 `ui_action` 버튼만 순서대로 돌려준다. */
    fun actions(screen: AnalyticsScreen): List<AnalyticsButton> =
        events.filterIsInstance<AnalyticsEvent.UiAction>().filter { it.screen == screen }.map { it.action }

    override fun registerBaseProperties() = Unit

    override fun identify(userId: String, method: String?) = Unit

    override fun track(event: AnalyticsEvent) {
        events += event
    }

    override fun reset() = Unit
}
