package com.hafiz.quran.domain.usecase

import com.hafiz.quran.domain.model.MemorizationStatus
import com.hafiz.quran.domain.repository.QuranRepository
import kotlinx.coroutines.flow.Flow

class ObserveMemorizationStatusUseCase(private val repository: QuranRepository) {
    fun observeAll(): Flow<Map<String, MemorizationStatus>> = repository.getAllStatuses()

    fun observe(surahId: Int, sectionId: Int): Flow<MemorizationStatus> =
        repository.getSectionStatus(surahId, sectionId)
}
