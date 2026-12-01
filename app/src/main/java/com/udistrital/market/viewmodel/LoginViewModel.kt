package com.udistrital.market.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class LoginViewModel : ViewModel() {
    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var error by mutableStateOf(false)
        private set

    fun onEmailChange(v: String) { email = v.trim(); error = false }
    fun onPasswordChange(v: String) { password = v; error = false }

    // Persona 2 lo conecta con ServiceLocator.auth.login()
    fun submit(onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) error = true else onSuccess()
    }
}