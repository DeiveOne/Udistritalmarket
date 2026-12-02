package com.udistrital.market.data.firebase

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.udistrital.market.data.repository.ArticleRepository
import com.udistrital.market.model.Article
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream

class FirestoreArticleRepository(
    private val context: Context? = null,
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

    init {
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

                _articles.value = snap.documents.mapNotNull { it.toArticle() }
            }

        favoritesListener = db.collection(USERS).document(uid).collection(FAVORITES)
            .addSnapshotListener { snap, _ ->
                if (snap != null) _favorites.value = snap.documents.map { it.id }.toSet()
            }
    }

    override fun byId(id: String): Article? = _articles.value.firstOrNull { it.id == id }

    override suspend fun add(article: Article): Result<Unit> = add(article, null)

    override suspend fun add(article: Article, imageUri: android.net.Uri?): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: "user_${System.currentTimeMillis()}"
        var imageUrl = article.imageUrl
        if (imageUri != null && imageUrl.isBlank()) {
            try {
                val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance().reference
                    .child("articles/${article.id}_${System.currentTimeMillis()}.jpg")
                storageRef.putFile(imageUri).await()
                imageUrl = storageRef.downloadUrl.await().toString()
            } catch (e: Exception) {
                e.printStackTrace()
                imageUrl = uriToBase64(imageUri) ?: imageUri.toString()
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
        _articles.value = listOf(finalArticle) + _articles.value.filter { it.id != finalArticle.id }
        Unit
    }

    override suspend fun deleteArticle(id: String): Result<Unit> = runCatching {
        try {
            db.collection(ARTICLES).document(id).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _articles.value = _articles.value.filter { it.id != id }
        Unit
    }

    override suspend fun updateArticleStatus(id: String, status: String): Result<Unit> = runCatching {
        try {
            db.collection(ARTICLES).document(id).update("status", status).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _articles.value = _articles.value.map {
            if (it.id == id) it.copy(status = status) else it
        }
        Unit
    }

    override suspend fun updateArticleDetails(
        id: String,
        title: String,
        price: Int,
        description: String
    ): Result<Unit> = runCatching {
        val trimmedTitle = title.trim()
        val trimmedDesc = description.trim()
        try {
            db.collection(ARTICLES).document(id).update(
                mapOf(
                    "title" to trimmedTitle,
                    "price" to price,
                    "description" to trimmedDesc
                )
            ).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _articles.value = _articles.value.map {
            if (it.id == id) it.copy(title = trimmedTitle, price = price, description = trimmedDesc) else it
        }
        Unit
    }

    private fun uriToBase64(uri: android.net.Uri): String? {
        val ctx = context ?: return null
        return try {
            val bytes = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            if (bitmap != null) {
                val scaled = scaleBitmap(bitmap, 600)
                val baos = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, 60, baos)
                val compressedBytes = baos.toByteArray()
                "data:image/jpeg;base64," + Base64.encodeToString(compressedBytes, Base64.NO_WRAP)
            } else {
                "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun scaleBitmap(bm: Bitmap, maxDim: Int): Bitmap {
        val w = bm.width
        val h = bm.height
        if (w <= maxDim && h <= maxDim) return bm
        val aspect = w.toFloat() / h.toFloat()
        val (targetW, targetH) = if (w > h) maxDim to (maxDim / aspect).toInt() else (maxDim * aspect).toInt() to maxDim
        return Bitmap.createScaledBitmap(bm, targetW, targetH, true)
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