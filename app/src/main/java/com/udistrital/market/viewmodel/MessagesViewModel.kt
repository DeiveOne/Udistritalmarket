package com.udistrital.market.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udistrital.market.data.MockData
import com.udistrital.market.data.ServiceLocator
import com.udistrital.market.model.ChatPreview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MessagesViewModel : ViewModel() {
    val chats: StateFlow<List<ChatPreview>> = ServiceLocator.chat.getConversations()
        .map { conversations ->
            if (conversations.isEmpty()) MockData.chats else conversations
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MockData.chats
        )
}