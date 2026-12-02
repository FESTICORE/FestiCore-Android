package io.festicore.domain.auth.sources.repository
import io.festicore.domain.auth.auth.AuthRepository
import io.festicore.domain.auth.entity.AuthDomainError
import io.festicore.domain.auth.entity.AuthLoginResult
import io.festicore.domain.auth.entity.AuthNicknameRule
import io.festicore.domain.auth.entity.AuthProfile
import io.festicore.domain.auth.entity.AuthUser
import io.festicore.domain.auth.sources.model.mapper.mapAuthErrors
import io.festicore.domain.auth.sources.model.mapper.toAuthDomainError
import io.festicore.service.api.AuthUserDto
import io.festicore.service.api.MeResponse
import io.festicore.service.apiendpoint.auth.AuthLoginBody
import io.festicore.service.apiendpoint.auth.AuthRequest
import io.festicore.service.apiendpoint.auth.BearerModeBody
import io.festicore.service.apiendpoint.auth.NicknameBody
import io.festicore.service.apiendpoint.auth.SignUpBody
import io.festicore.service.auth.AuthSession
import io.festicore.service.auth.expiry.SessionExpiryEvents
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** iOS `AuthRepositoryImpl`. 401 뒤 세션 정리와 만료 알림은 service/auth의 토큰 갱신이 맡는다. */
internal class AuthRepositoryImpl(
    private val api: AuthRequest,
    private val session: AuthSession,
    private val sessionExpiryEvents: SessionExpiryEvents,
) : AuthRepository {
    override val sessionExpired: Flow<Unit> = sessionExpiryEvents.events.map { }

    override fun hasSessionExpired(sessionId: String): Boolean = sessionExpiryEvents.expired.value.sessionId == sessionId

    override suspend fun login(idToken: String): AuthLoginResult {
        if (idToken.isBlank()) throw AuthDomainError.Unavailable()
        val response = mapAuthErrors { api.login(AuthLoginBody(provider = GOOGLE, token = idToken)) }
        if (response.accessToken.isEmpty() || response.refreshToken.isEmpty()) throw AuthDomainError.Unavailable()
        val sessionId = try {
            session.saveLogin(response.accessToken, response.refreshToken)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            throw AuthDomainError.CredentialSaveFailed()
        }
        return AuthLoginResult(newUser = response.newUser, user = response.user.toDomain(), sessionId = sessionId)
    }

    override suspend fun fetchProfile(expectedSessionId: String?): AuthProfile {
        val currentSessionId = session.currentSessionId() ?: throw AuthDomainError.NotAuthenticated()
        if (expectedSessionId != null && expectedSessionId != currentSessionId) throw AuthDomainError.NotAuthenticated()
        val sessionId = expectedSessionId ?: currentSessionId
        val response = mapAuthErrors { api.me(expectedSessionId = sessionId) }
        if (response.currentTermsVersion.isEmpty()) throw AuthDomainError.Unavailable()
        return response.toDomain()
    }

    override suspend fun signUp(
        nickname: String,
        termsVersion: String,
        expectedUserId: String,
        expectedSessionId: String?,
    ): AuthUser {
        val sessionId = expectedSessionId ?: session.currentSessionId() ?: throw AuthDomainError.NotAuthenticated()
        val trimmed = AuthNicknameRule.trimmed(nickname)
        if (!AuthNicknameRule.isValid(trimmed) || termsVersion.isEmpty()) throw AuthDomainError.Unavailable()
        val body = SignUpBody(nickname = trimmed, acceptTerms = SignUpBody.AcceptTerms(termsVersion), pushOptIn = true)
        val user = mapAuthErrors { api.patchMe(body, expectedSessionId = sessionId) }
        // 요청 사이 계정이 바뀌었으면 다른 계정의 가입 결과다.
        if (user.id != expectedUserId) throw AuthDomainError.Unavailable()
        return user.toDomain()
    }

    override suspend fun updateNickname(nickname: String): AuthUser {
        val sessionId = session.currentSessionId() ?: throw AuthDomainError.NotAuthenticated()
        val trimmed = AuthNicknameRule.trimmed(nickname)
        if (!AuthNicknameRule.isValid(trimmed)) throw AuthDomainError.InvalidNickname()
        return clearingUnauthorized(sessionId) { api.patchNickname(NicknameBody(trimmed), expectedSessionId = sessionId) }.toDomain()
    }

    override suspend fun setBearerMode(enabled: Boolean, expectedSessionId: String): Boolean {
        if (session.currentSessionId() != expectedSessionId) throw AuthDomainError.NotAuthenticated()
        return clearingUnauthorized(expectedSessionId) { api.putBearerMode(BearerModeBody(enabled), expectedSessionId).bearerMode }
    }

    override suspend fun signOut() {
        val sessionId = session.currentSessionId() ?: return
        val response = try {
            clearingUnauthorized(sessionId) { api.logout(expectedSessionId = sessionId) }
        } catch (e: AuthDomainError) {
            // 401로 지웠거나 토큰 갱신 실패가 먼저 세션을 지웠으면 로그아웃을 마친 상태다.
            if (!session.isLoggedIn()) return
            throw e
        }
        if (!response.success) throw AuthDomainError.Unavailable()
        session.clearIfCurrent(sessionId)
    }

    override suspend fun withdraw() {
        val sessionId = session.currentSessionId() ?: throw AuthDomainError.NotAuthenticated()
        clearingUnauthorized(sessionId) { api.withdraw(expectedSessionId = sessionId) }
        session.clearIfCurrent(sessionId)
    }

    /** 실패를 [AuthDomainError]로 바꾸고, 인증 실패(401 · 세션 불일치)면 [sessionId] 세션만 지운다(설계 쟁점 M2 b). */
    private suspend fun <T> clearingUnauthorized(sessionId: String, block: suspend () -> T): T = try {
        block()
    } catch (e: Exception) {
        val error = e.toAuthDomainError()
        if (error is AuthDomainError.NotAuthenticated) session.clearIfCurrent(sessionId)
        throw error
    }

    override suspend fun isLoggedIn(): Boolean = session.isLoggedIn()

    override suspend fun clearSession() = session.clear()

    override suspend fun clearSessionIf(sessionId: String): Boolean = session.clearIfCurrent(sessionId)

    private companion object {
        const val GOOGLE = "google"
    }
}

internal fun AuthUserDto.toDomain() = AuthUser(
    id = id,
    provider = provider,
    email = email,
    nickname = nickname,
    nicknameConfirmed = nicknameConfirmed,
    termsAcceptedAt = termsAcceptedAt,
    termsVersion = termsVersion,
    pushOptIn = pushOptIn,
    profileImageUrl = profileImageUrl,
)

internal fun MeResponse.toDomain() = AuthProfile(
    user = AuthUser(
        id = id,
        provider = provider,
        email = email,
        nickname = nickname,
        nicknameConfirmed = nicknameConfirmed,
        termsAcceptedAt = termsAcceptedAt,
        termsVersion = termsVersion,
        pushOptIn = pushOptIn,
        profileImageUrl = profileImageUrl,
    ),
    currentTermsVersion = currentTermsVersion,
    bearerMode = bearerMode,
)
