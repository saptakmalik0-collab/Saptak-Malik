package com.example.data.model

data class UserProfile(
    val id: String = "user_trial_01",
    val name: String = "Fashion Explorer",
    val email: String = "fashion.lover@example.com",
    val phone: String = "+1 (555) 019-2834",
    val freeGenerationsRemaining: Int = 5,
    val isPremium: Boolean = false,
    val subscriptionStatus: SubscriptionStatus = SubscriptionStatus.FREE,
    val subscriptionPlan: String = "Free Tier",
    val subscriptionExpiryDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val totalTryOnsGenerated: Int = 0,
    val role: UserRole = UserRole.USER
)

enum class SubscriptionStatus {
    FREE,
    ACTIVE_MONTHLY,
    CANCELLED,
    EXPIRED
}

enum class UserRole {
    USER,
    ADMIN
}

object AdminConstants {
    const val OWNER_EMAIL = "maliksaptak@gmail.com"
    const val SECONDARY_ADMIN_EMAIL = "saptakmalik0@gmail.com"

    fun isAdmin(email: String?): Boolean {
        if (email == null) return false
        val normalized = email.trim().lowercase()
        return normalized == OWNER_EMAIL.lowercase() || normalized == SECONDARY_ADMIN_EMAIL.lowercase()
    }
}
