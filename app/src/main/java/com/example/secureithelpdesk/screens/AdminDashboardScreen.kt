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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.secureithelpdesk.data.AppUser
import com.example.secureithelpdesk.data.HelpdeskTicket

@Composable
fun AdminDashboardScreen(
    tickets: List<HelpdeskTicket>,
    technicians: List<AppUser>,
    onUpdateStatus: (String, String, String) -> Unit,
    onAssignTechnician: (String, String) -> Unit,
    onViewAuditLogs: () -> Unit,
    onViewNotifications: () -> Unit,
    onLogout: () -> Unit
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
            text = "Admin Dashboard",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Manage and monitor support requests.",
            style = MaterialTheme.typography.bodyMedium
        )

        Button(
            onClick = onViewAuditLogs,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("View Audit Logs")
        }
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onViewNotifications,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Notifications")
        }
        Spacer(modifier = Modifier.height(16.dp))

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Total Tickets: ${tickets.size}",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))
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
            Text("No support tickets available.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = sortedTickets,
                    key = { it.id }
                ) { ticket ->

                    var notes by remember(ticket.id) {
                        mutableStateOf(ticket.resolutionNotes)
                    }
                    var showTechnicianDialog by remember(ticket.id) {
                        mutableStateOf(false)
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
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = ticket.title,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Ticket ID: ${ticket.id}")
                            Text(
                                text = "Submitted by: ${
                                    if (ticket.username.isNotBlank()) "@${ticket.username}" else "Unknown user"
                                }"
                            )
                            Text("Category: ${ticket.category}")
                            Text(
                                text = "Status: ${ticket.status}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(ticket.description)
                            Spacer(modifier = Modifier.height(12.dp))
                            if (ticket.assignedTechnicianId == null) {
                                Button(
                                    onClick = {
                                        showTechnicianDialog = true
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Assign Technician")
                                }
                            } else {
                                Text(
                                    text = "Assigned Technician: @${ticket.assignedTechnicianName}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = {
                                    Text("Resolution notes")
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    onUpdateStatus(
                                        ticket.id,
                                        "In Progress",
                                        notes
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Mark In Progress")
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    onUpdateStatus(
                                        ticket.id,
                                        "Resolved",
                                        notes
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Mark Resolved")
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            TextButton(
                                onClick = {
                                    onUpdateStatus(
                                        ticket.id,
                                        "Open",
                                        notes
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Reopen Ticket")
                            }
                        }
                    }
                    if (showTechnicianDialog) {
                        AlertDialog(
                            onDismissRequest = {
                                showTechnicianDialog = false
                            },
                            title = {
                                Text("Select a Technician")
                            },
                            text = {
                                Column {
                                    if (technicians.isEmpty()) {
                                        Text("No technicians found.")
                                    } else {
                                        technicians.forEach { technician ->
                                            TextButton(
                                                onClick = {
                                                    onAssignTechnician(
                                                        ticket.id,
                                                        technician.uid
                                                    )
                                                    showTechnicianDialog = false
                                                }
                                            ) {
                                                Text("@${technician.username}")
                                            }
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        showTechnicianDialog = false
                                    }
                                ) {
                                    Text("Close")
                                }
                            }
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Log Out")
        }
    }
}
