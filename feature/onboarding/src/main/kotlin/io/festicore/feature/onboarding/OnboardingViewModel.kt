package io.festicore.feature.onboarding

import androidx.lifecycle.ViewModel
import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import io.festicore.service.analytics.usecase.PreviewAnalyticsUseCase
import io.festicore.service.analytics.usecase.action
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

/** iOS `OnboardingFeature`. 완료 저장은 하지 않고 상위에 알리기만 한다. */
class OnboardingViewModel(private val analyticsUseCase: AnalyticsUseCase = PreviewAnalyticsUseCase) :
    ViewModel(),
    OrbitContainerHost<OnboardingState, OnboardingState, OnboardingSideEffect> {
    override val container = orbitContainer<OnboardingState, OnboardingSideEffect>(OnboardingState())

    fun onPageChanged(page: Int) = intent {
        // 다음 버튼이 바꾼 페이지를 따라가는 호출은 이미 상태와 같아 스와이프로 세지 않는다.
        if (page != state.page) analyticsUseCase.action(AnalyticsButton.SwipePage, AnalyticsScreen.Onboarding)
        reduce { state.copy(page = page.coerceIn(0, OnboardingPage.all.lastIndex)) }
    }

    fun onNextTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Next, AnalyticsScreen.Onboarding)
        if (state.page < OnboardingPage.all.lastIndex) {
            reduce { state.copy(page = state.page + 1) }
        } else {
            postSideEffect(OnboardingSideEffect.Completed)
        }
    }

    fun onSkipTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Skip, AnalyticsScreen.Onboarding)
        postSideEffect(OnboardingSideEffect.Completed)
    }
}
