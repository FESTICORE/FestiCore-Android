package io.festicore.feature.festival.flagdetail

import androidx.lifecycle.ViewModel
import io.festicore.domain.bearer.bearer.BearerUseCase
import io.festicore.domain.bearer.entity.BearerError
import io.festicore.domain.bearer.entity.BearerFestival
import io.festicore.domain.bearer.entity.BearerFlagFestival
import io.festicore.domain.bearer.entity.BearerOwnedFlag
import io.festicore.domain.festival.entity.FestivalFlagBlockError
import io.festicore.domain.festival.entity.FestivalFlagDetail
import io.festicore.domain.festival.entity.FestivalFlagDetailError
import io.festicore.domain.festival.entity.FestivalFlagFollowError
import io.festicore.domain.festival.entity.FestivalFlagFollowResult
import io.festicore.domain.festival.entity.FestivalFlagPinError
import io.festicore.domain.festival.entity.FestivalFlagReportError
import io.festicore.domain.festival.entity.FestivalFlagReportReason
import io.festicore.domain.festival.flagdetail.FestivalFlagDetailUseCase
import io.festicore.domain.festival.flagdetail.FestivalFlagUseCase
import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsEvent
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.event.FlagFollowData
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import io.festicore.service.analytics.usecase.PreviewAnalyticsUseCase
import io.festicore.service.analytics.usecase.action
import io.festicore.service.metrics.MetricEvent
import io.festicore.service.metrics.MetricName
import io.festicore.service.metrics.MetricProperty
import io.festicore.service.metrics.MetricsRecorder
import io.festicore.service.metrics.NoopMetricsRecorder
import java.time.Clock
import java.time.Instant
import java.util.concurrent.atomic.AtomicReference
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

/**
 * S05 깃발 상세(iOS `FestivalFlagDetailFeature`). 함수 이름은 iOS `Action.View`와 같고, 순서는 view → async → inner를 따른다.
 * 조회 · 시계 · 팔로우 · 대표 깃발 · 신고 · 토스트 만료는 각각 하나만 돈다(iOS `cancelInFlight`).
 * [clock] · [sleep]은 테스트에서 시각과 기다림을 조절하려고 주입한다.
 */
