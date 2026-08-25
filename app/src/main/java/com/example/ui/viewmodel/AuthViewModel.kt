package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.model.UserProfile
import com.example.data.repository.UserRepository
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel : ViewModel() {

    private val userRepository = UserRepository.getInstance()
    val currentUser: StateFlow<UserProfile> = userRepository.currentUser

    fun signInWithGoogle(email: String = "maliksaptak@gmail.com", name: String = "Saptak Malik") {
        userRepository.loginWithGoogle(email, name)
    }

    fun signInWithPhone(phoneNumber: String) {
        userRepository.loginWithPhone(phoneNumber)
    }

    fun upgradeToPremium(plan: String = "Trial AI Premium ($2/month)") {
        userRepository.upgradeToPremium(plan)
    }

    fun cancelSubscription() {
        userRepository.cancelSubscription()
    }

    fun signOut() {
        userRepository.signOut()
    }
}
