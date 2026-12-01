package com.udistrital.market.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.udistrital.market.model.ChatMessage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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