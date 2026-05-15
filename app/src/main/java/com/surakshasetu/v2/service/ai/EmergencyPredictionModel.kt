package com.surakshasetu.v2.service.ai

data class EmergencyPredictionModel(
    val locationName: String = "",
    val dangerIndex: Int = 0, // 0 to 100
    val predictedTrend: String = "Stable",
    val recentIncidents: Int = 0,
    val timeOfDayRiskFactor: Float = 1.0f // Multiplier for risk at night
)
