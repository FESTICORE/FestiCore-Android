package io.festicore.service.liveupdate.di

import io.festicore.service.liveupdate.LiveUpdateController
import io.festicore.service.liveupdate.LiveUpdateControllerImpl
import io.festicore.service.liveupdate.notification.NotificationLiveUpdateSurface
import io.festicore.service.liveupdate.work.WorkManagerLiveUpdateScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val serviceLiveUpdateModule = module {
    single<LiveUpdateController> {
        LiveUpdateControllerImpl(
            widgetUseCase = get(),
            settings = get(),
            surface = NotificationLiveUpdateSurface(androidContext()),
            scheduler = WorkManagerLiveUpdateScheduler(androidContext()),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
        )
    }
}
