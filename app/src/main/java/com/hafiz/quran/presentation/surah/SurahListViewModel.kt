package com.hafiz.quran.presentation.surah

import android.content.Context
import androidx.lifecycle.ViewModel
import com.hafiz.quran.domain.model.Surah
import com.hafiz.quran.domain.usecase.GetAllSurahsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// --- Data ---
data class JuzGroup(
    val juzNumber: Int,
    val surahCount: Int,
    val hasAudio: Boolean
)

// --- Juz List State ---
data class JuzListState(
    val juzGroups: List<JuzGroup> = emptyList()
)

// --- Surah List State ---
data class SurahListState(
    val juzNumber: Int = 0,
    val surahs: List<Surah> = emptyList(),
    val filteredSurahs: List<Surah> = emptyList(),
    val searchQuery: String = "",
    val hasAudio: Boolean = false
)

// --- Intent ---
sealed interface SurahListIntent {
    data class SearchQueryChanged(val query: String) : SurahListIntent
}

// --- Juz List ViewModel ---
class JuzListViewModel(
    private val getAllSurahs: GetAllSurahsUseCase,
    private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(JuzListState())
    val state: StateFlow<JuzListState> = _state.asStateFlow()

    init {
        val surahs = getAllSurahs()
        val surahsByJuz = surahs.groupBy { it.juzNumber }

        val juzGroups = (1..30).map { juzNumber ->
            val juzSurahs = surahsByJuz[juzNumber] ?: emptyList()
            val hasAudio = juzSurahs.any { surah ->
                surah.sections.any { section ->
                    val resId = context.resources.getIdentifier(
                        section.audioFileName, "raw", context.packageName
                    )
                    resId != 0
                }
            }
            JuzGroup(
                juzNumber = juzNumber,
                surahCount = juzSurahs.size,
                hasAudio = hasAudio
            )
        }
        _state.value = JuzListState(juzGroups = juzGroups)
    }
}

// --- Surah List ViewModel ---
class SurahListViewModel(
    private val getAllSurahs: GetAllSurahsUseCase,
    private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(SurahListState())
    val state: StateFlow<SurahListState> = _state.asStateFlow()

    fun loadSurahsForJuz(juzNumber: Int) {
        val allSurahs = getAllSurahs()
        val juzSurahs = allSurahs.filter { it.juzNumber == juzNumber }
        val hasAudio = juzSurahs.any { surah ->
            surah.sections.any { section ->
                val resId = context.resources.getIdentifier(
                    section.audioFileName, "raw", context.packageName
                )
                resId != 0
            }
        }
        _state.value = SurahListState(
            juzNumber = juzNumber,
            surahs = juzSurahs,
            filteredSurahs = juzSurahs,
            hasAudio = hasAudio
        )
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
