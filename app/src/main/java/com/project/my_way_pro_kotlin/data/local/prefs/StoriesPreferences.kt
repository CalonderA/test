package com.project.my_way_pro_kotlin.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.storiesDataStore: DataStore<Preferences> by preferencesDataStore(name = "stories_prefs")

@Singleton
class StoriesPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.storiesDataStore
    private val gson = Gson()

    companion object {
        private val VIEWED_IDS_KEY = stringPreferencesKey("viewed_story_ids")
    }

    val viewedIds: Flow<Set<String>> = dataStore.data.map { preferences ->
        val json = preferences[VIEWED_IDS_KEY] ?: "[]"
        runCatching {
            val type = object : TypeToken<List<String>>() {}.type
            val list = gson.fromJson<List<String>>(json, type) ?: emptyList()
            list.toSet()
        }.getOrElse { emptySet() }
    }

    suspend fun addViewed(id: String) {
        val current = viewedIds.first()
        val updated = (current + id).toList()
        dataStore.edit { preferences ->
            preferences[VIEWED_IDS_KEY] = gson.toJson(updated)
        }
    }
}

