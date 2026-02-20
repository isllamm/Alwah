package com.hafiz.quran.domain.usecase

import com.hafiz.quran.domain.model.Surah
import com.hafiz.quran.domain.repository.QuranRepository

class GetAllSurahsUseCase(private val repository: QuranRepository) {
    operator fun invoke(): List<Surah> = repository.getAllSurahs()
}
