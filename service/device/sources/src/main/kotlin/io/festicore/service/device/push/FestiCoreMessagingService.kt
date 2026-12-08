package io.festicore.service.device.push

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import io.festicore.service.device.DevicePushService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * FCM 수신(iOS `AppDelegate+Push`). 토큰이 바뀌면 기기 등록을 다시 하고, 받은 메시지는 앱이 보고 있어도 알림으로 띄운다
 * (iOS 포그라운드 `[.banner, .list, .sound]`). 문구는 서버가 보낸 값을 그대로 쓴다.
 */
class FestiCoreMessagingService :
    FirebaseMessagingService(),
    KoinComponent {
    private val push: DevicePushService by inject()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        scope.launch { runCatching { push.registerToken(token) } }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        PushNotifications.show(
            context = this,
            title = message.notification?.title ?: message.data["title"],
            body = message.notification?.body ?: message.data["body"],
            data = message.data,
            id = message.messageId,
        )
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
