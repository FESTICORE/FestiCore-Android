package io.festicore.app.navigation.account

import io.festicore.domain.auth.auth.AuthRepository
import io.festicore.domain.auth.entity.AuthDomainError
import io.festicore.domain.auth.entity.AuthLoginResult
import io.festicore.domain.auth.entity.AuthProfile
import io.festicore.domain.auth.entity.AuthUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** 기기 연결 해제를 기다리는 사이 계정이 바뀌면 계정 요청을 보내지 않는다. */
class AccountCoordinatorTest {
    private class FakeAuth : AuthRepository {
        var sessionId: String? = "s1"
        var userId: String? = "user-1"
        val calls = mutableListOf<String>()

        override val sessionExpired: Flow<Unit> = emptyFlow()

        override fun hasSessionExpired(sessionId: String): Boolean = false

        override suspend fun login(idToken: String): AuthLoginResult = throw AuthDomainError.Unavailable()

        override suspend fun fetchProfile(expectedSessionId: String?): AuthProfile = throw AuthDomainError.Unavailable()

        override suspend fun signUp(
            nickname: String,
            termsVersion: String,
            expectedUserId: String,
            expectedSessionId: String?,
        ): AuthUser = throw AuthDomainError.Unavailable()

        override suspend fun updateNickname(nickname: String): AuthUser = throw AuthDomainError.Unavailable()

        override suspend fun setBearerMode(enabled: Boolean, expectedSessionId: String): Boolean = enabled

        override suspend fun signOut() {
            calls += "signOut"
            sessionId = null
        }

        override suspend fun withdraw() {
            calls += "withdraw"
            sessionId = null
        }

        override suspend fun isLoggedIn(): Boolean = sessionId != null

        override suspend fun clearSession() {
            sessionId = null
        }

        override suspend fun clearSessionIf(sessionId: String): Boolean = false
    }

    private fun coordinator(auth: FakeAuth, duringUnbind: () -> Unit) = AccountCoordinator(
        authRepository = auth,
        unbindDevice = {
            auth.calls += "unbind"
            duringUnbind()
        },
        currentUserId = { auth.userId },
        currentSessionId = { auth.sessionId },
    )

    @Test fun reloginToAnotherAccountDuringUnbindSkipsSignOut() = runTest {
        val auth = FakeAuth()
        val result = coordinator(auth) {
            auth.sessionId = "s2"
            auth.userId = "user-2"
        }.run(AccountOperation.SignOut)
        assertEquals(AccountOperationResult.SessionLost, result)
        assertEquals(listOf("unbind"), auth.calls)
    }

    @Test fun sameUserNewSessionDuringUnbindSkipsWithdraw() = runTest {
        val auth = FakeAuth()
        val result = coordinator(auth) { auth.sessionId = "s2" }.run(AccountOperation.Withdraw)
        assertEquals(AccountOperationResult.SessionLost, result)
        assertEquals(listOf("unbind"), auth.calls)
    }

    @Test fun unchangedAccountContinuesWithSignOut() = runTest {
        val auth = FakeAuth()
        val result = coordinator(auth) {}.run(AccountOperation.SignOut)
        assertEquals(AccountOperationResult.Succeeded, result)
        assertEquals(listOf("unbind", "signOut"), auth.calls)
    }
}
