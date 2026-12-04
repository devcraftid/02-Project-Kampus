package com.bondan.campuslife.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.bondan.campuslife.MainActivity
import com.bondan.campuslife.R

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getIntExtra("EXTRA_REMINDER_ID", 0)
        val judul = intent.getStringExtra("EXTRA_REMINDER_JUDUL") ?: "Pengingat CampusLife+"
        val kategori = intent.getStringExtra("EXTRA_REMINDER_KATEGORI") ?: ""

        showNotification(context, reminderId, judul, kategori)
    }

    private fun showNotification(context: Context, id: Int, judul: String, kategori: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "campuslife_reminder_channel"
        val channelName = "CampusLife+ Reminder"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi pengingat tugas dan aktivitas"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val fullScreenIntent = Intent(context, com.bondan.campuslife.ui.AlarmRingingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("EXTRA_REMINDER_JUDUL", judul)
            putExtra("EXTRA_REMINDER_KATEGORI", kategori)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            id,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prefix = if (kategori == "Perkuliahan") "📚 " else "👤 "

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_app_logo)
            .setContentTitle("$prefix $judul")
            .setContentText("Waktunya untuk $judul!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000))
            .setFullScreenIntent(fullScreenPendingIntent, true)

        notificationManager.notify(id, builder.build())
    }
}
