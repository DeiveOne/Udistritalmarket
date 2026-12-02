package com.udistrital.market.data.repository

import com.udistrital.market.model.ChatMessage
import com.udistrital.market.model.ChatPreview
import kotlinx.coroutines.flow.StateFlow

interface ChatRepository {
    fun getConversations(): StateFlow<List<ChatPreview>>
    fun getMessages(articleId: String): StateFlow<List<ChatMessage>>
    suspend fun sendMessage(
        articleId: String,
        text: String,
        sellerId: String = "",
        sellerName: String = "",
        faculty: String = ""
    ): Result<Unit>
}