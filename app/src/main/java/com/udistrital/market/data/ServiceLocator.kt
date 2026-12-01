package com.udistrital.market.data

import android.content.Context
import com.udistrital.market.data.fake.FakeArticleRepository
import com.udistrital.market.data.fake.FakeAuthRepository
import com.udistrital.market.data.fake.FakeNotificationRepository
import com.udistrital.market.data.repository.ArticleRepository
import com.udistrital.market.data.repository.AuthRepository
import com.udistrital.market.data.repository.NotificationRepository

/**
 * Único lugar donde se decide qué implementación usa la app.
 * - Persona 1: cambia auth y articles por Firebase.
 * - Persona 3: cambia notifications por LocalNotificationRepository.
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
        auth = FakeAuthRepository()
        articles = FakeArticleRepository()
        notifications = FakeNotificationRepository(appContext)
        initialized = true
    }
}