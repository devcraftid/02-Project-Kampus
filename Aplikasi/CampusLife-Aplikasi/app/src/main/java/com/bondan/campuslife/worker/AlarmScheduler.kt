package com.bondan.campuslife.worker

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.bondan.campuslife.data.local.entity.Reminder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleAlarm(reminder: Reminder) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("EXTRA_REMINDER_ID", reminder.id)
            putExtra("EXTRA_REMINDER_JUDUL", reminder.judul)
            putExtra("EXTRA_REMINDER_KATEGORI", reminder.kategori)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Parse date and time
        val calendar = Calendar.getInstance()
        try {
            val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdfDate.parse(reminder.tanggal)
            if (date != null) {
                calendar.time = date
            }

            val timeParts = reminder.jam.split(":")
            if (timeParts.size == 2) {
                calendar.set(Calendar.HOUR_OF_DAY, timeParts[0].toInt())
                calendar.set(Calendar.MINUTE, timeParts[1].toInt())
                calendar.set(Calendar.SECOND, 0)
            }

            // Adjust based on 'pengingat'
            when (reminder.pengingat) {
                "15 menit sebelumnya" -> calendar.add(Calendar.MINUTE, -15)
                "30 menit sebelumnya" -> calendar.add(Calendar.MINUTE, -30)
                "1 jam sebelumnya" -> calendar.add(Calendar.HOUR_OF_DAY, -1)
            }

            // Schedule only if time is in future
            if (calendar.timeInMillis > System.currentTimeMillis()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            calendar.timeInMillis,
                            pendingIntent
                        )
                    } else {
                        // Request permission from user in UI
                        Log.e("AlarmScheduler", "Exact alarm permission not granted")
                    }
                } else {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun cancelAlarm(reminderId: Int) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
