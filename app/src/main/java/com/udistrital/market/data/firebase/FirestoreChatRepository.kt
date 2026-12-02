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
            val uid = firebaseAuth.currentUser?.uid
            startConversationsListener(uid)
        }
    }

    private fun startConversationsListener(uid: String?) {
        convListener?.remove()
        convListener = null
        if (uid == null) {
            _conversations.value = emptyList()
            return
        }

        convListener = db.collection(CHATS)
            .whereArrayContains("participants", uid)
            .orderBy("lastMessageTime", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                _conversations.value = snap.documents.mapNotNull { doc ->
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
            }
    }

    override fun getMessages(articleId: String): StateFlow<List<ChatMessage>> {
        val flow = messageFlows.getOrPut(articleId) { MutableStateFlow(emptyList()) }
        if (articleId !in messageListeners) {
            val uid = auth.currentUser?.uid ?: return flow.asStateFlow()
            val listener = db.collection(CHATS).document(articleId)
                .collection(MESSAGES)
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener { snap, _ ->
                    if (snap == null) return@addSnapshotListener
                    flow.value = snap.documents.mapNotNull { doc ->
                        val text = doc.getString("text") ?: return@mapNotNull null
                        val senderId = doc.getString("senderId").orEmpty()
                        val ts = doc.getLong("timestamp") ?: System.currentTimeMillis()
                        ChatMessage(
                            text = text,
                            mine = senderId == uid,
                            time = formatTime(ts),
                            id = doc.id,
                            senderId = senderId,
                            timestamp = ts
                        )
                    }
                }
            messageListeners[articleId] = listener
        }
        return flow.asStateFlow()
    }

    override suspend fun sendMessage(articleId: String, text: String): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: error("Debes iniciar sesión para enviar mensajes")
        val now = System.currentTimeMillis()

        val chatRef = db.collection(CHATS).document(articleId)
        val msgRef = chatRef.collection(MESSAGES).document()

        db.runTransaction { tx ->
            val chatDoc = tx.get(chatRef)
            if (!chatDoc.exists()) {
                tx.set(
                    chatRef, mapOf(
                        "articleId" to articleId,
                        "participants" to listOf(uid),
                        "lastMessage" to text,
                        "lastMessageTime" to now
                    )
                )
            } else {
                tx.update(
                    chatRef, mapOf(
                        "lastMessage" to text,
                        "lastMessageTime" to now,
                        "participants" to FieldValue.arrayUnion(uid)
                    )
                )
            }
            tx.set(
                msgRef, mapOf(
                    "text" to text,
                    "senderId" to uid,
                    "timestamp" to now
                )
            )
        }.await()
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