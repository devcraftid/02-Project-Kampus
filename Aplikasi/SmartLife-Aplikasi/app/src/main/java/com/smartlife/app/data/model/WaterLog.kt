package com.smartlife.app.data.model

import com.google.firebase.Timestamp

data class WaterLog(
    val id: String = "",
    val date: String = "", // yyyy-MM-dd
    val totalGlasses: Int = 0,
    val targetGlasses: Int = 8,
    val createdAt: Timestamp = Timestamp.now()
)
