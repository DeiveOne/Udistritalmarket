package com.udistrital.market.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udistrital.market.R
import com.udistrital.market.data.MockData
import com.udistrital.market.data.ServiceLocator
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {
    val faculties: List<String> = MockData.faculties

    var name by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var facultyIndex by mutableIntStateOf(0)
        private set
    var password by mutableStateOf("")
        private set
    var confirm by mutableStateOf("")
        private set

    var nameError by mutableStateOf<Int?>(null)
        private set
    var emailError by mutableStateOf<Int?>(null)
        private set
    var passwordError by mutableStateOf<Int?>(null)
        private set
    var confirmError by mutableStateOf<Int?>(null)
        private set
    var generalError by mutableStateOf<Int?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set

    fun onNameChange(v: String) { name = v; nameError = null; generalError = null }
    fun onEmailChange(v: String) { email = v.trim(); emailError = null; generalError = null }
    fun onFacultyChange(i: Int) { facultyIndex = i }
    fun onPasswordChange(v: String) { password = v; passwordError = null; generalError = null }
    fun onConfirmChange(v: String) { confirm = v; confirmError = null; generalError = null }

    private fun validate(): Boolean {
        nameError = FormValidators.name(name)
        emailError = FormValidators.email(email)
        passwordError = FormValidators.password(password)
        confirmError = when {
            confirm.isEmpty() -> R.string.error_required
            confirm != password -> R.string.passwords_mismatch
            else -> null
        }
        return listOf(nameError, emailError, passwordError, confirmError).all { it == null }
    }

    fun submit(onSuccess: () -> Unit) {
        if (isLoading || !validate()) return
        val cleanName = name.trim()

        viewModelScope.launch {
            isLoading = true
            val result = ServiceLocator.auth.register(cleanName, email, faculties[facultyIndex], password)
            isLoading = false
            result
                .onSuccess {
                    ServiceLocator.notifications.push(
                        R.string.notif_welcome_title, R.string.notif_welcome_body, cleanName
                    )
                    onSuccess()
                }
                .onFailure { generalError = authErrorMessage(it) }
        }
    }
}