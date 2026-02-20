package com.hafiz.quran.presentation.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hafiz.quran.data.local.ProgressDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// --- State ---
data class SettingsState(
    val themeMode: String = "system",
    val language: String = "ar",
    val autoPlayNext: Boolean = true,
    val defaultRepeat: Int = 3
)

// --- Intent ---
sealed interface SettingsIntent {
    data class SetThemeMode(val mode: String) : SettingsIntent
    data class SetLanguage(val lang: String) : SettingsIntent
    data class SetAutoPlayNext(val value: Boolean) : SettingsIntent
    data class SetDefaultRepeat(val count: Int) : SettingsIntent
}

// --- ViewModel ---
class SettingsViewModel(
    private val progressDataStore: ProgressDataStore
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            combine(
                progressDataStore.themeMode,
                progressDataStore.language,
                progressDataStore.autoPlayNext,
                progressDataStore.defaultRepeat
            ) { theme, lang, auto, repeat ->
                SettingsState(
                    themeMode = theme,
                    language = lang,
                    autoPlayNext = auto,
                    defaultRepeat = repeat
                )
            }.collect { _state.value = it }
        }
    }

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.SetThemeMode -> setThemeMode(intent.mode)
            is SettingsIntent.SetLanguage -> setLanguage(intent.lang)
            is SettingsIntent.SetAutoPlayNext -> setAutoPlayNext(intent.value)
            is SettingsIntent.SetDefaultRepeat -> setDefaultRepeat(intent.count)
        }
    }

    private fun setThemeMode(mode: String) {
        viewModelScope.launch(Dispatchers.IO) { progressDataStore.setThemeMode(mode) }
    }

    private fun setLanguage(lang: String) {
        viewModelScope.launch(Dispatchers.IO) { progressDataStore.setLanguage(lang) }
        // Apply locale immediately via AppCompatDelegate
        val localeList = LocaleListCompat.forLanguageTags(lang)
        AppCompatDelegate.setApplicationLocales(localeList)
    }

    private fun setAutoPlayNext(value: Boolean) {
        viewModelScope.launch(Dispatchers.IO) { progressDataStore.setAutoPlayNext(value) }
    }

    private fun setDefaultRepeat(count: Int) {
        viewModelScope.launch(Dispatchers.IO) { progressDataStore.setDefaultRepeat(count) }
    }
}
