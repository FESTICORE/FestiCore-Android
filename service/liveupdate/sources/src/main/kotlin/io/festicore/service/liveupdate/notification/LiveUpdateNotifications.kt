package io.festicore.service.liveupdate.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import io.festicore.core.utility.deeplink.FestiCoreDeeplink
import io.festicore.service.liveupdate.content.LiveUpdateContent
import io.festicore.service.liveupdate.sources.R

/** 알림을 올리고 내리는 면. 컨트롤러 테스트에서 가짜로 바꾼다. */
internal interface LiveUpdateSurface {
    fun notificationsAllowed(): Boolean

    fun post(content: LiveUpdateContent)

    fun cancel()

    /** 알림 창에 지금 떠 있는 Live Update의 페스티벌 이름. 없으면 null. */
    fun shownFestivalName(): String?
}

/**
 * Live Update 알림. Android 16(API 36) 이상은 승격 조건(ongoing · contentTitle · RemoteViews 없음 · colorized 아님 ·
 * IMPORTANCE_MIN 아닌 채널 · `setRequestPromotedOngoing`)을 모두 갖춰 잠금화면 상단 · 상태바 칩에 뜬다.
 * 그 아래 버전은 같은 내용의 일반 ongoing 알림이다.
 */
internal object LiveUpdateNotifications {
    const val CHANNEL_ID = "festicore_live_update"
    const val NOTIFICATION_ID = 0x4C495645

    /** 갱신마다 소리 · 진동이 나지 않는 기본 중요도 채널. 승격은 IMPORTANCE_MIN을 허용하지 않는다. */
    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(CHANNEL_ID, "잠금화면 실시간 정보", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "축제 당일 지금 무대와 다음 내 일정을 잠금화면에 보여요."
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    fun build(
        context: Context,
        content: LiveUpdateContent,
        contentIntent: PendingIntent?,
        deleteIntent: PendingIntent?,
    ): Notification {
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_festicore_live)
            .setContentTitle(content.title)
            .setContentText(content.text)
            .setSubText(content.subText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content.lines.joinToString("\n")))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setColorized(false)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setContentIntent(contentIntent)
            .setDeleteIntent(deleteIntent)
        if (content.countdownTo != null) {
            // 남은 시간은 시스템이 그린다. 분마다 갱신하지 않는다.
            builder.setWhen(content.countdownTo).setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(true)
        } else {
            builder.setShowWhen(false)
        }
        content.shortCriticalText?.let(builder::setShortCriticalText)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) builder.setRequestPromotedOngoing(true)
        return builder.build()
    }
}

internal class NotificationLiveUpdateSurface(private val context: Context) : LiveUpdateSurface {
    override fun notificationsAllowed(): Boolean {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        return granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    @android.annotation.SuppressLint("MissingPermission")
    override fun post(content: LiveUpdateContent) {
        if (!notificationsAllowed()) return
        LiveUpdateNotifications.ensureChannel(context)
        val open = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse(FestiCoreDeeplink.Festival(content.festivalId).encoded)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentIntent = open?.let {
            PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
        val deleteIntent = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, LiveUpdateDismissReceiver::class.java).putExtra(LiveUpdateDismissReceiver.EXTRA_KEY, content.key),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = LiveUpdateNotifications.build(context, content, contentIntent, deleteIntent)
        NotificationManagerCompat.from(context).notify(LiveUpdateNotifications.NOTIFICATION_ID, notification)
    }

    override fun cancel() {
        NotificationManagerCompat.from(context).cancel(LiveUpdateNotifications.NOTIFICATION_ID)
    }

    override fun shownFestivalName(): String? = NotificationManagerCompat.from(context)
        .activeNotifications
        .firstOrNull { it.id == LiveUpdateNotifications.NOTIFICATION_ID }
        ?.let { it.notification.extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString().orEmpty() }
}
