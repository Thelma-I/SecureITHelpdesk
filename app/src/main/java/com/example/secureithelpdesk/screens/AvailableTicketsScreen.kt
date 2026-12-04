package com.example.secureithelpdesk.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.secureithelpdesk.data.HelpdeskTicket

@Composable
fun AvailableTicketsScreen(
    tickets: List<HelpdeskTicket>,
    onAcceptTicket: (String) -> Unit,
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

        else -> tickets.sortedByDescending {
            it.createdAt
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Available Tickets",
            style = MaterialTheme.typography.headlineMedium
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
            Text("No available tickets at the moment.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(sortedTickets) { ticket ->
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
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("Category: ${ticket.category}")
                            Text("Description: ${ticket.description}")
                            Text(
                                text = "Submitted by: ${
                                    if (ticket.username.isNotBlank()) "@${ticket.username}" else "Unknown user"
                                }"
                            )
                            Text("Status: ${ticket.status}")
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    onAcceptTicket(ticket.id)
                                }
                            ) {
                                Text("Accept Ticket")
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(onClick = onBack) {
            Text("Back")
        }
    }
}
