package com.sahyadri.samrakshane.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.sahyadri.samrakshane.R
import com.sahyadri.samrakshane.ui.MainActivity
import timber.log.Timber

/**
 * Handles incoming FCM push notifications for alert status updates
 * and emergency announcements.
 */
class SahyadriMessagingService : FirebaseMessagingService() {

    companion object {
        const val CHANNEL_ALERTS = "sahyadri_alerts"
        const val CHANNEL_SYNC = "sahyadri_sync"
        const val CHANNEL_EMERGENCY = "sahyadri_emergency"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Timber.d("FCM Token refreshed: $token")
        // TODO: Save token to Firestore for targeted notifications
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Timber.d("FCM message received: ${message.data}")

        val title = message.notification?.title ?: message.data["title"] ?: "Sahyadri Alert"
        val body = message.notification?.body ?: message.data["body"] ?: ""
        val type = message.data["type"] ?: "general"
        val channelId = when (type) {
            "emergency" -> CHANNEL_EMERGENCY
            "sync" -> CHANNEL_SYNC
            else -> CHANNEL_ALERTS
        }

        showNotification(title, body, channelId)
    }

    private fun showNotification(title: String, body: String, channelId: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(
                if (channelId == CHANNEL_EMERGENCY)
                    NotificationCompat.PRIORITY_MAX
                else NotificationCompat.PRIORITY_HIGH
            )
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            listOf(
                NotificationChannel(
                    CHANNEL_ALERTS, "Alert Updates", NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "Updates on your reported incidents" },
                NotificationChannel(
                    CHANNEL_SYNC, "Sync Notifications", NotificationManager.IMPORTANCE_LOW
                ).apply { description = "Background data sync status" },
                NotificationChannel(
                    CHANNEL_EMERGENCY, "Emergency Alerts", NotificationManager.IMPORTANCE_MAX
                ).apply { description = "Critical environmental emergency alerts" }
            ).forEach { nm.createNotificationChannel(it) }
        }
    }
}
