package com.smartlife.app.data.model

import com.google.firebase.Timestamp

data class ExerciseLog(
    val id: String = "",
    val type: String = "", // Jalan kaki, Lari, Bersepeda, Gym, dll
    val date: String = "", // yyyy-MM-dd
    val durationMinutes: Int = 0,
    val caloriesBurned: Int = 0,
    val notes: String = "",
    val createdAt: Timestamp = Timestamp.now()
)
