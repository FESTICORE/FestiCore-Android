package io.festicore.service.liveupdate.content

import io.festicore.domain.festival.entity.FestivalWidgetSnapshot
import io.festicore.domain.festival.widget.FestivalWidgetRead
import io.festicore.domain.festival.widget.WidgetPhase
import io.festicore.domain.festival.widget.presentWidget
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 알림 한 장에 넣을 문구. iOS `FestiCoreFestivalActivityWidget` 잠금화면 카드를 알림 템플릿으로 옮긴 것이다.
 *
 * @param key `축제 ID@서울 날짜`. 사용자가 지우면 이 키로 같은 날 재게시를 막는다.
 * @param title iOS 헤드라인(지금 공연 · `15:00 개장` · `귀가 준비!`).
 * @param text 접힌 알림 한 줄(공연 시각 · 무대, 귀가 교통).
 * @param subText 헤더의 축제 이름(iOS eyebrow).
 * @param lines 펼친 알림 줄(BigTextStyle). 다음 내 일정 · 깃발 · 크루.
 * @param countdownTo 다음 내 일정 시작 시각. 시스템 카운트다운 크로노미터 · 상태바 칩에 쓴다.
 * @param shortCriticalText 카운트다운이 없을 때 상태바 칩 문구(7자 미만, iOS `shortStatusText`).
 */
internal data class LiveUpdateContent(
    val key: String,
    val festivalId: String,
    val title: String,
    val text: String,
    val subText: String,
    val lines: List<String>,
    val countdownTo: Long?,
    val shortCriticalText: String?,
)

internal enum class LiveUpdateEndReason { Disabled, NotificationsBlocked, NoFestival, NotYet, DayOver, NothingToShow, Dismissed }

/** 올릴지 내릴지와 다음 보정 시각(공연 시작 · 종료 · 개장 경계). */
internal sealed interface LiveUpdateDecision {
    val nextRefreshAt: Long?

    data class Show(
        val content: LiveUpdateContent,
        override val nextRefreshAt: Long?,
    ) : LiveUpdateDecision

    data class End(
        val reason: LiveUpdateEndReason,
        override val nextRefreshAt: Long?,
    ) : LiveUpdateDecision
}

private val liveUpdateZone = ZoneId.of("Asia/Seoul")
private const val HOUR = 60 * 60 * 1000L

/** iOS처럼 개장 2시간 전부터 올린다. */
internal const val START_WINDOW_MILLIS = 2 * HOUR

/** 내일 일정까지 상태바 칩에 큰 카운트다운이 뜨지 않도록 12시간 안의 내 일정만 센다. */
internal const val COUNTDOWN_WINDOW_MILLIS = 12 * HOUR

private fun clock(millis: Long) = Instant.ofEpochMilli(millis).atZone(liveUpdateZone).format(DateTimeFormatter.ofPattern("HH:mm"))

/**
 * 사용자가 지운 알림을 그 축제일 동안 다시 올리지 않기 위한 키. 날짜는 달력 날짜가 아니라 지금 속한 축제일(개장 2시간 전부터 다음 개장 전까지)이라
 * 자정을 넘기는 공연 중에 지워도 그날 밤은 다시 뜨지 않는다. 개장 정보가 없으면 지금 날짜를 쓴다.
 */
internal fun liveUpdateKey(snapshot: FestivalWidgetSnapshot, now: Long): String {
    val day = snapshot.days
        .filter { it.opensAt != null && it.opensAt!! <= now + START_WINDOW_MILLIS }
        .maxByOrNull { it.opensAt!! }
        ?.date
        ?: Instant.ofEpochMilli(now).atZone(liveUpdateZone).toLocalDate().toString()
    return "${snapshot.festivalId}@$day"
}

