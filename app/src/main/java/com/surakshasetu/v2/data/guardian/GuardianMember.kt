package com.surakshasetu.v2.data.guardian

data class GuardianMember(
    val id: String = "",
    val fullName: String = "",
    val relationship: String = "",
    val contactNumber: String = "",
    val priorityLevel: String = "Medium", // Critical, High, Medium, Low
    val additionalNotes: String = "",
    val safetyRole: String = "",
    val profileAvatarUrl: String = "",
    val isVerified: Boolean = false,
    val isOnline: Boolean = true,
    val addedTimestamp: Long = System.currentTimeMillis()
)
