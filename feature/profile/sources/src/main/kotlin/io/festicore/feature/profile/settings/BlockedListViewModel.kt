package io.festicore.feature.profile.settings

import androidx.lifecycle.ViewModel
import io.festicore.domain.festival.moderation.FestivalBlockedEntry
import io.festicore.domain.festival.moderation.FestivalBlockedList
import io.festicore.domain.festival.moderation.FestivalModerationUseCase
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

class BlockedListViewModel(private val moderation: FestivalModerationUseCase) :
    ViewModel(),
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

    fun onUnblockTapped(entry: FestivalBlockedEntry) = intent {
        if (state.unblocking || state.loading) return@intent
        reduce { state.copy(confirmation = entry, unblockFailed = false) }
    }

    fun onCancel() = intent {
        if (!state.unblocking) reduce { state.copy(confirmation = null, unblockFailed = false) }
    }

    fun onConfirm() = intent {
        val entry = state.confirmation ?: return@intent
        if (state.unblocking) return@intent
        reduce { state.copy(unblocking = true, unblockFailed = false) }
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
                    confirmation = null,
                )
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            reduce { state.copy(unblocking = false, unblockFailed = true) }
        }
    }
}
