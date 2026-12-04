package com.vehicare.app.models

data class SimData(
    val id: String,
    var nomorSim: String,
    var jenisSim: String, // e.g. "SIM A", "SIM C"
    var tanggalBerlaku: Long,
    var tanggalHabis: Long
)
