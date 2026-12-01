package com.udistrital.market.viewmodel

import androidx.lifecycle.ViewModel
import com.udistrital.market.data.MockData
import com.udistrital.market.model.ChatPreview

class MessagesViewModel : ViewModel() {
    val chats: List<ChatPreview> = MockData.chats
}