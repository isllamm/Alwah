package com.hafiz.quran.domain.usecase

import com.hafiz.quran.domain.model.MemorizationStatus
import com.hafiz.quran.domain.repository.QuranRepository

class SetMemorizationStatusUseCase(private val repository: QuranRepository) {
    suspend operator fun invoke(surahId: Int, sectionId: Int, status: MemorizationStatus) {
        repository.setSectionStatus(surahId, sectionId, status)
    }
}
