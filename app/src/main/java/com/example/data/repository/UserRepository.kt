package com.example.data.repository

import com.example.data.model.AdminConstants
import com.example.data.model.SubscriptionStatus
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class UserRepository {

    private val _currentUser = MutableStateFlow(
        UserProfile(
            id = "usr_fashion_vip",
            name = "Saptak Malik",
            email = "maliksaptak@gmail.com", // default to owner/admin email so all features & admin dashboard are seamlessly testable!
            phone = "+1 (555) 839-2041",
            freeGenerationsRemaining = 5,
            isPremium = true,
            subscriptionStatus = SubscriptionStatus.ACTIVE_MONTHLY,
            subscriptionPlan = "Trial AI VIP Premium ($2/mo)",
            subscriptionExpiryDate = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000),
            role = UserRole.ADMIN
        )
    )
    val currentUser: StateFlow<UserProfile> = _currentUser.asStateFlow()

    fun deductGenerationCredit(): Boolean {
        val user = _currentUser.value
        if (user.isPremium) {
            _currentUser.update { it.copy(totalTryOnsGenerated = it.totalTryOnsGenerated + 1) }
            return true
        }
        if (user.freeGenerationsRemaining > 0) {
            _currentUser.update {
                it.copy(
                    freeGenerationsRemaining = it.freeGenerationsRemaining - 1,
                    totalTryOnsGenerated = it.totalTryOnsGenerated + 1
                )
            }
            return true
        }
        return false
    }

    fun upgradeToPremium(plan: String = "Trial AI Premium ($2/month)") {
        _currentUser.update {
            it.copy(
                isPremium = true,
                subscriptionStatus = SubscriptionStatus.ACTIVE_MONTHLY,
                subscriptionPlan = plan,
                subscriptionExpiryDate = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000)
            )
        }
    }

    fun cancelSubscription() {
        _currentUser.update {
            it.copy(
                isPremium = false,
                subscriptionStatus = SubscriptionStatus.CANCELLED,
                subscriptionPlan = "Free Tier"
            )
        }
    }

    fun setFreeCredits(count: Int) {
        _currentUser.update { it.copy(freeGenerationsRemaining = count) }
    }

    fun loginWithGoogle(email: String, name: String) {
        val role = if (AdminConstants.isAdmin(email)) UserRole.ADMIN else UserRole.USER
        _currentUser.update {
            it.copy(
                id = "usr_g_" + email.hashCode().toString().takeLast(6),
                name = name,
                email = email,
                role = role
            )
        }
    }

    fun loginWithPhone(phoneNumber: String) {
        _currentUser.update {
            it.copy(
                id = "usr_ph_" + phoneNumber.hashCode().toString().takeLast(6),
                name = "Trial User",
                phone = phoneNumber,
                role = UserRole.USER
            )
        }
    }

    fun signOut() {
        _currentUser.value = UserProfile(
            id = "usr_guest_" + System.currentTimeMillis().toString().takeLast(5),
            name = "Guest User",
            email = "guest@trial.ai",
            phone = "",
            freeGenerationsRemaining = 5,
            isPremium = false,
            subscriptionStatus = SubscriptionStatus.FREE,
            role = UserRole.USER
        )
    }

    companion object {
        @Volatile
        private var INSTANCE: UserRepository? = null

        fun getInstance(): UserRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: UserRepository().also { INSTANCE = it }
            }
        }
    }
}
