package com.surakshasetu.v2.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseEmergencyRepository {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun logEmergency(
        userId: String,
        latitude: Double,
        longitude: Double,
        status: String
    ) {
        val emergencyData = hashMapOf(
            "userId" to userId,
            "latitude" to latitude,
            "longitude" to longitude,
            "timestamp" to System.currentTimeMillis(),
            "emergencyStatus" to status,
            "resolvedStatus" to false
        )
        
        try {
            firestore.collection("emergencies").add(emergencyData).await()
            firestore.collection("active_alerts").document(userId).set(emergencyData).await()
            firestore.collection("emergency_history").add(emergencyData).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
