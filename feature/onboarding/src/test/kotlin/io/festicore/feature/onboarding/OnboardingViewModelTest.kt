package io.festicore.feature.onboarding

import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.testing.RecordingAnalyticsUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.orbitmvi.orbit.test.test

class OnboardingViewModelTest {
    @Test
    fun `페이지 변경은 0 이상 마지막 페이지 이하로 제한된다`() = runTest {
        OnboardingViewModel().test(this) {
            containerHost.onPageChanged(2)
            expectState { copy(page = 2) }

            containerHost.onPageChanged(99)
            expectState { copy(page = 3) }

            containerHost.onPageChanged(-5)
            expectState { copy(page = 0) }
        }
    }

    @Test
    fun `다음을 누르면 중간 페이지에서는 한 페이지 넘어간다`() = runTest {
        OnboardingViewModel().test(this) {
            containerHost.onNextTapped()
            expectState { copy(page = 1) }
        }
    }

    @Test
    fun `다음을 누르면 마지막 페이지에서는 완료를 알린다`() = runTest {
        OnboardingViewModel().test(this) {
            containerHost.onPageChanged(3)
            expectState { copy(page = 3) }

            containerHost.onNextTapped()
            expectSideEffect(OnboardingSideEffect.Completed)
        }
    }

    /** iOS `OnboardingFeatureTests` 마지막 페이지 자동 완료. */
    @Test
    fun `마지막 페이지에 도착하면 0점4초 뒤 완료를 알린다`() = runTest {
        OnboardingViewModel().test(this) {
            containerHost.onPageChanged(2)
            expectState { copy(page = 2) }

            containerHost.onNextTapped()
            expectState { copy(page = 3) }
            expectSideEffect(OnboardingSideEffect.Completed)
        }
    }

    @Test
    fun `자동 완료 전에 마지막 페이지를 떠나면 완료하지 않는다`() = runTest {
        OnboardingViewModel().test(this) {
            containerHost.onPageChanged(3)
            expectState { copy(page = 3) }
            containerHost.onPageChanged(2)
            expectState { copy(page = 2) }
            testScheduler.advanceTimeBy(OnboardingViewModel.AUTO_COMPLETE_DELAY_MS * 2)
        }
    }

    @Test
    fun `건너뛰기는 어느 페이지에서든 완료를 알린다`() = runTest {
        OnboardingViewModel().test(this) {
            containerHost.onSkipTapped()
            expectSideEffect(OnboardingSideEffect.Completed)
        }
    }

    @Test
    fun `스와이프 · 다음 · 건너뛰기를 ui_action으로 남긴다`() = runTest {
        val analytics = RecordingAnalyticsUseCase()
        OnboardingViewModel(analytics).test(this) {
            containerHost.onPageChanged(0)
            containerHost.onPageChanged(1)
            expectState { copy(page = 1) }
            containerHost.onNextTapped()
            expectState { copy(page = 2) }
            containerHost.onSkipTapped()
            expectSideEffect(OnboardingSideEffect.Completed)
        }
        assertEquals(
            listOf(AnalyticsButton.SwipePage, AnalyticsButton.Next, AnalyticsButton.Skip),
            analytics.actions(AnalyticsScreen.Onboarding),
        )
    }
}
