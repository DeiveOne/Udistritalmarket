package com.udistrital.market.data.fake

import com.udistrital.market.data.MockData
import com.udistrital.market.data.repository.AuthRepository
import com.udistrital.market.model.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Autenticación en memoria (sin internet). Persona 1 la reemplaza por Firebase. */
class FakeAuthRepository : AuthRepository {
    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    override suspend fun login(email: String, password: String): Result<Unit> {
        delay(500)
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Credenciales inválidas"))
        }
        _currentUser.value = MockData.currentUser
        return Result.success(Unit)
    }

    override suspend fun register(name: String, email: String, faculty: String, password: String): Result<Unit> {
        delay(500)
        _currentUser.value = User(name, faculty)
        return Result.success(Unit)
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> {
        delay(500)
        return Result.success(Unit)
    }

    override fun logout() {
        _currentUser.value = null
    }
}