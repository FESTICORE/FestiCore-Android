package io.festicore.feature.profile.notice

import androidx.lifecycle.ViewModel
import io.festicore.domain.notice.entity.NoticeSummary
import io.festicore.domain.notice.notice.NoticeUseCase
import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import io.festicore.service.analytics.usecase.PreviewAnalyticsUseCase
import io.festicore.service.analytics.usecase.action
import kotlinx.coroutines.CancellationException
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

/** 공지 목록. iOS `NoticeListFeature`. 처음 나타날 때만 읽는다. */
class NoticeListViewModel(
    private val noticeUseCase: NoticeUseCase,
    private val analyticsUseCase: AnalyticsUseCase = PreviewAnalyticsUseCase,
) : ViewModel(),
    OrbitContainerHost<NoticeListState, NoticeListState, NoticeListSideEffect> {
    override val container = orbitContainer<NoticeListState, NoticeListSideEffect>(NoticeListState())

    // view

    fun onAppear() = intent {
        if (state.load != NoticeLoad.Idle) return@intent
        reduce { state.copy(load = NoticeLoad.Loading) }
        fetchNotices()
    }

    fun onBackTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Back, AnalyticsScreen.NoticeList)
        postSideEffect(NoticeListSideEffect.BackRequested)
    }

    fun onRetryTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Retry, AnalyticsScreen.NoticeList)
        if (state.load != NoticeLoad.Failed) return@intent
        reduce { state.copy(load = NoticeLoad.Loading) }
        fetchNotices()
    }

    fun onNoticeTapped(id: String) = intent {
        analyticsUseCase.action(AnalyticsButton.OpenNotice, AnalyticsScreen.NoticeList)
        val notice = state.notices.firstOrNull { it.id == id } ?: return@intent
        postSideEffect(NoticeListSideEffect.NoticeDetailRequested(id = notice.id, title = notice.title))
    }

    // async

    private suspend fun fetchNotices() = subIntent {
        val notices =
            try {
                noticeUseCase.notices()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                onNoticesFailed()
                return@subIntent
            }
        onNoticesLoaded(notices)
    }

    // inner

    private suspend fun onNoticesLoaded(notices: List<NoticeSummary>) = subIntent {
        reduce { state.copy(notices = notices, load = NoticeLoad.Loaded) }
    }

    private suspend fun onNoticesFailed() = subIntent {
        reduce { state.copy(load = NoticeLoad.Failed) }
    }
}
