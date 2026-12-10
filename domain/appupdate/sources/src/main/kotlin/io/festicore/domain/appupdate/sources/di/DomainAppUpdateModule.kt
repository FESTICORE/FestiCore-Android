package io.festicore.domain.appupdate.sources.di

import io.festicore.domain.appupdate.appupdate.AppUpdateRepository
import io.festicore.domain.appupdate.appupdate.AppUpdateUseCase
import io.festicore.domain.appupdate.sources.appupdate.AppUpdateUseCaseImpl
import io.festicore.domain.appupdate.sources.repository.PlayAppUpdateRepository
import org.koin.dsl.module

val domainAppUpdateModule = module {
    single<AppUpdateRepository> { PlayAppUpdateRepository(get()) }
    factory<AppUpdateUseCase> { AppUpdateUseCaseImpl(get()) }
}
