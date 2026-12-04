package com.vehicare.app.models

data class Pengeluaran(
    val id: String,
    var kendaraanId: String,
    var kategori: String, // "Pajak", "Servis", "BBM", "Sparepart", "Tol", "Parkir", "Asuransi"
    var tanggal: Long,
    var nominal: Double,
    var catatan: String
)
