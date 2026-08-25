package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "try_on_history")
data class TryOnEntity(
    @PrimaryKey val id: String,
    val timestamp: Long,
    val personImageBase64: String,
    val resultImageBase64: String,
    val itemsSummary: String,
    val itemsJson: String,
    val angleImagesJson: String,
    val fitAnalysis: String,
    val qualityScore: Int,
    val isFavorite: Boolean = false
)
