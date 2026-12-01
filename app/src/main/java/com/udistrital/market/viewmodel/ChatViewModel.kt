package com.udistrital.market.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.udistrital.market.R
import com.udistrital.market.data.ServiceLocator
import com.udistrital.market.model.Article
import com.udistrital.market.model.ChatMessage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val articleId: String = savedStateHandle.get<String>("articleId").orEmpty()
    val article: Article? = ServiceLocator.articles.byId(articleId)
    val sellerName: String = article?.sellerName ?: application.getString(R.string.chat_default_name)

    val messages = mutableStateListOf(
        ChatMessage(application.getString(R.string.chat_demo_mine), true, "9:41 AM"),
        ChatMessage(application.getString(R.string.chat_demo_reply), false, "9:43 AM")
    )
    var input by mutableStateOf("")

    fun send() {
        val text = input.trim()
        if (text.isEmpty()) return
        messages.add(ChatMessage(text, true, now()))
        input = ""

        // Respuesta simulada del vendedor + notificación interna
        viewModelScope.launch {
            delay(2500)
            messages.add(ChatMessage(getApplication<Application>().getString(R.string.chat_auto_reply), false, now()))
            ServiceLocator.notifications.push(R.string.notif_message_title, R.string.notif_message_body, sellerName)
        }
    }

    private fun now(): String = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
}