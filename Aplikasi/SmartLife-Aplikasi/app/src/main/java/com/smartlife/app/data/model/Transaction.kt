package com.smartlife.app.data.model

import com.google.firebase.Timestamp

data class Transaction(
    val id: String = "",
    val type: String = "Pengeluaran",   // Pemasukan, Pengeluaran
    val amount: Double = 0.0,
    val category: String = "Lainnya",  // Makanan, Transportasi, Pendidikan, Belanja, Hiburan, Gaji, Investasi, Lainnya
    val date: Timestamp = Timestamp.now(),
    val notes: String = "",
    val createdAt: Timestamp = Timestamp.now()
)
