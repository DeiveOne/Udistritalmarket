package com.udistrital.market.data.fake

import android.content.Context
import androidx.annotation.StringRes
import com.udistrital.market.data.MockData
import com.udistrital.market.data.repository.NotificationRepository
import com.udistrital.market.model.AppNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Solo guarda la notificación en la lista de la app. Persona 3 agrega luego la notificación del sistema. */
class FakeNotificationRepository(private val context: Context) : NotificationRepository {
    private val _notifications = MutableStateFlow(MockData.notifications)
    override val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    override fun push(@StringRes title: Int, @StringRes body: Int, vararg formatArgs: Any) {
        val time = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        val notification = AppNotification(
            title = context.getString(title),
            body = context.getString(body, *formatArgs),
            time = time
        )
        _notifications.update { listOf(notification) + it }
    }
}