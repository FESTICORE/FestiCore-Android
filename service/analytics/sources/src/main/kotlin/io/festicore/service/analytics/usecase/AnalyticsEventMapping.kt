package io.festicore.service.analytics.usecase

import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsEvent
import io.festicore.service.analytics.event.AnalyticsScreen

/** iOS `AnalyticsUseCase.eventName`. 이름은 snake_case로 iOS와 같다. */
internal fun eventName(event: AnalyticsEvent): String = when (event) {
    is AnalyticsEvent.SignUp -> "sign_up"
    is AnalyticsEvent.ScreenView -> "screen_view"
    is AnalyticsEvent.UiAction -> "ui_action"
    is AnalyticsEvent.FlagFollow -> "flag_follow"
    is AnalyticsEvent.TimetableAction -> "timetable_action"
    is AnalyticsEvent.PackSync -> "pack_sync"
    is AnalyticsEvent.FestivalJourney -> "festival_journey"
    is AnalyticsEvent.CrewAction -> "crew_action"
}

/** iOS `AnalyticsUseCase.eventProperties`. 화면 · 버튼 이름과 동작 결과만 담는다. 서버 ID는 보내지 않는다. 토큰 · 이메일 · 닉네임은 담지 않는다. */
internal fun eventProperties(event: AnalyticsEvent): Map<String, Any> = when (event) {
    is AnalyticsEvent.SignUp -> mapOf("method" to event.method.rawValue)

    is AnalyticsEvent.ScreenView ->
        buildMap {
            put("screen", event.screen.rawValue)
            event.referrer?.let { put("referrer", it.rawValue) }
        }

    is AnalyticsEvent.UiAction -> mapOf("action" to event.action.rawValue, "screen" to event.screen.rawValue)

    is AnalyticsEvent.FlagFollow -> mapOf("is_following" to event.data.isFollowing)

    is AnalyticsEvent.TimetableAction ->
        mapOf("action" to event.data.action.rawValue)

    is AnalyticsEvent.PackSync -> mapOf("result" to event.data.result.rawValue)

    is AnalyticsEvent.FestivalJourney -> mapOf("action" to event.action.rawValue)

    is AnalyticsEvent.CrewAction -> mapOf("action" to event.action.rawValue, "result" to event.result.rawValue)
}

/** iOS `includesSentryInteractionMetric`. 주요 화면 · 버튼만 `user.action.count` 차원에 넣어 메트릭 카디널리티를 제한한다. breadcrumb는 모든 이벤트에 남긴다. */
internal fun includesSentryInteractionMetric(event: AnalyticsEvent): Boolean = when (event) {
    is AnalyticsEvent.ScreenView -> event.screen in metricScreens
    is AnalyticsEvent.UiAction -> event.action in metricButtons
    else -> true
}

private val metricScreens = setOf(
    AnalyticsScreen.FestivalList, AnalyticsScreen.FestivalFlag, AnalyticsScreen.FlagDetail, AnalyticsScreen.LiveBoard,
    AnalyticsScreen.Timetable, AnalyticsScreen.Crew, AnalyticsScreen.NotificationInbox, AnalyticsScreen.PrepGuide,
    AnalyticsScreen.Profile, AnalyticsScreen.Web,
)

private val metricButtons = setOf(
    AnalyticsButton.LoginGoogle, AnalyticsButton.LoginApple, AnalyticsButton.LoginRetry, AnalyticsButton.TabLive,
    AnalyticsButton.TabTimetable, AnalyticsButton.TabFlag, AnalyticsButton.TabMy, AnalyticsButton.FestivalLiveActivity,
    AnalyticsButton.FestivalSearch, AnalyticsButton.FestivalFilter, AnalyticsButton.FestivalRefresh, AnalyticsButton.FestivalTicket,
    AnalyticsButton.FestivalDirections, AnalyticsButton.FestivalPackDownload, AnalyticsButton.FlagSort, AnalyticsButton.FlagFollow,
    AnalyticsButton.TimetableSearch, AnalyticsButton.TimetableNotify, AnalyticsButton.TimetableMineOnly,
    AnalyticsButton.TimetableDaySelect, AnalyticsButton.CrewJoin, AnalyticsButton.CrewInviteLink, AnalyticsButton.CrewStateShare,
    AnalyticsButton.CrewGather, AnalyticsButton.NotificationOpen, AnalyticsButton.PrepGuideNext, AnalyticsButton.PrepGuideSkip,
    AnalyticsButton.ProfileSettings, AnalyticsButton.ProfileLogout, AnalyticsButton.ProfileWithdraw,
)

/** iOS `baseSuperProperties`. 모든 이벤트에 붙는 플랫폼 · 환경 · 버전. is_logged_in은 identify · reset이 관리한다. */
internal fun baseSuperProperties(
    appVersion: String,
    build: String,
    environment: String = "unknown",
): Map<String, Any> = mapOf("os_type" to "android", "environment" to environment, "app_version" to appVersion, "build" to build)
