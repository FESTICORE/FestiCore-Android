package io.festicore.domain.appupdate.sources.appupdate

import io.festicore.core.logger.FestiCoreLogCategory
import io.festicore.core.logger.FestiCoreLogger
import io.festicore.domain.appupdate.appupdate.AppUpdateRepository
import io.festicore.domain.appupdate.appupdate.AppUpdateUseCase
import io.festicore.domain.appupdate.entity.AppUpdateInfo
import kotlinx.coroutines.CancellationException

/** iOS `AppUpdateUseCaseImpl`. 확인에 실패해도 앱 사용을 막지 않도록 `null`을 돌려준다. */
internal class AppUpdateUseCaseImpl(private val repository: AppUpdateRepository) : AppUpdateUseCase {
    override suspend fun checkForUpdate(): AppUpdateInfo? = try {
        repository.latestUpdate()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FestiCoreLogger.error("[Splash] 앱 업데이트 확인 실패: ${e::class.simpleName}", FestiCoreLogCategory.APP)
        null
    }
}
