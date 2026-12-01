package com.udistrital.market.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udistrital.market.data.ServiceLocator
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var error by mutableStateOf(false)
        private set
    var isLoading by mutableStateOf(false)
        private set

    fun onEmailChange(v: String) { email = v.trim(); error = false }
    fun onPasswordChange(v: String) { password = v; error = false }

    // Persona 2 agrega mensajes de error más específicos y el indicador de carga en la pantalla
    fun submit(onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            error = true
            return
        }
        if (isLoading) return
        viewModelScope.launch {
            isLoading = true
            val result = ServiceLocator.auth.login(email, password)
            isLoading = false
            if (result.isSuccess) onSuccess() else error = true
        }
    }
}