package io.festicore.feature.festival.flagdetail

import io.festicore.domain.bearer.entity.BearerBoard
import io.festicore.domain.bearer.entity.BearerCoBearer
import io.festicore.domain.bearer.entity.BearerError
import io.festicore.domain.bearer.entity.BearerFlagLifecycle
import io.festicore.domain.bearer.entity.BearerFlagProfile
import io.festicore.domain.bearer.entity.BearerFlagStatus
import io.festicore.domain.bearer.entity.BearerInvite
import io.festicore.domain.bearer.entity.BearerOwnedFlag
import io.festicore.domain.bearer.testing.FakeBearerUseCase
import io.festicore.domain.festival.entity.FestivalFlagFollowError
import io.festicore.feature.festival.RecordingAnalyticsUseCase
import io.festicore.feature.festival.flagdetail.FlagDetailFixtures.NOW
import io.festicore.feature.festival.liveboard.FakeFlagUseCase
import io.festicore.feature.festival.liveboard.TestSleeper
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.orbitmvi.orbit.test.test

/**
 * '다른 페스티벌로 옮기기' 버튼과 옮긴 뒤 다시 불러오기. Android 먼저(백엔드 #409).
 * 버튼은 내 깃발 · 원래 기수 · 공동 기수 없음일 때만 보인다.
 * '깃발 삭제하기'는 원래 기수에게만 보인다(백엔드 #531).
 */
class FlagDetailMenuTest {
    private val bearerDetail = FlagDetailFixtures.detail().copy(isBearer = true)
    private val eligibleState = FlagDetailFixtures.loaded(
        bearerDetail,
    ).copy(canTransferFestival = true, canDeleteFlag = true, bearerFestivalId = "fst_1")

    private val profile = BearerFlagProfile(id = "flg_1", name = "호락호락")

    private fun owned(isOwner: Boolean = true) = BearerOwnedFlag(
        festivalId = "fst_1",
        isOwner = isOwner,
        joinedAt = null,
        profile = profile,
        lifecycle = BearerFlagLifecycle.Scheduled,
        isHidden = false,
    )

    private fun board(bearers: Int) = BearerBoard(
        profile = profile,
        status = BearerFlagStatus("flg_1", BearerFlagLifecycle.Scheduled, null, null, NOW),
        followerCount = 0,
        coBearers = List(bearers) { BearerCoBearer("usr_$it", "기수$it") },
    )

    private fun bearerUseCase(isOwner: Boolean = true, bearers: Int = 1) =
        FakeBearerUseCase(onFetchBearerFlags = { listOf(owned(isOwner)) }, onFetchBoard = { board(bearers) })

    private fun viewModel(
        detailUseCase: FakeFlagDetailUseCase = FakeFlagDetailUseCase(detail = { bearerDetail }),
        bearerUseCase: FakeBearerUseCase = bearerUseCase(),
        sleeper: TestSleeper = TestSleeper(),
    ) = FlagDetailViewModel(
        flagId = "flg_1",
        context = FlagDetailFixtures.context(),
        detailUseCase = detailUseCase,
        flagUseCase = FakeFlagUseCase(setFollowing = { _, _ -> throw FestivalFlagFollowError.Unavailable() }),
        analyticsUseCase = RecordingAnalyticsUseCase(),
        bearerUseCase = bearerUseCase,
        clock = MutableClock(NOW),
        sleep = sleeper::sleep,
    )

    @Test
    fun ownerWithoutCoBearersGetsMenu() = runTest {
        viewModel().test(this, initialState = FlagDetailFixtures.state()) {
            containerHost.onAppeared()
            expectState { copy(loadGeneration = 1) }
            expectState { copy(content = FlagDetailContent.Loaded(bearerDetail), lastLoadedAt = NOW) }
            expectState { copy(canTransferFestival = true, canDeleteFlag = true, bearerFestivalId = "fst_1") }
            containerHost.onDisappeared()
            expectState { copy(loadGeneration = 2) }
        }
    }

