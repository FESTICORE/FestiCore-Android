package io.festicore.service.device.push

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import io.festicore.service.device.DeviceNotificationSettingsServiceImpl
import io.festicore.service.device.DevicePushService
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/** FCM 토큰을 기기 등록에 싣는다. Firebase를 켜지 않았으면(`service/config`가 초기화 안 함) 아무것도 하지 않는다. */
internal class FirebaseDevicePushService(
    private val context: Context,
    private val registration: DeviceNotificationSettingsServiceImpl,
) : DevicePushService {
    override suspend fun registerCurrentToken() {
        if (FirebaseApp.getApps(context).isEmpty()) return
        val token =
            suspendCancellableCoroutine { continuation ->
                FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        continuation.resume(task.result)
                    } else {
                        continuation.resumeWithException(task.exception ?: IllegalStateException())
                    }
                }
            }
        registerToken(token)
    }

    override suspend fun registerToken(token: String) {
        registration.updatePushToken(token)
    }
}
