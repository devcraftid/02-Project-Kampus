package com.vehicare.app.models

data class Reminder(
    val id: String,
    var kendaraanId: String,
    var kategori: String, // "Pajak", "STNK", "Servis", "Oli", "Ban", "Aki"
    var tanggalJatuhTempo: Long,
    var status: String, // "Aman", "Akan Jatuh Tempo", "Hari Ini", "Terlambat", "Selesai"
    var judul: String,
    var deskripsi: String,
    var isSelesai: Boolean = false
)
