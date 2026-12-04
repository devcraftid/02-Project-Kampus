package com.vehicare.app.models

data class BBM(
    val id: String,
    var kendaraanId: String,
    var tanggal: Long,
    var odometer: Int,
    var namaSPBU: String,
    var liter: Double,
    var hargaPerLiter: Double,
    var totalHarga: Double
)
