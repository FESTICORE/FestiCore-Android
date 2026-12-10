package io.festicore.feature.onboarding

import androidx.lifecycle.ViewModel
import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import io.festicore.service.analytics.usecase.PreviewAnalyticsUseCase
import io.festicore.service.analytics.usecase.action
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

/** iOS `OnboardingFeature`. 완료 저장은 하지 않고 상위에 알리기만 한다. */
class OnboardingViewModel(private val analyticsUseCase: AnalyticsUseCase = PreviewAnalyticsUseCase) :
    ViewModel(),
    OrbitContainerHost<OnboardingState, OnboardingState, OnboardingSideEffect> {
    override val container = orbitContainer<OnboardingState, OnboardingSideEffect>(OnboardingState())

    /** 마지막 페이지 도착 뒤 예약한 자동 완료(iOS `CancelID.autoComplete`). */
    @Volatile private var autoComplete: Job? = null

    /** 완료는 한 번만 알린다(자동 완료와 버튼이 겹쳐도 로그인으로 두 번 넘어가지 않게). */
    private val hasCompleted = AtomicBoolean(false)

    fun onPageChanged(page: Int) = intent {
        // 다음 버튼이 바꾼 페이지를 따라가는 호출은 이미 상태와 같아 스와이프로 세지 않는다.
        if (page != state.page) analyticsUseCase.action(AnalyticsButton.SwipePage, AnalyticsScreen.Onboarding)
        val previous = state.page
        reduce { state.copy(page = page.coerceIn(0, OnboardingPage.all.lastIndex)) }
        pageEffect(previous, state.page)
    }

    fun onNextTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Next, AnalyticsScreen.Onboarding)
        if (state.page < OnboardingPage.all.lastIndex) {
            val previous = state.page
            reduce { state.copy(page = state.page + 1) }
            pageEffect(previous, state.page)
        } else {
            cancelAutoComplete()
            if (hasCompleted.compareAndSet(false, true)) postSideEffect(OnboardingSideEffect.Completed)
        }
    }

    fun onSkipTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Skip, AnalyticsScreen.Onboarding)
        cancelAutoComplete()
        if (hasCompleted.compareAndSet(false, true)) postSideEffect(OnboardingSideEffect.Completed)
    }

    /** 마지막 페이지에 새로 도착하면 잠시 뒤 완료하고, 마지막 페이지를 떠나면 예약을 취소한다(iOS `pageEffect`). */
    private fun pageEffect(previous: Int, page: Int) {
        val lastPage = OnboardingPage.all.lastIndex
        if (page != lastPage) {
            cancelAutoComplete()
            return
        }
        if (previous == lastPage) return
        cancelAutoComplete()
        autoComplete = intent {
            delay(AUTO_COMPLETE_DELAY_MS)
            if (hasCompleted.compareAndSet(false, true)) postSideEffect(OnboardingSideEffect.Completed)
        }
    }

    private fun cancelAutoComplete() {
        autoComplete?.cancel()
        autoComplete = null
    }

    companion object {
        /** 마지막 페이지에 도착한 뒤 로그인으로 넘어가기까지 기다리는 시간(iOS `autoCompleteDelay`). */
        const val AUTO_COMPLETE_DELAY_MS = 400L
    }
}
