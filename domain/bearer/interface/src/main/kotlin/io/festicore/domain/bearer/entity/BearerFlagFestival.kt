package io.festicore.domain.bearer.entity

import java.time.LocalDate
import java.time.format.DateTimeParseException

/** 한 깃발(groupId)이 참여하는 페스티벌 한 곳. 페스티벌마다 깃발 행(flagId)이 따로 있다. */
data class BearerFlagFestival(
    val festivalId: String,
    val flagId: String,
    val name: String,
    /** `yyyy-MM-dd`. 서버에 없으면 null */
    val startDate: String? = null,
    val endDate: String? = null,
) {
    /** "원더리벳 2026 · 11/20–22" 뒤에 오늘 진행 중이면 "오늘", 끝났으면 "지난 페스티벌"을 붙인다([today]를 줄 때만). */
    fun displayTitle(today: LocalDate? = null): String {
        val start = parse(startDate)
        val end = parse(endDate) ?: start
        val dates =
            when {
                start == null || end == null -> null
                start == end -> "${start.monthValue}/${start.dayOfMonth}"
                start.month == end.month -> "${start.monthValue}/${start.dayOfMonth}–${end.dayOfMonth}"
                else -> "${start.monthValue}/${start.dayOfMonth}–${end.monthValue}/${end.dayOfMonth}"
            }
        val whenText =
            when {
                today == null || start == null || end == null -> null
                end.isBefore(today) -> "지난 페스티벌"
                !start.isAfter(today) -> "오늘"
                else -> null
            }
        return listOfNotNull(name, dates, whenText).joinToString(" · ")
    }

    private fun parse(value: String?): LocalDate? = try {
        value?.let(LocalDate::parse)
    } catch (_: DateTimeParseException) {
        null
    }
}
