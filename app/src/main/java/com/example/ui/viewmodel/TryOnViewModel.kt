package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ClothingItem
import com.example.data.model.FashionCategory
import com.example.data.model.ThreeDAngle
import com.example.data.model.TryOnResult
import com.example.data.model.TryOnStatus
import com.example.data.model.UserProfile
import com.example.data.remote.GeminiTryOnService
import com.example.data.repository.SampleModel
import com.example.data.repository.SampleWardrobeRepository
import com.example.data.repository.TryOnRepository
import com.example.data.repository.UserRepository
import com.example.util.ImageUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class TryOnUiState(
    val selectedPersonBitmap: Bitmap? = null,
    val selectedPersonBase64: String? = null,
    val selectedPersonName: String = "Custom Photo",
    val selectedClothingItems: List<ClothingItem> = emptyList(),
    val status: TryOnStatus = TryOnStatus.IDLE,
    val progressMessage: String = "",
    val latestResult: TryOnResult? = null,
    val errorMessage: String? = null,
    val showLimitUpgradePrompt: Boolean = false,
    val isMultiItemMode: Boolean = true
)

class TryOnViewModel(application: Application) : AndroidViewModel(application) {

    private val userRepository = UserRepository.getInstance()
    private val tryOnRepository = TryOnRepository.getInstance(application)
    private val geminiService = GeminiTryOnService()

    private val _uiState = MutableStateFlow(TryOnUiState())
    val uiState: StateFlow<TryOnUiState> = _uiState.asStateFlow()

    val currentUser: StateFlow<UserProfile> = userRepository.currentUser

    val savedHistory: StateFlow<List<TryOnResult>> = tryOnRepository.savedHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Pre-load default fashion sample model and sample clothing for instant high-fashion try-on
        val defaultModel = SampleWardrobeRepository.sampleModels.first()
        val defaultPersonBmp = ImageUtils.base64ToBitmap(defaultModel.imageBase64)
        val defaultGarment = SampleWardrobeRepository.sampleGarments.first()

        _uiState.update {
            it.copy(
                selectedPersonBitmap = defaultPersonBmp,
                selectedPersonBase64 = defaultModel.imageBase64,
                selectedPersonName = defaultModel.name,
                selectedClothingItems = listOf(defaultGarment)
            )
        }
    }

    fun selectSampleModel(model: SampleModel) {
        val bmp = ImageUtils.base64ToBitmap(model.imageBase64)
        _uiState.update {
            it.copy(
                selectedPersonBitmap = bmp,
                selectedPersonBase64 = model.imageBase64,
                selectedPersonName = model.name
            )
        }
    }

    fun setCustomPersonUri(uri: Uri) {
        val bmp = ImageUtils.uriToBitmap(getApplication(), uri)
        if (bmp != null) {
            setCustomPersonBitmap(bmp, "Uploaded Portrait")
        }
    }

    fun setCustomPersonBitmap(bmp: Bitmap, name: String = "Camera Portrait") {
        val base64 = ImageUtils.bitmapToBase64(bmp)
        _uiState.update {
            it.copy(
                selectedPersonBitmap = bmp,
                selectedPersonBase64 = base64,
                selectedPersonName = name
            )
        }
    }

    fun addSampleGarment(item: ClothingItem) {
        _uiState.update { current ->
            if (current.selectedClothingItems.any { it.id == item.id }) {
                current
            } else {
                current.copy(selectedClothingItems = current.selectedClothingItems + item)
            }
        }
    }

    fun addCustomGarmentBitmap(bmp: Bitmap, itemName: String = "Camera Garment") {
        viewModelScope.launch {
            val base64 = ImageUtils.bitmapToBase64(bmp)
            val analysis = geminiService.analyzeGarment(bmp, itemName)
            val newItem = ClothingItem(
                id = UUID.randomUUID().toString(),
                name = itemName.ifBlank { "Custom ${analysis.category.displayName}" },
                category = analysis.category,
                imageBase64 = base64,
                description = analysis.description,
                isSample = false
            )
            _uiState.update {
                it.copy(selectedClothingItems = it.selectedClothingItems + newItem)
            }
        }
    }

    fun addCustomGarmentUri(uri: Uri, itemName: String = "Uploaded Item") {
        val bmp = ImageUtils.uriToBitmap(getApplication(), uri)
        if (bmp != null) {
            addCustomGarmentBitmap(bmp, itemName)
        }
    }

    fun removeClothingItem(itemId: String) {
        _uiState.update { current ->
            current.copy(selectedClothingItems = current.selectedClothingItems.filterNot { it.id == itemId })
        }
    }

    fun clearAllClothingItems() {
        _uiState.update { it.copy(selectedClothingItems = emptyList()) }
    }

    fun runVirtualTryOn() {
        val state = _uiState.value
        val personBmp = state.selectedPersonBitmap
        val items = state.selectedClothingItems

        if (personBmp == null) {
            _uiState.update { it.copy(errorMessage = "Please upload or select a person photograph first.") }
            return
        }

        if (items.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please select or upload at least one clothing item or accessory.") }
            return
        }

        val user = currentUser.value
        if (!user.isPremium && user.freeGenerationsRemaining <= 0) {
            _uiState.update {
                it.copy(
                    showLimitUpgradePrompt = true,
                    errorMessage = "You've used all 5 free try-ons. Upgrade to Premium for $2/month for unlimited generations."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    status = TryOnStatus.VALIDATING_INPUT,
                    progressMessage = "Analyzing photo...",
                    errorMessage = null
                )
            }

            try {
                delay(400)
                _uiState.update { it.copy(progressMessage = "Detecting body position & pose...") }
                delay(400)
                _uiState.update { it.copy(progressMessage = "Understanding outfit & fabric texture...") }
                delay(400)
                _uiState.update { it.copy(progressMessage = "Fitting clothing naturally with realistic folds...") }

                val result = tryOnRepository.generateVirtualTryOn(
                    personBitmap = personBmp,
                    clothingItems = items,
                    onProgress = { msg ->
                        _uiState.update { it.copy(progressMessage = msg) }
                    }
                )

                // Deduct credit ONLY after successful generation
                userRepository.deductGenerationCredit()

                _uiState.update {
                    it.copy(
                        status = TryOnStatus.COMPLETED,
                        progressMessage = "Complete!",
                        latestResult = result
                    )
                }
            } catch (e: Exception) {
                // NEVER deduct credit if failed
                _uiState.update {
                    it.copy(
                        status = TryOnStatus.FAILED,
                        errorMessage = "Something went wrong. Your try-on credit has not been deducted."
                    )
                }
            }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null, status = TryOnStatus.IDLE) }
    }

    fun dismissLimitPrompt() {
        _uiState.update { it.copy(showLimitUpgradePrompt = false) }
    }

    fun deleteHistoryItem(id: String) {
        viewModelScope.launch {
            tryOnRepository.deleteTryOn(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            tryOnRepository.clearAllHistory()
        }
    }
}
