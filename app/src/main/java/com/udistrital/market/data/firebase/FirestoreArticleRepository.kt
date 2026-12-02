package com.udistrital.market.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.udistrital.market.data.MockData
import com.udistrital.market.data.repository.ArticleRepository
import com.udistrital.market.model.Article
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class FirestoreArticleRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ArticleRepository {

    private val _articles = MutableStateFlow<List<Article>>(emptyList())
    override val articles: StateFlow<List<Article>> = _articles.asStateFlow()

    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    override val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    override val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    override val error: StateFlow<String?> = _error.asStateFlow()

    private var articlesListener: ListenerRegistration? = null
    private var favoritesListener: ListenerRegistration? = null
    private var seedChecked = false

    init {
        // Las reglas de Firestore exigen sesión iniciada, así que se escucha solo con usuario autenticado
        auth.addAuthStateListener { start(it.currentUser?.uid) }
    }

    private fun start(uid: String?) {
        articlesListener?.remove()
        favoritesListener?.remove()
        articlesListener = null
        favoritesListener = null

        if (uid == null) {
            _articles.value = emptyList()
            _favorites.value = emptySet()
            _isLoading.value = false
            return
        }

        _isLoading.value = true
        _error.value = null

        articlesListener = db.collection(ARTICLES)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, e ->
                _isLoading.value = false
                if (e != null) {
                    _error.value = e.localizedMessage
                    return@addSnapshotListener
                }
                if (snap == null) return@addSnapshotListener
                _error.value = null

                // Primera vez: si la colección está vacía en el servidor, se suben los artículos de ejemplo
                if (!snap.metadata.isFromCache && snap.isEmpty && !seedChecked) {
                    seedChecked = true
                    seed(uid)
                }
                _articles.value = snap.documents.mapNotNull { it.toArticle() }
            }

        favoritesListener = db.collection(USERS).document(uid).collection(FAVORITES)
            .addSnapshotListener { snap, _ ->
                if (snap != null) _favorites.value = snap.documents.map { it.id }.toSet()
            }
    }

    private fun seed(uid: String) {
        val batch = db.batch()
        val now = System.currentTimeMillis()
        MockData.articles.forEachIndexed { i, article ->
            batch.set(
                db.collection(ARTICLES).document(article.id),
                article.toFirestoreMap(uid, now - i * 60_000L)
            )
        }
        batch.commit()
    }

    override fun byId(id: String): Article? = _articles.value.firstOrNull { it.id == id }

    override suspend fun add(article: Article): Result<Unit> = add(article, null)

    override suspend fun add(article: Article, imageUri: android.net.Uri?): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: "user_${System.currentTimeMillis()}"
        var imageUrl = article.imageUrl
        if (imageUri != null) {
            try {
                val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance().reference
                    .child("articles/${article.id}_${System.currentTimeMillis()}.jpg")
                storageRef.putFile(imageUri).await()
                imageUrl = storageRef.downloadUrl.await().toString()
            } catch (e: Exception) {
                e.printStackTrace()
                imageUrl = imageUri.toString()
            }
        }
        val finalArticle = article.copy(imageUrl = imageUrl)
        try {
            db.collection(ARTICLES).document(finalArticle.id)
                .set(finalArticle.toFirestoreMap(uid, System.currentTimeMillis()))
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        // Actualizamos inmediatamente el estado local para reflejo directo en la UI
        _articles.value = listOf(finalArticle) + _articles.value.filter { it.id != finalArticle.id }
        Unit
    }

    override fun toggleFavorite(id: String) {
        val uid = auth.currentUser?.uid ?: return
        val ref = db.collection(USERS).document(uid).collection(FAVORITES).document(id)
        if (id in _favorites.value) ref.delete()
        else ref.set(mapOf("addedAt" to System.currentTimeMillis()))
    }

    companion object {
        const val ARTICLES = "articles"
        const val USERS = "users"
        const val FAVORITES = "favorites"
    }
}