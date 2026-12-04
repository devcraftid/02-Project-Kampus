package com.smartlife.app.data.model

import com.google.firebase.Timestamp

data class WeightHistory(
    val id: String = "",
    val weightKg: Float = 0f,
    val date: String = "", // yyyy-MM-dd
    val bmi: Float = 0f,
    val createdAt: Timestamp = Timestamp.now()
)
