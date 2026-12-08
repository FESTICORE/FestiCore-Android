package io.festicore.domain.festival.library

/**
 * 계정별 예매 축제와 최근 검색어. [userId]가 null이면 비로그인 기록이다. iOS `FestivalLibraryUseCaseInterface`.
 */
interface FestivalLibraryUseCase {
    /** 계정이 예매(북마크)한 축제 ID. [userId]가 비면 빈 집합이다. */
    suspend fun bookedFestivalIds(userId: String): Set<String>

    /** [festivalId]의 예매 여부를 [booked]로 저장하고 바뀐 집합을 돌려준다(iOS `SessionCoordinator.resolvePendingBookmark`의 저장). */
    suspend fun setBooked(
        festivalId: String,
        booked: Boolean,
        userId: String,
    ): Set<String>

    /** 기기에 저장된 최근 검색어. 최신이 앞이다. */
    suspend fun recentSearches(userId: String?): List<String>

    /** 검색어를 맨 앞에 넣고 바뀐 목록을 돌려준다. 공백뿐이면 저장하지 않는다. */
    suspend fun addRecentSearch(query: String, userId: String?): List<String>

    /** 검색어를 지우고 바뀐 목록을 돌려준다. */
    suspend fun removeRecentSearch(query: String, userId: String?): List<String>

    /** 최근 검색어를 모두 지운다. */
    suspend fun clearRecentSearches(userId: String?)
}
