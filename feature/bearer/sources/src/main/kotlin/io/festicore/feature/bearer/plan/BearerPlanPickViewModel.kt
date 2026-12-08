package io.festicore.feature.bearer.plan

import androidx.lifecycle.ViewModel
import io.festicore.domain.bearer.entity.BearerSet
import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import io.festicore.service.analytics.usecase.PreviewAnalyticsUseCase
import io.festicore.service.analytics.usecase.action
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

/**
 * iOS `BearerPlanPickFeature`. 깃발 프로필(S10)의 '오늘 계획' 고르기. 고른 셋을 프로필에 돌려준다.
 * 서버 저장은 프로필 저장(`PATCH flags/:id`의 plan)이 맡는다.
 *
 * @param sets 받아 둔 팩의 공연(프로필 State의 `sets`)
 * @param plan 이미 고른 오늘 계획(프로필 State의 `plan`)
 */
class BearerPlanPickViewModel(
    sets: List<BearerSet>,
    plan: List<String>,
    private val analyticsUseCase: AnalyticsUseCase = PreviewAnalyticsUseCase,
) : ViewModel(),
    OrbitContainerHost<BearerPlanPickState, BearerPlanPickState, BearerPlanPickSideEffect> {
    override val container =
        orbitContainer<BearerPlanPickState, BearerPlanPickSideEffect>(BearerPlanPickState.initial(sets = sets, plan = plan))

    fun onDayTapped(index: Int) = intent {
        analyticsUseCase.action(AnalyticsButton.SelectDay, AnalyticsScreen.BearerPlanPick)
        if (index !in state.days.indices) return@intent
        reduce { state.copy(selectedDayIndex = index) }
    }

    fun onSetTapped(setId: String) = intent {
        analyticsUseCase.action(AnalyticsButton.Select, AnalyticsScreen.BearerPlanPick)
        val selected = state.selectedSetIds
        when {
            setId in selected -> reduce { state.copy(selectedSetIds = selected - setId, limitMessage = null) }

            selected.size >= BearerPlanPickState.PLAN_LIMIT ->
                reduce { state.copy(limitMessage = "오늘 계획은 ${BearerPlanPickState.PLAN_LIMIT}개까지 고를 수 있어요.") }

            else -> reduce { state.copy(selectedSetIds = selected + setId) }
        }
    }

    fun onDoneTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Finish, AnalyticsScreen.BearerPlanPick)
        postSideEffect(BearerPlanPickSideEffect.Picked(setIds = state.orderedPlan))
    }

    fun onBackTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Back, AnalyticsScreen.BearerPlanPick)
        postSideEffect(BearerPlanPickSideEffect.CloseRequested)
    }
}
