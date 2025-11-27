package com.project.my_way_pro_kotlin.data.repository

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

private val Context.diaryDataStore: DataStore<Preferences> by preferencesDataStore(name = "diary_prefs")

data class DiaryEntry(
    val date: String,
    val content: String
)

@Singleton
class DiaryRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.diaryDataStore
    private val gson = Gson()
    
    companion object {
        private val DIARY_ENTRIES_KEY = stringPreferencesKey("diary_entries")
    }
    
    val entries: Flow<List<DiaryEntry>> = dataStore.data.map { preferences ->
        val jsonString = preferences[DIARY_ENTRIES_KEY] ?: "[]"
        try {
            val type = object : TypeToken<List<DiaryEntry>>() {}.type
            gson.fromJson<List<DiaryEntry>>(jsonString, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun addEntry(entry: DiaryEntry) {
        dataStore.edit { preferences ->
            val currentJson = preferences[DIARY_ENTRIES_KEY] ?: "[]"
            val type = object : TypeToken<List<DiaryEntry>>() {}.type
            val entries = gson.fromJson<List<DiaryEntry>>(currentJson, type) ?: emptyList()
            val updatedEntries = (listOf(entry) + entries).distinctBy { "${it.date}_${it.content}" }
            preferences[DIARY_ENTRIES_KEY] = gson.toJson(updatedEntries)
        }
    }
    
    suspend fun deleteEntry(entry: DiaryEntry) {
        dataStore.edit { preferences ->
            val currentJson = preferences[DIARY_ENTRIES_KEY] ?: "[]"
            val type = object : TypeToken<List<DiaryEntry>>() {}.type
            val entries = gson.fromJson<List<DiaryEntry>>(currentJson, type) ?: emptyList()
            val updatedEntries = entries.filterNot { it.date == entry.date && it.content == entry.content }
            preferences[DIARY_ENTRIES_KEY] = gson.toJson(updatedEntries)
        }
    }
    
    suspend fun updateEntry(oldEntry: DiaryEntry, newEntry: DiaryEntry) {
        dataStore.edit { preferences ->
            val currentJson = preferences[DIARY_ENTRIES_KEY] ?: "[]"
            val type = object : TypeToken<List<DiaryEntry>>() {}.type
            val entries = gson.fromJson<List<DiaryEntry>>(currentJson, type) ?: emptyList()
            val updatedEntries = entries.map { 
                if (it.date == oldEntry.date && it.content == oldEntry.content) {
                    newEntry
                } else {
                    it
                }
            }
            preferences[DIARY_ENTRIES_KEY] = gson.toJson(updatedEntries)
        }
    }
    
    suspend fun getAllEntries(): List<DiaryEntry> {
        val jsonString = dataStore.data.map { it[DIARY_ENTRIES_KEY] ?: "[]" }.first()
        return try {
            val type = object : TypeToken<List<DiaryEntry>>() {}.type
            gson.fromJson<List<DiaryEntry>>(jsonString, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}

