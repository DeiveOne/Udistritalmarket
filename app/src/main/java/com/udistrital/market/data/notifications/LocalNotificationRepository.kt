package com.udistrital.market.data.notifications

import android.content.Context
import androidx.annotation.StringRes
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.udistrital.market.data.repository.NotificationRepository
import com.udistrital.market.model.AppNotification
import com.udistrital.market.notifications.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Guarda cada notificación en la lista de la app y además la muestra en la barra del sistema. */
class LocalNotificationRepository(
    private val context: Context,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : NotificationRepository {

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    override val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    private var notifListener: ListenerRegistration? = null

    init {
        NotificationHelper.createChannel(context)
        auth.addAuthStateListener { firebaseAuth ->
            startListener(firebaseAuth.currentUser?.uid)
        }
    }

    private fun startListener(uid: String?) {
        notifListener?.remove()
        notifListener = null

        if (uid == null) {
            _notifications.value = emptyList()
            return
        }

        notifListener = db.collection("users").document(uid).collection("notifications")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, e ->
                if (e != null) {
                    e.printStackTrace()
                    return@addSnapshotListener
                }
                if (snap == null) return@addSnapshotListener
                val list = snap.documents.mapNotNull { doc ->
                    val title = doc.getString("title") ?: return@mapNotNull null
                    val body = doc.getString("body") ?: return@mapNotNull null
                    val time = doc.getString("time").orEmpty()
                    AppNotification(title, body, time)
                }
                _notifications.value = list
            }
    }

    override fun push(@StringRes title: Int, @StringRes body: Int, vararg formatArgs: Any) {
        val titleText = context.getString(title)
        val bodyText = context.getString(body, *formatArgs)
        pushText(titleText, bodyText)
    }

    override fun pushText(title: String, body: String) {
        val uid = auth.currentUser?.uid ?: return
        val time = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        val notif = mapOf(
            "title" to title,
            "body" to body,
            "time" to time,
            "timestamp" to System.currentTimeMillis()
        )
        try {
            db.collection("users").document(uid).collection("notifications").add(notif)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        NotificationHelper.show(context, title, body)
    }
}