    /** 공동 기수 · 원래 기수 아님 · 조회 실패 · 기수 아님이면 버튼을 두지 않는다. */
    @Test
    fun noMenuUnlessOwnerWithoutCoBearers() = runTest {
        listOf(
            bearerDetail to FakeBearerUseCase(onFetchBearerFlags = { throw BearerError.Offline() }),
            FlagDetailFixtures.detail() to FakeBearerUseCase(),
        ).forEach { (detail, useCase) ->
            viewModel(FakeFlagDetailUseCase(detail = { detail }), useCase).test(this, initialState = FlagDetailFixtures.state()) {
                containerHost.onAppeared()
                expectState { copy(loadGeneration = 1) }
                expectState { copy(content = FlagDetailContent.Loaded(detail), lastLoadedAt = NOW) }
                containerHost.onTransferTapped()
                containerHost.onDisappeared()
                expectState { copy(loadGeneration = 2) }
            }
        }
    }

    /** 공동 기수는 옮기기 · 삭제는 없고 기수 보드 버튼만 얻는다. */
    @Test
    fun coBearerGetsOnlyBearerBoard() = runTest {
        viewModel(bearerUseCase = bearerUseCase(isOwner = false)).test(this, initialState = FlagDetailFixtures.state()) {
            containerHost.onAppeared()
            expectState { copy(loadGeneration = 1) }
            expectState { copy(content = FlagDetailContent.Loaded(bearerDetail), lastLoadedAt = NOW) }
            expectState { copy(bearerFestivalId = "fst_1") }
            containerHost.onTransferTapped()
            containerHost.onDisappeared()
            expectState { copy(loadGeneration = 2) }
        }
    }

    /** 기수 깃발이면 누르는 즉시 그 깃발의 축제와 깃발로 기수 보드를 요청한다. 기수가 아니거나 오프라인이면 아무 일도 없다. */
    @Test
    fun bearerBoardTappedRequestsBoardOnlyForBearerOnline() = runTest {
        viewModel().test(this, initialState = eligibleState) {
            containerHost.onBearerBoardTapped()
            expectSideEffect(FlagDetailSideEffect.BearerBoardRequested(festivalId = "fst_1", flagId = "flg_1"))
        }
        listOf(eligibleState.copy(bearerFestivalId = null), eligibleState.copy(isOffline = true)).forEach { initial ->
            viewModel().test(this, initialState = initial) { containerHost.onBearerBoardTapped() }
        }
    }

    /** 공동 기수가 있는 원래 기수는 지울 수만 있다. */
    @Test
    fun ownerWithCoBearersCanDeleteButNotTransfer() = runTest {
        viewModel(bearerUseCase = bearerUseCase(bearers = 2)).test(this, initialState = FlagDetailFixtures.state()) {
            containerHost.onAppeared()
            expectState { copy(loadGeneration = 1) }
            expectState { copy(content = FlagDetailContent.Loaded(bearerDetail), lastLoadedAt = NOW) }
            expectState { copy(canDeleteFlag = true, bearerFestivalId = "fst_1") }
            containerHost.onTransferTapped()
            containerHost.onDisappeared()
            expectState { copy(loadGeneration = 2) }
        }
    }

    @Test
    fun deleteConfirmedClosesScreen() = runTest {
        val deleted = mutableListOf<String>()
        val useCase = FakeBearerUseCase(onDeleteFlag = { deleted += it })
        viewModel(bearerUseCase = useCase).test(this, initialState = eligibleState) {
            containerHost.onDeleteFlagTapped()
            expectState { copy(moderationDialog = FlagModerationDialog.ConfirmDeleteFlag) }
            containerHost.onDeleteFlagConfirmed()
            expectState { copy(moderationDialog = null, isDeletePending = true) }
            expectState { copy(isDeletePending = false) }
            expectSideEffect(FlagDetailSideEffect.FlagDeleted)
        }
        assertEquals(listOf("flg_1"), deleted)
    }

    /** 공동 기수 403은 원래 기수만 지울 수 있다고, 그 밖의 실패는 다시 시도하라고 알린다. 화면은 닫지 않는다. */
    @Test
    fun deleteFailureShowsToast() = runTest {
        listOf(
            BearerError.NotOwner() to FlagDetailToast.DeleteNotOwner,
            BearerError.Unavailable() to FlagDetailToast.DeleteFailed,
        ).forEach { (error, toast) ->
            val sleeper = TestSleeper()
            val useCase = FakeBearerUseCase(onDeleteFlag = { throw error })
            viewModel(bearerUseCase = useCase, sleeper = sleeper).test(this, initialState = eligibleState) {
                containerHost.onDeleteFlagTapped()
                expectState { copy(moderationDialog = FlagModerationDialog.ConfirmDeleteFlag) }
                containerHost.onDeleteFlagConfirmed()
                expectState { copy(moderationDialog = null, isDeletePending = true) }
                expectState { copy(isDeletePending = false) }
                expectState { copy(toast = toast) }
                sleeper.release(2.seconds)
                expectState { copy(toast = null) }
            }
        }
    }

