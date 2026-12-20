package io.festicore.service.analytics.usecase

import io.festicore.core.logger.FestiCoreLogCategory
import io.festicore.core.logger.FestiCoreLogger
import io.festicore.service.analytics.event.AnalyticsEvent
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.metrics.MetricEvent
import io.festicore.service.metrics.MetricName
import io.festicore.service.metrics.MetricProperty
import io.festicore.service.metrics.MetricsRecorder
import io.festicore.service.metrics.NoopMetricsRecorder

/** iOS `AnalyticsUseCase.liveValue`. 각 SDK는 다른 SDK의 설정 여부와 독립적으로 동작한다. */
internal class AnalyticsUseCaseImpl(
    private val mixpanel: () -> MixpanelClient?,
    private val baseSuperProperties: Map<String, Any>,
    private val sentry: SentryClient? = null,
    private val firebase: () -> FirebaseAnalyticsClient? = { null },
    private val collectionEnabled: () -> Boolean = { true },
    private val updateCollection: (Boolean) -> Boolean = { false },
    private val metrics: MetricsRecorder = NoopMetricsRecorder,
) : AnalyticsUseCase {
    override val isCollectionEnabled: Boolean get() = collectionEnabled()
    override fun setCollectionEnabled(enabled: Boolean): Boolean {
        val saved = updateCollection(enabled)
        if (saved && enabled) registerBaseProperties()
        return saved
    }

    override fun registerBaseProperties() {
        if (!isCollectionEnabled) return
        runCatching { mixpanel()?.registerSuperProperties(baseSuperProperties) }
        runCatching { firebase()?.registerBaseProperties(baseSuperProperties) }
    }

    override fun identify(userId: String, method: String?) {
        if (!isCollectionEnabled || userId.isEmpty()) return
        runCatching {
            mixpanel()?.let { client ->
                client.identify(userId)
                val superProperties = mutableMapOf<String, Any>("is_logged_in" to true)
                if (!method.isNullOrEmpty()) {
                    superProperties["login_provider"] = method
                    client.setPeopleProperty("provider", method)
                }
                client.registerSuperProperties(superProperties)
            }
        }
        runCatching { sentry?.identify(userId, method) }
        runCatching { firebase()?.identify(userId, method) }
    }

    override fun track(event: AnalyticsEvent) {
        // 서버 운영 지표는 사용자 식별 없이 기기 단위로 쌓이므로 분석 수집 동의와 별개로 보낸다.
        recordScreenOpenMetric(event)
        if (!isCollectionEnabled) return
        val name = eventName(event)
        val properties = eventProperties(event)
        FestiCoreLogger.debug(analyticsDebugMessage(name, properties), FestiCoreLogCategory.APP)
        runCatching { mixpanel()?.track(name, properties) }
        if (event is AnalyticsEvent.ScreenView) runCatching { sentry?.navigation(event.screen.rawValue) }
        runCatching { sentry?.track(name, properties, includesSentryInteractionMetric(event)) }
        runCatching { firebase()?.track(name, properties) }
    }

    /** 주요 화면 진입을 서버 운영 지표(screen.open)로 보낸다. 축제 ID는 기록기가 선택한 축제로 채운다. */
    private fun recordScreenOpenMetric(event: AnalyticsEvent) {
        if (event !is AnalyticsEvent.ScreenView || event.screen !in METRIC_SCREENS) return
        runCatching {
            metrics.record(MetricEvent(MetricName.ScreenOpen, props = mapOf("screen" to MetricProperty.Text(event.screen.rawValue))))
        }
    }

    override fun reset() {
        runCatching {
            mixpanel()?.let { client ->
                // 계정을 분리하고 공통 프로퍼티만 다시 등록한다(is_logged_in 없음 = 로그아웃).
                client.reset()
                client.registerSuperProperties(baseSuperProperties)
            }
        }
        runCatching { sentry?.reset() }
        runCatching { firebase()?.reset() }
        if (isCollectionEnabled) runCatching { firebase()?.registerBaseProperties(baseSuperProperties) }
    }
}

private val METRIC_SCREENS = setOf(
    AnalyticsScreen.FestivalList,
    AnalyticsScreen.FestivalFlag,
    AnalyticsScreen.FlagDetail,
    AnalyticsScreen.LiveBoard,
    AnalyticsScreen.Timetable,
    AnalyticsScreen.Crew,
    AnalyticsScreen.NotificationInbox,
    AnalyticsScreen.PrepGuide,
    AnalyticsScreen.ZoneMap,
)

internal fun analyticsDebugMessage(name: String, properties: Map<String, Any>): String =
    "Analytics event — name: $name, property_keys: ${properties.keys.sorted()}"
