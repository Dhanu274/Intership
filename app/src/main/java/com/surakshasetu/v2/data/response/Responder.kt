package com.surakshasetu.v2.data.response

data class Responder(
    val id: String = "",
    val fullName: String = "",
    val phoneNumber: String = "",
    val villageName: String = "",
    val emergencySkills: String = "",
    val isAvailable: Boolean = true,
    val isVerified: Boolean = false,
    val profileAvatarUrl: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val responseRating: Float = 5.0f,
    val aiReliabilityScore: Int = 100,
    val lastUpdated: Long = System.currentTimeMillis()
)
