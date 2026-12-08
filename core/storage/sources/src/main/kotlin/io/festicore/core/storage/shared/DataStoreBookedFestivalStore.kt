package io.festicore.core.storage.shared

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.first

internal class DataStoreBookedFestivalStore(private val dataStore: DataStore<Preferences>) : BookedFestivalStore {
    override suspend fun load(userId: String): Set<String> {
        if (userId.isEmpty()) return emptySet()
        return dataStore.data.first()[key(userId)].orEmpty()
    }

    override suspend fun update(userId: String, transform: (Set<String>) -> Set<String>): Set<String> {
        if (userId.isEmpty()) return emptySet()
        var updated = emptySet<String>()
        dataStore.edit { preferences ->
            updated = transform(preferences[key(userId)].orEmpty())
            preferences[key(userId)] = updated
        }
        return updated
    }

    private companion object {
        /** iOS와 같은 키 이름. */
        fun key(userId: String): Preferences.Key<Set<String>> = stringSetPreferencesKey("FestiCore.bookedFestivalIDs.user.$userId")
    }
}
