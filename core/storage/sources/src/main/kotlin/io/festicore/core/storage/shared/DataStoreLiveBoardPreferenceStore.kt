package io.festicore.core.storage.shared

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.first

internal class DataStoreLiveBoardPreferenceStore(private val dataStore: DataStore<Preferences>) : LiveBoardPreferenceStore {
    override suspend fun selectedFestivalId(): String? = dataStore.data.first()[SELECTED_FESTIVAL]

    override suspend fun saveSelectedFestivalId(festivalId: String) {
        dataStore.edit {
            it[SELECTED_FESTIVAL] = festivalId
            it[EXCLUDED_SWITCHER_FESTIVALS] = it[EXCLUDED_SWITCHER_FESTIVALS].orEmpty() - festivalId
        }
    }

    override suspend fun excludedSwitcherFestivalIds(): Set<String> = dataStore.data.first()[EXCLUDED_SWITCHER_FESTIVALS].orEmpty()

    override suspend fun excludeSwitcherFestival(festivalId: String) {
        if (festivalId.isEmpty()) return
        dataStore.edit { it[EXCLUDED_SWITCHER_FESTIVALS] = it[EXCLUDED_SWITCHER_FESTIVALS].orEmpty() + festivalId }
    }

    override suspend fun consumeLockScreenGuide(festivalId: String, setId: String): Boolean {
        var isFirst = false
        dataStore.edit {
            val seen = it[LOCK_SCREEN_GUIDE_SETS].orEmpty()
            val key = "$festivalId/$setId"
            isFirst = key !in seen
            it[LOCK_SCREEN_GUIDE_SETS] = seen + key
        }
        return isFirst
    }

    override suspend fun isFollowedFlagGuideHidden(festivalId: String): Boolean =
        dataStore.data.first()[HIDDEN_FOLLOWED_FLAG_GUIDES]?.contains(festivalId) == true

    override suspend fun hideFollowedFlagGuide(festivalId: String) {
        if (festivalId.isEmpty()) return
        dataStore.edit { it[HIDDEN_FOLLOWED_FLAG_GUIDES] = it[HIDDEN_FOLLOWED_FLAG_GUIDES].orEmpty() + festivalId }
    }

    private companion object {
        val SELECTED_FESTIVAL = stringPreferencesKey("FestiCore.selectedFestivalID")

        // 공연 ID는 무대 · 아티스트 · 시각의 해시라 축제끼리 겹칠 수 있어 축제 ID와 함께 담는다.
        val LOCK_SCREEN_GUIDE_SETS = stringSetPreferencesKey("FestiCore.lockScreenGuideSets")
        val EXCLUDED_SWITCHER_FESTIVALS = stringSetPreferencesKey("FestiCore.excludedSwitcherFestivals")
        val HIDDEN_FOLLOWED_FLAG_GUIDES = stringSetPreferencesKey("FestiCore.hiddenFollowedFlagGuides")
    }
}
