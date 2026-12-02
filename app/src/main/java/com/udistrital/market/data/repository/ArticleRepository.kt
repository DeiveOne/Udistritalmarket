package com.udistrital.market.data.repository

import com.udistrital.market.model.Article
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface ArticleRepository {
    val articles: StateFlow<List<Article>>
    val favorites: StateFlow<Set<String>>

    /** true mientras se cargan los datos desde el servidor. */
    val isLoading: StateFlow<Boolean> get() = MutableStateFlow(false)

    /** Mensaje de error de red, o null si todo está bien. */
    val error: StateFlow<String?> get() = MutableStateFlow(null)

    fun byId(id: String): Article?
    suspend fun add(article: Article): Result<Unit>
    suspend fun add(article: Article, imageUri: android.net.Uri? = null): Result<Unit> = add(article)
    suspend fun deleteArticle(id: String): Result<Unit> = Result.success(Unit)
    suspend fun updateArticleStatus(id: String, status: String): Result<Unit> = Result.success(Unit)
    suspend fun updateArticleDetails(id: String, title: String, price: Int, description: String): Result<Unit> = Result.success(Unit)
    fun toggleFavorite(id: String)
}