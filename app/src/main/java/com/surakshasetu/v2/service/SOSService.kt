package com.surakshasetu.v2.service

import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.content.Context
import android.os.Build
import com.surakshasetu.v2.data.FirebaseEmergencyRepository
import com.surakshasetu.v2.data.LocationTracker
import com.surakshasetu.v2.service.GuardianNotificationHelper
import com.surakshasetu.v2.service.ResponseNotificationHelper
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class SOSService : Service() {
    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private lateinit var locationTracker: LocationTracker
    private lateinit var firebaseRepo: FirebaseEmergencyRepository
    private lateinit var notificationHelper: EmergencyNotificationHelper
    private var mediaPlayer: MediaPlayer? = null
    
    override fun onCreate() {
        super.onCreate()
        locationTracker = LocationTracker(this)
        firebaseRepo = FirebaseEmergencyRepository()
        notificationHelper = EmergencyNotificationHelper(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP_SOS") {
            stopSelf()
            return START_NOT_STICKY
        }
        
        startForeground(EmergencyNotificationHelper.NOTIFICATION_ID, notificationHelper.getEmergencyNotification())
        startEmergencyProtocol()
        return START_STICKY
    }

    private fun startEmergencyProtocol() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val userId = currentUser?.uid ?: "ANONYMOUS"
        val userEmail = currentUser?.email ?: "Unknown"

        // Vibrate
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        
        val pattern = longArrayOf(0, 1000, 1000)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern, 0)
        }

        // Siren
        try {
            val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            mediaPlayer = MediaPlayer.create(this, alarmSound)
            mediaPlayer?.isLooping = true
            mediaPlayer?.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Location & Firebase
        locationTracker.getLocationUpdates()
            .onEach { location ->
                serviceScope.launch {
                    firebaseRepo.logEmergency(
                        userId = userId,
                        latitude = location.latitude,
                        longitude = location.longitude,
                        status = "ACTIVE"
                    )
                    
                    // Generate Emergency Alert Message (can be sent via SMS/API)
                    val alertMessage = """
                        DANGER ALERT!
                        Agent $userEmail ($userId) may be in danger.
                        Live GPS:
                        Latitude: ${location.latitude}
                        Longitude: ${location.longitude}
                        Google Maps:
                        https://maps.google.com/?q=${location.latitude},${location.longitude}
                    """.trimIndent()
                    println(alertMessage) // Real impl would send SMS/Push Notification
                    
                    // Dispatch to Guardian Network
                    val guardianNotificationHelper = GuardianNotificationHelper(this@SOSService)
                    guardianNotificationHelper.sendGuardianAlert(
                        "SOS DISPATCHED",
                        "Alert sent to Guardian Network with live coordinates."
                    )
                    
                    // Dispatch to Response Grid
                    val responseNotificationHelper = ResponseNotificationHelper(this@SOSService)
                    responseNotificationHelper.sendResponderAlert(
                        "GRID ALERT: 500m RADIUS",
                        "Emergency detected nearby. AI routing initiated."
                    )
                }
            }
            .launchIn(serviceScope)
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.stop()
        mediaPlayer?.release()
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        vibrator.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
