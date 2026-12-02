package com.udistrital.market.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.udistrital.market.data.ServiceLocator
import com.udistrital.market.data.repository.ChatRepository
import com.udistrital.market.model.ChatMessage
import com.udistrital.market.model.ChatPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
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

        convListener = db.collection(CHATS)
            .whereArrayContains("participants", uid)
            .addSnapshotListener { snap, e ->
                if (e != null) {
                    e.printStackTrace()
                    return@addSnapshotListener
                }
                if (snap == null) return@addSnapshotListener
                val list = snap.documents.mapNotNull { doc ->
                    val articleId = doc.getString("articleId").orEmpty()
                    val sellerName = doc.getString("sellerName") ?: "Vendedor"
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
                _conversations.value = list
            }
    }

    private val notifiedMessageIds = mutableSetOf<String>()

    override fun getMessages(articleId: String): StateFlow<List<ChatMessage>> {
        val flow = messageFlows.getOrPut(articleId) { MutableStateFlow(emptyList()) }

        messageListeners[articleId]?.remove()

        val listener = db.collection(CHATS).document(articleId)
            .collection(MESSAGES)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, e ->
                if (e != null) {
                    e.printStackTrace()
                    return@addSnapshotListener
                }
                if (snap == null) return@addSnapshotListener
                val activeUid = auth.currentUser?.uid ?: "session_user"

                snap.documentChanges.forEach { change ->
                    if (change.type == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                        val doc = change.document
                        val senderId = doc.getString("senderId").orEmpty()
                        val text = doc.getString("text").orEmpty()
                        if (senderId != activeUid && senderId.isNotBlank() && doc.id !in notifiedMessageIds) {
                            notifiedMessageIds.add(doc.id)
                            ServiceLocator.notifications.pushText("Nuevo mensaje", text)
                        }
                    }
                }

                val list = snap.documents.mapNotNull { doc ->
                    val text = doc.getString("text") ?: return@mapNotNull null
                    val senderId = doc.getString("senderId").orEmpty()
                    val ts = doc.getLong("timestamp") ?: System.currentTimeMillis()
                    ChatMessage(
                        text = text,
                        mine = senderId == activeUid,
                        time = formatTime(ts),
                        id = doc.id,
                        senderId = senderId,
                        timestamp = ts
                    )
                }
                flow.value = list
            }
        messageListeners[articleId] = listener

        return flow.asStateFlow()
    }

    override suspend fun sendMessage(
        articleId: String,
        text: String,
        sellerId: String,
        sellerName: String,
        faculty: String
    ): Result<Unit> = runCatching {
        val currentUid = auth.currentUser?.uid ?: "session_user"
        val currentUserName = auth.currentUser?.displayName.orEmpty().ifBlank {
            ServiceLocator.auth.currentUser.value?.name ?: "Estudiante"
        }
        val now = System.currentTimeMillis()

        val newMsg = ChatMessage(
            text = text,
            mine = true,
            time = formatTime(now),
            id = now.toString(),
            senderId = currentUid,
            timestamp = now
        )

        // 1. Reflejar de inmediato los mensajes en el chat activo (optimistic update)
        val flow = messageFlows.getOrPut(articleId) { MutableStateFlow(emptyList()) }
        if (newMsg !in flow.value) {
            flow.value = flow.value + newMsg
        }

        // 2. Agregar o actualizar la conversación en el listado permanente de chats
        val targetSellerId = sellerId.ifBlank { "seller_$articleId" }
        val targetSellerName = sellerName.ifBlank { "Vendedor" }

        val newPreview = ChatPreview(
            articleId = articleId,
            name = if (currentUid == targetSellerId) currentUserName else targetSellerName,
            career = faculty,
            lastMessage = text,
            time = formatTime(now),
            chatId = articleId
        )

        _conversations.update { list ->
            listOf(newPreview) + list.filter { it.articleId != articleId }
        }

        // 3. Persistir en la colección de Firestore
        try {
            val chatRef = db.collection(CHATS).document(articleId)
            val msgRef = chatRef.collection(MESSAGES).document()

            db.runTransaction { tx ->
                val chatDoc = tx.get(chatRef)
                val actualSellerId = sellerId.ifBlank {
                    chatDoc.getString("sellerId") ?: targetSellerId
                }
                val existingBuyerId = chatDoc.getString("buyerId")
                val actualBuyerId = if (currentUid == actualSellerId) {
                    existingBuyerId ?: currentUid
                } else {
                    currentUid
                }
                val allParticipants = listOf(actualSellerId, actualBuyerId).distinct()

                if (!chatDoc.exists()) {
                    tx.set(
                        chatRef, mapOf(
                            "articleId" to articleId,
                            "sellerId" to actualSellerId,
                            "sellerName" to targetSellerName,
                            "buyerId" to actualBuyerId,
                            "buyerName" to currentUserName,
                            "faculty" to faculty,
                            "participants" to allParticipants,
                            "lastMessage" to text,
                            "lastMessageTime" to now
                        )
                    )
                } else {
                    tx.update(
                        chatRef, mapOf(
                            "lastMessage" to text,
                            "lastMessageTime" to now,
                            "participants" to allParticipants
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