package io.festicore.service.metrics

import java.time.Instant
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MetricEventWireTest {
    private val at = Instant.parse("2026-12-20T03:04:05.123456789Z")

    @Test
    fun `직렬화는 이름 · 밀리초 3자리 시각 · 축제 · 값 · props만 담는다`() {
        val wire = MetricEvent(
            MetricName.LivePoll,
            at = at,
            festivalId = "fst_abc123",
            props = mapOf("status" to MetricProperty.Number(304)),
        ).toWire(null)!!

        assertEquals(setOf("name", "at", "festivalId", "props"), wire.keys)
        assertEquals("live.poll", wire.str("name"))
        assertEquals("2026-12-20T03:04:05.123Z", wire.str("at"))
        assertEquals("fst_abc123", wire.str("festivalId"))
        assertEquals(304L, wire["props"]!!.jsonObject["status"]!!.jsonPrimitive.long)
    }

    @Test
    fun `value는 0 미만이면 0으로 올린다`() {
        val wire = MetricEvent(MetricName.AppColdStart, at = at, value = -5).toWire(null)!!

        assertEquals(0L, wire["value"]!!.jsonPrimitive.long)
        assertNull(wire["props"])
        assertNull(wire["festivalId"])
    }

    @Test
    fun `이름별 필수 항목이 없으면 버린다`() {
        assertNull(MetricEvent(MetricName.AppColdStart, at = at).toWire(null))
        assertNull(MetricEvent(MetricName.PackDownload, at = at, festivalId = "fst_a").toWire(null))
        // live.poll은 축제 ID와 status(200 · 304 · err)가 필요하다.
        assertNull(MetricEvent(MetricName.LivePoll, at = at, props = status(200)).toWire(null))
        assertNull(MetricEvent(MetricName.LivePoll, at = at, festivalId = "fst_a").toWire(null))
        assertNull(MetricEvent(MetricName.LivePoll, at = at, festivalId = "fst_a", props = status(500)).toWire(null))
        assertNull(
            MetricEvent(
                MetricName.LivePoll,
                at = at,
                festivalId = "fst_a",
                props = mapOf("status" to MetricProperty.Text("ok")),
            ).toWire(null),
        )
        assertNotNull(
            MetricEvent(
                MetricName.LivePoll,
                at = at,
                festivalId = "fst_a",
                props = mapOf("status" to MetricProperty.Text("err")),
            ).toWire(null),
        )
        assertNull(MetricEvent(MetricName.ScreenOpen, at = at, props = mapOf("screen" to MetricProperty.Text("  "))).toWire(null))
        assertNull(MetricEvent(MetricName.OfflineOpen, at = at).toWire(null))
        assertNull(MetricEvent(MetricName.PushReceived, at = at).toWire(null))
    }

    @Test
    fun `status update는 kind가 flag나 crew이고 queued가 불리언이어야 한다`() {
        fun update(kind: String, queued: MetricProperty) =
            MetricEvent(MetricName.StatusUpdate, at = at, props = mapOf("kind" to MetricProperty.Text(kind), "queued" to queued))

        assertNotNull(update("flag", MetricProperty.Flag(true)).toWire(null))
        assertNotNull(update("crew", MetricProperty.Flag(false)).toWire(null))
        assertNull(update("other", MetricProperty.Flag(true)).toWire(null))
        assertNull(update("flag", MetricProperty.Text("true")).toWire(null))
        assertEquals(true, update("flag", MetricProperty.Flag(true)).toWire(null)!!["props"]!!.jsonObject["queued"]!!.jsonPrimitive.boolean)
    }

    @Test
    fun `축제 ID 형식이 어긋나면 필드를 빼고 화면 이벤트만 선택한 축제로 채운다`() {
        val screen = mapOf("screen" to MetricProperty.Text("live_board"))

        assertNull(MetricEvent(MetricName.ScreenOpen, at = at, festivalId = "FST_A", props = screen).toWire(null)!!["festivalId"])
        assertEquals("fst_sel", MetricEvent(MetricName.ScreenOpen, at = at, props = screen).toWire("fst_sel")!!.str("festivalId"))
        assertEquals("fst_sel", MetricEvent(MetricName.OfflineOpen, at = at, props = screen).toWire("fst_sel")!!.str("festivalId"))
        // 잘못된 선택 축제는 채우지 않는다. push.received는 선택 축제로 채우지 않는다.
        assertNull(MetricEvent(MetricName.ScreenOpen, at = at, props = screen).toWire("bad")!!["festivalId"])
        val push = MetricEvent(MetricName.PushReceived, at = at, props = mapOf("type" to MetricProperty.Text("notice")))
        assertNull(push.toWire("fst_sel")!!["festivalId"])
        assertFalse(isValid("fst_"))
        assertFalse(isValid("fst_" + "a".repeat(29)))
        assertFalse(isValid("fst_ab-c"))
        assertEquals(true, isValid("fst_" + "a".repeat(28)))
    }

    @Test
    fun `props는 키 규칙 · 금지 키 · 16개 · 문자열 256자를 지킨다`() {
        val many = (0 until 20).associate { "z%02d".format(it) to MetricProperty.Number(it.toLong()) }
        val props = many + mapOf(
            "screen" to MetricProperty.Text("x".repeat(300)),
            "1bad" to MetricProperty.Number(1),
            "access_token" to MetricProperty.Text("secret"),
            "apiKey" to MetricProperty.Text("secret"),
            "Cookie" to MetricProperty.Text("secret"),
        )
        val wire = MetricEvent(MetricName.ScreenOpen, at = at, props = props).toWire(null)!!
        val out = wire["props"]!!.jsonObject

        assertEquals(16, out.size)
        assertFalse(out.containsKey("1bad"))
        assertFalse(out.containsKey("access_token"))
        assertFalse(out.containsKey("apiKey"))
        assertFalse(out.containsKey("Cookie"))
        // 키 정렬 순서로 16개를 남긴다(screen, z00..z14).
        assertEquals(256, out.getValue("screen").jsonPrimitive.content.length)
        assertTrue(out.containsKey("z14"))
        assertFalse(out.containsKey("z15"))
    }

    private fun status(code: Long) = mapOf("status" to MetricProperty.Number(code))

    private fun isValid(id: String) = id.isValidFestivalId()

    private fun JsonObject.str(key: String) = (getValue(key) as JsonPrimitive).content
}
