package com.udistrital.market.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udistrital.market.data.ServiceLocator
import com.udistrital.market.model.Article
import com.udistrital.market.model.User
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ProfileViewModel : ViewModel() {
    private val repo = ServiceLocator.articles

    /** Nunca vacío, para que el Avatar siempre tenga una inicial. */
    val user: StateFlow<User> = ServiceLocator.auth.currentUser
        .map { it.orPlaceholder() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ServiceLocator.auth.currentUser.value.orPlaceholder())

    val myArticles: StateFlow<List<Article>> =
        combine(repo.articles, user) { list, u -> list.filter { it.sellerName == u.name } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteArticles: StateFlow<List<Article>> =
        combine(repo.articles, repo.favorites) { list, fav -> list.filter { it.id in fav } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun User?.orPlaceholder(): User =
        if (this == null || name.isBlank()) User("?", this?.faculty.orEmpty()) else this
}