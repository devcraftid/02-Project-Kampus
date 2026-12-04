package com.vehicare.app.models

data class STNK(
    val id: String,
    var kendaraanId: String,
    var nomorSTNK: String,
    var tanggalBerlaku: Long,
    var tanggalBerakhir: Long
)
