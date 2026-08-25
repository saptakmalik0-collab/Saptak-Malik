package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ClothingItem
import com.example.data.model.StylistMessage
import com.example.data.model.StylistSender
import com.example.data.remote.GeminiTryOnService
import com.example.data.repository.SampleWardrobeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StylistUiState(
    val messages: List<StylistMessage> = emptyList(),
    val isTyping: Boolean = false,
    val quickPrompts: List<String> = listOf(
        "Which jacket goes with this shirt?",
        "Create a luxury casual outfit",
        "Try an elegant formal evening look",
        "Suggest accessories for this outfit",
        "Create a trendy streetwear outfit",
        "What shoes match these pants?"
    )
)

class StylistViewModel : ViewModel() {

    private val geminiService = GeminiTryOnService()

    private val _uiState = MutableStateFlow(
        StylistUiState(
            messages = listOf(
                StylistMessage(
                    id = "init_01",
                    sender = StylistSender.AI_STYLIST,
                    text = "Welcome to Trial AI Stylist! ✨\nI'm your personal fashion director. Ask me for outfit curation, color coordination, occasion styling, or multi-garment pairings.",
                    stylingTips = listOf("Color balance: 60-30-10 rule", "Mix structured outer layers with relaxed basics", "Elevate with statement timepieces")
                )
            )
        )
    )
    val uiState: StateFlow<StylistUiState> = _uiState.asStateFlow()

    fun sendMessage(userText: String, currentItems: List<ClothingItem> = emptyList()) {
        if (userText.isBlank()) return

        val userMsg = StylistMessage(
            id = System.currentTimeMillis().toString(),
            sender = StylistSender.USER,
            text = userText.trim()
        )

        _uiState.update {
            it.copy(
                messages = it.messages + userMsg,
                isTyping = true
            )
        }

        viewModelScope.launch {
            val responseText = geminiService.getStylistAdvice(userText, currentItems)

            // Suggest relevant wardrobe items if matching prompt
            val suggested = mutableListOf<ClothingItem>()
            val lower = userText.lowercase()
            if (lower.contains("jacket") || lower.contains("casual")) {
                suggested.add(SampleWardrobeRepository.sampleGarments.first { it.category.name == "JACKET" })
            }
            if (lower.contains("formal") || lower.contains("dress") || lower.contains("party")) {
                suggested.add(SampleWardrobeRepository.sampleGarments.first { it.category.name == "DRESS" })
            }
            if (lower.contains("shoes") || lower.contains("sneaker")) {
                suggested.add(SampleWardrobeRepository.sampleGarments.first { it.category.name == "SHOES" })
            }
            if (lower.contains("accessor") || lower.contains("watch")) {
                suggested.add(SampleWardrobeRepository.sampleGarments.first { it.category.name == "WATCH" })
            }

            val stylistMsg = StylistMessage(
                id = (System.currentTimeMillis() + 1).toString(),
                sender = StylistSender.AI_STYLIST,
                text = responseText,
                suggestedItems = suggested
            )

            _uiState.update {
                it.copy(
                    messages = it.messages + stylistMsg,
                    isTyping = false
                )
            }
        }
    }
}