    /** 원래 기수가 아니거나 오프라인이면 확인 팝업을 열지 않는다. */
    @Test
    fun deleteHiddenUnlessOwnerOnline() = runTest {
        listOf(
            eligibleState.copy(canDeleteFlag = false),
            eligibleState.copy(isOffline = true),
        ).forEach { initial ->
            viewModel().test(this, initialState = initial) {
                containerHost.onDeleteFlagTapped()
            }
        }
    }

    @Test
    fun transferButtonRequestsFestivalTransfer() = runTest {
        viewModel().test(this, initialState = eligibleState) {
            containerHost.onTransferTapped()
            expectSideEffect(FlagDetailSideEffect.FestivalTransferRequested(flagId = "flg_1"))
        }
    }

    @Test
    fun transferredReloadsDetailAndShowsToast() = runTest {
        val sleeper = TestSleeper()
        val moved = bearerDetail.copy(planSetIds = emptyList(), homeZoneId = null, zoneId = null)
        viewModel(FakeFlagDetailUseCase(detail = { moved }), sleeper = sleeper).test(this, initialState = eligibleState) {
            containerHost.onFestivalTransferred()
            expectState { copy(loadGeneration = 1) }
            expectState { copy(toast = FlagDetailToast.FestivalTransferred) }
            expectState { copy(content = FlagDetailContent.Loaded(moved), lastLoadedAt = NOW) }
            sleeper.release(2.seconds)
            expectState { copy(toast = null) }
        }
    }

    /** 원래 기수가 누르면 초대 코드 팝업을, 닫으면 팝업을 지운다. */
    @Test
    fun inviteShowsCodeDialog() = runTest {
        val invited = mutableListOf<String>()
        val useCase =
            FakeBearerUseCase(
                onInviteCoBearer = {
                    invited += it
                    BearerInvite("ABCDEF", NOW)
                },
            )
        viewModel(bearerUseCase = useCase).test(this, initialState = eligibleState) {
            containerHost.onInviteTapped()
            expectState { copy(isInvitePending = true) }
            expectState { copy(isInvitePending = false, inviteAlert = FlagInviteAlert.Code("ABCDEF")) }
            containerHost.onInviteAlertDismissed()
            expectState { copy(inviteAlert = null) }
        }
        assertEquals(listOf("flg_1"), invited)
    }

    @Test
    fun inviteFailureShowsFailedDialog() = runTest {
        listOf(
            BearerError.NotOwner() to "처음 깃발을 만든 기수만 초대할 수 있어요.",
            BearerError.CoBearerFull() to "공동 기수는 깃발마다 3명까지예요.",
            BearerError.Unavailable() to "초대 코드를 만들지 못했어요. 잠시 후 다시 시도해 주세요.",
        ).forEach { (error, message) ->
            viewModel(bearerUseCase = FakeBearerUseCase(onInviteCoBearer = { throw error })).test(this, initialState = eligibleState) {
                containerHost.onInviteTapped()
                expectState { copy(isInvitePending = true) }
                expectState { copy(isInvitePending = false, inviteAlert = FlagInviteAlert.Failed(message)) }
            }
        }
    }

    /** 원래 기수가 아니거나 오프라인이면 초대하지 않는다. */
    @Test
    fun inviteHiddenUnlessOwnerOnline() = runTest {
        listOf(
            eligibleState.copy(canDeleteFlag = false),
            eligibleState.copy(isOffline = true),
        ).forEach { initial ->
            viewModel().test(this, initialState = initial) {
                containerHost.onInviteTapped()
            }
        }
    }

    /** ⋯ 메뉴의 프로필 수정은 온라인인 기수가 연다. */
    @Test
    fun editProfileRequestedForBearerOnline() = runTest {
        viewModel().test(this, initialState = eligibleState) {
            containerHost.onEditProfileTapped()
            expectSideEffect(FlagDetailSideEffect.ProfileEditRequested(festivalId = "fst_1", flagId = "flg_1"))
        }
        listOf(eligibleState.copy(bearerFestivalId = null), eligibleState.copy(isOffline = true)).forEach { initial ->
            viewModel().test(this, initialState = initial) { containerHost.onEditProfileTapped() }
        }
    }
}
