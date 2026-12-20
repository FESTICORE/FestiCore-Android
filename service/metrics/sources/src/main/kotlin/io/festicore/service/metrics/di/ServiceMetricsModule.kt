package io.festicore.service.metrics.di

import io.festicore.core.storage.shared.LiveBoardPreferenceStore
import io.festicore.service.apiendpoint.metrics.MetricsRequest
import io.festicore.service.device.DeviceInstallationService
import io.festicore.service.metrics.MetricsRecorder
import io.festicore.service.metrics.NetworkMetricsRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.dsl.module

/** 버퍼와 전송 간격을 앱 전체가 하나로 써야 하므로 하나만 둔다. 사용자 식별 없이 기기 ID만 쓰므로 분석 수집 동의와 무관하다. */
val serviceMetricsModule = module {
    single<MetricsRecorder> {
        val request = get<MetricsRequest>()
        NetworkMetricsRecorder(
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
            deviceId = get<DeviceInstallationService>()::installationDeviceId,
            currentFestivalId = get<LiveBoardPreferenceStore>()::selectedFestivalId,
            transport = request::send,
        )
    }
}
