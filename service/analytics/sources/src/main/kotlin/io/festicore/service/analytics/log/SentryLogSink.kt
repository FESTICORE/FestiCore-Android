package io.festicore.service.analytics.log

import io.festicore.core.logger.FestiCoreLogCategory
import io.festicore.core.logger.FestiCoreLogEntry
import io.festicore.core.logger.FestiCoreLogLevel
import io.festicore.core.logger.FestiCoreLogSink
import io.festicore.service.analytics.configuration.SentryConfiguration
import io.sentry.Sentry
import io.sentry.SentryAttributes
import io.sentry.SentryLogLevel
import io.sentry.logger.SentryLogParameters

/**
 * FestiCoreLogger 로그를 Sentry Logs로 보낸다(iOS `SentryLogSink`). 분석 이벤트 추적과는 별개다.
 *
 * 원문에는 서버 오류 · 사용자 입력이 섞일 수 있으므로 iOS처럼 고정 메시지(`app_log`)와 분류 · 코드 위치만 보낸다.
 * NETWORK 로그는 URL · 응답 본문이 들어갈 수 있어 보내지 않는다.
 */
internal class SentryLogSink(
    private val enabled: () -> Boolean = { SentryConfiguration.isEnabled() },
    private val write: (SentryLogLevel, String, Map<String, Any>) -> Unit = { level, message, attributes ->
        Sentry.logger().log(level, SentryLogParameters.create(SentryAttributes.fromMap(attributes)), message)
    },
) : FestiCoreLogSink {
    /** iOS는 production이면 ERROR, 그 밖에는 INFO 이상만 보낸다. [SentryConfiguration.configure]가 flavor로 정한다. */
    @Volatile
    var minimumLevel: FestiCoreLogLevel = FestiCoreLogLevel.INFO

    override fun send(entry: FestiCoreLogEntry) {
        if (!enabled() || entry.category == FestiCoreLogCategory.NETWORK || entry.level < minimumLevel) return
        val level = when (entry.level) {
            FestiCoreLogLevel.DEBUG -> return
            FestiCoreLogLevel.INFO -> SentryLogLevel.INFO
            FestiCoreLogLevel.NOTICE -> SentryLogLevel.WARN
            FestiCoreLogLevel.ERROR -> SentryLogLevel.ERROR
            FestiCoreLogLevel.FAULT -> SentryLogLevel.FATAL
        }
        write(level, MESSAGE, attributes(entry.category, callerFrame()))
    }

    companion object {
        const val MESSAGE = "app_log"

        /** iOS `SentryLogSink.attributes`. 코드 위치는 찾을 수 있을 때만 붙인다. */
        fun attributes(category: FestiCoreLogCategory, frame: StackTraceElement?): Map<String, Any> = buildMap {
            put("category", category.name.lowercase())
            if (frame != null) {
                frame.fileName?.let { put("code.file", it) }
                put("code.function", "${frame.className.substringAfterLast('.')}.${frame.methodName}")
                if (frame.lineNumber > 0) put("code.line", frame.lineNumber.toLong())
            }
        }

        /** 로거 · sink · 표준 라이브러리 프레임을 건너뛴 첫 앱 프레임(로그를 남긴 곳). */
        private fun callerFrame(): StackTraceElement? = Throwable().stackTrace.firstOrNull { frame ->
            frame.className != SINK_CLASS && !frame.className.startsWith("$SINK_CLASS$") &&
                skippedPrefixes.none { frame.className.startsWith(it) }
        }

        private val SINK_CLASS = SentryLogSink::class.java.name

        private val skippedPrefixes = listOf(
            "io.festicore.core.logger.",
            "java.",
            "kotlin.",
            "dalvik.",
        )
    }
}
