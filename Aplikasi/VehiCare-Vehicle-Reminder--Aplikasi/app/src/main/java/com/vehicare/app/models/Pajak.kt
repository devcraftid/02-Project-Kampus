package com.vehicare.app.models

data class Pajak(
    val id: String,
    var kendaraanId: String,
    var jenisPajak: String, // "Tahunan" or "5 Tahunan"
    var nominal: Double,
    var tanggalJatuhTempo: Long,
    var status: String, // "Belum Dibayar", "Sudah Dibayar"
    var catatan: String = ""
)
