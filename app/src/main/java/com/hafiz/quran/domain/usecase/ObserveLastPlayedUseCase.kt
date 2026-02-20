package com.hafiz.quran.domain.usecase

import com.hafiz.quran.domain.model.Surah
import com.hafiz.quran.domain.repository.QuranRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class LastPlayed(
    val surah: Surah?,
    val sectionId: Int?
)

class ObserveLastPlayedUseCase(
    private val repository: QuranRepository,
    private val getSurahById: GetSurahByIdUseCase
) {
    operator fun invoke(): Flow<LastPlayed> {
        return combine(
            repository.getLastPlayedSurahId(),
            repository.getLastPlayedSectionId()
        ) { surahId, sectionId ->
            LastPlayed(
                surah = surahId?.let { getSurahById(it) },
                sectionId = sectionId
            )
        }
    }
}
