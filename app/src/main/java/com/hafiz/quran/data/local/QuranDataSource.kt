package com.hafiz.quran.data.local

import android.content.Context
import android.util.Log
import com.hafiz.quran.domain.model.QuranData
import kotlinx.serialization.json.Json

class QuranDataSource(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    fun loadQuranData(): QuranData {
        return try {
            val jsonString = context.assets.open("quran_data.json")
                .bufferedReader()
                .use { it.readText() }
            json.decodeFromString<QuranData>(jsonString)
        } catch (e: Exception) {
            Log.e("QuranDataSource", "Failed to load quran data", e)
            QuranData(surahs = emptyList())
        }
    }
}
