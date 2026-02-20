package com.hafiz.quran.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hafiz.quran.domain.model.MemorizationStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "hafiz_prefs")

class ProgressDataStore(private val context: Context) {

    companion object {
        private val THEME_MODE = stringPreferencesKey("theme_mode")
        private val LANGUAGE = stringPreferencesKey("language")
        private val AUTO_PLAY_NEXT = booleanPreferencesKey("auto_play_next")
        private val DEFAULT_REPEAT = intPreferencesKey("default_repeat")
        private val LAST_PLAYED_SURAH = intPreferencesKey("last_played_surah")
        private val LAST_PLAYED_SECTION = intPreferencesKey("last_played_section")

        private fun sectionStatusKey(surahId: Int, sectionId: Int) =
            stringPreferencesKey("status_${surahId}_$sectionId")
    }

    // Theme
    val themeMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[THEME_MODE] ?: "system"
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { prefs -> prefs[THEME_MODE] = mode }
    }

    // Language
    val language: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[LANGUAGE] ?: "ar"
    }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { prefs -> prefs[LANGUAGE] = lang }
    }

    // Auto-play
    val autoPlayNext: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[AUTO_PLAY_NEXT] ?: true
    }

    suspend fun setAutoPlayNext(value: Boolean) {
        context.dataStore.edit { prefs -> prefs[AUTO_PLAY_NEXT] = value }
    }

    // Default repeat
    val defaultRepeat: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[DEFAULT_REPEAT] ?: 3
    }

    suspend fun setDefaultRepeat(count: Int) {
        context.dataStore.edit { prefs -> prefs[DEFAULT_REPEAT] = count }
    }

    // Last played
    val lastPlayedSurahId: Flow<Int?> = context.dataStore.data.map { prefs ->
        prefs[LAST_PLAYED_SURAH]
    }

    val lastPlayedSectionId: Flow<Int?> = context.dataStore.data.map { prefs ->
        prefs[LAST_PLAYED_SECTION]
    }

    suspend fun setLastPlayed(surahId: Int, sectionId: Int) {
        context.dataStore.edit { prefs ->
            prefs[LAST_PLAYED_SURAH] = surahId
            prefs[LAST_PLAYED_SECTION] = sectionId
        }
    }

    // Section memorization status
    fun getSectionStatus(surahId: Int, sectionId: Int): Flow<MemorizationStatus> {
        return context.dataStore.data.map { prefs ->
            val value = prefs[sectionStatusKey(surahId, sectionId)]
            value?.let { MemorizationStatus.valueOf(it) } ?: MemorizationStatus.NOT_STARTED
        }
    }

    suspend fun setSectionStatus(surahId: Int, sectionId: Int, status: MemorizationStatus) {
        context.dataStore.edit { prefs ->
            prefs[sectionStatusKey(surahId, sectionId)] = status.name
        }
    }

    // Get all statuses as a map
    fun getAllStatuses(): Flow<Map<String, MemorizationStatus>> {
        return context.dataStore.data.map { prefs ->
            prefs.asMap()
                .filter { it.key.name.startsWith("status_") }
                .mapKeys { it.key.name }
                .mapValues {
                    try {
                        MemorizationStatus.valueOf(it.value as String)
                    } catch (_: Exception) {
                        MemorizationStatus.NOT_STARTED
                    }
                }
        }
    }
}
