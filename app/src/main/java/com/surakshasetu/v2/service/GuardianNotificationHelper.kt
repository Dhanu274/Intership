package com.surakshasetu.v2.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.surakshasetu.v2.R

class GuardianNotificationHelper(private val context: Context) {
    companion object {
        const val GUARDIAN_CHANNEL_ID = "guardian_alert_channel"
        const val NOTIFICATION_ID = 202
    }

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                GUARDIAN_CHANNEL_ID,
                "Guardian Network Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Critical alerts from your Guardian Network"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun sendGuardianAlert(title: String, message: String) {
        val notification = NotificationCompat.Builder(context, GUARDIAN_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setAutoCancel(true)
            .setColor(android.graphics.Color.RED)
            .build()
        
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}
