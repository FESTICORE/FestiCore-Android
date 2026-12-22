package io.festicore.core.storage.shared

/**
 * 라이브 보드 설정. 마지막으로 고른 축제(iOS `FestivalSelectionStore`)와 팔로우 안내를 숨긴 축제(iOS `FestivalGuideVisibilityStore`).
 * 키 이름은 iOS `UserDefaults` 키와 같다.
 */
interface LiveBoardPreferenceStore {
    suspend fun selectedFestivalId(): String?

    /** 축제 전환 시트에서 사용자가 지운 축제. 다시 고르면([saveSelectedFestivalId]) 빠진다. */
    suspend fun excludedSwitcherFestivalIds(): Set<String>

    suspend fun excludeSwitcherFestival(festivalId: String)

    /** 이 공연의 잠금화면 안내를 아직 보이지 않았으면 true를 돌려주고 보인 것으로 남긴다. */
    suspend fun consumeLockScreenGuide(festivalId: String, setId: String): Boolean

    suspend fun saveSelectedFestivalId(festivalId: String)

    suspend fun isFollowedFlagGuideHidden(festivalId: String): Boolean

    /** 빈 ID는 저장하지 않는다(iOS와 같음). */
    suspend fun hideFollowedFlagGuide(festivalId: String)
}
