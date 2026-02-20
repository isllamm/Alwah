package com.hafiz.quran.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hafiz.quran.data.player.AudioPlayerManager
import com.hafiz.quran.data.player.PlayerState
import com.hafiz.quran.domain.model.MemorizationStatus
import com.hafiz.quran.domain.model.Section
import com.hafiz.quran.domain.model.Surah
import com.hafiz.quran.domain.usecase.GetSectionsForSurahUseCase
import com.hafiz.quran.domain.usecase.GetSurahByIdUseCase
import com.hafiz.quran.domain.usecase.ObserveMemorizationStatusUseCase
import com.hafiz.quran.domain.usecase.SetLastPlayedUseCase
import com.hafiz.quran.domain.usecase.SetMemorizationStatusUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// --- State ---
data class PlayerUiState(
    val surah: Surah? = null,
    val currentSection: Section? = null,
    val sections: List<Section> = emptyList(),
    val currentSectionIndex: Int = 0,
    val playerState: PlayerState = PlayerState(),
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val isMemorized: Boolean = false
)

// --- Intent ---
sealed interface PlayerIntent {
    data object TogglePlayPause : PlayerIntent
    data class SeekTo(val position: Long) : PlayerIntent
    data object SeekForward : PlayerIntent
    data object SeekBackward : PlayerIntent
    data object PlayNext : PlayerIntent
    data object PlayPrevious : PlayerIntent
    data class SetPlaybackSpeed(val speed: Float) : PlayerIntent
    data class SetRepeatCount(val count: Int) : PlayerIntent
    data object ToggleMemorized : PlayerIntent
}

// --- ViewModel ---
class PlayerViewModel(
    private val getSurahById: GetSurahByIdUseCase,
    private val getSectionsForSurah: GetSectionsForSurahUseCase,
    private val observeStatuses: ObserveMemorizationStatusUseCase,
    private val setLastPlayed: SetLastPlayedUseCase,
    private val setStatus: SetMemorizationStatusUseCase,
    private val playerManager: AudioPlayerManager
) : ViewModel() {

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private var statusJob: Job? = null
    private var positionJob: Job? = null

    init {
        // Observe player state changes
        viewModelScope.launch(Dispatchers.Main) {
            playerManager.playerState.collect { playerState ->
                _state.value = _state.value.copy(playerState = playerState)
                if (playerState.currentSurahId > 0) {
                    loadSurahInfo(playerState.currentSurahId, playerState.currentSectionId)
                }
            }
        }

        // Lightweight position ticker — only runs while playing
        positionJob = viewModelScope.launch(Dispatchers.Main) {
            while (isActive) {
                delay(1000)
                if (_state.value.playerState.isPlaying) {
                    _state.value = _state.value.copy(
                        currentPosition = playerManager.getCurrentPosition(),
                        duration = playerManager.getDuration()
                    )
                }
            }
        }
    }

    /** Called from the composable when navigated with explicit surahId/sectionId */
    fun loadAndPlay(surahId: Int, sectionId: Int) {
        if (surahId <= 0) return
        viewModelScope.launch(Dispatchers.Main) {
            val surah = getSurahById(surahId)
            if (surah != null) {
                val sections = getSectionsForSurah(surahId)
                val section = sections.find { it.id == sectionId } ?: sections.firstOrNull()
                if (section != null) {
                    playerManager.play(
                        surahId = surahId,
                        sectionId = section.id,
                        audioFileName = section.audioFileName,
                        repeat = _state.value.playerState.repeatCount,
                        surahName = surah.nameArabic,
                        sectionInfo = "Ayahs ${section.startAyah} - ${section.endAyah}"
                    )
                    setLastPlayed(surahId, section.id)
                }
            }
        }
    }

    fun onIntent(intent: PlayerIntent) {
        when (intent) {
            PlayerIntent.TogglePlayPause -> playerManager.togglePlayPause()
            is PlayerIntent.SeekTo -> playerManager.seekTo(intent.position)
            PlayerIntent.SeekForward -> playerManager.seekForward()
            PlayerIntent.SeekBackward -> playerManager.seekBackward()
            PlayerIntent.PlayNext -> playNext()
            PlayerIntent.PlayPrevious -> playPrevious()
            is PlayerIntent.SetPlaybackSpeed -> playerManager.setPlaybackSpeed(intent.speed)
            is PlayerIntent.SetRepeatCount -> playerManager.setRepeatCount(intent.count)
            PlayerIntent.ToggleMemorized -> toggleMemorized()
        }
    }

    private fun loadSurahInfo(surahId: Int, sectionId: Int) {
        val surah = getSurahById(surahId) ?: return
        val sections = getSectionsForSurah(surahId)
        val currentSection = sections.find { it.id == sectionId }
        val currentIndex = sections.indexOfFirst { it.id == sectionId }

        _state.value = _state.value.copy(
            surah = surah,
            currentSection = currentSection,
            sections = sections,
            currentSectionIndex = currentIndex
        )

        // Cancel previous status observation and start new one
        statusJob?.cancel()
        statusJob = viewModelScope.launch(Dispatchers.IO) {
            observeStatuses.observe(surahId, sectionId).collect { status ->
                _state.value = _state.value.copy(
                    isMemorized = status == MemorizationStatus.MEMORIZED
                )
            }
        }
    }

    private fun playNext() {
        val currentState = _state.value
        val nextIndex = currentState.currentSectionIndex + 1
        if (nextIndex < currentState.sections.size) {
            val nextSection = currentState.sections[nextIndex]
            playerManager.play(
                surahId = currentState.surah?.id ?: return,
                sectionId = nextSection.id,
                audioFileName = nextSection.audioFileName,
                repeat = currentState.playerState.repeatCount,
                surahName = currentState.surah.nameArabic,
                sectionInfo = "Ayahs ${nextSection.startAyah} - ${nextSection.endAyah}"
            )
            viewModelScope.launch(Dispatchers.IO) {
                setLastPlayed(currentState.surah.id, nextSection.id)
            }
        }
    }

    private fun playPrevious() {
        val currentState = _state.value
        val prevIndex = currentState.currentSectionIndex - 1
        if (prevIndex >= 0) {
            val prevSection = currentState.sections[prevIndex]
            playerManager.play(
                surahId = currentState.surah?.id ?: return,
                sectionId = prevSection.id,
                audioFileName = prevSection.audioFileName,
                repeat = currentState.playerState.repeatCount,
                surahName = currentState.surah.nameArabic,
                sectionInfo = "Ayahs ${prevSection.startAyah} - ${prevSection.endAyah}"
            )
            viewModelScope.launch(Dispatchers.IO) {
                setLastPlayed(currentState.surah.id, prevSection.id)
            }
        }
    }

    private fun toggleMemorized() {
        val currentState = _state.value
        val surahId = currentState.surah?.id ?: return
        val sectionId = currentState.currentSection?.id ?: return
        val newStatus = if (currentState.isMemorized) {
            MemorizationStatus.IN_PROGRESS
        } else {
            MemorizationStatus.MEMORIZED
        }
        viewModelScope.launch(Dispatchers.IO) {
            setStatus(surahId, sectionId, newStatus)
        }
    }
}
