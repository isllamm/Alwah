package com.hafiz.quran.presentation.home

import android.content.Context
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// --- Data ---
data class QuickJuz(
    val juzNumber: Int,
    val surahCount: Int,
    val hasAudio: Boolean
)

// --- State ---
data class HomeState(
    val totalSurahs: Int = 0,
    val memorizedCount: Int = 0,
    val inProgressCount: Int = 0,
    val notStartedCount: Int = 0,
    val lastPlayedSurah: Surah? = null,
    val lastPlayedSectionId: Int? = null,
    val recentSurahs: List<Surah> = emptyList(),
    val quickJuzList: List<QuickJuz> = emptyList()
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
    private val playerManager: AudioPlayerManager,
    private val context: Context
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

        // Build quick-access Juz list (only Juz with audio)
        val surahsByJuz = surahs.groupBy { it.juzNumber }
        val quickJuzList = (1..30).mapNotNull { juzNumber ->
            val juzSurahs = surahsByJuz[juzNumber] ?: emptyList()
            val hasAudio = juzSurahs.any { surah ->
                surah.sections.any { section ->
                    context.resources.getIdentifier(
                        section.audioFileName, "raw", context.packageName
                    ) != 0
                }
            }
            if (hasAudio || juzSurahs.isNotEmpty()) {
                QuickJuz(juzNumber, juzSurahs.size, hasAudio)
            } else null
        }

        _state.value = _state.value.copy(
            totalSurahs = surahs.size,
            quickJuzList = quickJuzList
        )

        viewModelScope.launch(Dispatchers.IO) {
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

                // Get recently accessed surahs (surahs with any status set)
                val activeSurahs = surahs.filter { surah ->
                    surah.sections.any { section ->
                        val key = "status_${surah.id}_${section.id}"
                        statuses[key] != null && statuses[key] != MemorizationStatus.NOT_STARTED
                    }
                }.take(5)

                _state.value = _state.value.copy(
                    memorizedCount = memorizedSurahs,
                    inProgressCount = inProgressSurahs,
                    notStartedCount = surahs.size - memorizedSurahs - inProgressSurahs,
                    lastPlayedSurah = lastPlayed.surah,
                    lastPlayedSectionId = lastPlayed.sectionId,
                    recentSurahs = activeSurahs
                )
            }
        }
    }
}
