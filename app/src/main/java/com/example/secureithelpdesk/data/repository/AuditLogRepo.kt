package com.example.secureithelpdesk.data.repository

import com.example.secureithelpdesk.data.AuditLog
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuditLogRepository(
    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance()
) {

    suspend fun saveAuditLog(auditLog: AuditLog) {
        val document = firestore
            .collection("auditLogs")
            .document()

        val newAuditLog = auditLog.copy(
            id = document.id,
            timestamp = System.currentTimeMillis()
        )

        document.set(newAuditLog).await()
    }

    suspend fun getAuditLogs(): List<AuditLog> {
        val snapshot = firestore
            .collection("auditLogs")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .await()

        return snapshot.toObjects(AuditLog::class.java)
    }
}
