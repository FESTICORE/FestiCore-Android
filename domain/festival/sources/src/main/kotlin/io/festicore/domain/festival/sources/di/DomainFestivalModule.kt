package io.festicore.domain.festival.sources.di

import android.content.Context
import io.festicore.core.storage.shared.LiveBoardPreferenceStore
import io.festicore.domain.auth.auth.CurrentUserProvider
import io.festicore.domain.festival.catalog.FestivalCatalogRepository
import io.festicore.domain.festival.catalog.FestivalCatalogUseCase
import io.festicore.domain.festival.crew.FestivalCrewRepository
import io.festicore.domain.festival.crew.FestivalCrewUseCase
import io.festicore.domain.festival.flagdetail.FestivalFlagDetailRepository
import io.festicore.domain.festival.flagdetail.FestivalFlagDetailUseCase
import io.festicore.domain.festival.flagdetail.FestivalFlagRepository
import io.festicore.domain.festival.flagdetail.FestivalFlagUseCase
import io.festicore.domain.festival.library.FestivalLibraryUseCase
import io.festicore.domain.festival.liveboard.FestivalLiveBoardPreferenceUseCase
import io.festicore.domain.festival.liveboard.FestivalLiveBoardRepository
import io.festicore.domain.festival.liveboard.FestivalLiveBoardUseCase
import io.festicore.domain.festival.moderation.FestivalModerationUseCase
import io.festicore.domain.festival.notificationsettings.FestivalNotificationSettingsUseCase
import io.festicore.domain.festival.pack.FestivalPackRepository
import io.festicore.domain.festival.pack.FestivalPackUseCase
import io.festicore.domain.festival.packdetail.FestivalPackChangesRepository
import io.festicore.domain.festival.packdetail.FestivalPackDetailUseCase
import io.festicore.domain.festival.receivedpack.FestivalReceivedPackUseCase
import io.festicore.domain.festival.receivedpack.FestivalWiFiStatus
import io.festicore.domain.festival.schedule.FestivalScheduleRepository
import io.festicore.domain.festival.schedule.FestivalScheduleUseCase
import io.festicore.domain.festival.selection.FestivalBoardSelectionUseCase
import io.festicore.domain.festival.sources.catalog.FestivalCatalogUseCaseImpl
import io.festicore.domain.festival.sources.crew.FestivalCrewUseCaseImpl
import io.festicore.domain.festival.sources.flag.FestivalFlagDetailUseCaseImpl
import io.festicore.domain.festival.sources.flag.FestivalFlagUseCaseImpl
import io.festicore.domain.festival.sources.library.FestivalLibraryUseCaseImpl
import io.festicore.domain.festival.sources.liveboard.FestivalLiveBoardPreferenceUseCaseImpl
import io.festicore.domain.festival.sources.liveboard.FestivalLiveBoardUseCaseImpl
import io.festicore.domain.festival.sources.moderation.FestivalModerationUseCaseImpl
import io.festicore.domain.festival.sources.notificationsettings.FestivalNotificationSettingsUseCaseImpl
import io.festicore.domain.festival.sources.pack.FestivalPackUseCaseImpl
import io.festicore.domain.festival.sources.packdetail.FestivalPackDetailUseCaseImpl
import io.festicore.domain.festival.sources.receivedpack.ConnectivityFestivalWiFiStatus
import io.festicore.domain.festival.sources.receivedpack.FestivalReceivedPackUseCaseImpl
import io.festicore.domain.festival.sources.repository.FestivalCatalogRepositoryImpl
import io.festicore.domain.festival.sources.repository.FestivalCrewRepositoryImpl
import io.festicore.domain.festival.sources.repository.FestivalFlagDetailRepositoryImpl
import io.festicore.domain.festival.sources.repository.FestivalFlagRepositoryImpl
import io.festicore.domain.festival.sources.repository.FestivalLiveBoardRepositoryImpl
import io.festicore.domain.festival.sources.repository.FestivalPackChangesRepositoryImpl
import io.festicore.domain.festival.sources.repository.FestivalPackRepositoryImpl
import io.festicore.domain.festival.sources.repository.FestivalScheduleRepositoryImpl
import io.festicore.domain.festival.sources.repository.FestivalZoneMapRepositoryImpl
import io.festicore.domain.festival.sources.repository.FlagBlockStore
import io.festicore.domain.festival.sources.schedule.FestivalScheduleSavedEvents
import io.festicore.domain.festival.sources.schedule.FestivalScheduleUseCaseImpl
import io.festicore.domain.festival.sources.selection.FestivalBoardSelectionStore
import io.festicore.domain.festival.sources.widget.FestivalWidgetRepository
import io.festicore.domain.festival.sources.widget.readWidgetPack
import io.festicore.domain.festival.sources.zonemap.FestivalZoneMapUseCaseImpl
import io.festicore.domain.festival.widget.FestivalWidgetUseCase
import io.festicore.domain.festival.zonemap.FestivalZoneMapRepository
import io.festicore.domain.festival.zonemap.FestivalZoneMapUseCase
import io.festicore.service.apiendpoint.crew.CrewRequest
import io.festicore.service.apiendpoint.flag.FlagRequest
import io.festicore.service.auth.AuthSession
import io.festicore.service.pack.PackSyncService
import org.koin.dsl.module

