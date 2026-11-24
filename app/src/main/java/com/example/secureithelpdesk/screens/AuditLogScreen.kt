package com.example.secureithelpdesk.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.secureithelpdesk.data.AuditLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.platform.LocalLocale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditLogsScreen(
    auditLogs: List<AuditLog>,
    isLoading: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onRefresh: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Audit Logs") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                },
                actions = {
                    TextButton(onClick = onRefresh) {
                        Text("Refresh")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(
                text = "System Activity Records",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            when {
                isLoading -> {
                    CircularProgressIndicator()
                }

                errorMessage != null -> {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                auditLogs.isEmpty() -> {
                    Text("No audit records found.")
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = auditLogs,
                            key = { it.id }
                        ) { log ->
                            AuditLogItem(log)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditLogItem(log: AuditLog) {

    val formattedDate = SimpleDateFormat(
        "dd MMM yyyy, hh:mm a",
        LocalLocale.current.platformLocale
    ).format(Date(log.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Text(
                text = log.action.replace("_", " "),
                style = MaterialTheme.typography.titleMedium
            )

            Text("Actor: ${log.actorEmail}")
            Text("Role: ${log.actorRole}")
            Text("Ticket ID: ${log.ticketId}")
            Text("Description: ${log.description}")

            if (log.previousStatus != null || log.newStatus != null) {
                Text(
                    "Status: ${log.previousStatus ?: "N/A"} → ${log.newStatus ?: "N/A"}"
                )
            }

            HorizontalDivider()

            Text(
                text = "Date: $formattedDate",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
