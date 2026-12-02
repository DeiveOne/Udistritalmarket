package com.udistrital.market.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.udistrital.market.data.repository.ChatRepository
import com.udistrital.market.model.ChatMessage
import com.udistrital.market.model.ChatPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FirestoreChatRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ChatRepository {

    private val _conversations = MutableStateFlow<List<ChatPreview>>(emptyList())
    override fun getConversations(): StateFlow<List<ChatPreview>> = _conversations.asStateFlow()

    private val messageListeners = mutableMapOf<String, ListenerRegistration>()
    private val messageFlows = mutableMapOf<String, MutableStateFlow<List<ChatMessage>>>()

    private var convListener: ListenerRegistration? = null

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val uid = firebaseAuth.currentUser?.uid ?: "session_user"
            startConversationsListener(uid)
        }
    }

    private fun startConversationsListener(uid: String) {
        convListener?.remove()
        convListener = null

        // Sin orderBy para no requerir índice compuesto en Firestore Console
        convListener = db.collection(CHATS)
            .whereArrayContains("participants", uid)
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                val list = snap.documents.mapNotNull { doc ->
                    val articleId = doc.getString("articleId").orEmpty()
                    val sellerName = doc.getString("sellerName") ?: "Usuario"
                    val buyerName = doc.getString("buyerName") ?: "Estudiante"
                    val sellerId = doc.getString("sellerId").orEmpty()
                    val otherName = if (uid == sellerId) buyerName else sellerName
                    val lastMsg = doc.getString("lastMessage").orEmpty()
                    val timeMillis = doc.getLong("lastMessageTime") ?: System.currentTimeMillis()
                    ChatPreview(
                        articleId = articleId,
                        name = otherName,
                        career = doc.getString("faculty").orEmpty(),
                        lastMessage = lastMsg,
                        time = formatTime(timeMillis),
                        chatId = doc.id
                    )
                }
                _conversations.value = list.sortedByDescending { it.time }
            }
    }

    override fun getMessages(articleId: String): StateFlow<List<ChatMessage>> {
        val flow = messageFlows.getOrPut(articleId) { MutableStateFlow(emptyList()) }
        val currentUid = auth.currentUser?.uid ?: "session_user"

        if (articleId !in messageListeners) {
            val listener = db.collection(CHATS).document(articleId)
                .collection(MESSAGES)
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener { snap, _ ->
                    if (snap == null) return@addSnapshotListener
                    val list = snap.documents.mapNotNull { doc ->
                        val text = doc.getString("text") ?: return@mapNotNull null
                        val senderId = doc.getString("senderId").orEmpty()
                        val ts = doc.getLong("timestamp") ?: System.currentTimeMillis()
                        ChatMessage(
                            text = text,
                            mine = senderId == currentUid,
                            time = formatTime(ts),
                            id = doc.id,
                            senderId = senderId,
                            timestamp = ts
                        )
                    }
                    if (list.isNotEmpty()) {
                        flow.value = list
                    }
                }
            messageListeners[articleId] = listener
        }
        return flow.asStateFlow()
    }

    override suspend fun sendMessage(articleId: String, text: String): Result<Unit> = runCatching {
        val currentUid = auth.currentUser?.uid ?: "session_user"
        val now = System.currentTimeMillis()

        val newMsg = ChatMessage(
            text = text,
            mine = true,
            time = formatTime(now),
            id = now.toString(),
            senderId = currentUid,
            timestamp = now
        )

        // 1. Reflejar de inmediato en la interfaz para respuesta fluida al enviar
        val flow = messageFlows.getOrPut(articleId) { MutableStateFlow(emptyList()) }
        flow.value = flow.value + newMsg

        // 2. Persistir en la colección de Firestore
        try {
            val chatRef = db.collection(CHATS).document(articleId)
            val msgRef = chatRef.collection(MESSAGES).document()

            db.runTransaction { tx ->
                val chatDoc = tx.get(chatRef)
                if (!chatDoc.exists()) {
                    tx.set(
                        chatRef, mapOf(
                            "articleId" to articleId,
                            "participants" to listOf(currentUid),
                            "lastMessage" to text,
                            "lastMessageTime" to now
                        )
                    )
                } else {
                    tx.update(
                        chatRef, mapOf(
                            "lastMessage" to text,
                            "lastMessageTime" to now,
                            "participants" to FieldValue.arrayUnion(currentUid)
                        )
                    )
                }
                tx.set(
                    msgRef, mapOf(
                        "text" to text,
                        "senderId" to currentUid,
                        "timestamp" to now
                    )
                )
            }.await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        Unit
    }

    private fun formatTime(millis: Long): String {
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))
    }

    companion object {
        const val CHATS = "chats"
        const val MESSAGES = "messages"
    }
}