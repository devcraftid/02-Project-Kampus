package com.vehicare.app.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.vehicare.app.utils.NotificationHelper

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("EXTRA_TITLE") ?: "Pengingat Kendaraan"
        val message = intent.getStringExtra("EXTRA_MESSAGE") ?: "Ada pengingat yang jatuh tempo hari ini."
        val notificationId = intent.getIntExtra("EXTRA_NOTIFICATION_ID", 100)

        NotificationHelper.createNotificationChannel(context)
        NotificationHelper.showNotification(context, title, message, notificationId)
    }
}
