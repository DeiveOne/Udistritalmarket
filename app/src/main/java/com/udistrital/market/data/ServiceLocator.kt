package com.udistrital.market.data

import android.content.Context
import com.udistrital.market.data.firebase.FirebaseAuthRepository
import com.udistrital.market.data.firebase.FirestoreArticleRepository
import com.udistrital.market.data.firebase.FirestoreChatRepository
import com.udistrital.market.data.firebase.FirestoreTransactionRepository
import com.udistrital.market.data.notifications.LocalNotificationRepository
import com.udistrital.market.data.repository.ArticleRepository
import com.udistrital.market.data.repository.AuthRepository
import com.udistrital.market.data.repository.ChatRepository
import com.udistrital.market.data.repository.NotificationRepository
import com.udistrital.market.data.repository.TransactionRepository

/**
 * Único lugar donde se decide qué implementación usa la app.
 * Para probar sin internet: FakeAuthRepository(), FakeArticleRepository(), FakeNotificationRepository(appContext).
 */
object ServiceLocator {
    lateinit var auth: AuthRepository
        private set
    lateinit var articles: ArticleRepository
        private set
    lateinit var notifications: NotificationRepository
        private set
    lateinit var chat: ChatRepository
        private set
    lateinit var transactions: TransactionRepository
        private set

    private var initialized = false

    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        val appContext = context.applicationContext
        auth = FirebaseAuthRepository()
        articles = FirestoreArticleRepository(appContext)
        notifications = LocalNotificationRepository(appContext)
        chat = FirestoreChatRepository()
        transactions = FirestoreTransactionRepository()
        initialized = true
    }
}