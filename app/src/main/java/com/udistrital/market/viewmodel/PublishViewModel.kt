package com.udistrital.market.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udistrital.market.data.MockData
import com.udistrital.market.data.ServiceLocator
import com.udistrital.market.model.Article
import com.udistrital.market.model.DealType
import com.udistrital.market.model.ItemCategory
import kotlinx.coroutines.launch

class PublishViewModel : ViewModel() {
    var title by mutableStateOf("")
    var categoryIndex by mutableIntStateOf(0)
    var dealType by mutableStateOf(DealType.SALE)
    var price by mutableStateOf("")
    var description by mutableStateOf("")
    var facultyIndex by mutableIntStateOf(0)
    var subject by mutableStateOf("")
    var error by mutableStateOf(false)

    // Persona 2 agrega validaciones completas, estado de carga y notificación
    fun publish(): Boolean {
        if (title.isBlank() || (dealType == DealType.SALE && price.isBlank())) {
            error = true
            return false
        }
        val user = ServiceLocator.auth.currentUser.value ?: MockData.currentUser
        val article = Article(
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
        viewModelScope.launch { ServiceLocator.articles.add(article) }
        title = ""; price = ""; description = ""; subject = ""; error = false
        return true
    }
}