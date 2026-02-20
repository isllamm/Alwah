package com.hafiz.quran.domain.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class Section(
    val id: Int,
    val surahId: Int,
    val startAyah: Int,
    val endAyah: Int,
    val audioFileName: String
)
