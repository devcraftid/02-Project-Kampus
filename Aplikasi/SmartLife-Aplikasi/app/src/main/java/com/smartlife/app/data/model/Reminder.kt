package com.smartlife.app.data.model

import com.google.firebase.Timestamp

data class Reminder(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val dateTime: Timestamp? = null,
    val type: String = "Aktivitas",  // Aktivitas, Meeting, Deadline, Ulang Tahun, Tagihan, Obat, Servis
    val isActive: Boolean = true,
    val createdAt: Timestamp = Timestamp.now()
)
