package com.surakshasetu.v2.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.surakshasetu.v2.R

class ResponseNotificationHelper(private val context: Context) {
    companion object {
        const val RESPONSE_CHANNEL_ID = "response_grid_channel"
        const val NOTIFICATION_ID = 303
    }

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                RESPONSE_CHANNEL_ID,
                "Emergency Response Grid",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Tactical response network alerts"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun sendResponderAlert(title: String, message: String) {
        val notification = NotificationCompat.Builder(context, RESPONSE_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setAutoCancel(true)
            .setColor(android.graphics.Color.CYAN)
            .build()
        
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}
