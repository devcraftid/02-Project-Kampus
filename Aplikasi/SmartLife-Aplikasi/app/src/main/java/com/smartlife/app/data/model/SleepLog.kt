package com.smartlife.app.data.model

import com.google.firebase.Timestamp

data class SleepLog(
    val id: String = "",
    val date: String = "", // yyyy-MM-dd (Date of waking up)
    val sleepTime: String = "", // HH:mm
    val wakeTime: String = "", // HH:mm
    val totalSleepMinutes: Int = 0,
    val quality: String = "", // Buruk, Cukup, Baik, Sangat Baik
    val createdAt: Timestamp = Timestamp.now()
)
