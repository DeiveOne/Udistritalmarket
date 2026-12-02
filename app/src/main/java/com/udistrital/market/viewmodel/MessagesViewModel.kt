package com.udistrital.market.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udistrital.market.data.ServiceLocator
import com.udistrital.market.model.ChatPreview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class MessagesViewModel : ViewModel() {
    val chats: StateFlow<List<ChatPreview>> = ServiceLocator.chat.getConversations()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}