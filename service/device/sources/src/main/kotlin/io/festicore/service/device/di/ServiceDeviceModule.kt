package io.festicore.service.device.di

import android.content.Context
import io.festicore.domain.auth.auth.CurrentUserProvider
import io.festicore.service.auth.AuthSession
import io.festicore.service.device.DeviceAccountBindingService
import io.festicore.service.device.DeviceInstallationService
import io.festicore.service.device.DeviceInstallationServiceImpl
import io.festicore.service.device.DeviceNotificationSettingsService
import io.festicore.service.device.DeviceNotificationSettingsServiceImpl
import io.festicore.service.device.DevicePushService
import io.festicore.service.device.DeviceUserSession
import io.festicore.service.device.deviceRegistrationMetadata
import io.festicore.service.device.push.FirebaseDevicePushService
import org.koin.dsl.module

val serviceDeviceModule = module {
    single {
        val context = get<Context>()
        val session = get<AuthSession>()
        val currentUser = get<CurrentUserProvider>()
        DeviceNotificationSettingsServiceImpl(
            request = get(),
            installation = get(),
            storage = get(),
            // iOS `DeviceUserSession`: 현재 세션 ID와 확인한 사용자 ID가 모두 있을 때만 로그인으로 본다.
            userSession = {
                val sessionId = session.currentSessionId()
                val userId = currentUser.currentUserId.value
                if (sessionId != null && userId != null) DeviceUserSession(sessionId, userId) else null
            },
        ) { deviceRegistrationMetadata(context) }
    }
    single<DeviceNotificationSettingsService> { get<DeviceNotificationSettingsServiceImpl>() }
    single<DeviceAccountBindingService> { get<DeviceNotificationSettingsServiceImpl>() }
    single<DevicePushService> { FirebaseDevicePushService(get(), get()) }
    single<DeviceInstallationService> { DeviceInstallationServiceImpl(get()) }
}
