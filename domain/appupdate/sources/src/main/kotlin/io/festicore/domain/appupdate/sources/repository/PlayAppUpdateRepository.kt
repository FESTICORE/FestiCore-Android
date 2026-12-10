package io.festicore.domain.appupdate.sources.repository

import android.content.Context
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.UpdateAvailability
import io.festicore.domain.appupdate.appupdate.AppUpdateRepository
import io.festicore.domain.appupdate.entity.AppUpdateInfo
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Play In-App Updates로 새 버전을 확인한다(iOS는 iTunes Lookup). Play에서 설치하지 않은 빌드는 확인에 실패해 `null`이다.
 * 확인이 늦어도 스플래시를 오래 붙잡지 않도록 5초에서 끊는다.
 */
internal class PlayAppUpdateRepository(private val context: Context) : AppUpdateRepository {
    override suspend fun latestUpdate(): AppUpdateInfo? = withTimeoutOrNull(5.seconds) {
        val manager = AppUpdateManagerFactory.create(context)
        val availability =
            suspendCancellableCoroutine { continuation ->
                manager.appUpdateInfo
                    .addOnSuccessListener { continuation.resume(it.updateAvailability()) }
                    .addOnFailureListener { continuation.resume(UpdateAvailability.UNKNOWN) }
            }
        appUpdateInfo(availability, context.packageName)
    }
}

/** 새 버전이 있을 때만 안내 정보를 만든다. Play는 버전 이름을 주지 않아 버전 문구는 비운다. */
internal fun appUpdateInfo(availability: Int, packageName: String): AppUpdateInfo? =
    if (availability == UpdateAvailability.UPDATE_AVAILABLE) {
        AppUpdateInfo(displayVersion = null, storeUrl = playStoreUrl(packageName))
    } else {
        null
    }

internal fun playStoreUrl(packageName: String): String = "https://play.google.com/store/apps/details?id=$packageName"
