package io.festicore.service.analytics.event

/** iOS `AnalyticsFestivalAction`. 축제 탐색 · 준비 흐름의 명시적 사용자 액션. 축제 ID · 검색어는 담지 않는다. */
enum class AnalyticsFestivalAction(val rawValue: String) {
    Selected("festival_selected"),
    SearchSubmitted("search_submitted"),
    Bookmarked("festival_bookmarked"),
    Unbookmarked("festival_unbookmarked"),
    TicketOpened("ticket_opened"),
    LiveBoardOpened("live_board_opened"),
    DirectionsOpened("directions_opened"),
    PrepGuideOpened("prep_guide_opened"),
    LoginCompleted("login_completed"),
}

/** iOS `AnalyticsCrewAction`. 크루 ID · 이름 · 구역 · 초대 코드는 담지 않는다. */
enum class AnalyticsCrewAction(val rawValue: String) {
    Created("created"),
    Joined("joined"),
    Left("left"),
    StatusChanged("status_changed"),
    GatherCreated("gather_created"),
    GatherResponded("gather_responded"),
}

/** iOS `AnalyticsActionResult`. 서버 오류 원문 대신 성공 · 실패만 남긴다. */
enum class AnalyticsActionResult(val rawValue: String) {
    Success("success"),
    Failure("failure"),
}
