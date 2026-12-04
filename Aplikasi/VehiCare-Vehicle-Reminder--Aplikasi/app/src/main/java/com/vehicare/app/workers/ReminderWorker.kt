package com.vehicare.app.workers

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.vehicare.app.R
import com.vehicare.app.storage.JsonStorageManager
import com.vehicare.app.models.Reminder
import com.vehicare.app.models.SimData
import java.util.Calendar

class ReminderWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    private val storageManager = JsonStorageManager(context)

    override fun doWork(): Result {
        val reminderList = storageManager.loadData<Reminder>("reminder.json")
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        reminderList.forEach { reminder ->
            if (!reminder.isSelesai) {
                // Remove time part from due date for accurate day difference
                val dueCal = Calendar.getInstance().apply {
                    timeInMillis = reminder.tanggalJatuhTempo
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                
                val diffInMillis = dueCal.timeInMillis - today
                val daysDiff = diffInMillis / (1000 * 60 * 60 * 24)

                when (daysDiff) {
                    30L -> sendNotification("${reminder.kategori} Akan Datang", "${reminder.judul} akan jatuh tempo 30 hari lagi.", reminder.id.hashCode())
                    7L -> sendNotification("${reminder.kategori} Akan Datang", "${reminder.judul} akan jatuh tempo 7 hari lagi.", reminder.id.hashCode())
                    0L -> sendNotification("${reminder.kategori} Hari Ini", "${reminder.judul} jatuh tempo HARI INI!", reminder.id.hashCode())
                    -7L -> sendNotification("${reminder.kategori} Terlambat", "${reminder.judul} sudah terlambat 7 hari.", reminder.id.hashCode())
                }
            }
        }
        
        // Cek Pengingat SIM
        val simList = storageManager.loadData<SimData>("sim.json")
        simList.forEach { sim ->
            val dueCal = Calendar.getInstance().apply {
                timeInMillis = sim.tanggalHabis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val diffInMillis = dueCal.timeInMillis - today
            val daysDiff = diffInMillis / (1000 * 60 * 60 * 24)
            
            when (daysDiff) {
                90L -> sendNotification("Pengingat SIM", "${sim.jenisSim} Anda akan habis masa berlakunya dalam 90 hari.", sim.id.hashCode())
                30L -> sendNotification("Pengingat SIM", "${sim.jenisSim} Anda akan habis masa berlakunya dalam 30 hari.", sim.id.hashCode())
                14L -> sendNotification("Pengingat SIM", "${sim.jenisSim} Anda akan habis masa berlakunya dalam 14 hari.", sim.id.hashCode())
                7L -> sendNotification("Pengingat SIM", "${sim.jenisSim} Anda akan habis masa berlakunya dalam 7 hari.", sim.id.hashCode())
                1L -> sendNotification("Pengingat SIM BESOK", "Segera perpanjang ${sim.jenisSim} Anda, BESOK habis masa berlakunya!", sim.id.hashCode())
            }
        }
        
        return Result.success()
    }

    private fun sendNotification(title: String, message: String, notificationId: Int) {
        val channelId = "VEHICARE_CHANNEL"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "VehiCare Reminder", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        notificationManager.notify(notificationId, notification)
    }
}
