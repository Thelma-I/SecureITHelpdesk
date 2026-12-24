package com.example.secureithelpdesk.data.repository

import com.example.secureithelpdesk.data.AppUser
import com.example.secureithelpdesk.data.AuditLog
import com.example.secureithelpdesk.data.HelpdeskNotification
import com.example.secureithelpdesk.data.HelpdeskTicket
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class TicketRepo(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val localRepository: RoomTicketRepo,
    private val auditLogRepository: AuditLogRepository = AuditLogRepository(),
    private val authRepository: AuthRepository = AuthRepository(),
    private val userRepository: UserRepository = UserRepository(),
    private val notificationRepository: NotificationRepository = NotificationRepository()
) {

    suspend fun createTicket(ticket: HelpdeskTicket) {

        val currentUser = authRepository.getCurrentUserProfile()
            ?: throw Exception("User profile not found. Please log in again.")

        if (currentUser.username.isBlank()) {
            throw Exception("Your account does not have a username yet.")
        }

        // Generate a new ticket document.
        val document = firestore.collection("tickets").document()

        val newTicket = ticket.copy(
            id = document.id,
            userId = currentUser.uid,
            username = currentUser.username,
            createdAt = System.currentTimeMillis()
        )

        // Retrieve all admin accounts.
        val admins = userRepository.getAdmins()

        // Start one batch for the ticket and its notifications.
        val batch = firestore.batch()

        // Add the ticket to the batch.
        batch.set(document, newTicket)

        // Prepare one notification for each admin.
        admins.forEach { admin ->

            val notificationId = "${newTicket.id}_${admin.uid}"

            val notification = HelpdeskNotification(
                recipientId = admin.uid,
                title = "New Support Ticket",
                message = "@${currentUser.username} created a new ticket: ${newTicket.title}",
                ticketId = newTicket.id,
                type = "TICKET_CREATED",
                isRead = false
            )

            notificationRepository.addNotificationToBatch(
                batch = batch,
                notification = notification,
                documentId = notificationId
            )
        }

        // Commit the ticket and all admin notifications together.
        batch.commit().await()

        // Save the ticket locally.
        localRepository.saveTicket(newTicket)

        // Record the audit event.
        recordAudit(
            action = "TICKET_CREATED",
            ticketId = newTicket.id,
            description = "A new support ticket was created.",
            newStatus = "Open"
        )
    }


    fun getMyTickets(userId: String): Flow<List<HelpdeskTicket>> {
        return localRepository.getMyTickets(userId)
    }

    suspend fun refreshMyTickets(userId: String) {
        val snapshot = firestore.collection("tickets")
            .whereEqualTo("userId", userId)
            .get()
            .await()

        val tickets = snapshot.toObjects(HelpdeskTicket::class.java)

        localRepository.saveTickets(tickets)
    }

    suspend fun refreshAllTickets() {
        val snapshot = firestore.collection("tickets")
            .get()
            .await()

        val tickets = snapshot.toObjects(HelpdeskTicket::class.java)

        localRepository.saveTickets(tickets)
    }

    fun getAllTickets(): Flow<List<HelpdeskTicket>> {
        return localRepository.getAllTickets()
    }

    fun getAvailableTickets(): Flow<List<HelpdeskTicket>> {
        return localRepository.getAvailableTickets()
    }

    fun getAssignedTickets(technicianId: String): Flow<List<HelpdeskTicket>> {
        return localRepository.getAssignedTickets(technicianId)
    }
    suspend fun updateTicketStatus(
        ticketId: String,
        status: String,
        resolutionNotes: String
    ) {
        val document = firestore.collection("tickets")
            .document(ticketId)

        val previousTicket = document.get()
            .await()
            .toObject(HelpdeskTicket::class.java)
            ?: throw Exception("Ticket not found.")

        // Update Firestore first.
        document.update(
            mapOf(
                "status" to status,
                "resolutionNotes" to resolutionNotes
            )
        ).await()

        // Retrieve the updated ticket.
        val updatedTicket = document.get()
            .await()
            .toObject(HelpdeskTicket::class.java)
            ?: throw Exception("Updated ticket could not be retrieved.")

        // Update the local Room cache.
        localRepository.saveTicket(updatedTicket)

        recordAudit(
            action = "TICKET_STATUS_CHANGED",
            ticketId = ticketId,
            description = "Administrator changed the ticket status.",
            previousStatus = previousTicket.status,
            newStatus = status
        )
    }


    suspend fun updateTechnicianTicketStatus(
        ticketId: String,
        status: String,
        resolutionNotes: String
    ) {
        val document = firestore.collection("tickets").document(ticketId)

        val previousTicket = document.get()
            .await()
            .toObject(HelpdeskTicket::class.java)
            ?: throw Exception("Ticket not found.")

        val updates = mutableMapOf<String, Any>(
            "status" to status,
            "resolutionNotes" to resolutionNotes
        )

        if (status == "Resolved") {
            updates["completedAt"] = System.currentTimeMillis()
        }

        document.update(updates).await()

        val updatedTicket = document.get()
            .await()
            .toObject(HelpdeskTicket::class.java)
            ?: throw Exception("Updated ticket could not be retrieved.")

        localRepository.saveTicket(updatedTicket)

        recordAudit(
            action = if (status == "Resolved") {
                "TICKET_RESOLVED"
            } else {
                "TICKET_STATUS_CHANGED"
            },
            ticketId = ticketId,
            description = if (status == "Resolved") {
                "Technician resolved the support ticket."
            } else {
                "Technician updated the ticket status."
            },
            previousStatus = previousTicket.status,
            newStatus = status
        )
    }



    suspend fun assignTicket(
        ticketId: String,
        technicianId: String
    ) {
        // Get the technician's profile.
        val technicianSnapshot = firestore.collection("users")
            .document(technicianId)
            .get()
            .await()

        val technician = technicianSnapshot.toObject(AppUser::class.java)
            ?: throw Exception("Technician profile not found.")

        if (technician.role != "TECHNICIAN") {
            throw Exception("Selected user is not a technician.")
        }

        // Get the existing ticket before updating it.
        val document = firestore.collection("tickets")
            .document(ticketId)

        val existingTicket = document.get()
            .await()
            .toObject(HelpdeskTicket::class.java)
            ?: throw Exception("Ticket not found.")

        // Prepare the updated ticket.
        val updatedTicket = existingTicket.copy(
            assignedTechnicianId = technician.uid,
            assignedTechnicianName = technician.username
        )

        // Start one atomic batch.
        val batch = firestore.batch()

        // Update the ticket.
        batch.update(
            document,
            mapOf(
                "assignedTechnicianId" to technician.uid,
                "assignedTechnicianName" to technician.username
            )
        )

        // Prepare the technician's notification.
        val technicianNotification = HelpdeskNotification(
            recipientId = technician.uid,
            title = "New Ticket Assigned",
            message = "You have been assigned a new ticket: ${existingTicket.title}.",
            ticketId = ticketId,
            type = "TICKET_ASSIGNED",
            isRead = false
        )

        // Prepare the user's notification.
        val userNotification = HelpdeskNotification(
            recipientId = existingTicket.userId,
            title = "Ticket Assigned",
            message = "Your ticket has been assigned to @${technician.username}.",
            ticketId = ticketId,
            type = "TICKET_ASSIGNED",
            isRead = false
        )

        // Add both notifications to the same batch.
        notificationRepository.addNotificationToBatch(
            batch = batch,
            notification = technicianNotification,
            documentId = firestore.collection("notifications").document().id
        )

        notificationRepository.addNotificationToBatch(
            batch = batch,
            notification = userNotification,
            documentId = firestore.collection("notifications").document().id
        )

        // Commit the ticket update and both notifications together.
        batch.commit().await()

        // Update the local database.
        localRepository.saveTicket(updatedTicket)

        // Record the audit event.
        recordAudit(
            action = "TECHNICIAN_ASSIGNED",
            ticketId = ticketId,
            description = "Administrator assigned the ticket to @${technician.username}."
        )
    }



    suspend fun acceptTicket(
        ticketId: String,
        technicianId: String
    ) {
        val technicianSnapshot = firestore.collection("users")
            .document(technicianId)
            .get()
            .await()

        val technician = technicianSnapshot.toObject(AppUser::class.java)
            ?: throw Exception("Technician profile not found.")

        if (technician.role != "TECHNICIAN") {
            throw Exception("Only technicians can accept tickets.")
        }

        val document = firestore.collection("tickets")
            .document(ticketId)

        val ticketSnapshot = document.get().await()

        val ticket = ticketSnapshot.toObject(HelpdeskTicket::class.java)
            ?: throw Exception("Ticket not found.")

        recordAudit(
            action = "TICKET_ACCEPTED",
            ticketId = ticketId,
            description = "Technician accepted the support ticket.",
            previousStatus = ticket.status,
            newStatus = "In Progress"
        )

        if (ticket.assignedTechnicianId != null) {
            throw Exception("This ticket has already been assigned.")
        }

        if (ticket.status != "Open") {
            throw Exception("Only open tickets can be accepted.")
        }

        document.update(
            mapOf(
                "assignedTechnicianId" to technician.uid,
                "assignedTechnicianName" to technician.username,
                "acceptedAt" to System.currentTimeMillis(),
                "status" to "In Progress"
            )
        ).await()

        val updatedTicket = document.get()
            .await()
            .toObject(HelpdeskTicket::class.java)
            ?: throw Exception("Updated ticket could not be retrieved.")

        localRepository.saveTicket(updatedTicket)
    }


    private suspend fun recordAudit(
        action: String,
        ticketId: String,
        description: String,
        previousStatus: String? = null,
        newStatus: String? = null
    ) {
        val user = authRepository.getCurrentUserProfile()
            ?: throw Exception("Unable to identify the authenticated user.")

        val auditLog = AuditLog(
            actorId = user.uid,
            actorEmail = user.email,
            actorRole = user.role,
            action = action,
            ticketId = ticketId,
            description = description,
            previousStatus = previousStatus,
            newStatus = newStatus
        )

        auditLogRepository.saveAuditLog(auditLog)
    }

}