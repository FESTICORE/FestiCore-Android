package io.festicore.domain.festival.sources

import io.festicore.core.network.client.createFestiCoreHttpClient
import io.festicore.domain.festival.entity.FestivalLiveBoardSnapshot
import io.festicore.domain.festival.moderation.CrewReportReason
import io.festicore.domain.festival.moderation.FestivalBlockedEntry
import io.festicore.domain.festival.moderation.FestivalBlockedList
import io.festicore.domain.festival.moderation.FestivalModerationError
import io.festicore.domain.festival.sources.moderation.FestivalModerationUseCaseImpl
import io.festicore.domain.festival.sources.repository.FlagBlockStore
import io.festicore.service.api.base.BearerAuthorization
import io.festicore.service.api.base.BearerAuthorizationKey
import io.festicore.service.apiendpoint.crew.CrewRequest
import io.festicore.service.apiendpoint.flag.FlagRequest
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FestivalModerationUseCaseTest {
    private val requests = mutableListOf<HttpRequestData>()
    private var session: String? = "session-1"
    private var response = HttpStatusCode.OK to ""
    private val userId = "22446aff-80e4-4dc9-b687-030006758201"
    private val client = createFestiCoreHttpClient(
        baseUrl = "https://example.test/",
        engine = MockEngine { request ->
            requests += request
            respond(response.second, response.first, headersOf(HttpHeaders.ContentType, "application/json"))
        },
    )
    private val flags = FlagRequest(client)
    private val blocks = FlagBlockStore(flags) { session }
    private val useCase = FestivalModerationUseCaseImpl(CrewRequest(client), flags, blocks) { session }

    @Test
    fun `크루원 신고는 서버 사유 코드 요청이며 중복은 전용 오류로 바꾼다`() = runTest {
        response = success("""{"reportId":"rpt_a"}""")
        useCase.reportCrewMember("crw_a", userId, CrewReportReason.Harassment)
        val request = requests.single()
        assertEquals(HttpMethod.Post, request.method)
        assertEquals("/api/v1/crews/crw_a/members/$userId/report", request.url.encodedPath)
        assertEquals("""{"reason":"harassment"}""", (request.body as TextContent).text)
        assertEquals(BearerAuthorization("session-1"), request.attributes[BearerAuthorizationKey])

        response = HttpStatusCode.Conflict to """{"code":"ALREADY_REPORTED","message":"이미 신고했습니다"}"""
        assertTrue(
            runCatching {
                useCase.reportCrewMember("crw_a", userId, CrewReportReason.Other)
            }.exceptionOrNull() is FestivalModerationError.AlreadyReported,
        )
    }

    @Test
    fun `계정 차단 목록을 읽고 204로 두 타입을 해제한다`() = runTest {
        response = success("""{"userId":"$userId"}""")
        useCase.blockCrewMember("crw_a", userId)
        assertEquals(setOf(userId), blocks.knownCrewIds())

        response = success("""{"flags":[{"flagId":"flg_a","name":"호락호락"}],"crewMembers":[{"userId":"$userId","nickname":"민지"}]}""")
        val flag = FestivalBlockedEntry.Flag("flg_a", "호락호락")
        val crewMember = FestivalBlockedEntry.CrewMember(userId, "민지")
        assertEquals(FestivalBlockedList(listOf(flag), listOf(crewMember)), useCase.blockedList())

        response = HttpStatusCode.NoContent to ""
        useCase.unblock(flag)
        useCase.unblock(crewMember)
        assertTrue(blocks.knownCrewIds().isEmpty())
        assertTrue(requests.all { it.attributes[BearerAuthorizationKey] == BearerAuthorization("session-1") })
        assertEquals(
            listOf(
                HttpMethod.Post to "/api/v1/crews/crw_a/members/$userId/block",
                HttpMethod.Get to "/api/v1/flags/blocked/list",
                HttpMethod.Delete to "/api/v1/flags/blocked/flg_a",
                HttpMethod.Delete to "/api/v1/crews/blocked/$userId",
            ),
            requests.map { it.method to it.url.encodedPath },
        )
    }

    @Test
    fun `크루장 차단 실패와 세션 변경은 다른 계정의 목록에 영향을 주지 않는다`() = runTest {
        response = HttpStatusCode.BadRequest to """{"code":"CANNOT_BLOCK_CREW_OWNER","message":"크루장은 차단할 수 없습니다"}"""
        assertTrue(runCatching { useCase.blockCrewMember("crw_a", userId) }.exceptionOrNull() is FestivalModerationError.CannotBlock)
        assertTrue(blocks.knownCrewIds().isEmpty())

        // iOS `FestivalCrewRepositoryImpl.map`: 자기 자신 차단은 크루장 차단과 따로 구분한다.
        response = HttpStatusCode.BadRequest to """{"code":"CANNOT_BLOCK_SELF","message":"자기 자신은 차단할 수 없습니다"}"""
        assertTrue(runCatching { useCase.blockCrewMember("crw_a", userId) }.exceptionOrNull() is FestivalModerationError.CannotBlockSelf)
        assertTrue(blocks.knownCrewIds().isEmpty())

        response = success("""{"userId":"$userId"}""")
        useCase.blockCrewMember("crw_a", userId)
        session = "session-2"
        assertTrue(blocks.knownCrewIds().isEmpty())

        session = null
        assertTrue(runCatching { useCase.blockedList() }.exceptionOrNull() is FestivalModerationError.LoginRequired)
        assertEquals(3, requests.size)
    }

    @Test
    fun `이전 크루에서 차단한 사람이 현재 크루장이면 라이브 보드에서 유지한다`() {
        val leader = FestivalLiveBoardSnapshot.Crew.Member("leader", "준호", null, null)
        val blocked = FestivalLiveBoardSnapshot.Crew.Member("blocked", "민지", null, null)
        val crew = FestivalLiveBoardSnapshot.Crew("crw_a", "크루", listOf(leader, blocked), ownerId = leader.id)

        val visible = crew.hidingBlockedMembers(setOf(leader.id, blocked.id))

        assertEquals(listOf(leader), visible.members)
        assertEquals(2, visible.memberCount)
    }

    private fun success(data: String) = HttpStatusCode.OK to """{"code":"SUCCESS","message":"OK","data":$data}"""
}
