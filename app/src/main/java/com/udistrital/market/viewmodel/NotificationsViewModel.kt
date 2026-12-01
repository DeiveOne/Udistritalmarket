package com.udistrital.market.viewmodel

import androidx.lifecycle.ViewModel
import com.udistrital.market.data.ServiceLocator
import com.udistrital.market.model.AppNotification
import kotlinx.coroutines.flow.StateFlow

class NotificationsViewModel : ViewModel() {
    val notifications: StateFlow<List<AppNotification>> = ServiceLocator.notifications.notifications
}