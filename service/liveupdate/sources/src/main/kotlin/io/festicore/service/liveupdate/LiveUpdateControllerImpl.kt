package io.festicore.service.liveupdate

import io.festicore.core.storage.shared.LiveUpdateSettingsStore
import io.festicore.domain.festival.widget.FestivalWidgetRead
import io.festicore.domain.festival.widget.FestivalWidgetUseCase
import io.festicore.service.liveupdate.content.LiveUpdateDecision
import io.festicore.service.liveupdate.content.decideLiveUpdate
import io.festicore.service.liveupdate.content.liveUpdateKey
import io.festicore.service.liveupdate.notification.LiveUpdateSurface
import io.festicore.service.liveupdate.work.LiveUpdateScheduler
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** 설정이 켜져 있을 때만 위젯과 같은 스냅숏으로 알림을 올린다. 모든 갱신은 한 잠금 안에서 지금 값을 다시 읽는다. */
internal class LiveUpdateControllerImpl(
    private val widgetUseCase: FestivalWidgetUseCase,
    private val settings: LiveUpdateSettingsStore,
    private val surface: LiveUpdateSurface,
    private val scheduler: LiveUpdateScheduler,
    private val scope: CoroutineScope,
    private val now: () -> Long = System::currentTimeMillis,
) : LiveUpdateController {
    private val mutex = Mutex()
    private var started = false

    @Synchronized
    override fun start() {
        if (started) return
        started = true
        // 설정 흐름이 지금 값을 먼저 내므로 시작 때 한 번 갱신된다.
        scope.launch { merge(settings.autoStart.map { }, widgetUseCase.changes).collect { safely { refresh() } } }
    }

    override suspend fun refresh() {
        refreshShown()
    }

    override suspend fun refreshShown(): String? = mutex.withLock {
        val autoStart = settings.autoStart.first()
        if (!autoStart) {
            surface.cancel()
            scheduler.cancel()
            return@withLock null
        }
        val read = try {
            widgetUseCase.read()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            FestivalWidgetRead(null, -1, unavailable = true)
        }
        val time = now()
        val decision = decideLiveUpdate(autoStart, surface.notificationsAllowed(), read, settings.dismissedKey(), time)
        when (decision) {
            is LiveUpdateDecision.Show -> surface.post(decision.content)
            is LiveUpdateDecision.End -> surface.cancel()
        }
        scheduler.schedule(decision.nextRefreshAt, time)
        (decision as? LiveUpdateDecision.Show)?.content?.subText?.takeIf { surface.notificationsAllowed() }
    }

    override suspend fun onDismissed(key: String) {
        settings.saveDismissedKey(key)
        refresh()
    }

    override fun shownFestivalName(): String? = surface.shownFestivalName()

    override suspend fun turnOn(): Boolean {
        settings.saveAutoStart(true)
        return refreshShown() != null
    }

    override suspend fun turnOffToday() {
        val snapshot =
            try {
                widgetUseCase.read().snapshot
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
        // 읽지 못하면 오늘 키를 알 수 없어 지금 알림만 내린다.
        if (snapshot == null) {
            surface.cancel()
            return
        }
        onDismissed(liveUpdateKey(snapshot, now()))
    }

    private suspend fun safely(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // 알림 실패가 앱 범위 구독을 끊지 않는다. 다음 변경 · 보정 작업이 다시 시도한다.
        }
    }
}
