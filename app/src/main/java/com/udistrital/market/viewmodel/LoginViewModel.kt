package com.udistrital.market.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udistrital.market.R
import com.udistrital.market.data.ServiceLocator
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set

    var emailError by mutableStateOf<Int?>(null)
        private set
    var passwordError by mutableStateOf<Int?>(null)
        private set
    var generalError by mutableStateOf<Int?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set

    fun onEmailChange(v: String) { email = v.trim(); emailError = null; generalError = null }
    fun onPasswordChange(v: String) { password = v; passwordError = null; generalError = null }

    fun submit(onSuccess: () -> Unit) {
        if (isLoading) return
        emailError = FormValidators.email(email)
        passwordError = if (password.isEmpty()) R.string.error_required else null
        if (emailError != null || passwordError != null) return

        viewModelScope.launch {
            isLoading = true
            val result = ServiceLocator.auth.login(email, password)
            isLoading = false
            result
                .onSuccess { onSuccess() }
                .onFailure { generalError = authErrorMessage(it) }
        }
    }
}