package com.hafiz.quran.presentation.surah

import androidx.lifecycle.ViewModel
import com.hafiz.quran.domain.model.Surah
import com.hafiz.quran.domain.usecase.GetAllSurahsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// --- State ---
data class SurahListState(
    val surahs: List<Surah> = emptyList(),
    val filteredSurahs: List<Surah> = emptyList(),
    val searchQuery: String = ""
)

// --- Intent ---
sealed interface SurahListIntent {
    data class SearchQueryChanged(val query: String) : SurahListIntent
}

// --- ViewModel ---
class SurahListViewModel(
    private val getAllSurahs: GetAllSurahsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SurahListState())
    val state: StateFlow<SurahListState> = _state.asStateFlow()

    init {
        val surahs = getAllSurahs()
        _state.value = SurahListState(surahs = surahs, filteredSurahs = surahs)
    }

    fun onIntent(intent: SurahListIntent) {
        when (intent) {
            is SurahListIntent.SearchQueryChanged -> reduce(intent.query)
        }
    }

    private fun reduce(query: String) {
        val filtered = if (query.isBlank()) {
            _state.value.surahs
        } else {
            _state.value.surahs.filter {
                it.nameArabic.contains(query, ignoreCase = true) ||
                    it.nameEnglish.contains(query, ignoreCase = true) ||
                    it.id.toString() == query
            }
        }
        _state.value = _state.value.copy(
            searchQuery = query,
            filteredSurahs = filtered
        )
    }
}
