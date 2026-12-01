package com.udistrital.market.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udistrital.market.data.ServiceLocator
import kotlinx.coroutines.launch

class ForgotPasswordViewModel : ViewModel() {
    var email by mutableStateOf("")
        private set
    var emailError by mutableStateOf<Int?>(null)
        private set
    var generalError by mutableStateOf<Int?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set

    fun onEmailChange(v: String) { email = v.trim(); emailError = null; generalError = null }

    fun submit(onSent: () -> Unit) {
        if (isLoading) return
        emailError = FormValidators.email(email)
        if (emailError != null) return

        viewModelScope.launch {
            isLoading = true
            val result = ServiceLocator.auth.sendPasswordReset(email)
            isLoading = false
            result
                .onSuccess { onSent() }
                .onFailure { generalError = authErrorMessage(it) }
        }
    }
}