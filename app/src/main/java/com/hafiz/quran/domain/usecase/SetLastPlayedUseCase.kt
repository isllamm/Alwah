package com.hafiz.quran.domain.usecase

import com.hafiz.quran.domain.repository.QuranRepository

class SetLastPlayedUseCase(private val repository: QuranRepository) {
    suspend operator fun invoke(surahId: Int, sectionId: Int) {
        repository.setLastPlayed(surahId, sectionId)
    }
}
