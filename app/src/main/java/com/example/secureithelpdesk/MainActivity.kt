package com.example.secureithelpdesk

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.secureithelpdesk.data.HelpdeskDatabase
import com.example.secureithelpdesk.data.repository.RoomTicketRepo
import com.example.secureithelpdesk.data.repository.TicketRepo
import com.example.secureithelpdesk.navigation.AppNavigation
import com.example.secureithelpdesk.viewmodel.TicketViewModel
import com.example.secureithelpdesk.viewmodel.TicketViewModelFactory

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            if (isGranted) {
                android.util.Log.d(
                    "NOTIFICATION_PERMISSION",
                    "Notification permission granted."
                )
            } else {
                android.util.Log.d(
                    "NOTIFICATION_PERMISSION",
                    "Notification permission denied."
                )
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            val permissionStatus = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            )

            if (permissionStatus != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }

        val database = HelpdeskDatabase.getDatabase(applicationContext)
        val ticketDao = database.ticketDao()
        val roomTicketRepo = RoomTicketRepo(ticketDao)
        val ticketRepository = TicketRepo(localRepository = roomTicketRepo)
        setContent {

            val ticketViewModel: TicketViewModel = viewModel(
                factory = TicketViewModelFactory(ticketRepository)
            )
            AppNavigation(
                ticketViewModel = ticketViewModel
            )
        }
    }
}
