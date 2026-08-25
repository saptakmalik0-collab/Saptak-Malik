package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import com.example.data.local.AppDatabase
import com.example.data.local.TryOnDao
import com.example.data.local.TryOnEntity
import com.example.data.model.ClothingItem
import com.example.data.model.TryOnResult
import com.example.data.remote.GeminiTryOnService
import com.example.data.remote.VirtualTryOnOutput
import com.example.util.ImageUtils
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class TryOnRepository(
    private val tryOnDao: TryOnDao,
    private val geminiService: GeminiTryOnService = GeminiTryOnService()
) {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val mapAdapter = moshi.adapter<Map<String, String>>(
        Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
    )

    val savedHistory: Flow<List<TryOnResult>> = tryOnDao.getAllHistory().map { entities ->
        entities.map { entity ->
            val angleMap = try {
                mapAdapter.fromJson(entity.angleImagesJson).orEmpty()
            } catch (e: Exception) {
                emptyMap()
            }
            TryOnResult(
                id = entity.id,
                timestamp = entity.timestamp,
                personImageBase64 = entity.personImageBase64,
                resultImageBase64 = entity.resultImageBase64,
                clothingItems = emptyList(),
                angleImagesBase64 = angleMap,
                fitAnalysis = entity.fitAnalysis,
                qualityScore = entity.qualityScore,
                isSaved = true
            )
        }
    }

    suspend fun generateVirtualTryOn(
        personBitmap: Bitmap,
        clothingItems: List<ClothingItem>,
        onProgress: (String) -> Unit
    ): TryOnResult {
        val output: VirtualTryOnOutput = geminiService.performVirtualTryOn(
            personBitmap = personBitmap,
            clothingItems = clothingItems,
            onProgress = onProgress
        )

        val id = UUID.randomUUID().toString()
        val personBase64 = ImageUtils.bitmapToBase64(personBitmap)
        val angleJson = mapAdapter.toJson(output.angleViewsBase64)
        val itemsSummary = clothingItems.joinToString(", ") { "${it.name} (${it.category.displayName})" }

        val entity = TryOnEntity(
            id = id,
            timestamp = System.currentTimeMillis(),
            personImageBase64 = personBase64,
            resultImageBase64 = output.resultImageBase64,
            itemsSummary = itemsSummary,
            itemsJson = "",
            angleImagesJson = angleJson,
            fitAnalysis = output.fitNotes,
            qualityScore = output.qualityScore,
            isFavorite = false
        )
        tryOnDao.insertTryOn(entity)

        return TryOnResult(
            id = id,
            timestamp = entity.timestamp,
            personImageBase64 = personBase64,
            resultImageBase64 = output.resultImageBase64,
            clothingItems = clothingItems,
            angleImagesBase64 = output.angleViewsBase64,
            fitAnalysis = output.fitNotes,
            qualityScore = output.qualityScore,
            isSaved = true
        )
    }

    suspend fun deleteTryOn(id: String) {
        tryOnDao.deleteById(id)
    }

    suspend fun clearAllHistory() {
        tryOnDao.clearAll()
    }

    companion object {
        @Volatile
        private var INSTANCE: TryOnRepository? = null

        fun getInstance(context: Context): TryOnRepository {
            return INSTANCE ?: synchronized(this) {
                val db = AppDatabase.getInstance(context)
                val repo = TryOnRepository(db.tryOnDao())
                INSTANCE = repo
                repo
            }
        }
    }
}
