package com.udistrital.market.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.Filter
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.udistrital.market.data.MockData
import com.udistrital.market.data.repository.TransactionRepository
import com.udistrital.market.model.Article
import com.udistrital.market.model.ItemCategory
import com.udistrital.market.model.Transaction
import com.udistrital.market.model.TxStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FirestoreTransactionRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : TransactionRepository {

    private val _transactions = MutableStateFlow<List<Transaction>>(MockData.transactions)
    override val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private var listener: ListenerRegistration? = null

    init {
        auth.addAuthStateListener { firebaseAuth ->
            startListener(firebaseAuth.currentUser?.uid)
        }
    }

    private fun startListener(uid: String?) {
        listener?.remove()
        listener = null
        if (uid == null) {
            _transactions.value = MockData.transactions
            return
        }

        listener = db.collection(TRANSACTIONS)
            .where(
                Filter.or(
                    Filter.equalTo("buyerId", uid),
                    Filter.equalTo("sellerId", uid)
                )
            )
            .addSnapshotListener { snap, _ ->
                if (snap == null || snap.isEmpty) return@addSnapshotListener
                val list = snap.documents.mapNotNull { doc ->
                    val title = doc.getString("title") ?: return@mapNotNull null
                    val price = (doc.getLong("price") ?: 0L).toInt()
                    val statusStr = doc.getString("status") ?: TxStatus.ON_SALE.name
                    val categoryStr = doc.getString("category") ?: ItemCategory.OTHER.name
                    val ts = doc.getLong("timestamp") ?: System.currentTimeMillis()

                    Transaction(
                        title = title,
                        price = price,
                        date = formatDate(ts),
                        status = enumOrDefault(statusStr, TxStatus.ON_SALE),
                        category = enumOrDefault(categoryStr, ItemCategory.OTHER),
                        id = doc.id,
                        articleId = doc.getString("articleId").orEmpty(),
                        buyerId = doc.getString("buyerId").orEmpty(),
                        sellerId = doc.getString("sellerId").orEmpty(),
                        timestamp = ts
                    )
                }
                if (list.isNotEmpty()) _transactions.value = list
            }
    }

    override suspend fun createTransaction(article: Article, type: TxStatus): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: error("Debes iniciar sesión")
        val now = System.currentTimeMillis()
        val docRef = db.collection(TRANSACTIONS).document()
        val data = mapOf(
            "title" to article.title,
            "price" to article.price,
            "status" to type.name,
            "category" to article.category.name,
            "articleId" to article.id,
            "buyerId" to uid,
            "sellerId" to article.sellerId,
            "timestamp" to now
        )
        docRef.set(data).await()
        Unit
    }

    private fun formatDate(millis: Long): String {
        return SimpleDateFormat("dd MMM, yyyy", Locale.getDefault()).format(Date(millis))
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(value: String, default: T): T =
        enumValues<T>().firstOrNull { it.name == value } ?: default

    companion object {
        const val TRANSACTIONS = "transactions"
    }
}