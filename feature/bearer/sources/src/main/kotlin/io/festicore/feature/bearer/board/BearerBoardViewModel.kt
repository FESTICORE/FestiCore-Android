package io.festicore.feature.bearer.board

import androidx.lifecycle.ViewModel
import io.festicore.domain.bearer.bearer.BearerUseCase
import io.festicore.domain.bearer.entity.BearerActivity
import io.festicore.domain.bearer.entity.BearerBoard
import io.festicore.domain.bearer.entity.BearerError
import io.festicore.domain.bearer.entity.BearerFestival
import io.festicore.domain.bearer.entity.BearerFlagLifecycle
import io.festicore.domain.bearer.entity.BearerOutboxEvent
import io.festicore.domain.bearer.entity.BearerStatusChange
import io.festicore.domain.bearer.entity.BearerStatusRequest
import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import io.festicore.service.analytics.usecase.PreviewAnalyticsUseCase
import io.festicore.service.analytics.usecase.action
import io.festicore.service.metrics.MetricEvent
import io.festicore.service.metrics.MetricName
import io.festicore.service.metrics.MetricProperty
import io.festicore.service.metrics.MetricsRecorder
import io.festicore.service.metrics.NoopMetricsRecorder
import java.time.Clock
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

/**
 * iOS `BearerBoardFeature`(Figma S09 A~J 기수 보드). 누르면 바로 화면에 반영하고, 보내지 못한 변경은 앱 범위 대기열이 순서대로 다시 보낸다.
 * 읽기 · 대기열 구독 · 확인 오버레이는 각각 하나만 돈다(iOS `cancelInFlight`).
 *
 * 최신 상태 다시 읽기(설계 B-3): 보드 진입 · "다시 시도" · `Rejected`(iOS와 같음) + 포그라운드 복귀([onForeground]) · 오프라인 중 첫 `Sent`(Android 추가).
 * 다시 읽어도 지금 보드를 유지하고, 결과 위에 남은 대기 건을 다시 얹는다. 주기 폴링 · 웹소켓은 두지 않는다.
 *
 * @param viewerUserId 로그인한 사용자. 없으면 상태를 바꾸지 않는다.
 */
