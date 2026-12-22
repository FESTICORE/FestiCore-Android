package io.festicore.domain.bearer.sources

import io.festicore.domain.bearer.entity.BearerError
import io.festicore.domain.bearer.entity.BearerFlagFestival
import io.festicore.domain.bearer.entity.BearerFlagTag
import io.festicore.domain.bearer.entity.BearerProfileChange
import io.festicore.domain.bearer.entity.BearerRegisterRequest
import io.ktor.http.HttpMethod
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** 깃발 하나로 여러 페스티벌 참여 API(백엔드 계약)의 요청 · 응답 매핑. */
class BearerFlagFestivalTest {
    private val festivals = listOf(BearerFlagFestival("fst_2", "flg_2", "펜타포트", "2027-08-06", "2027-08-08"))

    @Test
    fun addSendsKeyAndReadsWholeGroup() = runTest {
        val client = RecordingClient(201, """{"data":{"groupId":"flg_1","festivals":[$FESTIVAL]}}""")

        val added = makeRepository(client).addFestivals("flg_1", listOf("fst_2"), "festivals-1")

        val sent = client.last
        assertEquals("api/v1/flags/flg_1/festivals", sent.path)
        assertEquals(HttpMethod.Post, sent.method)
        assertEquals("festivals-1", sent.headers["Idempotency-Key"])
        assertEquals(listOf("fst_2"), sent.jsonBody.getValue("festivalIds").jsonArray.map { it.jsonPrimitive.content })
        assertEquals(festivals, added)
    }

    @Test
    fun removeAcceptsNoContentAndMapsConflicts() = runTest {
        val client = RecordingClient(204)

        makeRepository(client).removeFestival("flg_1", "fst_2")

        assertEquals("api/v1/flags/flg_1/festivals/fst_2", client.last.path)
        assertEquals(HttpMethod.Delete, client.last.method)
        listOf(
            "LAST_FLAG_FESTIVAL" to BearerError.LastFestival(),
            "FLAG_HIDDEN" to BearerError.FlagHidden(),
        ).forEach { (code, expected) ->
            val failed = RecordingClient(409, """{"code":"$code","data":null,"message":"x"}""")
            assertEquals(code, expected, failure { makeRepository(failed).removeFestival("flg_1", "fst_2") })
        }
    }

    @Test
    fun addFailuresCarryTheFestival() = runTest {
        listOf(
            Triple(404, "NOT_FOUND", BearerError.NotFound()),
            Triple(410, "FESTIVAL_ENDED", BearerError.FestivalEnded()),
            Triple(409, "BEARER_LIMIT", BearerError.BearerLimit()),
            Triple(409, "FLAG_NAME_TAKEN", BearerError.NameTaken()),
            Triple(409, "BEARER_MODE_OFF", BearerError.BearerModeOff()),
        ).forEach { (status, code, expected) ->
            val named = RecordingClient(status, """{"code":"$code","data":{"festivalId":"fst_2"},"message":"x"}""")
            assertEquals(
                code,
                BearerError.FestivalRejected(expected, "fst_2"),
                failure { makeRepository(named).addFestivals("flg_1", listOf("fst_2"), "key") },
            )
            val unnamed = RecordingClient(status, """{"code":"$code","data":null,"message":"x"}""")
            assertEquals(code, expected, failure { makeRepository(unnamed).addFestivals("flg_1", listOf("fst_2"), "key") })
        }
    }

    @Test
    fun registerSendsAdditionalFestivalsAndNamesOnlyThem() = runTest {
        val request =
            BearerRegisterRequest(
                festivalId = "fst_1",
                change = BearerProfileChange("호락호락", null, listOf(BearerFlagTag.Slam), planVisible = true, homeZoneId = null),
                idempotencyKey = "register-1",
                additionalFestivalIds = listOf("fst_2"),
            )
        val client = RecordingClient(410, """{"code":"FESTIVAL_ENDED","data":{"festivalId":"fst_2"},"message":"x"}""")

        assertEquals(
            BearerError.FestivalRejected(BearerError.FestivalEnded(), "fst_2"),
            failure { makeRepository(client).register(request) },
        )
        assertEquals(listOf("fst_2"), client.last.jsonBody.getValue("additionalFestivalIds").jsonArray.map { it.jsonPrimitive.content })
        val primary = RecordingClient(409, """{"code":"FLAG_NAME_TAKEN","data":{"festivalId":"fst_1"},"message":"x"}""")
        assertEquals(BearerError.NameTaken(), failure { makeRepository(primary).register(request) })
    }

    @Test
    fun listReadsGroupFieldsInsideFlag() = runTest {
        val client = RecordingClient(json = list(""","groupId":"flg_1","groupFollowerCount":7,"festivals":[$FESTIVAL]"""))

        val flag = makeRepository(client).fetchBearerFlags(null).single()

        assertEquals("flg_1", flag.groupId)
        assertEquals(7, flag.profile.groupFollowerCount)
        assertEquals(festivals, flag.profile.festivals)
    }

    @Test
    fun listWithoutGroupTreatsFlagAsItsOwnGroup() = runTest {
        val flag = makeRepository(RecordingClient(json = list(""))).fetchBearerFlags(null).single()

        assertEquals("flg_2", flag.groupId)
        assertNull(flag.profile.groupFollowerCount)
        assertEquals(emptyList<BearerFlagFestival>(), flag.profile.festivals)
    }

    @Test
    fun boardReadsGroupFieldsAtTopLevel() = runTest {
        val json =
            """{"code":"SUCCESS","message":"OK","data":{"flag":{"id":"flg_2","name":"호락호락"},"status":{"flagId":"flg_2","status":"scheduled",
            "updatedAt":"2026-12-12T00:00:00.000Z"},"groupId":"flg_1","groupFollowerCount":7,"festivals":[$FESTIVAL]}}"""

        val board = makeRepository(RecordingClient(json = json)).fetchBoard("flg_2")

        assertEquals("flg_1", board.profile.groupId)
        assertEquals(7, board.profile.groupFollowerCount)
        assertEquals(festivals, board.profile.festivals)
    }

    private suspend fun failure(block: suspend () -> Any?): BearerError? = try {
        block()
        null
    } catch (error: BearerError) {
        error
    }

    private fun list(groupFields: String) =
        """{"code":"SUCCESS","message":"OK","data":{"items":[{"flagId":"flg_2","festivalId":"fst_2","isOwner":true,
        "flag":{"id":"flg_2","name":"호락호락"$groupFields}}]}}"""

    private companion object {
        const val FESTIVAL =
            """{"festivalId":"fst_2","flagId":"flg_2","name":"펜타포트","startDate":"2027-08-06","endDate":"2027-08-08"}"""
    }
}
