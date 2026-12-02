package com.udistrital.market.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.udistrital.market.data.ServiceLocator
import com.udistrital.market.model.Article
import com.udistrital.market.model.TxStatus
import com.udistrital.market.model.User
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

class ProfileViewModel : ViewModel() {
    private val repo = ServiceLocator.articles
    private val txRepo = ServiceLocator.transactions

    /** Nunca vacío, para que el Avatar siempre tenga una inicial. */
    val user: StateFlow<User> = ServiceLocator.auth.currentUser
        .map { it.orPlaceholder() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ServiceLocator.auth.currentUser.value.orPlaceholder())

    val myArticles: StateFlow<List<Article>> =
        combine(repo.articles, user) { list, u ->
            val uid = FirebaseAuth.getInstance().currentUser?.uid
            list.filter { a ->
                (uid != null && a.sellerId == uid) || a.sellerName.equals(u.name, ignoreCase = true)
            }
        }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeArticles: StateFlow<List<Article>> = myArticles.map { list ->
        list.filter { it.status == "ON_SALE" || it.status == "ON_LOAN" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val archivedArticles: StateFlow<List<Article>> = myArticles.map { list ->
        list.filter { it.status == "SOLD" || it.status == "PAUSED" || it.status == "ARCHIVED" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteArticles: StateFlow<List<Article>> =
        combine(repo.articles, repo.favorites) { list, fav -> list.filter { it.id in fav } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Conteo de ventas en tiempo real (artículos vendidos y transacciones de venta). */
    val salesCount: StateFlow<Int> = combine(myArticles, txRepo.transactions) { articles, txs ->
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        val soldArticles = articles.count { it.status == "SOLD" }
        val soldTxs = txs.count { t ->
            t.status == TxStatus.SOLD && (uid == null || t.sellerId == uid) &&
                    articles.none { a -> a.id == t.articleId && a.status == "SOLD" }
        }
        soldArticles + soldTxs
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    /** Calificación promedio en tiempo real de las publicaciones del usuario. */
    val userRating: StateFlow<String> = myArticles.map { list ->
        if (list.isEmpty()) {
            "5.0"
        } else {
            val avg = list.map { it.rating }.average()
            "%.1f".format(Locale.US, avg)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "5.0")

    fun updateProfile(name: String, faculty: String, onDone: () -> Unit) {
        viewModelScope.launch {
            ServiceLocator.auth.updateProfile(name, faculty)
            onDone()
        }
    }

    fun updateArticleStatus(articleId: String, newStatus: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.updateArticleStatus(articleId, newStatus)
            if (newStatus == "SOLD") {
                val article = repo.byId(articleId)
                if (article != null) {
                    txRepo.createTransaction(article, TxStatus.SOLD)
                }
            }
            onDone()
        }
    }

    private fun User?.orPlaceholder(): User =
        if (this == null || name.isBlank()) User("Estudiante UD", this?.faculty.orEmpty()) else this
}