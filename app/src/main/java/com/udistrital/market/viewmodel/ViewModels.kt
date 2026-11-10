package com.udistrital.market.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udistrital.market.data.ArticleRepository
import com.udistrital.market.data.MockData
import com.udistrital.market.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LoginViewModel : ViewModel() {
    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var error by mutableStateOf(false)
        private set

    fun onEmailChange(v: String) { email = v.trim(); error = false }
    fun onPasswordChange(v: String) { password = v; error = false }

    // Por ahora solo valida que no esté vacío. Luego se conectará con Firebase Authentication.
    fun submit(onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) error = true else onSuccess()
    }
}

class HomeViewModel : ViewModel() {
    val query = MutableStateFlow("")
    val filter = MutableStateFlow<DealType?>(null)

    val articles: StateFlow<List<Article>> =
        combine(ArticleRepository.articles, query, filter) { list, q, f ->
            list.filter { a ->
                (f == null || a.dealType == f) &&
                    (q.isBlank() ||
                        a.title.contains(q, ignoreCase = true) ||
                        a.faculty.contains(q, ignoreCase = true) ||
                        a.subject.contains(q, ignoreCase = true))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ArticleRepository.articles.value)
}

class PublishViewModel : ViewModel() {
    var title by mutableStateOf("")
    var categoryIndex by mutableStateOf(0)
    var dealType by mutableStateOf(DealType.SALE)
    var price by mutableStateOf("")
    var description by mutableStateOf("")
    var facultyIndex by mutableStateOf(0)
    var subject by mutableStateOf("")
    var error by mutableStateOf(false)

    fun publish(): Boolean {
        if (title.isBlank() || (dealType == DealType.SALE && price.isBlank())) {
            error = true
            return false
        }
        val user = MockData.currentUser
        ArticleRepository.add(
            Article(
                id = System.currentTimeMillis().toString(),
                title = title.trim(),
                price = price.toIntOrNull() ?: 0,
                dealType = dealType,
                category = ItemCategory.entries[categoryIndex],
                faculty = MockData.faculties[facultyIndex],
                subject = subject,
                condition = "Usado",
                sellerName = user.name,
                sellerFaculty = user.faculty,
                rating = 4.9,
                description = description
            )
        )
        title = ""; price = ""; description = ""; subject = ""; error = false
        return true
    }
}

class ChatViewModel : ViewModel() {
    val messages = mutableStateListOf(
        ChatMessage("Hola Carlos! ¿Sigue disponible la calculadora? Me interesa verla mañana.", true, "9:41 AM"),
        ChatMessage(
            "¡Hola! Sí, aún la tengo disponible. Mañana estaré en la sede de Ingeniería en el bloque B " +
                "por la tarde. ¿Te queda fácil encontrarnos ahí?", false, "9:43 AM"
        )
    )
    var input by mutableStateOf("")

    fun send() {
        if (input.isBlank()) return
        val time = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        messages.add(ChatMessage(input.trim(), true, time))
        input = ""
    }
}
