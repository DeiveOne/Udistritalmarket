package com.udistrital.market.data

import android.content.Context
import com.udistrital.market.data.fake.FakeNotificationRepository
import com.udistrital.market.data.firebase.FirebaseAuthRepository
import com.udistrital.market.data.firebase.FirestoreArticleRepository
import com.udistrital.market.data.repository.ArticleRepository
import com.udistrital.market.data.repository.AuthRepository
import com.udistrital.market.data.repository.NotificationRepository

/**
 * Único lugar donde se decide qué implementación usa la app.
 * - auth y articles: Firebase (Persona 1).
 * - notifications: Persona 3 la cambia por LocalNotificationRepository.
 * Para probar sin internet, volver a FakeAuthRepository() y FakeArticleRepository().
 */
object ServiceLocator {
    lateinit var auth: AuthRepository
        private set
    lateinit var articles: ArticleRepository
        private set
    lateinit var notifications: NotificationRepository
        private set

    private var initialized = false

    /** Se puede llamar varias veces: solo inicializa la primera. */
    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        val appContext = context.applicationContext
        auth = FirebaseAuthRepository()
        articles = FirestoreArticleRepository()
        notifications = FakeNotificationRepository(appContext)
        initialized = true
    }
}