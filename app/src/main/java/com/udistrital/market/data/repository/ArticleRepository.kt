package com.udistrital.market.data.repository

import com.udistrital.market.model.Article
import kotlinx.coroutines.flow.StateFlow

interface ArticleRepository {
    val articles: StateFlow<List<Article>>
    val favorites: StateFlow<Set<String>>

    fun byId(id: String): Article?
    suspend fun add(article: Article): Result<Unit>
    fun toggleFavorite(id: String)
}