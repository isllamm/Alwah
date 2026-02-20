package com.hafiz.quran.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class QuranData(
    val surahs: List<Surah>
)
