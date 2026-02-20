package com.hafiz.quran.domain.usecase

import com.hafiz.quran.domain.model.Surah
import com.hafiz.quran.domain.repository.QuranRepository

class GetSurahByIdUseCase(private val repository: QuranRepository) {
    operator fun invoke(id: Int): Surah? = repository.getSurahById(id)
}