class FlagDetailViewModel(
    flagId: String,
    context: FlagDetailContext,
    private val detailUseCase: FestivalFlagDetailUseCase,
    private val flagUseCase: FestivalFlagUseCase,
    private val analyticsUseCase: AnalyticsUseCase,
    private val bearerUseCase: BearerUseCase,
    private val clock: Clock = Clock.systemUTC(),
    private val sleep: suspend (Duration) -> Unit = { delay(it) },
    private val metrics: MetricsRecorder = NoopMetricsRecorder,
) : ViewModel(),
    OrbitContainerHost<FlagDetailState, FlagDetailState, FlagDetailSideEffect> {
    override val container =
        orbitContainer<FlagDetailState, FlagDetailSideEffect>(FlagDetailState(flagId = flagId, context = context, now = clock.instant()))

    private val loadJob = AtomicReference<Job?>(null)
    private val clockJob = AtomicReference<Job?>(null)
    private val followJob = AtomicReference<Job?>(null)
    private val reportJob = AtomicReference<Job?>(null)
    private val blockJob = AtomicReference<Job?>(null)
    private val deleteJob = AtomicReference<Job?>(null)
    private val inviteJob = AtomicReference<Job?>(null)
    private val pinJob = AtomicReference<Job?>(null)
    private var pinGeneration = 0
    private val toastJob = AtomicReference<Job?>(null)

    // MARK: - View

    /** 받은 상세가 있으면 그대로 두고 새로 불러온다. */
    fun onAppeared() = intent {
        reduce {
            state.copy(
                loadGeneration = state.loadGeneration + 1,
                now = clock.instant(),
                content = if (state.content is FlagDetailContent.Failed) FlagDetailContent.Loading else state.content,
            )
        }
        load(state.loadGeneration)
        startClock()
    }

    /** 닫은 화면에 늦은 조회 · 팔로우 · 신고 결과나 로그인 요청이 오지 않게 모두 멈춘다. */
    fun onDisappeared() = intent {
        listOf(loadJob, clockJob, followJob, reportJob, blockJob, deleteJob, inviteJob, pinJob).forEach { it.getAndSet(null)?.cancel() }
        pinGeneration++
        reduce {
            state.copy(
                loadGeneration = state.loadGeneration + 1,
                isFollowPending = false,
                isReportPending = false,
                isBlockPending = false,
                isDeletePending = false,
                isInvitePending = false,
                isPinPending = false,
            )
        }
    }

    /** 상단 뒤로 버튼(iOS `backTapped`). 시스템 뒤로는 내비게이션이 맡아 남기지 않는다. */
    fun onBackTapped() {
        analyticsUseCase.action(AnalyticsButton.Back, AnalyticsScreen.FlagDetail)
    }

    fun onRetryTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Retry, AnalyticsScreen.FlagDetail)
        reduce {
            state.copy(
                loadGeneration = state.loadGeneration + 1,
                content = if (state.content is FlagDetailContent.Failed) FlagDetailContent.Loading else state.content,
            )
        }
        load(state.loadGeneration)
    }

    fun onFollowTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.FlagFollow, AnalyticsScreen.FlagDetail)
        if (state.detail == null || state.isFollowPending || state.isOffline) return@intent
        if (!state.context.hasSession) {
            postSideEffect(FlagDetailSideEffect.LoginRequested)
            return@intent
        }
        pinJob.getAndSet(null)?.cancel()
        pinGeneration++
        reduce { state.copy(isFollowPending = true, isPinPending = false) }
        follow(!state.isFollowing)
    }

    fun onWidgetPinChanged(isOn: Boolean) = intent {
        analyticsUseCase.action(AnalyticsButton.ChangePreference, AnalyticsScreen.FlagDetail)
        if (!state.showsWidgetPin || state.isPinPending || state.isFollowPending || state.isOffline || isOn == state.isPinned) return@intent
        val generation = ++pinGeneration
        loadJob.getAndSet(null)?.cancel()
        reduce { state.copy(isPinPending = true, loadGeneration = state.loadGeneration + 1) }
        setPinned(isOn, generation)
    }

    /** 상세를 받은 뒤에만 공유한다. */
    fun onShareTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Share, AnalyticsScreen.FlagDetail)
        val detail = state.detail ?: return@intent
        postSideEffect(FlagDetailSideEffect.ShareRequested(url = state.shareUrl, title = detail.name))
    }

    fun onReportTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.OpenReport, AnalyticsScreen.FlagDetail)
        if (state.detail == null || state.isReportPending) return@intent
        if (!state.context.hasSession) {
            postSideEffect(FlagDetailSideEffect.ReportLoginRequested)
            return@intent
        }
        if (state.hasReported) {
            showToast(FlagDetailToast.AlreadyReported)
            return@intent
        }
        reduce { state.copy(reportSheet = FlagReportSheetState()) }
    }

    fun onBlockTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Block, AnalyticsScreen.FlagDetail)
        if (!state.canBlock || state.isBlockPending) return@intent
        if (!state.context.hasSession) {
            postSideEffect(FlagDetailSideEffect.ReportLoginRequested)
            return@intent
        }
        reduce { state.copy(moderationDialog = FlagModerationDialog.ConfirmBlock) }
    }

    fun onModerationDialogDismissed(dialog: FlagModerationDialog) = intent {
        analyticsUseCase.action(AnalyticsButton.Cancel, AnalyticsScreen.FlagDetail)
        if (state.moderationDialog == dialog) reduce { state.copy(moderationDialog = null) }
    }

    fun onBlockConfirmed() = intent {
        analyticsUseCase.action(AnalyticsButton.Confirm, AnalyticsScreen.FlagDetail)
        val detail = state.detail ?: return@intent
        if (state.moderationDialog == null || detail.isBearer == true || state.isBlockPending) return@intent
        val flagId = state.flagId
        reduce { state.copy(moderationDialog = null, isBlockPending = true) }
        val job =
            intent {
                val result =
                    try {
                        Result.success(detailUseCase.block(flagId))
                    } catch (cancellation: CancellationException) {
                        throw cancellation
                    } catch (error: FestivalFlagBlockError) {
                        Result.failure(error)
                    }
                if (!state.isBlockPending) return@intent
                reduce { state.copy(isBlockPending = false) }
                when (result.exceptionOrNull()) {
                    null -> postSideEffect(FlagDetailSideEffect.Blocked(result.getOrThrow(), detail.name))
                    is FestivalFlagBlockError.LoginRequired -> postSideEffect(FlagDetailSideEffect.ReportLoginRequested)
                    is FestivalFlagBlockError.TermsRequired -> postSideEffect(FlagDetailSideEffect.TermsAcceptanceRequested)
                    else -> showToast(FlagDetailToast.BlockFailed)
                }
            }
        blockJob.getAndSet(job)?.cancel()
    }

    /** 부모가 축제 팩 · 내 일정 · 계정이 바뀌었을 때 보내는 새 표시 입력. 계정이 바뀔 때만 다시 불러온다. */
    fun onContextChanged(context: FlagDetailContext) = intent {
        val isAccountChanged = context.hasSession != state.context.hasSession || context.accountId != state.context.accountId
        if (!isAccountChanged) {
            reduce { state.copy(context = context) }
            return@intent
        }
        // 다른 계정의 팔로우 값이 남지 않게 비우고 새 계정으로 다시 불러온다.
        followJob.getAndSet(null)?.cancel()
        reportJob.getAndSet(null)?.cancel()
        blockJob.getAndSet(null)?.cancel()
        deleteJob.getAndSet(null)?.cancel()
        inviteJob.getAndSet(null)?.cancel()
        pinJob.getAndSet(null)?.cancel()
        pinGeneration++
        reduce {
            state.copy(
                context = context,
                followOverride = null,
                isFollowPending = false,
                isReportPending = false,
                hasReported = false,
                isBlockPending = false,
                moderationDialog = null,
                isPinPending = false,
                pinOverride = null,
                toast = null,
                reportSheet = null,
                canTransferFestival = false,
                canDeleteFlag = false,
                bearerFestivalId = null,
                myFestivals = emptyList(),
                ownFestival = null,
                myGroupFollowerCount = null,
                isDeletePending = false,
                isInvitePending = false,
                inviteAlert = null,
                content = FlagDetailContent.Loading,
                isOffline = false,
                loadGeneration = state.loadGeneration + 1,
            )
        }
        load(state.loadGeneration)
    }

    /** 본문 아래 '다른 페스티벌로 옮기기'. 옮길 수 있는 내 깃발이 아니거나 오프라인이면 열지 않는다(iOS `showsTransferMenu`). */
    fun onTransferTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.OpenTransfer, AnalyticsScreen.FlagDetail)
        if (!state.canTransferFestival || state.isOffline) return@intent
        postSideEffect(FlagDetailSideEffect.FestivalTransferRequested(flagId = state.flagId))
    }

    // "지금 위치 올리기": 보드를 열면서 존 시트까지 연다(Figma S05 J).
    fun onPostLocationTapped() = openBearerBoard(opensZonePicker = true)

    /** 히어로 아래 '기수 보드 열기'. 내 깃발이 아니거나 오프라인이면 열지 않는다. */
    fun onBearerBoardTapped() = openBearerBoard(opensZonePicker = false)

    private fun openBearerBoard(opensZonePicker: Boolean) = intent {
        analyticsUseCase.action(AnalyticsButton.OpenBearer, AnalyticsScreen.FlagDetail)
        val festivalId = state.bearerFestivalId ?: return@intent
        if (state.isOffline || state.detail == null) return@intent
        postSideEffect(FlagDetailSideEffect.BearerBoardRequested(festivalId, state.flagId, opensZonePicker))
    }

    /** ⋯ 메뉴의 '깃발 프로필 수정'. 공동 기수도 열고, 고칠 수 있는 칸은 수정 화면이 가른다. */
    fun onEditProfileTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.OpenEditor, AnalyticsScreen.FlagDetail)
        val festivalId = state.bearerFestivalId ?: return@intent
        if (state.isOffline) return@intent
        postSideEffect(FlagDetailSideEffect.ProfileEditRequested(festivalId = festivalId, flagId = state.flagId))
    }

    /** "참여 페스티벌" 줄. 그 페스티벌의 기수 보드를 연다. */
    fun onMyFestivalTapped(festival: BearerFlagFestival) = intent {
        analyticsUseCase.action(AnalyticsButton.OpenBearer, AnalyticsScreen.FlagDetail)
        if (state.isOffline) return@intent
        postSideEffect(FlagDetailSideEffect.BearerBoardRequested(festivalId = festival.festivalId, flagId = festival.flagId))
    }

    /** 본문 아래 '공동 기수 초대하기'. 원래 기수만 초대 코드를 만든다. */
    fun onInviteTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Invite, AnalyticsScreen.FlagDetail)
        if (!state.canDeleteFlag || state.isOffline || state.isInvitePending) return@intent
        val flagId = state.flagId
        reduce { state.copy(isInvitePending = true) }
        val job =
            intent {
                val alert =
                    try {
                        FlagInviteAlert.Code(code = bearerUseCase.inviteCoBearer(flagId = flagId).code)
                    } catch (cancellation: CancellationException) {
                        throw cancellation
                    } catch (error: Exception) {
                        FlagInviteAlert.Failed(message = inviteMessage(error))
                    }
                if (!state.isInvitePending) return@intent
                reduce { state.copy(isInvitePending = false, inviteAlert = alert) }
            }
        inviteJob.getAndSet(job)?.cancel()
    }

    fun onInviteAlertDismissed() = intent {
        reduce { state.copy(inviteAlert = null) }
    }

    /** ⋯ 메뉴의 '깃발 삭제'. 원래 기수만 확인 팝업을 연다. */
    fun onDeleteFlagTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Delete, AnalyticsScreen.FlagDetail)
        if (!state.canDeleteFlag || state.isOffline || state.isDeletePending) return@intent
        reduce { state.copy(moderationDialog = FlagModerationDialog.ConfirmDeleteFlag) }
    }

    fun onDeleteFlagConfirmed() = intent {
        analyticsUseCase.action(AnalyticsButton.Confirm, AnalyticsScreen.FlagDetail)
        if (state.moderationDialog != FlagModerationDialog.ConfirmDeleteFlag || state.isDeletePending) return@intent
        val flagId = state.flagId
        reduce { state.copy(moderationDialog = null, isDeletePending = true) }
        val job =
            intent {
                val failure =
                    try {
                        bearerUseCase.deleteFlag(flagId)
                        null
                    } catch (cancellation: CancellationException) {
                        throw cancellation
                    } catch (error: Exception) {
                        error
                    }
                if (!state.isDeletePending) return@intent
                reduce { state.copy(isDeletePending = false) }
                when (failure) {
                    null -> postSideEffect(FlagDetailSideEffect.FlagDeleted)
                    is BearerError.NotOwner -> showToast(FlagDetailToast.DeleteNotOwner)
                    else -> showToast(FlagDetailToast.DeleteFailed)
                }
            }
        deleteJob.getAndSet(job)?.cancel()
    }

    /** 차단한 깃발 화면의 '차단 목록 보기'(iOS `FestivalFlagDetailView` `trackAction(.openBlockedList)` → `blockedListTapped`). */
    fun onBlockedListTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.OpenBlockedList, AnalyticsScreen.FlagDetail)
        postSideEffect(FlagDetailSideEffect.BlockedListRequested)
    }

    /** 이동 화면에서 옮기기를 마쳤다. 계획 · 존 · 현장 상태가 바뀌었으니 다시 불러온다. */
    fun onFestivalTransferred() = intent {
        reduce { state.copy(loadGeneration = state.loadGeneration + 1) }
        load(state.loadGeneration)
        showToast(FlagDetailToast.FestivalTransferred)
    }

    // MARK: - Scope (신고 시트, iOS `FestivalFlagReportFeature`)

    fun onReportReasonSelected(reason: FestivalFlagReportReason) = intent {
        analyticsUseCase.action(AnalyticsButton.Select, AnalyticsScreen.FlagReport)
        val sheet = state.reportSheet ?: return@intent
        reduce { state.copy(reportSheet = sheet.copy(selectedReason = reason)) }
    }

    /** 사유를 고르기 전에는 버튼이 꺼져 있지만 접근성 동작으로 들어와도 보내지 않는다. */
    fun onReportSubmitTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Submit, AnalyticsScreen.FlagReport)
        val reason = state.reportSheet?.selectedReason ?: return@intent
        reduce { state.copy(reportSheet = null, isReportPending = true) }
        report(reason)
    }

    fun onReportSheetDismissed() = intent {
        analyticsUseCase.action(AnalyticsButton.Cancel, AnalyticsScreen.FlagReport)
        reduce { state.copy(reportSheet = null) }
    }

    // MARK: - Async

    private suspend fun load(generation: Int) = subIntent {
        val flagId = state.flagId
        val job =
            intent {
                val failure =
                    try {
                        val detail = detailUseCase.detail(flagId)
                        onLoaded(generation, detail, clock.instant())
                        val mine = if (detail.isBearer == true) ownedFlag(flagId) else null
                        if (mine !=
                            null
                        ) {
                            onOwned(generation, mine.festivalId, mine.isOwner, canTransfer = mine.isOwner && hasNoCoBearers(flagId))
                            onMyFestivals(generation, mine.profile.groupFollowerCount, myFestivals(mine))
                            if (mine.festivalId != state.context.festivalId) loadOwnFestival(generation, mine.festivalId)
                        }
                        return@intent
                    } catch (cancellation: CancellationException) {
                        throw cancellation
                    } catch (error: FestivalFlagDetailError) {
                        error
                    } catch (_: Exception) {
                        FestivalFlagDetailError.Unavailable()
                    }
                onLoadFailed(generation, failure)
            }
        loadJob.getAndSet(job)?.cancel()
    }

    private suspend fun follow(following: Boolean) = subIntent {
        val flagId = state.flagId
        val job =
            intent {
                val result =
                    try {
                        Result.success(flagUseCase.setFollowing(following, flagId))
                    } catch (cancellation: CancellationException) {
                        throw cancellation
                    } catch (error: FestivalFlagFollowError) {
                        Result.failure(error)
                    } catch (_: Exception) {
                        Result.failure(FestivalFlagFollowError.Unavailable())
                    }
                onFollowFinished(result)
            }
        followJob.getAndSet(job)?.cancel()
    }

    private suspend fun setPinned(isOn: Boolean, generation: Int) = subIntent {
        val requestedId = if (isOn) state.flagId else null
        val job = intent {
            val result = try {
                Result.success(detailUseCase.setPinnedFlag(requestedId))
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                Result.failure(error)
            }
            onPinFinished(generation, result)
        }
        pinJob.getAndSet(job)?.cancel()
    }

    internal fun onPinFinished(generation: Int, result: Result<String?>) = intent {
        if (generation != pinGeneration || !state.isPinPending || !state.showsWidgetPin) return@intent
        if (result.isSuccess) {
            reduce { state.copy(isPinPending = false, pinOverride = result.getOrNull() == state.flagId) }
            postSideEffect(FlagDetailSideEffect.PinChanged)
        } else {
            reduce { state.copy(isPinPending = false) }
            showToast(FlagDetailToast.PinFailed)
            when (result.exceptionOrNull()) {
                is FestivalFlagPinError.LoginRequired -> postSideEffect(FlagDetailSideEffect.LoginRequested)
                is FestivalFlagPinError.TermsRequired -> postSideEffect(FlagDetailSideEffect.TermsAcceptanceRequested)
                else -> Unit
            }
        }
    }

    private suspend fun report(reason: FestivalFlagReportReason) = subIntent {
        val flagId = state.flagId
        val job =
            intent {
                val failure =
                    try {
                        detailUseCase.report(flagId, reason)
                        null
                    } catch (cancellation: CancellationException) {
                        throw cancellation
                    } catch (error: FestivalFlagReportError) {
                        error
                    } catch (_: Exception) {
                        FestivalFlagReportError.Unavailable()
                    }
                if (failure == null) onReported() else onReportFailed(failure)
            }
        reportJob.getAndSet(job)?.cancel()
    }

    /** 내가 기수인 깃발 목록에서 이 깃발을 찾는다. 원래 기수만 지우고 옮길 수 있다(서버도 403 `FLAG_NOT_OWNER`로 거절). 읽지 못하면 메뉴를 두지 않는다. */
    private suspend fun ownedFlag(flagId: String): BearerOwnedFlag? = try {
        bearerUseCase.fetchBearerFlags(festivalId = null).firstOrNull { it.id == flagId }
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        null
    }

    /** 공동 기수가 없어야 옮길 수 있다(서버도 409 `FLAG_HAS_CO_BEARERS`로 거절). 읽지 못하면 옮기기를 두지 않는다. */
    private suspend fun hasNoCoBearers(flagId: String): Boolean = try {
        // 기수 보드의 coBearers에는 원래 기수도 들어 있다.
        bearerUseCase.fetchBoard(flagId = flagId).coBearers.size <= 1
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        false
    }

    /** 1분마다 지금 시각을 바꿔 경과 시간 문구 · 계획 행 상태를 다시 그린다(iOS `clock.timer(60)`). */
    private suspend fun startClock() = subIntent {
        val job =
            intent {
                while (true) {
                    sleep(CLOCK_INTERVAL)
                    reduce { state.copy(now = clock.instant()) }
                }
            }
        clockJob.getAndSet(job)?.cancel()
    }

    private suspend fun showToast(toast: FlagDetailToast) = subIntent {
        reduce { state.copy(toast = toast) }
        val job =
            intent {
                sleep(TOAST_DURATION)
                reduce { state.copy(toast = null) }
            }
        toastJob.getAndSet(job)?.cancel()
    }

    // MARK: - Inner (테스트에서 늦은 응답을 보내려고 internal)

    internal fun onLoaded(
        generation: Int,
        detail: FestivalFlagDetail,
        at: Instant,
    ) = intent {
        reduce {
            if (generation != state.loadGeneration) return@reduce state
            state.copy(
                content = FlagDetailContent.Loaded(detail),
                lastLoadedAt = at,
                now = at,
                isOffline = false,
                followOverride = null,
                pinOverride = if (!state.isPinPending && detail.isPinned != null) null else state.pinOverride,
            )
        }
    }

    private fun onOwned(
        generation: Int,
        festivalId: String,
        isOwner: Boolean,
        canTransfer: Boolean,
    ) = intent {
        reduce {
            if (generation != state.loadGeneration) {
                state
            } else {
                state.copy(bearerFestivalId = festivalId, canDeleteFlag = isOwner, canTransferFestival = canTransfer)
            }
        }
    }

    /** 배포 전 서버는 목록을 주지 않는다. 지금 페스티벌 하나로 보고 이름은 팩에서 읽는다. 이름을 모르면 두지 않는다. */
    private suspend fun myFestivals(mine: BearerOwnedFlag): List<BearerFlagFestival> = mine.profile.festivals.ifEmpty {
        try {
            val name = bearerUseCase.fetchFestival(festivalId = mine.festivalId).name
            listOfNotNull(name?.let { BearerFlagFestival(mine.festivalId, mine.id, it) })
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun loadOwnFestival(generation: Int, festivalId: String) {
        val festival =
            try {
                bearerUseCase.fetchFestival(festivalId = festivalId)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                return
            }
        onOwnFestival(generation, festival)
    }

    private fun onOwnFestival(generation: Int, festival: BearerFestival) = intent {
        if (generation == state.loadGeneration) reduce { state.copy(ownFestival = festival) }
    }

    private fun onMyFestivals(
        generation: Int,
        followerCount: Int?,
        festivals: List<BearerFlagFestival>,
    ) = intent {
        if (generation != state.loadGeneration || (festivals.isEmpty() && followerCount == null)) return@intent
        reduce { state.copy(myFestivals = festivals, myGroupFollowerCount = followerCount) }
    }

    internal fun onLoadFailed(generation: Int, error: FestivalFlagDetailError) = intent {
        // 받은 상세를 둔 채 오프라인으로 바뀌는 처음 한 번만 서버 운영 지표 offline.open을 남긴다.
        val becomesOffline = generation == state.loadGeneration &&
            error !is FestivalFlagDetailError.Blocked &&
            error !is FestivalFlagDetailError.NotFound &&
            state.detail != null &&
            !state.isOffline
        if (becomesOffline) {
            metrics.record(
                MetricEvent(MetricName.OfflineOpen, props = mapOf("screen" to MetricProperty.Text(AnalyticsScreen.FlagDetail.rawValue))),
            )
        }
        reduce {
            when {
                generation != state.loadGeneration -> state

                error is FestivalFlagDetailError.Blocked ->
                    state.copy(content = FlagDetailContent.Failed(FlagDetailFailure.Blocked), isOffline = false)

                error is FestivalFlagDetailError.NotFound ->
                    state.copy(content = FlagDetailContent.Failed(FlagDetailFailure.NotFound), isOffline = false)

                // 받은 상세는 남기고 오프라인으로 알린다.
                state.detail != null -> state.copy(isOffline = true)

                else -> state.copy(content = FlagDetailContent.Failed(FlagDetailFailure.Unavailable))
            }
        }
    }

    /** 화면을 떠나며 취소한 요청의 늦은 응답은 버린다. */
    internal fun onFollowFinished(result: Result<FestivalFlagFollowResult>) = intent {
        if (!state.isFollowPending) return@intent
        val response = result.getOrNull()
        if (response == null) {
            reduce { state.copy(isFollowPending = false) }
            when (result.exceptionOrNull()) {
                is FestivalFlagFollowError.LoginRequired -> postSideEffect(FlagDetailSideEffect.LoginRequested)
                is FestivalFlagFollowError.TermsRequired -> postSideEffect(FlagDetailSideEffect.TermsAcceptanceRequested)
                is FestivalFlagFollowError.LimitReached -> showToast(FlagDetailToast.FollowLimit)
                else -> showToast(FlagDetailToast.FollowFailed)
            }
            return@intent
        }
        reduce {
            state.copy(
                isFollowPending = false,
                pinOverride = null,
                followOverride = FlagDetailFollowOverride(isFollowing = response.isFollowing, followerCount = response.followerCount),
                loadGeneration = state.loadGeneration + 1,
            )
        }
        analyticsUseCase.track(AnalyticsEvent.FlagFollow(FlagFollowData(flagId = response.flagId, isFollowing = response.isFollowing)))
        postSideEffect(
            FlagDetailSideEffect.FollowChanged(
                flagId = response.flagId,
                isFollowing = response.isFollowing,
                followerCount = response.followerCount,
            ),
        )
        // 서버 값을 다시 받는다.
        load(state.loadGeneration)
        val name = state.detail?.name
        if (response.isFollowing && name != null) showToast(FlagDetailToast.Followed(name))
    }

    private suspend fun onReported() = subIntent {
        if (!state.isReportPending) return@subIntent
        // 차단 안내를 줄 수 있을 때만 팝업, 아니면 토스트(iOS `reported`).
        val showsDialog = state.canBlock && !state.isOffline && state.context.hasSession &&
            !state.isBlockPending && state.moderationDialog == null
        reduce {
            state.copy(
                isReportPending = false,
                hasReported = true,
                moderationDialog = if (showsDialog) FlagModerationDialog.ReportReceived else state.moderationDialog,
            )
        }
        if (!showsDialog) showToast(FlagDetailToast.Reported)
    }

    internal fun onReportFailed(error: FestivalFlagReportError) = intent {
        if (!state.isReportPending) return@intent
        reduce { state.copy(isReportPending = false) }
        when (error) {
            is FestivalFlagReportError.LoginRequired -> postSideEffect(FlagDetailSideEffect.ReportLoginRequested)

            is FestivalFlagReportError.TermsRequired -> postSideEffect(FlagDetailSideEffect.TermsAcceptanceRequested)

            is FestivalFlagReportError.AlreadyReported -> {
                reduce { state.copy(hasReported = true) }
                showToast(FlagDetailToast.AlreadyReported)
            }

            else -> showToast(FlagDetailToast.ReportFailed)
        }
    }

    private companion object {
        val CLOCK_INTERVAL = 60.seconds
        val TOAST_DURATION = 2.seconds

        fun inviteMessage(error: Exception): String = when (error) {
            is BearerError.NotOwner -> "처음 깃발을 만든 기수만 초대할 수 있어요."
            is BearerError.CoBearerFull -> "공동 기수는 깃발마다 3명까지예요."
            is BearerError.Offline -> "인터넷에 연결되지 않았어요."
            else -> "초대 코드를 만들지 못했어요. 잠시 후 다시 시도해 주세요."
        }
    }
}
