package io.festicore.core.storage.shared

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

internal class DataStoreLiveUpdateSettingsStore(private val dataStore: DataStore<Preferences>) : LiveUpdateSettingsStore {
    override val autoStart: Flow<Boolean> = dataStore.data.map { it[AUTO_START] ?: false }.distinctUntilChanged()

    override suspend fun saveAutoStart(enabled: Boolean) {
        dataStore.edit {
            it[AUTO_START] = enabled
            if (enabled) it.remove(DISMISSED_KEY)
        }
    }

    override suspend fun dismissedKey(): String? = dataStore.data.first()[DISMISSED_KEY]

    override suspend fun saveDismissedKey(key: String) {
        dataStore.edit { it[DISMISSED_KEY] = key }
    }

    private companion object {
        val AUTO_START = booleanPreferencesKey("FestiCore.liveUpdateAutoStart")
        val DISMISSED_KEY = stringPreferencesKey("FestiCore.liveUpdateDismissedKey")
    }
}
