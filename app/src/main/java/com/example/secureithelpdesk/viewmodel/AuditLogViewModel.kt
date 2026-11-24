package com.example.secureithelpdesk.viewmodel


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.secureithelpdesk.data.AuditLog
import com.example.secureithelpdesk.data.repository.AuditLogRepository
import kotlinx.coroutines.launch

class AuditLogViewModel(
    private val repository: AuditLogRepository = AuditLogRepository()
) : ViewModel() {

    var auditLogs by mutableStateOf<List<AuditLog>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadAuditLogs() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                auditLogs = repository.getAuditLogs()
            } catch (e: Exception) {
                errorMessage = e.message ?: "Unable to load audit logs."
            } finally {
                isLoading = false
            }
        }
    }
}
