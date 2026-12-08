package io.festicore.core.storage.shared

/**
 * 계정별 예매(북마크) 축제 ID. iOS `FestivalBookedStore`(+Live)의 계정 저장 부분.
 * [userId]가 비면 읽으면 빈 집합, 저장하면 무시한다. Android에는 계정 이전 기록(legacy)이 없어 이전 처리는 두지 않는다.
 */
interface BookedFestivalStore {
    suspend fun load(userId: String): Set<String>

    /** 읽기 · 바꾸기 · 쓰기를 한 트랜잭션으로 하고 바뀐 집합을 돌려준다. [userId]가 비면 저장하지 않고 빈 집합을 돌려준다. */
    suspend fun update(userId: String, transform: (Set<String>) -> Set<String>): Set<String>
}
