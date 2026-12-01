package io.festicore.domain.festival.flagdetail

import io.festicore.domain.festival.entity.FestivalFlagDetail
import io.festicore.domain.festival.entity.FestivalFlagDetailError
import io.festicore.domain.festival.entity.FestivalFlagFollowError
import io.festicore.domain.festival.entity.FestivalFlagFollowResult
import io.festicore.domain.festival.entity.FestivalFlagPinError
import io.festicore.domain.festival.entity.FestivalFlagReportError
import io.festicore.domain.festival.entity.FestivalFlagReportReason
import io.festicore.domain.festival.liveboard.FestivalLiveBoardUseCase

/** 깃발 상세 화면의 조회 · 신고 · 대표 깃발. iOS `FestivalFlagDetailUseCaseInterface`. 대표 깃발은 라이브 액티비티 단계 전까지 화면에서 부르지 않는다. */
interface FestivalFlagDetailUseCase {
    /** 실패는 [FestivalFlagDetailError]. */
    suspend fun detail(flagId: String): FestivalFlagDetail

    /** 실패는 [FestivalFlagReportError]. */
    suspend fun report(flagId: String, reason: FestivalFlagReportReason)

    suspend fun block(flagId: String): Set<String>

    /** 실패는 [FestivalFlagPinError]. */
    suspend fun setPinnedFlag(flagId: String?): String?
}

/** 깃발 팔로우 · 언팔로우. 실패는 [FestivalFlagFollowError]. iOS `FestivalFlagUseCaseInterface.setFollowing`(라이브 보드는 [FestivalLiveBoardUseCase]). */
interface FestivalFlagUseCase {
    suspend fun setFollowing(following: Boolean, flagId: String): FestivalFlagFollowResult
}
