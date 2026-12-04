package com.smartlife.app.data.model

import com.google.firebase.Timestamp

data class MenstrualLog(
    val id: String = "",
    val startDate: String = "", // yyyy-MM-dd
    val endDate: String = "", // yyyy-MM-dd
    val flowIntensity: String = "", // Ringan, Sedang, Berat
    val symptoms: String = "",
    val isPregnancy: Boolean = false,
    val pregnancyWeek: Int = 0,
    val notes: String = "",
    val createdAt: Timestamp = Timestamp.now()
)
