package io.festicore.service.analytics.configuration

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import io.festicore.core.logger.FestiCoreLogLevel
import io.festicore.core.logger.FestiCoreLogSink
import io.festicore.core.logger.FestiCoreLogger
import io.festicore.service.analytics.log.SentryLogSink
import io.sentry.ProfileLifecycle
import io.sentry.Sentry
import io.sentry.SentryAttributes
import io.sentry.android.core.SentryAndroid
import io.sentry.android.core.SentryAndroidOptions
import io.sentry.metrics.SentryMetricsParameters
import java.net.URI

internal object SentryConfiguration {
    @Volatile
    private var hasValidConfiguration = false

    private val logSink = SentryLogSink()

    fun isEnabled(sdkEnabled: () -> Boolean = Sentry::isEnabled): Boolean = hasValidConfiguration && sdkEnabled()

    fun disable() {
        hasValidConfiguration = false
        runCatching { Sentry.close() }
    }

    internal fun resetForTesting() {
        hasValidConfiguration = false
    }

    fun dsn(raw: String): String? {
        val value = raw.trim()
        val uri = runCatching { URI(value) }.getOrNull() ?: return null
        if (uri.scheme != "https" || uri.host.isNullOrBlank()) return null
        if (uri.rawUserInfo?.matches(Regex("[a-zA-Z0-9]+")) != true) return null
        if (uri.rawPath?.matches(Regex("/[0-9]+")) != true) return null
        if (uri.rawQuery != null || uri.rawFragment != null || uri.port != -1) return null
        return value
    }

    fun environment(isDebug: Boolean, isStage: Boolean): String = if (isDebug || isStage) "stage" else "production"

    fun configure(
        context: Context,
        rawDsn: String,
        isDebug: Boolean,
        isStage: Boolean,
        versionName: String,
        versionCode: Int,
        sdkEnabled: () -> Boolean = Sentry::isEnabled,
        registerSink: (FestiCoreLogSink) -> Unit = FestiCoreLogger::addSink,
        initialize: (Context, (SentryAndroidOptions) -> Unit) -> Unit = { appContext, configureOptions ->
            SentryAndroid.init(appContext) { options -> configureOptions(options) }
        },
    ) {
        hasValidConfiguration = false
        val dsn = dsn(rawDsn) ?: return
        initialize(context.applicationContext ?: context) { options ->
            options.dsn = dsn
            options.environment = environment(isDebug, isStage)
            options.release = "festicore-android@$versionName+$versionCode"
            // SDK 원문 진단에는 식별자와 페이로드가 포함될 수 있다. 앱의 안전한 로그만 사용한다.
            options.isDebug = false
            options.setDiagnosticLevel(if (isDebug && isStage) io.sentry.SentryLevel.INFO else io.sentry.SentryLevel.ERROR)
            options.isSendDefaultPii = false
            options.setBeforeSend { event, _ -> if (FestiCoreAnalyticsConfiguration.collectionEnabled) event else null }
            options.setBeforeSendTransaction { event, _ -> if (FestiCoreAnalyticsConfiguration.collectionEnabled) event else null }
            options.logs.setBeforeSend { event -> if (FestiCoreAnalyticsConfiguration.collectionEnabled) event else null }
            options.isEnableUserInteractionBreadcrumbs = false
            options.isEnableSystemEventBreadcrumbs = false
            options.tracesSampleRate = 0.2
            // iOS configureProfiling(lifecycle = .trace, sessionSampleRate = 1.0): 샘플된 트랜잭션 동안만 프로파일링한다.
            options.profileSessionSampleRate = 1.0
            options.profileLifecycle = ProfileLifecycle.TRACE
            // iOS enableLogs · enableMetrics.
            options.logs.isEnabled = true
            options.metrics.isEnabled = true
            // iOS appHangTimeoutInterval = 2.0: 메인 스레드 2초 정지부터 보고한다.
            options.anrTimeoutIntervalMillis = APP_HANG_TIMEOUT_MILLIS
            // iOS enableNetworkBreadcrumbs · enableCaptureFailedRequests = false와 같이 HTTP 요청은 자동 계측하지 않는다.
            // (Gradle 플러그인 tracingInstrumentation이 꺼져 있어 OkHttp 요청 breadcrumb · span이 생기지 않는다.)
            options.isAttachScreenshot = false
            options.isAttachViewHierarchy = false
            options.sessionReplay.sessionSampleRate = 0.0
            options.sessionReplay.onErrorSampleRate = 0.0
        }
        hasValidConfiguration = sdkEnabled()
        // iOS: production은 ERROR, 그 밖에는 INFO 이상 로그를 보낸다.
        logSink.minimumLevel = if (isStage) FestiCoreLogLevel.INFO else FestiCoreLogLevel.ERROR
        if (hasValidConfiguration) {
            registerSink(logSink)
            runCatching { emitLaunchMetrics(launchMetrics(context, environment(isDebug, isStage))) }
        }
    }

    /** iOS `emitLaunchMetrics`. 실행당 한 번 실행 횟수와 기기 리소스 스냅샷을 환경 태그와 함께 보낸다. 식별자는 없다. */
    internal fun launchMetrics(context: Context, environment: String): LaunchMetrics {
        val attributes = mapOf<String, Any>("environment" to environment, "source" to "app_launch")
        val memory = ActivityManager.MemoryInfo()
        runCatching { (context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager)?.getMemoryInfo(memory) }
        val power = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val thermal = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) power?.currentThermalStatus ?: 0 else 0
        return LaunchMetrics(
            attributes = attributes,
            gauges = mapOf(
                "app.device.memory_total_mb" to memory.totalMem / 1_048_576.0,
                "app.device.processor_count" to Runtime.getRuntime().availableProcessors().toDouble(),
                "app.device.thermal_state" to thermal.toDouble(),
                "app.device.low_power_mode" to if (power?.isPowerSaveMode == true) 1.0 else 0.0,
            ),
        )
    }

    internal data class LaunchMetrics(
        val attributes: Map<String, Any>,
        val gauges: Map<String, Double>,
    )

    private fun emitLaunchMetrics(metrics: LaunchMetrics) {
        val parameters = SentryMetricsParameters.create(SentryAttributes.fromMap(metrics.attributes))
        Sentry.metrics().count("app.launch.count", 1.0, null, parameters)
        metrics.gauges.forEach { (key, value) -> Sentry.metrics().gauge(key, value, null, parameters) }
    }

    private const val APP_HANG_TIMEOUT_MILLIS = 2_000L
}
