package io.festicore.service.analytics.usecase

import io.festicore.service.analytics.configuration.SentryConfiguration
import io.sentry.Breadcrumb
import io.sentry.Sentry
import io.sentry.SentryAttributes
import io.sentry.SentryLevel
import io.sentry.metrics.SentryMetricsParameters
import io.sentry.protocol.User

internal interface SentryClient {
    fun identify(userId: String, method: String?)

    fun reset()

    fun track(
        name: String,
        properties: Map<String, Any>,
        includesMetric: Boolean = true,
    )

    /** 화면 전환 breadcrumb. 값은 `AnalyticsScreen` rawValue뿐이다. */
    fun navigation(screen: String) = Unit
}

internal class SentryApiClient(
    private val enabled: () -> Boolean = { SentryConfiguration.isEnabled() },
    private val setUser: (User?) -> Unit = Sentry::setUser,
    private val addBreadcrumb: (Breadcrumb) -> Unit = Sentry::addBreadcrumb,
    private val count: (String, Double, Map<String, Any>) -> Unit = { name, value, attributes ->
        Sentry.metrics().count(name, value, null, SentryMetricsParameters.create(SentryAttributes.fromMap(attributes)))
    },
) : SentryClient {
    override fun identify(userId: String, method: String?) {
        if (!enabled() || userId.isEmpty()) return
        setUser(
            User().apply {
                id = userId
                if (!method.isNullOrEmpty()) data = mapOf("login_provider" to method)
            },
        )
    }

    override fun reset() {
        if (!enabled()) return
        setUser(null)
    }

    override fun track(
        name: String,
        properties: Map<String, Any>,
        includesMetric: Boolean,
    ) {
        if (!enabled()) return
        addBreadcrumb(
            Breadcrumb().apply {
                level = SentryLevel.INFO
                category = "user.action"
                message = name
                properties.forEach { (key, value) -> setData(key, value) }
            },
        )
        // iOS와 같이 주요 화면 · 버튼만 메트릭으로 세고, 문자열 속성만 차원에 포함한다(Boolean 제외).
        if (!includesMetric) return
        val attributes = properties.filterValues { it is String } + ("event" to name)
        count("user.action.count", 1.0, attributes)
    }

    override fun navigation(screen: String) {
        if (!enabled()) return
        // iOS는 UIKit 화면 전환이 자동 breadcrumb로 남는다. Android(Compose)는 화면 진입 때 같은 의미로 직접 남긴다.
        addBreadcrumb(
            Breadcrumb().apply {
                type = "navigation"
                category = "navigation"
                level = SentryLevel.INFO
                setData("to", screen)
            },
        )
    }
}
