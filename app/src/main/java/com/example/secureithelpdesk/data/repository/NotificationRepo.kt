package com.example.secureithelpdesk.data.repository


import com.example.secureithelpdesk.data.HelpdeskNotification
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await

class NotificationRepository(
    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance()
) {

    private val notificationsCollection =
        firestore.collection("notifications")

    fun addNotificationToBatch(
        batch: com.google.firebase.firestore.WriteBatch,
        notification: HelpdeskNotification,
        documentId: String
    ) {
        val newNotification = notification.copy(
            id = documentId,
            createdAt = System.currentTimeMillis()
        )

        batch.set(
            notificationsCollection.document(documentId),
            newNotification
        )
    }

    suspend fun saveNotification(
        notification: HelpdeskNotification
    ) {
        val document = notificationsCollection.document()

        val newNotification = notification.copy(
            id = document.id,
            createdAt = System.currentTimeMillis()
        )

        document.set(newNotification).await()
    }
    suspend fun getNotifications(
        recipientId: String
    ): List<HelpdeskNotification> {

        val snapshot = notificationsCollection
            .whereEqualTo("recipientId", recipientId)
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->
            document.toObject(HelpdeskNotification::class.java)
        }.sortedByDescending { it.createdAt }
    }

    suspend fun markAsRead(notificationId: String) {
        notificationsCollection
            .document(notificationId)
            .update("isRead", true)
            .await()
    }

    suspend fun markAllAsRead(recipientId: String) {
        val snapshot = notificationsCollection
            .whereEqualTo("recipientId", recipientId)
            .whereEqualTo("isRead", false)
            .get()
            .await()

        val batch = firestore.batch()

        snapshot.documents.forEach { document ->
            batch.update(document.reference, "isRead", true)
        }

        batch.commit().await()
    }
    fun listenToNotifications(
        recipientId: String,
        onUpdate: (List<HelpdeskNotification>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {

        return notificationsCollection
            .whereEqualTo("recipientId", recipientId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }

                val notifications = snapshot
                    ?.documents
                    ?.mapNotNull { document ->
                        document.toObject(
                            HelpdeskNotification::class.java
                        )
                    }
                    ?.sortedByDescending { it.createdAt }
                    ?: emptyList()

                onUpdate(notifications)
            }
    }

    suspend fun getUnreadCount(
        recipientId: String
    ): Int {

        val snapshot = notificationsCollection
            .whereEqualTo("recipientId", recipientId)
            .whereEqualTo("isRead", false)
            .get()
            .await()

        return snapshot.size()
    }
}