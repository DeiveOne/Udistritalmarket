package com.udistrital.market.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.udistrital.market.data.ServiceLocator
import com.udistrital.market.model.Article
import com.udistrital.market.model.User
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {
    private val repo = ServiceLocator.articles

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

    val favoriteArticles: StateFlow<List<Article>> =
        combine(repo.articles, repo.favorites) { list, fav -> list.filter { it.id in fav } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateProfile(name: String, faculty: String, onDone: () -> Unit) {
        viewModelScope.launch {
            ServiceLocator.auth.updateProfile(name, faculty)
            onDone()
        }
    }

    private fun User?.orPlaceholder(): User =
        if (this == null || name.isBlank()) User("Estudiante UD", this?.faculty.orEmpty()) else this
}