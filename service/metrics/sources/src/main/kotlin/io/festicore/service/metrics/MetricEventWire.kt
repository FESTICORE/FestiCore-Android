package io.festicore.service.metrics

import java.time.temporal.ChronoUnit
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 서버는 이벤트 한 건이라도 어긋나면 배치 전체를 400으로 거절한다(`metrics.service.ts`의 `validateEvents`).
 * 보내기 전에 같은 규칙으로 걸러, 서버가 받지 않을 이벤트면 null을 돌려준다. iOS `MetricEventBody`.
 */
internal fun MetricEvent.toWire(fallbackFestivalId: String?): JsonObject? {
    val festival = festivalId.takeIf { it.isValidFestivalId() }
        ?: fallbackFestivalId.takeIf { name.usesSelectedFestival && it.isValidFestivalId() }
    val props = props.sanitized()
    if (!hasRequiredFields(props, festival)) return null
    return buildJsonObject {
        put("name", name.wire)
        // 서버는 밀리초 3자리까지만 받는다.
        put("at", at.truncatedTo(ChronoUnit.MILLIS).toString())
        festival?.let { put("festivalId", it) }
        value?.let { put("value", maxOf(it, 0L)) }
        if (props.isNotEmpty()) {
            put(
                "props",
                buildJsonObject {
                    props.forEach { (key, property) ->
                        when (property) {
                            is MetricProperty.Text -> put(key, property.value)
                            is MetricProperty.Number -> put(key, property.value)
                            is MetricProperty.Flag -> put(key, property.value)
                        }
                    }
                },
            )
        }
    }
}

/** 축제 ID를 못 채운 화면 · 오프라인 이벤트는 기록기가 선택한 축제로 채운다. */
internal val MetricName.usesSelectedFestival: Boolean
    get() = this == MetricName.ScreenOpen || this == MetricName.OfflineOpen

internal fun String?.isValidFestivalId(): Boolean = this != null && FESTIVAL_ID.matches(this)

private val FESTIVAL_ID = Regex("^fst_[0-9a-z]{1,28}$")
private val PROP_KEY = Regex("^[A-Za-z][A-Za-z0-9_.-]{0,63}$")
private val FORBIDDEN_KEY = Regex("token|secret|password|authorization|cookie|credential|api[_-]?key", RegexOption.IGNORE_CASE)
private const val MAX_PROPS = 16
private const val MAX_TEXT_LENGTH = 256

private fun Map<String, MetricProperty>.sanitized(): Map<String, MetricProperty> {
    val result = linkedMapOf<String, MetricProperty>()
    for (key in keys.sorted()) {
        if (result.size >= MAX_PROPS) break
        if (!PROP_KEY.matches(key) || FORBIDDEN_KEY.containsMatchIn(key)) continue
        result[key] = when (val property = getValue(key)) {
            is MetricProperty.Text -> MetricProperty.Text(property.value.take(MAX_TEXT_LENGTH))
            else -> property
        }
    }
    return result
}

private fun MetricEvent.hasRequiredFields(props: Map<String, MetricProperty>, festival: String?): Boolean {
    fun text(key: String): String = (props[key] as? MetricProperty.Text)?.value?.trim().orEmpty()
    return when (name) {
        MetricName.AppColdStart, MetricName.PackDownload -> value != null
        MetricName.LivePoll -> festival != null && props["status"].isPollStatus()
        MetricName.ScreenOpen, MetricName.OfflineOpen -> text("screen").isNotEmpty()
        MetricName.StatusUpdate -> props["queued"] is MetricProperty.Flag && text("kind") in setOf("flag", "crew")
        MetricName.PushReceived -> text("type").isNotEmpty()
    }
}

private fun MetricProperty?.isPollStatus(): Boolean = when (this) {
    is MetricProperty.Number -> value == 200L || value == 304L
    is MetricProperty.Text -> value == "err"
    else -> false
}
