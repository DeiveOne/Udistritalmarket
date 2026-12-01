package com.udistrital.market.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udistrital.market.data.ServiceLocator
import com.udistrital.market.model.Article
import com.udistrital.market.model.DealType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class HomeViewModel : ViewModel() {
    private val repo = ServiceLocator.articles

    val query = MutableStateFlow("")
    val filter = MutableStateFlow<DealType?>(null)

    val isLoading: StateFlow<Boolean> = repo.isLoading
    val error: StateFlow<String?> = repo.error

    val articles: StateFlow<List<Article>> =
        combine(repo.articles, query, filter) { list, q, f ->
            list.filter { a ->
                (f == null || a.dealType == f) &&
                        (q.isBlank() ||
                                a.title.contains(q, ignoreCase = true) ||
                                a.faculty.contains(q, ignoreCase = true) ||
                                a.subject.contains(q, ignoreCase = true))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repo.articles.value)
}