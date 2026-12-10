package com.example.secureithelpdesk.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.secureithelpdesk.data.HelpdeskNotification
import com.example.secureithelpdesk.data.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NotificationViewModel(
    private val repository: NotificationRepository =
        NotificationRepository()
) : ViewModel() {

    private val _notifications =
        MutableStateFlow<List<HelpdeskNotification>>(emptyList())

    val notifications: StateFlow<List<HelpdeskNotification>> =
        _notifications

    private val _unreadCount = MutableStateFlow(0)

    val unreadCount: StateFlow<Int> = _unreadCount

    private val _error = MutableStateFlow<String?>(null)

    val error: StateFlow<String?> = _error

    private var notificationListener:
            com.google.firebase.firestore.ListenerRegistration? = null

    fun startListening(recipientId: String) {
        notificationListener?.remove()

        notificationListener = repository.listenToNotifications(
            recipientId = recipientId,
            onUpdate = { updatedNotifications ->
                _notifications.value = updatedNotifications
                android.util.Log.d(
                    "NOTIFICATION_DEBUG",
                    "Updated notifications: ${updatedNotifications.map { "${it.title}: ${it.isRead}" }}"
                )
                _unreadCount.value = updatedNotifications.count {
                    !it.isRead
                }
            },
            onError = { exception ->
                _error.value = exception.message
            }
        )
    }

    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            try {
                repository.markAsRead(notificationId)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun markAllAsRead(recipientId: String) {
        viewModelScope.launch {
            try {
                repository.markAllAsRead(recipientId)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    override fun onCleared() {
        super.onCleared()

        notificationListener?.remove()
    }
}