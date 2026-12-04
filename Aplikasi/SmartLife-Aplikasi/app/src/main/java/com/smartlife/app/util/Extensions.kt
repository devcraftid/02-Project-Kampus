package com.smartlife.app.util

import android.content.Context
import android.view.View
import android.widget.Toast
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// View Extensions
fun View.visible() { visibility = View.VISIBLE }
fun View.gone() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

fun View.showSnackbar(message: String, isError: Boolean = false) {
    val snackbar = Snackbar.make(this, message, Snackbar.LENGTH_SHORT)
    snackbar.show()
}

fun Context.toast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

// Currency Formatting
fun Double.toRupiah(): String {
    val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    return format.format(this)
        .replace("IDR", "Rp")
        .replace(",00", "")
        .trim()
}

fun Double.toShortRupiah(): String {
    return when {
        this >= 1_000_000_000 -> "Rp ${String.format("%.1f", this / 1_000_000_000)}M"
        this >= 1_000_000 -> "Rp ${String.format("%.1f", this / 1_000_000)}jt"
        this >= 1_000 -> "Rp ${String.format("%.0f", this / 1_000)}rb"
        else -> this.toRupiah()
    }
}

// Date Extensions
fun Timestamp.toFormattedDate(): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
    return sdf.format(this.toDate())
}

fun Timestamp.toFormattedDateTime(): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
    return sdf.format(this.toDate())
}

fun Timestamp.toFormattedTime(): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(this.toDate())
}

fun Timestamp.isToday(): Boolean {
    val cal = Calendar.getInstance()
    val today = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(cal.time)
    val dateStr = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(this.toDate())
    return today == dateStr
}

fun Timestamp.isTomorrow(): Boolean {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, 1)
    val tomorrow = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(cal.time)
    val dateStr = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(this.toDate())
    return tomorrow == dateStr
}

fun Timestamp.toRelativeDate(): String {
    return when {
        isToday() -> "Hari Ini, ${toFormattedTime()}"
        isTomorrow() -> "Besok, ${toFormattedTime()}"
        else -> toFormattedDateTime()
    }
}

fun Timestamp.minutesUntil(): Long {
    val now = System.currentTimeMillis()
    val target = this.toDate().time
    return (target - now) / 60_000
}

// String Masking
fun String.maskNumber(): String {
    if (length <= 4) return this
    val visible = takeLast(4)
    val masked = "*".repeat(length - 4)
    return "$masked$visible"
}

// Category Icon
fun getCategoryIcon(category: String): String {
    return when (category) {
        "Kuliah" -> "🎓"
        "Pekerjaan" -> "💼"
        "Pribadi" -> "🏠"
        "Makanan" -> "🍔"
        "Transportasi" -> "🚌"
        "Pendidikan" -> "📚"
        "Belanja" -> "🛍️"
        "Hiburan" -> "🎮"
        "Gaji" -> "💰"
        "Investasi" -> "📈"
        "Minum Air" -> "💧"
        "Olahraga" -> "🏃"
        "Membaca" -> "📖"
        "Belajar" -> "✏️"
        "Tidur Tepat Waktu" -> "😴"
        else -> "📌"
    }
}

// Priority color resource IDs
fun getPriorityColorRes(priority: String): Int {
    return when (priority) {
        "Tinggi" -> com.smartlife.app.R.color.priority_high
        "Sedang" -> com.smartlife.app.R.color.priority_medium
        "Rendah" -> com.smartlife.app.R.color.priority_low
        else -> com.smartlife.app.R.color.on_surface_variant
    }
}
