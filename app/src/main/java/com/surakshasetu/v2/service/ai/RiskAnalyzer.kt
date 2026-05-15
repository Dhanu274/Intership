package com.surakshasetu.v2.service.ai

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.Calendar

class RiskAnalyzer {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun analyzeLocationRisk(latitude: Double, longitude: Double): EmergencyPredictionModel {
        // AI Simulation: fetch incidents nearby and calculate danger index.
        return try {
            val snapshot = firestore.collection("ai_safety_data")
                .document("risk_heatmaps")
                .collection("nodes")
                .get()
                .await()
            
            // In a real AI, this would use a spatial geohash search
            val incidents = snapshot.size() // Mocked to represent dynamic DB size
            
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val timeMultiplier = if (hour < 6 || hour > 19) 1.5f else 1.0f
            
            val computedRisk = ((incidents * 5) * timeMultiplier).toInt().coerceIn(0, 100)
            val trend = if (computedRisk > 60) "High Risk" else if (computedRisk > 30) "Elevated" else "Stable"

            EmergencyPredictionModel(
                locationName = "Sector Alpha", // Resolved via Geocoder normally
                dangerIndex = computedRisk,
                predictedTrend = trend,
                recentIncidents = incidents,
                timeOfDayRiskFactor = timeMultiplier
            )
        } catch (e: Exception) {
            EmergencyPredictionModel(locationName = "Unknown", dangerIndex = 50, predictedTrend = "Offline")
        }
    }
}
