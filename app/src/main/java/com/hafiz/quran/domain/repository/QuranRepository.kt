package com.hafiz.quran.domain.repository

import com.hafiz.quran.domain.model.MemorizationStatus
import com.hafiz.quran.domain.model.Section
import com.hafiz.quran.domain.model.Surah
import kotlinx.coroutines.flow.Flow

interface QuranRepository {
    fun getAllSurahs(): List<Surah>
    fun getSurahById(id: Int): Surah?
    fun getSectionsForSurah(surahId: Int): List<Section>
    fun getSectionStatus(surahId: Int, sectionId: Int): Flow<MemorizationStatus>
    suspend fun setSectionStatus(surahId: Int, sectionId: Int, status: MemorizationStatus)
    fun getAllStatuses(): Flow<Map<String, MemorizationStatus>>
    fun getLastPlayedSurahId(): Flow<Int?>
    fun getLastPlayedSectionId(): Flow<Int?>
    suspend fun setLastPlayed(surahId: Int, sectionId: Int)
}
