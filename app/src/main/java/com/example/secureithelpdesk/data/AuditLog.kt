package com.example.secureithelpdesk.data

data class AuditLog(
    val id: String = "",
    val actorId: String = "",
    val actorEmail: String = "",
    val actorRole: String = "",
    val action: String = "",
    val ticketId: String = "",
    val description: String = "",
    val previousStatus: String? = null,
    val newStatus: String? = null,
    val timestamp: Long = 0L
)

