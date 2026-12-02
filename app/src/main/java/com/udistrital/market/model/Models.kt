package com.udistrital.market.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Science
import androidx.compose.ui.graphics.vector.ImageVector
import com.udistrital.market.R

enum class DealType(@StringRes val label: Int) {
    SALE(R.string.deal_sale),
    LOAN(R.string.deal_loan),
    EXCHANGE(R.string.deal_exchange)
}

enum class ItemCategory(@StringRes val label: Int, val icon: ImageVector) {
    BOOKS(R.string.cat_books, Icons.Filled.Book),
    CALCULATORS(R.string.cat_calculators, Icons.Filled.Calculate),
    LAB(R.string.cat_lab, Icons.Filled.Science),
    ELECTRONICS(R.string.cat_electronics, Icons.Filled.Memory),
    OTHER(R.string.cat_other, Icons.Filled.Inventory2)
}

enum class TxStatus(@StringRes val label: Int) {
    ON_SALE(R.string.status_on_sale),
    SOLD(R.string.status_sold),
    BOUGHT(R.string.status_bought)
}

data class Article(
    val id: String,
    val title: String,
    val price: Int,
    val dealType: DealType,
    val category: ItemCategory,
    val faculty: String,
    val subject: String,
    val condition: String,
    val sellerName: String,
    val sellerFaculty: String,
    val rating: Double,
    val description: String,
    /** UID de Firebase del vendedor. Lo llena el repositorio al publicar. */
    val sellerId: String = "",
    val imageUrl: String = "",
    val status: String = "ON_SALE"
)

data class User(val name: String, val faculty: String)

data class ChatPreview(
    val articleId: String,
    val name: String,
    val career: String,
    val lastMessage: String,
    val time: String,
    val chatId: String = articleId
)

data class ChatMessage(
    val text: String,
    val mine: Boolean,
    val time: String,
    val id: String = "",
    val senderId: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class Transaction(
    val title: String,
    val price: Int,
    val date: String,
    val status: TxStatus,
    val category: ItemCategory,
    val id: String = "",
    val articleId: String = "",
    val buyerId: String = "",
    val sellerId: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class AppNotification(val title: String, val body: String, val time: String)