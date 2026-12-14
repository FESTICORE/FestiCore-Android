package io.festicore.service.analytics.log

import io.festicore.core.logger.FestiCoreLogCategory
import io.festicore.core.logger.FestiCoreLogEntry
import io.festicore.core.logger.FestiCoreLogLevel
import io.festicore.service.analytics.configuration.SentryConfiguration
import io.sentry.SentryLogLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SentryLogSinkTest {
    @Test
    fun `INFO 이상 로그는 원문 대신 고정 메시지와 category · 코드 위치만 전달하고 NETWORK는 제외한다`() {
        val received = mutableListOf<Triple<SentryLogLevel, String, Map<String, Any>>>()
        val sink = SentryLogSink(enabled = { true }) { level, message, attributes -> received += Triple(level, message, attributes) }
        FestiCoreLogLevel.entries.forEach { level ->
            sink.send(FestiCoreLogEntry(level, FestiCoreLogCategory.AUTH, "safe message"))
            sink.send(FestiCoreLogEntry(level, FestiCoreLogCategory.NETWORK, "excluded"))
        }
        assertEquals(
            listOf(SentryLogLevel.INFO, SentryLogLevel.WARN, SentryLogLevel.ERROR, SentryLogLevel.FATAL),
            received.map {
                it.first
            },
        )
        received.forEach {
            assertEquals("app_log", it.second)
            assertEquals("auth", it.third["category"])
            assertEquals("SentryLogSinkTest.kt", it.third["code.file"])
            assertTrue(it.third["code.function"].toString().startsWith("SentryLogSinkTest."))
            assertFalse(it.third.values.any { value -> value.toString().contains("message") })
        }
    }

    @Test
    fun `운영 수준이면 ERROR 미만 로그를 보내지 않는다`() {
        val received = mutableListOf<SentryLogLevel>()
        val sink = SentryLogSink(enabled = { true }) { level, _, _ -> received += level }
        sink.minimumLevel = FestiCoreLogLevel.ERROR
        FestiCoreLogLevel.entries.forEach { sink.send(FestiCoreLogEntry(it, FestiCoreLogCategory.APP, "safe")) }
        assertEquals(listOf(SentryLogLevel.ERROR, SentryLogLevel.FATAL), received)
    }

    @Test
    fun `설정이 없거나 SDK가 비활성이면 로그를 보내지 않는다`() {
        SentryConfiguration.resetForTesting()
        var calls = 0
        val sink = SentryLogSink(enabled = { SentryConfiguration.isEnabled { true } }) { _, _, _ -> calls++ }
        sink.send(FestiCoreLogEntry(FestiCoreLogLevel.ERROR, FestiCoreLogCategory.APP, "safe"))
        SentryLogSink(enabled = { false }) { _, _, _ -> calls++ }
            .send(FestiCoreLogEntry(FestiCoreLogLevel.ERROR, FestiCoreLogCategory.APP, "safe"))
        assertEquals(0, calls)
    }
}
