package io.festicore.service.device.push

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import io.festicore.service.device.sources.R

/**
 * 푸시를 시스템 알림으로 띄운다. 누르면 앱 시작 화면을 열고 data(`deeplink` · `route` · `flagId` · `festivalId`)를
 * 인텐트 extra로 넘긴다. 앱의 `MainActivity`가 그 extra로 딥링크를 연다(iOS `handlePushPayload`).
 */
object PushNotifications {
    const val CHANNEL_ID = "festicore_default"

    /** 알림 채널을 만든다(같은 ID면 다시 만들어도 바뀌지 않는다). */
    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "알림", NotificationManager.IMPORTANCE_HIGH))
    }

    fun show(
        context: Context,
        title: String?,
        body: String?,
        data: Map<String, String>,
        id: String?,
    ) {
        if (title.isNullOrBlank() && body.isNullOrBlank()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ensureChannel(context)
        val launch =
            context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                data.forEach { (key, value) -> putExtra(key, value) }
            } ?: return
        val requestCode = (id ?: data.toString()).hashCode()
        val pending = PendingIntent.getActivity(
            context,
            requestCode,
            launch,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification =
            NotificationCompat
                .Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_festicore)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pending)
                .build()
        NotificationManagerCompat.from(context).notify(requestCode, notification)
    }
}
