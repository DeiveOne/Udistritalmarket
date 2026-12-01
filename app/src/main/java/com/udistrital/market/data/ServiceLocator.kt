package com.udistrital.market.data

import android.content.Context
import com.udistrital.market.data.firebase.FirebaseAuthRepository
import com.udistrital.market.data.firebase.FirestoreArticleRepository
import com.udistrital.market.data.notifications.LocalNotificationRepository
import com.udistrital.market.data.repository.ArticleRepository
import com.udistrital.market.data.repository.AuthRepository
import com.udistrital.market.data.repository.NotificationRepository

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

    private var initialized = false

    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        val appContext = context.applicationContext
        auth = FirebaseAuthRepository()
        articles = FirestoreArticleRepository()
        notifications = LocalNotificationRepository(appContext)
        initialized = true
    }
}