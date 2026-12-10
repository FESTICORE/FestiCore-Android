package io.festicore.service.liveupdate.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.festicore.service.liveupdate.LiveUpdateHost
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** 사용자가 Live Update를 지웠다(Android 14+는 ongoing도 지울 수 있다). 앱이 `cancel`한 경우에는 불리지 않는다. */
class LiveUpdateDismissReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val key = intent.getStringExtra(EXTRA_KEY) ?: return
        val controller = (context.applicationContext as? LiveUpdateHost)?.liveUpdateController ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                controller.onDismissed(key)
            } finally {
                pending.finish()
            }
        }
    }

    internal companion object {
        const val EXTRA_KEY = "io.festicore.liveupdate.KEY"
    }
}
