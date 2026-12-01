package com.udistrital.market.data.notifications

import android.content.Context
import androidx.annotation.StringRes
import com.udistrital.market.data.repository.NotificationRepository
import com.udistrital.market.model.AppNotification
import com.udistrital.market.notifications.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Guarda cada notificación en la lista de la app y además la muestra en la barra del sistema. */
class LocalNotificationRepository(private val context: Context) : NotificationRepository {

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    override val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    init {
        NotificationHelper.createChannel(context)
    }

    override fun push(@StringRes title: Int, @StringRes body: Int, vararg formatArgs: Any) {
        val titleText = context.getString(title)
        val bodyText = context.getString(body, *formatArgs)
        val time = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())

        _notifications.update { listOf(AppNotification(titleText, bodyText, time)) + it }
        NotificationHelper.show(context, titleText, bodyText)
    }
}