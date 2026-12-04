package com.vehicare.app.utils

import com.vehicare.app.models.Kendaraan
import com.vehicare.app.models.Pajak
import com.vehicare.app.models.Reminder

object HealthScoreUtil {

    fun calculateHealthScore(
        kendaraan: Kendaraan,
        pajakList: List<Pajak>,
        reminderList: List<Reminder>
    ): Int {
        var score = 100

        // Cek Reminder
        val kendaraanReminders = reminderList.filter { it.kendaraanId == kendaraan.id && !it.isSelesai }
        for (reminder in kendaraanReminders) {
            val currentTime = System.currentTimeMillis()
            val diff = reminder.tanggalJatuhTempo - currentTime
            val daysDiff = diff / (1000 * 60 * 60 * 24)

            if (daysDiff < 0) {
                // Terlambat
                score -= 15
            } else if (daysDiff <= 7) {
                // Akan Jatuh Tempo
                score -= 5
            }
        }

        // Cek Pajak
        val kendaraanPajak = pajakList.filter { it.kendaraanId == kendaraan.id && it.status != "Sudah Dibayar" }
        for (pajak in kendaraanPajak) {
            val currentTime = System.currentTimeMillis()
            val diff = pajak.tanggalJatuhTempo - currentTime
            val daysDiff = diff / (1000 * 60 * 60 * 24)

            if (daysDiff < 0) {
                // Pajak Mati
                score -= 20
            } else if (daysDiff <= 30) {
                // Pajak hampir habis
                score -= 5
            }
        }

        return score.coerceIn(0, 100)
    }

    fun getHealthStatusText(score: Int): String {
        return when {
            score >= 90 -> "Sangat Baik"
            score >= 75 -> "Cukup Baik"
            score >= 50 -> "Perlu Perhatian"
            else -> "Bermasalah"
        }
    }
    
    fun getHealthStatusColor(score: Int): String {
        return when {
            score >= 90 -> "#4CAF50" // Hijau
            score >= 75 -> "#8BC34A" // Hijau Muda
            score >= 50 -> "#FFC107" // Kuning/Orange
            else -> "#F44336" // Merah
        }
    }
}
