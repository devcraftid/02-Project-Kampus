package com.unpam.kelasmanager

data class Siswa(
    val id: Int = 0,
    val nama: String,
    val nim: String,
    val jurusan: String,
    val ipk: Double,
    val statusAktif: Int = 0 // 0 = tidak aktif, 1 = aktif
)
