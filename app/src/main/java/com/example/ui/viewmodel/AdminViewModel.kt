package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.model.AdminStats
import com.example.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AdminViewModel : ViewModel() {

    private val userRepository = UserRepository.getInstance()

    private val _stats = MutableStateFlow(AdminStats())
    val stats: StateFlow<AdminStats> = _stats.asStateFlow()

    fun resetSystemQuota() {
        _stats.update { it.copy(failedGenerations = 0, successRatePercent = 100.0) }
    }

    fun grantCreditsToUser(amount: Int) {
        userRepository.setFreeCredits(amount)
    }

    fun toggleUserPremiumStatus() {
        val user = userRepository.currentUser.value
        if (user.isPremium) {
            userRepository.cancelSubscription()
        } else {
            userRepository.upgradeToPremium()
        }
    }
}
