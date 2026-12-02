package com.udistrital.market.data.fake

import com.udistrital.market.data.MockData
import com.udistrital.market.data.repository.ArticleRepository
import com.udistrital.market.model.Article
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Artículos en memoria. Persona 1 lo reemplaza por Firestore. */
class FakeArticleRepository : ArticleRepository {
    private val _articles = MutableStateFlow(MockData.articles)
    override val articles: StateFlow<List<Article>> = _articles.asStateFlow()

    private val _favorites = MutableStateFlow(setOf("1"))
    override val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    override fun byId(id: String): Article? = _articles.value.firstOrNull { it.id == id }

    override suspend fun add(article: Article): Result<Unit> = add(article, null)

    override suspend fun add(article: Article, imageUri: android.net.Uri?): Result<Unit> {
        val finalArticle = if (imageUri != null) article.copy(imageUrl = imageUri.toString()) else article
        _articles.update { listOf(finalArticle) + it }
        return Result.success(Unit)
    }

    override fun toggleFavorite(id: String) {
        _favorites.update { if (id in it) it - id else it + id }
    }
}