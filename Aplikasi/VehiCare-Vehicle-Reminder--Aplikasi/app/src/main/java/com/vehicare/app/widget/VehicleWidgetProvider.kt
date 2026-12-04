package com.vehicare.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.vehicare.app.R
import com.vehicare.app.storage.JsonStorageManager
import com.vehicare.app.models.Kendaraan
import com.vehicare.app.models.Reminder
import java.util.Calendar

class VehicleWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val storageManager = JsonStorageManager(context)
        val kendaraanList = storageManager.loadData<Kendaraan>("kendaraan.json")
        val reminderList = storageManager.loadData<Reminder>("reminder.json")

        val views = RemoteViews(context.packageName, R.layout.widget_layout)

        if (kendaraanList.isNotEmpty()) {
            val primaryVehicle = kendaraanList.first() // Ambil kendaraan pertama sebagai utama
            views.setTextViewText(R.id.tvWidgetVehicleName, primaryVehicle.namaKendaraan)

            // Cari reminder pajak dan servis terdekat untuk kendaraan ini
            val vehicleReminders = reminderList.filter { it.kendaraanId == primaryVehicle.id && !it.isSelesai }
            
            val pajakReminder = vehicleReminders.find { it.kategori == "Pajak" }
            val servisReminder = vehicleReminders.find { it.kategori == "Servis" }

            val today = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            if (pajakReminder != null) {
                val diff = pajakReminder.tanggalJatuhTempo - today
                val days = diff / (1000 * 60 * 60 * 24)
                if (days < 0) {
                    views.setTextViewText(R.id.tvWidgetPajak, "Pajak: Mati (Lewat ${-days} Hari)")
                } else {
                    views.setTextViewText(R.id.tvWidgetPajak, "Pajak: $days Hari Lagi")
                }
            } else {
                views.setTextViewText(R.id.tvWidgetPajak, "Pajak: Aman")
            }

            if (servisReminder != null) {
                val diff = servisReminder.tanggalJatuhTempo - today
                val days = diff / (1000 * 60 * 60 * 24)
                if (days < 0) {
                    views.setTextViewText(R.id.tvWidgetServis, "Servis: Terlewat ${-days} Hari")
                } else {
                    views.setTextViewText(R.id.tvWidgetServis, "Servis: $days Hari Lagi")
                }
            } else {
                views.setTextViewText(R.id.tvWidgetServis, "Servis: Aman")
            }

        } else {
            views.setTextViewText(R.id.tvWidgetVehicleName, "Belum ada kendaraan")
            views.setTextViewText(R.id.tvWidgetPajak, "Pajak: -")
            views.setTextViewText(R.id.tvWidgetServis, "Servis: -")
        }

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
