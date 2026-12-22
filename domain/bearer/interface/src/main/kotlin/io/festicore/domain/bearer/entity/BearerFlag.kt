package io.festicore.domain.bearer.entity

import java.time.Instant

/** 기수가 고르는 활동. 서버 값 `slam` · `sing` · `train` · `calm`. iOS `BearerActivity`. */
enum class BearerActivity(val value: String) {
    Slam("slam"),
    Sing("sing"),
    Train("train"),
    Calm("calm"),
    ;

    companion object {
        /** 모르는 값(쉬는 중 `resting` 포함)은 null. */
        fun from(value: String?): BearerActivity? = entries.firstOrNull { it.value == value }
    }
}

/** 깃발 태그. iOS `BearerFlagTag`. */
enum class BearerFlagTag(val value: String) {
    Slam("slam"),
    Sing("sing"),
    Train("train"),
    Calm("calm"),
    Newbie("newbie"),
    ;

    companion object {
        fun from(value: String?): BearerFlagTag? = entries.firstOrNull { it.value == value }
    }
}

/** 깃발 하루 상태. iOS `BearerFlagLifecycle`. */
enum class BearerFlagLifecycle(val value: String) {
    Scheduled("scheduled"),
    Active("active"),
    Resting("resting"),
    Ended("ended"),
    ;

    companion object {
        fun from(value: String?): BearerFlagLifecycle? = entries.firstOrNull { it.value == value }
    }
}

/** 깃발 현재 상태. iOS `BearerFlagStatus`. */
data class BearerFlagStatus(
    val flagId: String,
    val lifecycle: BearerFlagLifecycle,
    val zoneId: String?,
    /** 쉬는 중이면 서버가 `resting`을 보내므로 null이다. */
    val activity: BearerActivity?,
    val updatedAt: Instant,
    /** 마지막으로 바꾼 기수(공동 기수 포함). 관리자 변경 · 변경 전이면 null이다. */
    val updatedBy: BearerCoBearer? = null,
    /** 존 대신 기수가 직접 쓴 위치. 있으면 [zoneId]는 null이다. */
    val zoneLabel: String? = null,
)

/** 기수가 보는 깃발 프로필. 사진 주소는 https 절대 주소이거나 null이다. iOS `BearerFlagProfile`. */
data class BearerFlagProfile(
    val id: String,
    val name: String,
    val photoUrl: String? = null,
    val thumbnailUrl: String? = null,
    val tags: List<BearerFlagTag> = emptyList(),
    val bio: String? = null,
    val followerCount: Int = 0,
    val planVisible: Boolean = true,
    val plan: List<String> = emptyList(),
    val homeZoneId: String? = null,
    /** 여러 페스티벌의 같은 깃발 묶음. 아직 배포 전 서버는 주지 않는다. */
    val groupId: String? = null,
    /** 묶음 전체에서 중복 없는 팔로워 수 */
    val groupFollowerCount: Int? = null,
    val festivals: List<BearerFlagFestival> = emptyList(),
)

/** 공동 기수. iOS `BearerCoBearer`. */
data class BearerCoBearer(
    val userId: String,
    val nickname: String,
)

/** 기수 보드(`GET flags/{id}/bearer`). iOS `BearerBoard`. */
data class BearerBoard(
    val profile: BearerFlagProfile,
    val status: BearerFlagStatus,
    val followerCount: Int,
    val coBearers: List<BearerCoBearer> = emptyList(),
    val hidden: Boolean = false,
    val restartUsedToday: Boolean = false,
    /** 깃발을 내린 상태에서 서버가 주는 마지막 위치 */
    val lastPlace: BearerLastPlace? = null,
)

data class BearerLastPlace(
    val zoneId: String?,
    val zoneLabel: String?,
)

/** 기기에 남긴 마지막 보드 응답. 오프라인에서 처음 열 때만 쓴다. */
data class BearerCachedBoard(
    val board: BearerBoard,
    val savedAt: Instant,
)
