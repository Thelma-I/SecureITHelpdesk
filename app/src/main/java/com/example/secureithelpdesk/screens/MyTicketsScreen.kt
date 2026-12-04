
package com.example.secureithelpdesk.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.secureithelpdesk.data.HelpdeskTicket
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MyTicketsScreen(
    tickets: List<HelpdeskTicket>,
    onBack: () -> Unit
) {
    var sortBy by remember {
        mutableStateOf("Date")
    }

    val sortedTickets = when (sortBy) {
        "Status" -> tickets.sortedWith(
            compareBy<HelpdeskTicket> {
                when (it.status) {
                    "Open" -> 0
                    "In Progress" -> 1
                    "Resolved" -> 2
                    else -> 3
                }
            }.thenByDescending { it.createdAt }
        )

        else -> tickets.sortedByDescending { it.createdAt }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "My Tickets",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Track the progress of your support requests.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = sortBy == "Date",
                onClick = { sortBy = "Date" },
                label = { Text("Sort by Date") }
            )

            FilterChip(
                selected = sortBy == "Status",
                onClick = { sortBy = "Status" },
                label = { Text("Sort by Status") }
            )
        }
        if (tickets.isEmpty()) {
            Text(
                text = "You haven't submitted any tickets yet.",
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = sortedTickets,
                    key = { it.id }
                ) { ticket ->
                    TicketCard(ticket = ticket)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = onBack) {
            Text("Back to Home")
        }
    }
}

@Composable
fun TicketCard(ticket: HelpdeskTicket) {

    val formattedDate = if (ticket.createdAt > 0L) {
        SimpleDateFormat(
            "dd MMM yyyy, hh:mm a",
            Locale.getDefault()
        ).format(Date(ticket.createdAt))
    } else {
        "Date unavailable"
    }

    val reference = if (ticket.id.isNotBlank()) {
        ticket.id.takeLast(8).uppercase()
    } else {
        "Unavailable"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when (ticket.status) {
                "Open" -> Color(0xFFE3F2FD)
                "In Progress" -> Color(0xFFFFF3E0)
                "Resolved" -> Color(0xFFE8F5E9)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = ticket.title,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Reference: #$reference",
                style = MaterialTheme.typography.labelMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Status: ${ticket.status}",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleSmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (!ticket.assignedTechnicianName.isNullOrBlank()) {
                    "Assigned Technician: @${ticket.assignedTechnicianName}"
                } else {
                    "Assigned Technician: Not assigned yet"
                },
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Category: ${ticket.category}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Submitted: $formattedDate",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Description",
                style = MaterialTheme.typography.titleSmall
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = ticket.description,
                style = MaterialTheme.typography.bodyMedium
            )

            if (ticket.resolutionNotes.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Resolution Notes",
                    style = MaterialTheme.typography.titleSmall
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = ticket.resolutionNotes,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
