package io.festicore.domain.appupdate.appupdate

import io.festicore.domain.appupdate.entity.AppUpdateInfo

/** 앱 시작 때 선택 업데이트 안내를 띄울지 정한다. iOS `AppUpdateUseCaseInterface`. */
interface AppUpdateUseCase {
    /** 새 버전이 있으면 안내 정보, 없거나 확인에 실패하면 `null`. 앱 사용을 막지 않는다. */
    suspend fun checkForUpdate(): AppUpdateInfo?
}
