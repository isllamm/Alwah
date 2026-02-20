package com.hafiz.quran.domain.usecase

import com.hafiz.quran.domain.model.Section
import com.hafiz.quran.domain.repository.QuranRepository

class GetSectionsForSurahUseCase(private val repository: QuranRepository) {
    operator fun invoke(surahId: Int): List<Section> = repository.getSectionsForSurah(surahId)
}
