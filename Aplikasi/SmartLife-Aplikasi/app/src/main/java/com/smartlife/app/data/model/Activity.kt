package com.smartlife.app.data.model

import com.google.firebase.Timestamp

data class Activity(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Lainnya",   // Kuliah, Pekerjaan, Pribadi, Lainnya
    val priority: String = "Sedang",    // Tinggi, Sedang, Rendah
    val deadline: Timestamp? = null,
    val reminderOption: String = "Tepat waktu", // Tepat waktu, 15 menit sebelumnya, 30 menit sebelumnya, 1 jam sebelumnya
    val reminderTime: Timestamp? = null,
    val repeat: String = "Tidak", // Tidak, Harian, Mingguan, Bulanan
    val status: String = "Belum Dimulai", // Belum Dimulai, Sedang Berjalan, Selesai
    val createdAt: Timestamp = Timestamp.now()
)