val domainFestivalModule = module {
    single<FestivalNotificationSettingsUseCase> { FestivalNotificationSettingsUseCaseImpl(get()) }
    single {
        val preferences = get<LiveBoardPreferenceStore>()
        val session = get<AuthSession>()
        val packs = get<PackSyncService>()
        FestivalWidgetRepository(get(), preferences::selectedFestivalId, session::currentSessionId, session::sessionIdentities) { id ->
            packs.cachedPack(id)?.let(::readWidgetPack)
        }
    }
    single<FestivalWidgetUseCase> { get<FestivalWidgetRepository>() }
    single<FestivalCatalogRepository> { FestivalCatalogRepositoryImpl(get()) }
    factory<FestivalCatalogUseCase> { FestivalCatalogUseCaseImpl(get()) }
    factory<FestivalLibraryUseCase> { FestivalLibraryUseCaseImpl(get(), get()) }
    single { FlagBlockStore(get(), get<AuthSession>()::currentSessionId) }
    single<FestivalModerationUseCase> { FestivalModerationUseCaseImpl(get(), get(), get(), get<AuthSession>()::currentSessionId) }
    single<FestivalLiveBoardRepository> { FestivalLiveBoardRepositoryImpl(get(), get(), get(), get(), get()) }
    factory<FestivalLiveBoardUseCase> { FestivalLiveBoardUseCaseImpl(get()) }
    factory<FestivalLiveBoardPreferenceUseCase> { FestivalLiveBoardPreferenceUseCaseImpl(get(), get()) }
    // 목록 · 보드가 같은 팩 상태를 보도록 하나만 둔다(설계 D1).
    single<FestivalPackRepository> { FestivalPackRepositoryImpl(get(), get(), get()) }
    factory<FestivalPackUseCase> { FestivalPackUseCaseImpl(get(), get()) }
    single<FestivalWiFiStatus> { ConnectivityFestivalWiFiStatus(get<Context>()) }
    factory<FestivalReceivedPackUseCase> { FestivalReceivedPackUseCaseImpl(get(), get(), get(), get()) }
    single<FestivalPackChangesRepository> { FestivalPackChangesRepositoryImpl(get()) }
    factory<FestivalPackDetailUseCase> { FestivalPackDetailUseCaseImpl(get(), get(), get(), get(), get()) }
    single<FestivalZoneMapRepository> { FestivalZoneMapRepositoryImpl(get()) }
    factory<FestivalZoneMapUseCase> { FestivalZoneMapUseCaseImpl(get(), get()) }
    single<FestivalScheduleRepository> { FestivalScheduleRepositoryImpl(get(), get()) }
    // 저장 알림 · 보드 선택은 타임테이블 · 보드가 함께 보도록 하나만 둔다(설계 T1 · T2).
    single { FestivalScheduleSavedEvents() }
    factory<FestivalScheduleUseCase> { FestivalScheduleUseCaseImpl(get(), get()) }
    single<FestivalBoardSelectionUseCase> { FestivalBoardSelectionStore() }
    single<FestivalFlagDetailRepository> {
        FestivalFlagDetailRepositoryImpl(
            api = get<FlagRequest>(),
            catalogService = get(),
            currentSessionId = get<AuthSession>()::currentSessionId,
            widget = get(),
            blocks = get(),
        )
    }
    factory<FestivalFlagDetailUseCase> { FestivalFlagDetailUseCaseImpl(get()) }
    single<FestivalFlagRepository> { FestivalFlagRepositoryImpl(get()) }
    factory<FestivalFlagUseCase> { FestivalFlagUseCaseImpl(get()) }
    single<FestivalCrewRepository> {
        val currentUser = get<CurrentUserProvider>()
        FestivalCrewRepositoryImpl(
            api = get<CrewRequest>(),
            currentSessionId = get<AuthSession>()::currentSessionId,
            widget = get(),
        ) { currentUser.currentUserId.value }
    }
    factory<FestivalCrewUseCase> { FestivalCrewUseCaseImpl(get()) }
}
