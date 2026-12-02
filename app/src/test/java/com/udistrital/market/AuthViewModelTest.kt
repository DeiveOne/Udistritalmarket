package com.udistrital.market

import com.udistrital.market.data.firebase.FirebaseAuthRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthViewModelTest {

    @Test
    fun normalizeEmailAddsDomainIfMissing() {
        val result = FirebaseAuthRepository.normalizeEmail("estudiante")
        assertEquals("estudiante@udistrital.edu.co", result)
    }

    @Test
    fun normalizeEmailPreservesFullEmail() {
        val result = FirebaseAuthRepository.normalizeEmail("estudiante@udistrital.edu.co")
        assertEquals("estudiante@udistrital.edu.co", result)
    }

    @Test
    fun normalizeEmailTrimsWhitespace() {
        val result = FirebaseAuthRepository.normalizeEmail("  estudiante  ")
        assertEquals("estudiante@udistrital.edu.co", result)
    }
}