package com.bondan.campuslife.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val judul: String,
    val kategori: String, // "Perkuliahan" atau "Pribadi"
    val jenis: String,
    val tanggal: String,
    val jam: String,
    val prioritas: String, // "Tinggi", "Sedang", "Rendah"
    val repeat: String, // "Tidak", "Harian", "Mingguan", "Bulanan"
    val pengingat: String,
    val catatan: String,
    val status: Boolean = false, // false = Belum selesai, true = Selesai
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
