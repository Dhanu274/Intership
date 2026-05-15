package com.surakshasetu.v2.ui.screens.dashboard

import android.content.Context
import android.content.Intent
import android.os.Build
import com.surakshasetu.v2.service.SOSService

object EmergencyManager {
    var isEmergencyActive = false

    fun startEmergency(context: Context) {
        if (isEmergencyActive) return
        isEmergencyActive = true
        val intent = Intent(context, SOSService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    fun stopEmergency(context: Context) {
        isEmergencyActive = false
        val intent = Intent(context, SOSService::class.java).apply {
            action = "STOP_SOS"
        }
        context.startService(intent)
    }
}
