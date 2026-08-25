package com.example.data.model

data class StylistMessage(
    val id: String = System.currentTimeMillis().toString(),
    val sender: StylistSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val suggestedItems: List<ClothingItem> = emptyList(),
    val outfitTheme: String? = null,
    val stylingTips: List<String> = emptyList()
)

enum class StylistSender {
    USER,
    AI_STYLIST
}

data class AdminStats(
    val totalUsers: Int = 14280,
    val activeUsersToday: Int = 3890,
    val premiumSubscribers: Int = 1845,
    val freeUsers: Int = 12435,
    val totalGenerations: Int = 48920,
    val subscriptionRevenueMonthlyUsd: Double = 3690.0,
    val failedGenerations: Int = 32,
    val successRatePercent: Double = 99.3,
    val averageApiLatencyMs: Int = 1420,
    val storageUsedGb: Double = 42.8,
    val serverStatus: String = "All AI Engines Operational (Gemini 2.5/3.5 Active)"
)
