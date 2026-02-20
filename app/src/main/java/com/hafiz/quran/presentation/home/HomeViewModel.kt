package com.hafiz.quran.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hafiz.quran.data.player.AudioPlayerManager
import com.hafiz.quran.domain.model.MemorizationStatus
import com.hafiz.quran.domain.model.Surah
import com.hafiz.quran.domain.usecase.GetAllSurahsUseCase
import com.hafiz.quran.domain.usecase.ObserveLastPlayedUseCase
import com.hafiz.quran.domain.usecase.ObserveMemorizationStatusUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// --- State ---
data class HomeState(
    val totalSurahs: Int = 0,
    val memorizedCount: Int = 0,
    val inProgressCount: Int = 0,
    val lastPlayedSurah: Surah? = null,
    val lastPlayedSectionId: Int? = null,
    val surahs: List<Surah> = emptyList()
)

// --- Intent ---
sealed interface HomeIntent {
    data object LoadData : HomeIntent
}

// --- ViewModel ---
class HomeViewModel(
    private val getAllSurahs: GetAllSurahsUseCase,
    private val observeLastPlayed: ObserveLastPlayedUseCase,
    private val observeStatuses: ObserveMemorizationStatusUseCase,
    private val playerManager: AudioPlayerManager
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        onIntent(HomeIntent.LoadData)
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.LoadData -> loadData()
        }
    }

    private fun loadData() {
        val surahs = getAllSurahs()
        _state.value = reduce(_state.value, surahs)

        viewModelScope.launch {
            combine(
                observeStatuses.observeAll(),
                observeLastPlayed()
            ) { statuses, lastPlayed ->
                Pair(statuses, lastPlayed)
            }.collect { (statuses, lastPlayed) ->
                val memorizedSurahs = surahs.count { surah ->
                    surah.sections.all { section ->
                        val key = "status_${surah.id}_${section.id}"
                        statuses[key] == MemorizationStatus.MEMORIZED
                    }
                }
                val inProgressSurahs = surahs.count { surah ->
                    surah.sections.any { section ->
                        val key = "status_${surah.id}_${section.id}"
                        statuses[key] == MemorizationStatus.IN_PROGRESS ||
                            statuses[key] == MemorizationStatus.MEMORIZED
                    } && !surah.sections.all { section ->
                        val key = "status_${surah.id}_${section.id}"
                        statuses[key] == MemorizationStatus.MEMORIZED
                    }
                }

                _state.value = _state.value.copy(
                    memorizedCount = memorizedSurahs,
                    inProgressCount = inProgressSurahs,
                    lastPlayedSurah = lastPlayed.surah,
                    lastPlayedSectionId = lastPlayed.sectionId
                )
            }
        }
    }

    private fun reduce(currentState: HomeState, surahs: List<Surah>): HomeState {
        return currentState.copy(
            totalSurahs = surahs.size,
            surahs = surahs
        )
    }
}
