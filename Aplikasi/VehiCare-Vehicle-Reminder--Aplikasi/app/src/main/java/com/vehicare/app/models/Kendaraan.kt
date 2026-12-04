package com.vehicare.app.models

data class Kendaraan(
    val id: String,
    var namaKendaraan: String,
    var platNomor: String,
    var merk: String,
    var tipe: String,
    var tahun: Int,
    var warna: String,
    var nomorMesin: String,
    var nomorRangka: String,
    var jenisBBM: String,
    var tanggalPembelian: Long,
    var hargaPembelian: Double,
    var catatan: String,
    var status: String, // "Aktif", "Maintenance", "Tidak Aktif"
    var fotoUri: String? = null
)
