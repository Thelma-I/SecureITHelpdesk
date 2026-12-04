package com.example.secureithelpdesk.data

data class HelpdeskNotification(
    val id: String = "",
    val recipientId: String = "",
    val title: String = "",
    val message: String = "",
    val ticketId: String = "",
    val type: String = "",
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)