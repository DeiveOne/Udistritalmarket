package com.udistrital.market.data.repository

import androidx.annotation.StringRes
import com.udistrital.market.model.AppNotification
import kotlinx.coroutines.flow.StateFlow

interface NotificationRepository {
    val notifications: StateFlow<List<AppNotification>>

    /** Recibe IDs de strings para que la notificación salga en el idioma del celular. */
    fun push(@StringRes title: Int, @StringRes body: Int, vararg formatArgs: Any)

    fun pushText(title: String, body: String) {}
}