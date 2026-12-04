package com.vehicare.app.models

data class Servis(
    val id: String,
    var kendaraanId: String,
    var jenisServis: String, // "Servis Berkala", "Ganti Oli Mesin", etc.
    var tanggalServis: Long,
    var kilometer: Int,
    var bengkel: String,
    var biaya: Double,
    var catatan: String,
    var fotoNotaUri: String? = null
)
