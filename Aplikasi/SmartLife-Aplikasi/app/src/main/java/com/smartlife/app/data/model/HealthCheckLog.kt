package com.smartlife.app.data.model

import com.google.firebase.Timestamp

data class HealthCheckLog(
    val id: String = "",
    val date: String = "", // yyyy-MM-dd
    val bloodPressureSystolic: Int = 0,
    val bloodPressureDiastolic: Int = 0,
    val bloodSugar: Int = 0, // mg/dL
    val heartRate: Int = 0, // bpm
    val oxygenSaturation: Int = 0, // %
    val temperature: Float = 0f, // Celcius
    val cholesterol: Int = 0, // mg/dL
    val notes: String = "",
    val createdAt: Timestamp = Timestamp.now()
)
