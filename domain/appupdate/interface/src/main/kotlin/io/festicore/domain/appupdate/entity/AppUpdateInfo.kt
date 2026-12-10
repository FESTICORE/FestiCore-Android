package io.festicore.domain.appupdate.entity

/**
 * 스토어에 더 새 버전이 있다는 안내 정보. iOS `AppUpdateInfo`.
 * Play는 버전 이름을 주지 않아 [displayVersion]이 없을 수 있다.
 */
data class AppUpdateInfo(
    val displayVersion: String?,
    val storeUrl: String,
)
