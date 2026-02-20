package com.hafiz.quran.data.repository

import com.hafiz.quran.data.local.ProgressDataStore
import com.hafiz.quran.data.local.QuranDataSource
import com.hafiz.quran.domain.model.MemorizationStatus
import com.hafiz.quran.domain.model.Section
import com.hafiz.quran.domain.model.Surah
import com.hafiz.quran.domain.repository.QuranRepository
import kotlinx.coroutines.flow.Flow

class QuranRepositoryImpl(
    private val dataSource: QuranDataSource,
    private val progressDataStore: ProgressDataStore
) : QuranRepository {

    private val surahs: List<Surah> by lazy {
        dataSource.loadQuranData().surahs
    }

    override fun getAllSurahs(): List<Surah> = surahs

    override fun getSurahById(id: Int): Surah? = surahs.find { it.id == id }

    override fun getSectionsForSurah(surahId: Int): List<Section> {
        return surahs.find { it.id == surahId }?.sections ?: emptyList()
    }

    override fun getSectionStatus(surahId: Int, sectionId: Int): Flow<MemorizationStatus> {
        return progressDataStore.getSectionStatus(surahId, sectionId)
    }

    override suspend fun setSectionStatus(surahId: Int, sectionId: Int, status: MemorizationStatus) {
        progressDataStore.setSectionStatus(surahId, sectionId, status)
    }

    override fun getAllStatuses(): Flow<Map<String, MemorizationStatus>> {
        return progressDataStore.getAllStatuses()
    }

    override fun getLastPlayedSurahId(): Flow<Int?> = progressDataStore.lastPlayedSurahId

    override fun getLastPlayedSectionId(): Flow<Int?> = progressDataStore.lastPlayedSectionId

    override suspend fun setLastPlayed(surahId: Int, sectionId: Int) {
        progressDataStore.setLastPlayed(surahId, sectionId)
    }
}
