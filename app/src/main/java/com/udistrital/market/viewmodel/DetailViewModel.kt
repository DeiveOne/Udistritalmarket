package com.udistrital.market.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.udistrital.market.data.ServiceLocator
import com.udistrital.market.model.Article
import com.udistrital.market.model.TxStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** El articleId llega solo desde la ruta "detail/{articleId}" gracias a SavedStateHandle. */
class DetailViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val repo = ServiceLocator.articles
    private val articleId: String = savedStateHandle.get<String>("articleId").orEmpty()

    val article: StateFlow<Article?> = repo.articles
        .map { list -> list.firstOrNull { it.id == articleId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repo.byId(articleId))

    val isFavorite: StateFlow<Boolean> = repo.favorites
        .map { articleId in it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), articleId in repo.favorites.value)

    val isOwnArticle: StateFlow<Boolean> = combine(article, ServiceLocator.auth.currentUser) { a, u ->
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (a == null) false
        else (uid != null && a.sellerId == uid) || (u != null && a.sellerName.equals(u.name, ignoreCase = true))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun toggleFavorite() = repo.toggleFavorite(articleId)

    fun contactSeller(onSuccess: () -> Unit) {
        val a = article.value ?: return
        viewModelScope.launch {
            ServiceLocator.transactions.createTransaction(a)
            onSuccess()
        }
    }

    fun deleteArticle(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.deleteArticle(articleId)
            onDone()
        }
    }

    fun updateStatus(newStatus: String) {
        confirmStatusChange(newStatus)
    }

    fun confirmStatusChange(newStatus: String, onDone: () -> Unit = {}) {
        val a = article.value ?: return
        viewModelScope.launch {
            repo.updateArticleStatus(articleId, newStatus)
            if (newStatus == "SOLD") {
                ServiceLocator.transactions.createTransaction(a, TxStatus.SOLD)
            }
            onDone()
        }
    }

    fun updateDetails(title: String, price: Int, description: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.updateArticleDetails(articleId, title, price, description)
            onDone()
        }
    }
}