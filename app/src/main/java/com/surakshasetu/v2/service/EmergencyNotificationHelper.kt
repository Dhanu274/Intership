package com.surakshasetu.v2.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.surakshasetu.v2.R

class EmergencyNotificationHelper(private val context: Context) {
    companion object {
        const val CHANNEL_ID = "emergency_sos_channel"
        const val NOTIFICATION_ID = 101
    }

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Emergency SOS Active",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Active emergency tracking and alerts"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun getEmergencyNotification(): Notification {
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("SOS EMERGENCY ACTIVE")
            .setContentText("Broadcasting live location to Guardian Network")
            .setSmallIcon(R.drawable.ic_launcher_foreground) // fallback icon
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setOngoing(true)
            .setColor(android.graphics.Color.RED)
            .build()
    }
}