class BearerBoardViewModel(
    festivalId: String,
    flagId: String,
    viewerUserId: String?,
    private val bearerUseCase: BearerUseCase,
    private val clock: Clock = Clock.systemUTC(),
    private val analyticsUseCase: AnalyticsUseCase = PreviewAnalyticsUseCase,
    private val metrics: MetricsRecorder = NoopMetricsRecorder,
    opensZonePicker: Boolean = false,
) : ViewModel(),
    OrbitContainerHost<BearerBoardState, BearerBoardState, BearerBoardSideEffect> {
    override val container =
        orbitContainer<BearerBoardState, BearerBoardSideEffect>(
            BearerBoardState(festivalId = festivalId, flagId = flagId, viewerUserId = viewerUserId),
        )

    private val loadJob = AtomicReference<Job?>(null)
    private val outboxJob = AtomicReference<Job?>(null)

    /** 처음 보드를 읽으면 한 번만 존 시트를 연다. */
    private val opensZonePickerOnce = AtomicBoolean(opensZonePicker)
    private val checkJob = AtomicReference<Job?>(null)

    // MARK: - View

    /** 대기열을 먼저 구독하고 보내지 못한 변경을 받은 뒤, 보드가 없으면 상태를 읽는다. */
    fun onAppear() = intent { observeOutbox() }

    /** 구독 · 로딩 · 확인 표시만 끝낸다. 대기열 전송은 계속된다. */
    fun onDisappear() = intent {
        outboxJob.getAndSet(null)?.cancel()
        loadJob.getAndSet(null)?.cancel()
        checkJob.getAndSet(null)?.cancel()
        reduce { state.copy(isLoading = false, check = null) }
    }

    /** 보드가 보이는 동안 앱이 포그라운드로 돌아왔다(`LifecycleEventEffect(ON_START)`). Android 추가(설계 B-3). 첫 읽기 전에는 [onAppear]가 읽는다. */
    fun onForeground() = intent {
        if (state.board != null) load()
    }

    fun onRetryTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Retry, AnalyticsScreen.BearerBoard)
        load()
    }

    /** 상단 닫기 · 시스템 뒤로. 못 보낸 변경이 있으면 한 번 알린다(닫아도 대기열은 이어 보낸다). */
    fun onCloseTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Close, AnalyticsScreen.BearerBoard)
        if (state.pending.isEmpty()) {
            postSideEffect(BearerBoardSideEffect.CloseRequested)
        } else {
            reduce { state.copy(destination = BearerBoardDestination.CloseConfirm(count = state.pending.size)) }
        }
    }

    fun onRetrySendTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.RetrySend, AnalyticsScreen.BearerBoard)
        reduce { state.copy(isSendPaused = false, errorMessage = null) }
        bearerUseCase.retryPendingStatus()
    }

    fun onZoneTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.OpenZone, AnalyticsScreen.BearerBoard)
        val current = state.current ?: return@intent
        if (!current.isLive) return@intent
        presentZonePicker(sheet = BearerBoardSheet.Move, selected = current.zoneId)
    }

    fun onActivityTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.OpenActivity, AnalyticsScreen.BearerBoard)
        val current = state.current ?: return@intent
        if (!current.isLive) return@intent
        reduce {
            state.copy(
                sheet = BearerBoardSheet.ChangeActivity,
                destination = BearerBoardDestination.ActivityPicker(selected = current.activity ?: state.lastActivity),
            )
        }
    }

    fun onRestTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Pause, AnalyticsScreen.BearerBoard)
        if (state.current?.lifecycle != BearerFlagLifecycle.Active) return@intent
        enqueue(BearerStatusChange.Rest)
    }

    fun onResumeTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Resume, AnalyticsScreen.BearerBoard)
        if (state.current?.lifecycle != BearerFlagLifecycle.Resting) return@intent
        val activity = state.lastActivity
        if (activity != null) {
            enqueue(BearerStatusChange.Activity(activity))
        } else {
            reduce {
                state.copy(sheet = BearerBoardSheet.ChangeActivity, destination = BearerBoardDestination.ActivityPicker(selected = null))
            }
        }
    }

    fun onEndTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Stop, AnalyticsScreen.BearerBoard)
        val lifecycle = state.current?.lifecycle ?: return@intent
        if (lifecycle == BearerFlagLifecycle.Ended) return@intent
        reduce { state.copy(destination = BearerBoardDestination.EndConfirm) }
    }

    fun onRaiseTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Start, AnalyticsScreen.BearerBoard)
        if (state.current?.lifecycle != BearerFlagLifecycle.Scheduled) return@intent
        presentZonePicker(sheet = BearerBoardSheet.StartZone, selected = state.board?.profile?.homeZoneId)
    }

    fun onRestartTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Restart, AnalyticsScreen.BearerBoard)
        if (state.current?.lifecycle != BearerFlagLifecycle.Ended || state.restartUsedToday) return@intent
        // Figma S09 G: 누르면 마지막 위치 · 활동으로 바로 활동 중이 된다.
        val position = state.current?.let(state::lastPosition)
        val zoneLabel = position?.zoneLabel
        val zoneId = if (zoneLabel != null) null else position?.zoneId ?: state.board?.profile?.homeZoneId
        enqueue(BearerStatusChange.Restart(zoneId = zoneId, activity = state.startActivity, zoneLabel = zoneLabel))
    }

    // MARK: - Destination

    /** 존 시트에서 골랐다(iOS `zonePicker(.delegate(.picked))`). */
    fun onZonePicked(zoneId: String) = intent {
        analyticsUseCase.action(AnalyticsButton.Select, AnalyticsScreen.BearerZonePicker)
        pickZone(zoneId = zoneId, zoneLabel = null)
    }

    /** 존 시트 "직접 입력"에서 확인을 눌렀다. 앞뒤 공백을 지우고, 비었으면 무시한다. 존을 고를 때와 같은 흐름으로 보낸다. */
    fun onZoneLabelPicked(text: String) = intent {
        val label = text.trim()
        if (label.isEmpty()) return@intent
        analyticsUseCase.action(AnalyticsButton.Submit, AnalyticsScreen.BearerZonePicker)
        pickZone(zoneId = null, zoneLabel = label)
    }

    private suspend fun pickZone(zoneId: String?, zoneLabel: String?) = subIntent {
        when (state.sheet) {
            BearerBoardSheet.Move -> {
                reduce { state.copy(sheet = null, destination = null) }
                enqueue(BearerStatusChange.Move(zoneId, zoneLabel))
            }

            BearerBoardSheet.StartZone -> {
                reduce { state.copy(sheet = null, destination = null) }
                enqueue(BearerStatusChange.Start(zoneId = zoneId, activity = state.startActivity, zoneLabel = zoneLabel))
            }

            else -> reduce { state.copy(sheet = null, destination = null) }
        }
    }

    /** 활동 시트에서 골랐다(iOS `activityPicker(.delegate(.picked))`). */
    fun onActivityPicked(activity: BearerActivity) = intent {
        analyticsUseCase.action(AnalyticsButton.Select, AnalyticsScreen.BearerActivityPicker)
        val sheet = state.sheet
        reduce { state.copy(sheet = null, destination = null) }
        when (sheet) {
            BearerBoardSheet.ChangeActivity -> {
                val current = state.current
                if (current?.lifecycle == BearerFlagLifecycle.Resting || activity != current?.activity) {
                    enqueue(BearerStatusChange.Activity(activity))
                }
            }

            else -> Unit
        }
    }

    /** 종료 팝업 "깃발 내리기" */
    fun onEndConfirmed() = intent {
        analyticsUseCase.action(AnalyticsButton.Confirm, AnalyticsScreen.BearerBoard)
        reduce { state.copy(destination = null) }
        enqueue(BearerStatusChange.End)
    }

    /** 닫기 팝업 "닫기" */
    fun onCloseConfirmed() = intent {
        analyticsUseCase.action(AnalyticsButton.Confirm, AnalyticsScreen.BearerBoard)
        reduce { state.copy(destination = null) }
        postSideEffect(BearerBoardSideEffect.CloseRequested)
    }

    /** 종료 팝업 "닫기" · 닫기 팝업 "계속 보기" */
    fun onDialogDismissed() = intent {
        analyticsUseCase.action(AnalyticsButton.Cancel, AnalyticsScreen.BearerBoard)
        reduce { state.copy(destination = null) }
    }

    /** 사용자가 시트를 내렸다(끌어내리기 · 바깥 누르기). 고른 뒤 다음 시트로 넘어갈 때는 부르지 않는다. iOS `.dismiss`. */
    fun onSheetDismissed() = intent {
        analyticsUseCase.action(AnalyticsButton.Cancel, AnalyticsScreen.BearerBoard)
        reduce { state.copy(sheet = null, destination = null) }
    }

    // MARK: - Async

    private suspend fun load() = subIntent {
        reduce { state.copy(isLoading = true, loadFailed = false) }
        val flagId = state.flagId
        val festivalId = state.festivalId
        val job =
            intent {
                coroutineScope {
                    // 팩(존 이름) 실패는 무시한다.
                    val festival = async { fetchFestivalOrNull(festivalId) }
                    val board =
                        try {
                            bearerUseCase.fetchBoard(flagId = flagId)
                        } catch (cancellation: CancellationException) {
                            throw cancellation
                        } catch (error: BearerError) {
                            loadFailed(error, festival.await())
                            return@coroutineScope
                        } catch (_: Exception) {
                            loadFailed(BearerError.Unavailable(), festival.await())
                            return@coroutineScope
                        }
                    loaded(board, festival.await())
                }
            }
        loadJob.getAndSet(job)?.cancel()
    }

    private suspend fun fetchFestivalOrNull(festivalId: String): BearerFestival? = try {
        bearerUseCase.fetchFestival(festivalId = festivalId)
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        null
    }

    /** 대기열 알림을 먼저 구독한 뒤 대기 건을 받고 전송을 다시 시작한다. iOS `observeOutbox`. */
    private suspend fun observeOutbox() = subIntent {
        val flagId = state.flagId
        val job =
            intent {
                coroutineScope {
                    val events = Channel<BearerOutboxEvent>(Channel.UNLIMITED)
                    // 저장본으로 열었거나 못 읽었으면 연결이 돌아올 때 다시 읽는다. 대기 건이 없어도 같다.
                    launch(start = CoroutineStart.UNDISPATCHED) {
                        bearerUseCase.reconnections().collect { if (state.isOffline || state.loadFailed) load() }
                    }
                    // 대기 건을 읽기 전에 구독해 그 사이 알림을 놓치지 않는다.
                    launch(start = CoroutineStart.UNDISPATCHED) {
                        try {
                            bearerUseCase.statusEvents(flagId = flagId).collect { events.send(it) }
                        } finally {
                            events.close()
                        }
                    }
                    pendingLoaded(bearerUseCase.pendingStatus(flagId = flagId))
                    bearerUseCase.retryPendingStatus()
                    for (event in events) outboxEvent(event)
                }
            }
        outboxJob.getAndSet(job)?.cancel()
    }

    private suspend fun expireCheck(id: Int) = subIntent {
        val job =
            intent {
                delay(CHECK_DURATION)
                reduce { if (state.check?.id == id) state.copy(check = null) else state }
            }
        checkJob.getAndSet(job)?.cancel()
    }

    // MARK: - Inner

    /** 테스트가 서버 응답을 바로 넣을 때도 쓴다(iOS `.inner(.loaded)`). */
    internal fun onLoaded(board: BearerBoard, festival: BearerFestival?) = intent { loaded(board, festival) }

    /** 테스트가 대기열 알림을 바로 넣을 때도 쓴다(iOS `.inner(.outbox)`). */
    internal fun onOutboxEvent(event: BearerOutboxEvent) = intent { outboxEvent(event) }

    private suspend fun loaded(board: BearerBoard, festival: BearerFestival?) = subIntent {
        reduce {
            // 보내지 못한 변경이 있으면 서버 상태 위에 그 변경을 다시 얹어 보인다.
            state
                .copy(
                    isLoading = false,
                    board = board,
                    festival = festival ?: state.festival,
                    lastSyncedAt = clock.instant(),
                    isOffline = false,
                ).adopting(board.status)
                .applyingPending()
        }
        openRequestedZonePicker()
    }

    /** "지금 위치 올리기"로 들어왔으면 시작 전은 올리기, 활동 · 쉬는 중은 옮기기 시트를 연다. 누른 버튼이 없어 버튼 이벤트는 남기지 않는다. */
    private suspend fun openRequestedZonePicker() = subIntent {
        if (!opensZonePickerOnce.getAndSet(false)) return@subIntent
        val current = state.current ?: return@subIntent
        if (current.lifecycle == BearerFlagLifecycle.Scheduled) {
            presentZonePicker(sheet = BearerBoardSheet.StartZone, selected = state.board?.profile?.homeZoneId)
        } else if (current.isLive) {
            presentZonePicker(sheet = BearerBoardSheet.Move, selected = current.zoneId)
        }
    }

    private suspend fun loadFailed(error: BearerError, festival: BearerFestival?) = subIntent {
        // 처음 여는 오프라인이면 오늘 저장해 둔 보드를 오프라인 상태로 연다.
        val cached = if (state.board == null && error is BearerError.Offline) bearerUseCase.cachedBoard(state.flagId) else null
        reduce {
            if (cached != null && state.board == null) {
                return@reduce state
                    .copy(
                        isLoading = false,
                        board = cached.board,
                        festival = festival ?: state.festival,
                        lastSyncedAt = cached.savedAt,
                        isOffline = true,
                    )
                    .adopting(cached.board.status)
                    .applyingPending()
            }
            if (state.board == null) {
                state.copy(isLoading = false, loadFailed = true, errorMessage = loadMessage(error))
            } else {
                // 보드가 있으면 실패 화면 대신 오프라인 표시만 한다.
                state.copy(isLoading = false, isOffline = error is BearerError.Offline)
            }
        }
        if (cached != null) openRequestedZonePicker()
    }

    private suspend fun pendingLoaded(pending: List<BearerStatusRequest>) = subIntent {
        reduce { state.copy(pending = pending).applyingPending() }
        if (state.board == null) load()
    }

    private suspend fun outboxEvent(event: BearerOutboxEvent) = subIntent {
        when (event) {
            is BearerOutboxEvent.Pending -> reduce { state.copy(pending = event.requests) }

            is BearerOutboxEvent.Sent -> {
                val wasOffline = state.isOffline
                reduce {
                    val next = state.copy(isOffline = false, isSendPaused = false, errorMessage = null, lastSyncedAt = clock.instant())
                    if (next.pending.isEmpty()) next.adopting(event.status) else next
                }
                // 연결이 돌아왔다. 오프라인 동안 다른 기수 · 운영팀이 바꾼 상태를 다시 읽는다(Android 추가, 설계 B-3).
                if (wasOffline) load()
            }

            BearerOutboxEvent.Offline -> reduce { state.copy(isOffline = true) }

            BearerOutboxEvent.NeedsLogin -> reduce {
                state.copy(isSendPaused = true, errorMessage = "로그인이 풀렸어요. 다시 로그인하면 이어서 보내요")
            }

            is BearerOutboxEvent.GaveUp -> reduce {
                state.copy(isSendPaused = true, errorMessage = "서버에 보내지 못했어요. 잠시 뒤 다시 보내기를 눌러 주세요")
            }

            is BearerOutboxEvent.Rejected -> {
                reduce { state.copy(errorMessage = rejectMessage(event.error)) }
                load()
            }
        }
    }

    // MARK: - Helper

    private suspend fun presentZonePicker(sheet: BearerBoardSheet, selected: String?) = subIntent {
        reduce {
            state.copy(
                sheet = sheet,
                destination =
                    BearerBoardDestination.ZonePicker(zones = state.zones, selectedZoneId = selected, zoneLabel = state.current?.zoneLabel),
            )
        }
    }

    /** 화면에 먼저 반영하고 1초 확인을 띄운 뒤 대기열에 넣는다. iOS `enqueue(_:_:)`. */
    private suspend fun enqueue(change: BearerStatusChange) = subIntent {
        // 누른 사용자를 모르면 다른 계정으로 보낼 수 있어 받지 않는다.
        val ownerUserId = state.viewerUserId
        if (ownerUserId == null) {
            reduce { state.copy(errorMessage = "로그인한 뒤에 바꿀 수 있어요") }
            return@subIntent
        }
        val request = bearerUseCase.makeStatusRequest(change)
        reduce {
            val sequence = state.checkSequence + 1
            val lastActivity =
                when (change) {
                    is BearerStatusChange.Activity -> change.activity
                    is BearerStatusChange.Start -> change.activity
                    is BearerStatusChange.Restart -> change.activity
                    else -> state.lastActivity
                }
            val current = state.current?.applying(change, request.clientAt)
            state.copy(
                pending = state.pending + request,
                errorMessage = null,
                current = current,
                seenPlace = current?.place ?: state.seenPlace,
                lastActivity = lastActivity,
                checkSequence = sequence,
                check =
                    BearerBoardCheck(
                        id = sequence,
                        title = state.checkTitle(change),
                        message = if (state.isOffline) "연결되면 팔로워에게 알려요" else "팔로워에게 알렸어요",
                    ),
            )
        }
        postSideEffect(BearerBoardSideEffect.CheckHaptic)
        expireCheck(state.checkSequence)
        val flagId = state.flagId
        // 깃발 상태 · 위치 변경은 모두 오프라인 대기열을 거쳐 보낸다.
        metrics.record(
            MetricEvent(
                MetricName.StatusUpdate,
                festivalId = state.festivalId,
                props = mapOf("kind" to MetricProperty.Text("flag"), "queued" to MetricProperty.Flag(true)),
            ),
        )
        intent { bearerUseCase.enqueueStatus(flagId = flagId, ownerUserId = ownerUserId, request = request) }
    }

    private fun BearerBoardState.checkTitle(change: BearerStatusChange): String = when (change) {
        is BearerStatusChange.Start -> "깃발을 올렸어요"
        is BearerStatusChange.Restart -> "깃발을 다시 올렸어요"
        is BearerStatusChange.Move -> "${(change.zoneLabel ?: zoneName(change.zoneId) ?: "새 존").withEuro()} 바꿨어요"
        is BearerStatusChange.Activity -> "${change.activity.title.withEuro()} 바꿨어요"
        BearerStatusChange.Rest -> "쉬는 중으로 바꿨어요"
        BearerStatusChange.End -> "오늘 깃발을 내렸어요"
    }

    private val BearerBoardCurrent.isLive: Boolean
        get() = lifecycle == BearerFlagLifecycle.Active || lifecycle == BearerFlagLifecycle.Resting

    companion object {
        /** 확인 오버레이를 보이는 시간(iOS `checkDuration`) */
        val CHECK_DURATION = 1.seconds

        /** 직접 쓴 위치의 최대 글자 수(서버 1~20자) */
        const val ZONE_LABEL_MAX_LENGTH = 20

        fun loadMessage(error: BearerError): String = when (error) {
            is BearerError.Offline -> "인터넷에 연결되지 않아 기수 보드를 열지 못했어요"
            is BearerError.NotBearer -> "이 깃발의 기수가 아니에요"
            is BearerError.NotFound -> "깃발을 찾을 수 없어요"
            is BearerError.NotAuthenticated -> "로그인한 뒤에 열어 주세요"
            else -> "기수 보드를 불러오지 못했어요"
        }

        fun rejectMessage(error: BearerError): String = when (error) {
            is BearerError.Stale -> "다른 기기에서 먼저 바뀌어 최신 상태로 돌렸어요"
            is BearerError.TransitionRejected -> "지금 상태에서는 바꿀 수 없어 최신 상태로 돌렸어요"
            is BearerError.ZoneNotFound -> "존을 찾을 수 없어 최신 상태로 돌렸어요"
            is BearerError.NotBearer -> "이 깃발의 기수가 아니에요"
            is BearerError.TermsRequired -> "새 약관에 동의한 뒤에 바꿀 수 있어요"
            is BearerError.NotAuthenticated -> "로그인한 뒤에 바꿀 수 있어요"
            else -> "바꾸지 못해 최신 상태로 돌렸어요"
        }
    }
}
