package io.festicore.feature.profile.settings

import androidx.lifecycle.ViewModel
import io.festicore.domain.festival.moderation.FestivalBlockedEntry
import io.festicore.domain.festival.moderation.FestivalBlockedList
import io.festicore.domain.festival.moderation.FestivalModerationUseCase
import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import io.festicore.service.analytics.usecase.PreviewAnalyticsUseCase
import io.festicore.service.analytics.usecase.action
import kotlinx.coroutines.CancellationException
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

data class BlockedListState(
    val list: FestivalBlockedList? = null,
    val loading: Boolean = false,
    val loadFailed: Boolean = false,
    val confirmation: FestivalBlockedEntry? = null,
    val unblocking: Boolean = false,
    val unblockFailed: Boolean = false,
)

class BlockedListViewModel(
    private val moderation: FestivalModerationUseCase,
    private val analyticsUseCase: AnalyticsUseCase = PreviewAnalyticsUseCase,
) : ViewModel(),
    OrbitContainerHost<BlockedListState, BlockedListState, Nothing> {
    override val container = orbitContainer<BlockedListState, Nothing>(BlockedListState())

    fun onAppear() = intent {
        if (state.loading || state.unblocking) return@intent
        reduce { state.copy(loading = true, loadFailed = false) }
        val list = try {
            moderation.blockedList()
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            null
        }
        reduce { state.copy(list = list, loading = false, loadFailed = list == null) }
    }

    /** 상단 뒤로 버튼(iOS `backTapped`). */
    fun onBackTapped() {
        analyticsUseCase.action(AnalyticsButton.Back, AnalyticsScreen.BlockedList)
    }

    /** 불러오기 실패의 "다시 시도"(iOS `retryTapped`). */
    fun onRetryTapped() {
        analyticsUseCase.action(AnalyticsButton.Retry, AnalyticsScreen.BlockedList)
        onAppear()
    }

    fun onUnblockTapped(entry: FestivalBlockedEntry) = intent {
        analyticsUseCase.action(AnalyticsButton.Unblock, AnalyticsScreen.BlockedList)
        if (state.unblocking || state.loading) return@intent
        reduce { state.copy(confirmation = entry, unblockFailed = false) }
    }

    fun onCancel() = intent {
        analyticsUseCase.action(AnalyticsButton.Cancel, AnalyticsScreen.BlockedList)
        if (!state.unblocking) reduce { state.copy(confirmation = null, unblockFailed = false) }
    }

    fun onConfirm() = intent {
        analyticsUseCase.action(AnalyticsButton.Confirm, AnalyticsScreen.BlockedList)
        val entry = state.confirmation ?: return@intent
        if (state.unblocking) return@intent
        // iOS처럼 확인 팝업은 닫고, 실패하면 목록 아래에 인라인 문구를 보인다.
        reduce { state.copy(confirmation = null, unblocking = true, unblockFailed = false) }
        try {
            moderation.unblock(entry)
            reduce {
                val list = state.list
                state.copy(
                    list = list?.copy(
                        flags = list.flags.filterNot { entry is FestivalBlockedEntry.Flag && it.id == entry.id },
                        crewMembers = list.crewMembers.filterNot { entry is FestivalBlockedEntry.CrewMember && it.id == entry.id },
                    ),
                    unblocking = false,
                )
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            reduce { state.copy(unblocking = false, unblockFailed = true) }
        }
    }
}
