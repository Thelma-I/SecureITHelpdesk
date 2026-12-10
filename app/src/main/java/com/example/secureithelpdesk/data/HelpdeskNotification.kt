package com.example.secureithelpdesk.data

import com.google.firebase.firestore.PropertyName

data class HelpdeskNotification(
    val id: String = "",
    val recipientId: String = "",
    val title: String = "",
    val message: String = "",
    val ticketId: String = "",
    val type: String = "",
    @get:PropertyName("isRead")
    @set:PropertyName("isRead")
    var isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)