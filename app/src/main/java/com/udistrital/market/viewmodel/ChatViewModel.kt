package com.udistrital.market.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.udistrital.market.R
import com.udistrital.market.data.ServiceLocator
import com.udistrital.market.model.Article
import com.udistrital.market.model.ChatMessage
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    val articleId: String = savedStateHandle.get<String>("articleId").orEmpty()
    val article: Article? = ServiceLocator.articles.byId(articleId)
    val sellerName: String = article?.sellerName ?: application.getString(R.string.chat_default_name)

    val messages: StateFlow<List<ChatMessage>> = ServiceLocator.chat.getMessages(articleId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    var input by mutableStateOf("")

    fun send() {
        val text = input.trim()
        if (text.isEmpty()) return
        input = ""

        viewModelScope.launch {
            ServiceLocator.chat.sendMessage(
                articleId = articleId,
                text = text,
                sellerId = article?.sellerId.orEmpty(),
                sellerName = article?.sellerName.orEmpty(),
                faculty = article?.faculty.orEmpty()
            )
        }
    }
}