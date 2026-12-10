package io.festicore.service.liveupdate.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import io.festicore.service.liveupdate.LiveUpdateHost
import java.util.concurrent.TimeUnit
import kotlin.coroutines.cancellation.CancellationException

/** 앱이 꺼져 있을 때의 보정 예약. 정확 알람이 아니라 시스템이 몇 분 늦게 깨울 수 있다. 카운트다운은 시스템이 그려 영향이 작다. */
internal interface LiveUpdateScheduler {
    /** 켜져 있는 동안 주기 보정을 두고, [at]이 있으면 그 경계에 한 번 더 깨운다. */
    fun schedule(at: Long?, now: Long)

    fun cancel()
}

internal class WorkManagerLiveUpdateScheduler(private val context: Context) : LiveUpdateScheduler {
    override fun schedule(at: Long?, now: Long) {
        val workManager = WorkManager.getInstance(context)
        workManager.enqueueUniquePeriodicWork(
            PERIODIC,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<LiveUpdateRefreshWorker>(1, TimeUnit.HOURS).build(),
        )
        if (at == null) {
            workManager.cancelUniqueWork(BOUNDARY)
            return
        }
        // 경계 직후에 읽도록 몇 초 늦춘다. REPLACE는 실행 중인 같은 작업을 멈추지만 갱신은 예약 전에 끝난다.
        val delay = (at - now).coerceAtLeast(0) + BOUNDARY_SLACK_MILLIS
        workManager.enqueueUniqueWork(
            BOUNDARY,
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<LiveUpdateRefreshWorker>().setInitialDelay(delay, TimeUnit.MILLISECONDS).build(),
        )
    }

    override fun cancel() {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(PERIODIC)
        workManager.cancelUniqueWork(BOUNDARY)
    }

    private companion object {
        const val PERIODIC = "festicore-live-update-periodic"
        const val BOUNDARY = "festicore-live-update-boundary"
        const val BOUNDARY_SLACK_MILLIS = 5_000L
    }
}

/** 앱 프로세스를 깨워 [io.festicore.service.liveupdate.LiveUpdateController.refresh]만 부른다. */
class LiveUpdateRefreshWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val controller = (applicationContext as? LiveUpdateHost)?.liveUpdateController ?: return Result.success()
        try {
            controller.refresh()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // 다음 주기 보정이 다시 시도한다.
        }
        return Result.success()
    }
}
