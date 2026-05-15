package com.surakshasetu.v2.data.response

object ResponseAnalytics {
    fun calculateAIReliabilityScore(successfulResponses: Int, totalEmergencies: Int, averageETA: Int): Int {
        if (totalEmergencies == 0) return 100
        val successRate = (successfulResponses.toFloat() / totalEmergencies) * 100
        val etaPenalty = if (averageETA > 15) 10 else 0
        return (successRate - etaPenalty).toInt().coerceIn(0, 100)
    }

    fun rankResponders(responders: List<Responder>, victimLat: Double, victimLng: Double): List<Responder> {
        return responders.sortedBy { responder ->
            val distance = GeoFenceManager.calculateDistance(victimLat, victimLng, responder.latitude, responder.longitude)
            val scoreWeight = (100 - responder.aiReliabilityScore) * 10 // Penalize lower scores
            distance + scoreWeight
        }
    }
}
