package com.udistrital.market.data.repository

import com.udistrital.market.model.User
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    /** Usuario con sesión iniciada, o null si no hay sesión. */
    val currentUser: StateFlow<User?>

    suspend fun login(email: String, password: String): Result<Unit>
    suspend fun register(name: String, email: String, faculty: String, password: String): Result<Unit>
    suspend fun sendPasswordReset(email: String): Result<Unit>
    suspend fun updateProfile(name: String, faculty: String): Result<Unit> = Result.success(Unit)
    fun logout()
}