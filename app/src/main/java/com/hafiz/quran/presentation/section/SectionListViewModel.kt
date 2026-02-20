package com.hafiz.quran.presentation.section

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hafiz.quran.data.player.AudioPlayerManager
import com.hafiz.quran.domain.model.MemorizationStatus
import com.hafiz.quran.domain.model.Section
import com.hafiz.quran.domain.model.Surah
import com.hafiz.quran.domain.usecase.GetSectionsForSurahUseCase
import com.hafiz.quran.domain.usecase.GetSurahByIdUseCase
import com.hafiz.quran.domain.usecase.ObserveMemorizationStatusUseCase
import com.hafiz.quran.domain.usecase.SetLastPlayedUseCase
import com.hafiz.quran.domain.usecase.SetMemorizationStatusUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// --- State ---
data class SectionListState(
    val surah: Surah? = null,
    val sections: List<Section> = emptyList(),
    val sectionStatuses: Map<Int, MemorizationStatus> = emptyMap()
)

// --- Intent ---
sealed interface SectionListIntent {
    data class PlaySection(val section: Section) : SectionListIntent
    data object PlayAll : SectionListIntent
}

// --- ViewModel ---
class SectionListViewModel(
    private val surahId: Int,
    private val getSurahById: GetSurahByIdUseCase,
    private val getSectionsForSurah: GetSectionsForSurahUseCase,
    private val observeStatuses: ObserveMemorizationStatusUseCase,
    private val setLastPlayed: SetLastPlayedUseCase,
    private val setStatus: SetMemorizationStatusUseCase,
    private val playerManager: AudioPlayerManager
) : ViewModel() {

    private val _state = MutableStateFlow(SectionListState())
    val state: StateFlow<SectionListState> = _state.asStateFlow()

    init {
        loadData()
    }

    fun onIntent(intent: SectionListIntent) {
        when (intent) {
            is SectionListIntent.PlaySection -> playSection(intent.section)
            SectionListIntent.PlayAll -> playAll()
        }
    }

    private fun loadData() {
        val surah = getSurahById(surahId)
        val sections = getSectionsForSurah(surahId)

        _state.value = SectionListState(surah = surah, sections = sections)

        viewModelScope.launch(Dispatchers.IO) {
            observeStatuses.observeAll().collect { allStatuses ->
                val statusMap = sections.associate { section ->
                    val key = "status_${surahId}_${section.id}"
                    section.id to (allStatuses[key] ?: MemorizationStatus.NOT_STARTED)
                }
                _state.value = _state.value.copy(sectionStatuses = statusMap)
            }
        }
    }

    private fun playSection(section: Section) {
        viewModelScope.launch(Dispatchers.IO) {
            setLastPlayed(surahId, section.id)
            val currentStatus = _state.value.sectionStatuses[section.id]
            if (currentStatus == MemorizationStatus.NOT_STARTED) {
                setStatus(surahId, section.id, MemorizationStatus.IN_PROGRESS)
            }
        }
        val surah = _state.value.surah
        playerManager.play(
            surahId = surahId,
            sectionId = section.id,
            audioFileName = section.audioFileName,
            surahName = surah?.nameArabic ?: surah?.nameEnglish,
            sectionInfo = "Ayahs ${section.startAyah} - ${section.endAyah}"
        )
    }

    private fun playAll() {
        val sections = _state.value.sections
        if (sections.isNotEmpty()) {
            playSection(sections.first())
        }
    }
}