/** 홈 위젯과 같은 상태 계산([presentWidget])에서 Live Update를 올릴지 정한다. 순수 함수라 시계를 주입해 시험한다. */
internal fun decideLiveUpdate(
    autoStart: Boolean,
    notificationsAllowed: Boolean,
    read: FestivalWidgetRead,
    dismissedKey: String?,
    now: Long,
): LiveUpdateDecision {
    if (!autoStart) return LiveUpdateDecision.End(LiveUpdateEndReason.Disabled, null)
    val snapshot = read.snapshot
    val next = snapshot?.let { nextBoundary(it, now) }
    if (!notificationsAllowed) return LiveUpdateDecision.End(LiveUpdateEndReason.NotificationsBlocked, next)
    if (snapshot == null || read.unavailable) return LiveUpdateDecision.End(LiveUpdateEndReason.NoFestival, next)
    val key = liveUpdateKey(snapshot, now)
    if (dismissedKey == key) return LiveUpdateDecision.End(LiveUpdateEndReason.Dismissed, next)
    val presentation = presentWidget(snapshot, now)
    val opening = snapshot.days.mapNotNull { it.opensAt }.filter { it > now }.minOrNull()
    when (presentation.phase) {
        WidgetPhase.NoPack, WidgetPhase.Unavailable -> return LiveUpdateDecision.End(LiveUpdateEndReason.NoFestival, next)

        WidgetPhase.Finished -> return LiveUpdateDecision.End(LiveUpdateEndReason.DayOver, next)

        WidgetPhase.Before -> if (opening == null || opening - now > START_WINDOW_MILLIS) {
            return LiveUpdateDecision.End(LiveUpdateEndReason.NotYet, next)
        }

        WidgetPhase.Playing -> {
            val playing = snapshot.performances.any { it.startsAt <= now && now < (it.endsAt ?: (it.startsAt + 3 * HOUR)) }
            val soon = snapshot.performances.any { it.startsAt > now && it.startsAt - now <= START_WINDOW_MILLIS }
            if (!playing && !soon) return LiveUpdateDecision.End(LiveUpdateEndReason.NothingToShow, next)
        }

        WidgetPhase.GoingHome, WidgetPhase.Unknown -> Unit
    }
    val before = presentation.phase == WidgetPhase.Before
    val nextMine = snapshot.performances
        .filter { it.isSaved && it.startsAt > now }
        .minWithOrNull(compareBy({ it.startsAt }, { it.id }))
    val nextMineLine = nextMine?.let {
        "${if (before) "첫 내 일정" else "다음 내 일정"} · ${it.artist} · ${it.stageName} ${clock(it.startsAt)}"
    }
    val text = if (before) presentation.title else presentation.subtitle
    val countdownTo = nextMine?.startsAt?.takeIf { it - now <= COUNTDOWN_WINDOW_MILLIS }
    val content = LiveUpdateContent(
        key = key,
        festivalId = snapshot.festivalId,
        title = if (before && opening != null) "${clock(opening)} 개장" else presentation.title,
        text = text,
        subText = snapshot.festivalName,
        lines = listOfNotNull(
            text,
            nextMineLine,
            listOfNotNull(snapshot.pinnedFlagSummary, snapshot.crewSummary).joinToString(" · ").ifBlank { null },
        ),
        countdownTo = countdownTo,
        shortCriticalText = if (countdownTo != null) {
            null
        } else {
            when (presentation.phase) {
                WidgetPhase.Before -> "예정"
                WidgetPhase.GoingHome -> "귀가"
                else -> "진행"
            }
        },
    )
    return LiveUpdateDecision.Show(content, next)
}

/** 다음 공연 시작 · 종료, 개장 2시간 전 · 개장, 그날 마지막 종료 1시간 전(귀가 준비) 중 가장 이른 미래 시각. */
internal fun nextBoundary(snapshot: FestivalWidgetSnapshot, now: Long): Long? {
    val performances = snapshot.performances
    val lastEnds = performances
        .groupBy { Instant.ofEpochMilli(it.startsAt).atZone(liveUpdateZone).toLocalDate() }
        .values.mapNotNull { day -> day.mapNotNull { it.endsAt }.maxOrNull()?.minus(HOUR) }
    val candidates = performances.flatMap { listOfNotNull(it.startsAt, it.endsAt) } +
        snapshot.days.mapNotNull { it.opensAt }.flatMap { listOf(it - START_WINDOW_MILLIS, it) } +
        lastEnds
    return candidates.filter { it > now }.minOrNull()
}
