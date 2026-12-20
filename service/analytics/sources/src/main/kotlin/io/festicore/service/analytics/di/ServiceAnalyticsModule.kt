package io.festicore.service.analytics.di

import android.content.Context
import android.os.Build
import io.festicore.service.analytics.configuration.FestiCoreAnalyticsConfiguration
import io.festicore.service.analytics.configuration.MixpanelConfiguration
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import io.festicore.service.analytics.usecase.AnalyticsUseCaseImpl
import io.festicore.service.analytics.usecase.SentryApiClient
import io.festicore.service.analytics.usecase.baseSuperProperties
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

/** Mixpanel은 `FestiCoreApplication`이 [io.festicore.service.analytics.configuration.FestiCoreAnalyticsConfiguration]으로 먼저 시작한다. */
val serviceAnalyticsModule: Module = module {
    single<AnalyticsUseCase> {
        AnalyticsUseCaseImpl(
            mixpanel = { MixpanelConfiguration.mainInstance },
            baseSuperProperties = androidContext().appBaseSuperProperties(FestiCoreAnalyticsConfiguration.environment),
            sentry = SentryApiClient(),
            firebase = { FestiCoreAnalyticsConfiguration.firebase },
            collectionEnabled = { FestiCoreAnalyticsConfiguration.collectionEnabled },
            updateCollection = FestiCoreAnalyticsConfiguration::setCollectionEnabled,
            metrics = get(),
        )
    }
}

/** iOS `CFBundleShortVersionString` · `CFBundleVersion` · `FestiCoreEnvironment` 자리. 버전을 읽지 못하면 빈 값(iOS와 같음). */
private fun Context.appBaseSuperProperties(environment: String): Map<String, Any> {
    val info = runCatching { packageManager.getPackageInfo(packageName, 0) }.getOrNull()
    val build =
        when {
            info == null -> ""

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> info.longVersionCode.toString()

            else ->
                @Suppress("DEPRECATION")
                info.versionCode.toString()
        }
    return baseSuperProperties(appVersion = info?.versionName.orEmpty(), build = build, environment = environment)
}
