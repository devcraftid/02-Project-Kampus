package com.vehicare.app.models

data class RiwayatItem(
    val id: String,
    val tipe: String, // "Pajak", "Servis", "BBM"
    val judul: String,
    val tanggal: Long,
    val kendaraanId: String,
    val harga: Double,
    val iconResId: Int
)
