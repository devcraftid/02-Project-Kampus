package com.smartlife.app.data.model

import com.google.firebase.Timestamp

data class HealthProfile(
    val id: String = "",
    val gender: String = "", // "Pria" or "Wanita"
    val birthDate: String = "", // yyyy-MM-dd
    val heightCm: Float = 0f,
    val weightKg: Float = 0f,
    val bloodType: String = "", // A, B, AB, O
    val rhesus: String = "", // +, -
    val allergies: String = "",
    val diseases: String = "",
    val emergencyContact: String = "",
    val updatedAt: Timestamp = Timestamp.now()
)
