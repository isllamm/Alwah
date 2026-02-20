package com.hafiz.quran.domain.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class Surah(
    val id: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val totalAyahs: Int,
    val juzNumber: Int,
    val sections: List<Section>
)
