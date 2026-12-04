package com.example.secureithelpdesk

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import android.Manifest
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.launch

class HelpdeskMessagingService : FirebaseMessagingService() {

    companion object {
        const val CHANNEL_ID = "helpdesk_notifications"
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)

        val uid = com.google.firebase.auth.FirebaseAuth
            .getInstance()
            .currentUser
            ?.uid

        if (uid != null) {
            kotlinx.coroutines.CoroutineScope(
                kotlinx.coroutines.Dispatchers.IO
            ).launch {
                try {
                    com.example.secureithelpdesk.data.repository
                        .UserRepository()
                        .saveFcmToken(uid, token)

                    android.util.Log.d(
                        "FCM_TOKEN",
                        "Device token saved successfully."
                    )

                } catch (e: Exception) {
                    android.util.Log.e(
                        "FCM_TOKEN",
                        "Failed to save device token.",
                        e
                    )
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.data["title"]
            ?: message.notification?.title
            ?: "Secure IT Helpdesk"

        val body = message.data["body"]
            ?: message.notification?.body
            ?: "You have a new notification."

        showNotification(title, body)
    }

    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "Helpdesk Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Updates about support tickets"
            }

            val manager = getSystemService(
                NotificationManager::class.java
            )

            manager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(title: String, body: String) {

        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notification = NotificationCompat.Builder(
            this,
            CHANNEL_ID
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(body)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(this).notify(
            System.currentTimeMillis().toInt(),
            notification
        )
    }
}
