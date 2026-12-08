package io.festicore.feature.timetable.setlist

import androidx.lifecycle.ViewModel
import io.festicore.domain.timetable.entity.TimetableDay
import io.festicore.feature.timetable.TimetableSetListMode
import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import io.festicore.service.analytics.usecase.PreviewAnalyticsUseCase
import io.festicore.service.analytics.usecase.action
import org.orbitmvi.orbit.OrbitContainer
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

/** 공연 검색 · 시간표 변경 목록(iOS `TimetableSetListFeature`). 날짜는 열 때 타임테이블이 가진 값을 받는다(iOS `TimetableCoordinator`). */
class TimetableSetListViewModel(
    mode: TimetableSetListMode,
    days: List<TimetableDay>,
    private val analyticsUseCase: AnalyticsUseCase = PreviewAnalyticsUseCase,
) : ViewModel(),
    OrbitContainerHost<TimetableSetListState, TimetableSetListState, TimetableSetListSideEffect> {
    override val container: OrbitContainer<TimetableSetListState, TimetableSetListState, TimetableSetListSideEffect> =
        orbitContainer(TimetableSetListState(mode = mode, days = days))

    fun onQueryChanged(query: String) = intent {
        reduce { state.copy(query = query) }
    }

    /** 결과에 있는 공연만 고른다(iOS `setTapped`). */
    fun onSetClicked(id: String) = intent {
        analyticsUseCase.action(AnalyticsButton.OpenSet, AnalyticsScreen.TimetableSetList)
        if (state.results.none { day -> day.sets.any { it.id == id } }) return@intent
        postSideEffect(TimetableSetListSideEffect.SetSelected(id))
    }

    fun onBackClicked() = intent {
        analyticsUseCase.action(AnalyticsButton.Back, AnalyticsScreen.TimetableSetList)
        postSideEffect(TimetableSetListSideEffect.Close)
    }

    /** 같은 축제의 팩이 바뀌었다. 검색어는 두고 날짜만 바꾼다(iOS `MainTabCoordinator+Sync.syncTimetable`이 목록을 다시 만든다). */
    fun onDaysChanged(days: List<TimetableDay>) = intent {
        reduce { state.copy(days = days) }
    }
}
