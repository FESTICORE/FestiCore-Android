package io.festicore.service.liveupdate

import io.festicore.domain.festival.entity.FestivalWidgetSnapshot
import java.time.Instant

internal fun time(value: String) = Instant.parse(value).toEpochMilli()

/** 2026-12-12 서울 15:00 개장, 16:00 A(메인) · 17:00 B(메인, 저장) · 19:00–21:00 C(서브, 저장). */
internal fun festivalSnapshot(
    performances: List<FestivalWidgetSnapshot.Performance> = listOf(
        FestivalWidgetSnapshot.Performance("a", "아티스트A", "main", "메인", time("2026-12-12T07:00:00Z"), time("2026-12-12T08:00:00Z")),
        FestivalWidgetSnapshot.Performance(
            "b",
            "아티스트B",
            "main",
            "메인",
            time("2026-12-12T08:00:00Z"),
            time("2026-12-12T09:00:00Z"),
            isSaved = true,
        ),
        FestivalWidgetSnapshot.Performance(
            "c",
            "아티스트C",
            "sub",
            "서브",
            time("2026-12-12T10:00:00Z"),
            time("2026-12-12T12:00:00Z"),
            isSaved = true,
        ),
    ),
    days: List<FestivalWidgetSnapshot.Day> = listOf(FestivalWidgetSnapshot.Day("2026-12-12", time("2026-12-12T06:00:00Z"))),
) = FestivalWidgetSnapshot(
    festivalId = "festival",
    festivalName = "축제",
    packVersion = 1,
    etag = "v1",
    performances = performances,
    days = days,
    pinnedFlagSummary = "호락호락 · 슬램",
    crewSummary = "크루 4명 · 3명 현장",
)
