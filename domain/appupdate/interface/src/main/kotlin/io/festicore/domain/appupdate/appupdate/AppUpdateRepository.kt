package io.festicore.domain.appupdate.appupdate

import io.festicore.domain.appupdate.entity.AppUpdateInfo

/** 스토어의 새 버전을 확인한다. iOS `AppUpdateRepositoryInterface`. */
interface AppUpdateRepository {
    /** 새 버전이 있으면 안내 정보, 없거나 확인할 수 없으면 `null`. */
    suspend fun latestUpdate(): AppUpdateInfo?
}
