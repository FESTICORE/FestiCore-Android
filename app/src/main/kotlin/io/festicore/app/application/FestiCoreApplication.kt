package io.festicore.app.application

import android.app.Application
import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import io.festicore.app.BuildConfig
import io.festicore.app.MainActivity
import io.festicore.app.di.appModules
import io.festicore.core.logger.FestiCoreLogger
import io.festicore.core.utility.deeplink.FestiCoreDeeplink
import io.festicore.feature.festival.widget.FestivalWidgetHost
import io.festicore.feature.festival.widget.FestivalWidgetUpdater
import io.festicore.service.analytics.configuration.FestiCoreAnalyticsConfiguration
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import io.festicore.service.config.FirebaseConfiguration
import io.festicore.service.config.FirebaseValues
import io.festicore.service.device.DevicePushService
import io.festicore.service.liveupdate.LiveUpdateController
import io.festicore.service.liveupdate.LiveUpdateHost
import io.festicore.service.metrics.MetricsRecorder
import io.festicore.ui.sharedui.remoteimage.installFestiCoreImageLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class FestiCoreApplication :
    Application(),
    FestivalWidgetHost,
    LiveUpdateHost {
    override val festivalWidgetUpdater: FestivalWidgetUpdater by lazy { get() }
    override val liveUpdateController: LiveUpdateController by lazy { get() }
    override fun widgetOpenIntent(festivalId: String?): PendingIntent {
        val destination = festivalId?.let { FestiCoreDeeplink.Festival(it) } ?: FestiCoreDeeplink.FestivalList
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(destination.encoded))
            .setClass(this, MainActivity::class.java)
            .setPackage(packageName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    /** 화면이 모두 가려지면(앱 백그라운드 진입) 멈추기 전에 쌓인 운영 지표를 보낸다. */
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level == TRIM_MEMORY_UI_HIDDEN) {
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch { runCatching { get<MetricsRecorder>().flush() } }
        }
    }

    override fun onCreate() {
        super.onCreate()
        FestiCoreLogger.minimumLevel = FestiCoreAnalyticsConfiguration.minimumLogLevel(BuildConfig.DEBUG, BuildConfig.IS_STAGE)
        // iOS AppDelegate+Configuration 순서: Firebase → 분석 → 공통 슈퍼 프로퍼티
        runCatching {
            FirebaseConfiguration.configure(
                this,
                FirebaseValues(
                    apiKey = BuildConfig.FIREBASE_API_KEY,
                    appId = BuildConfig.FIREBASE_APP_ID,
                    projectId = BuildConfig.FIREBASE_PROJECT_ID,
                    senderId = BuildConfig.FIREBASE_SENDER_ID,
                ),
            )
        }
        installFestiCoreImageLoader(this)
        startKoin {
            androidContext(this@FestiCoreApplication)
            modules(appModules)
        }
        FestiCoreAnalyticsConfiguration.configure(
            context = this,
            mixpanelToken = BuildConfig.MIXPANEL_TOKEN,
            sentryDsn = BuildConfig.SENTRY_DSN,
            isDebug = BuildConfig.DEBUG,
            isStage = BuildConfig.IS_STAGE,
            versionName = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE,
            consentStore = get(),
        )
        // iOS는 분석 설정 직후 부른다. Android는 AnalyticsUseCase가 Koin에 있어 Koin 시작 뒤에 부른다. 토큰이 없으면 아무것도 하지 않는다.
        get<AnalyticsUseCase>().registerBaseProperties()
        festivalWidgetUpdater.start()
        // 잠금화면 Live Update: 설정이 켜져 있을 때만 위젯과 같은 변경 흐름으로 올리고 내린다.
        liveUpdateController.start()
        // iOS AppDelegate+Push: 시작할 때 푸시 토큰으로 기기를 등록한다. Firebase가 꺼져 있거나 실패해도 앱 시작은 막지 않는다.
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching { get<DevicePushService>().registerCurrentToken() }
        }
    }
}
