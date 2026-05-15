package com.surakshasetu.v2.data.response

import android.location.Location

object GeoFenceManager {
    const val EMERGENCY_RADIUS_METERS = 500f

    fun calculateDistance(startLat: Double, startLng: Double, endLat: Double, endLng: Double): Float {
        val results = FloatArray(1)
        Location.distanceBetween(startLat, startLng, endLat, endLng, results)
        return results[0]
    }

    fun isWithinRadius(startLat: Double, startLng: Double, endLat: Double, endLng: Double, radius: Float = EMERGENCY_RADIUS_METERS): Boolean {
        return calculateDistance(startLat, startLng, endLat, endLng) <= radius
    }
    
    fun calculateETA(distanceMeters: Float, speedKmH: Float = 40f): Int {
        val speedMs = speedKmH * (1000f / 3600f)
        return if (speedMs > 0) (distanceMeters / speedMs / 60).toInt() else 0 // in minutes
    }
}
