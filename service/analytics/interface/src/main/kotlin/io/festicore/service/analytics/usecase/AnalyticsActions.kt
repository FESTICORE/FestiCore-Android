package io.festicore.service.analytics.usecase

import io.festicore.service.analytics.event.AnalyticsActionResult
import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsCrewAction
import io.festicore.service.analytics.event.AnalyticsEvent
import io.festicore.service.analytics.event.AnalyticsFestivalAction
import io.festicore.service.analytics.event.AnalyticsScreen

/** 버튼 탭 · 토글 · 스와이프 · 시트 확인/취소 같은 사용자 상호작용 하나를 `ui_action`으로 남긴다(iOS `AnalyticsScreen.trackAction`). */
fun AnalyticsUseCase.action(button: AnalyticsButton, screen: AnalyticsScreen) {
    track(AnalyticsEvent.UiAction(action = button, screen = screen))
}

/** 축제 탐색 · 준비 흐름의 한 단계를 `festival_journey`로 남긴다(iOS `.festivalJourney`). */
fun AnalyticsUseCase.journey(action: AnalyticsFestivalAction) {
    track(AnalyticsEvent.FestivalJourney(action))
}

/** 크루 작업 결과를 `crew_action`으로 남긴다(iOS `.crewAction`). */
fun AnalyticsUseCase.crew(action: AnalyticsCrewAction, result: AnalyticsActionResult = AnalyticsActionResult.Success) {
    track(AnalyticsEvent.CrewAction(action, result))
}
