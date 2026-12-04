package com.vehicare.app.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.vehicare.app.models.Reminder
import com.vehicare.app.storage.JsonStorageManager

import java.util.Calendar

class ReminderViewModel(application: Application) : AndroidViewModel(application) {

    private val storageManager = JsonStorageManager(application)
    private val fileName = "reminder.json"

    private val _reminderList = MutableLiveData<List<Reminder>>()
    val reminderList: LiveData<List<Reminder>> get() = _reminderList

    init {
        loadData()
    }

    private fun loadData() {
        val data = storageManager.loadData<Reminder>(fileName)
        
        // Update statuses dynamically
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        var changed = false
        data.forEach { reminder ->
            if (!reminder.isSelesai) {
                val dueCal = Calendar.getInstance().apply {
                    timeInMillis = reminder.tanggalJatuhTempo
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val diffInMillis = dueCal.timeInMillis - today
                val daysDiff = diffInMillis / (1000 * 60 * 60 * 24)
                
                val newStatus = when {
                    daysDiff < 0 -> "Terlambat"
                    daysDiff == 0L -> "Hari Ini"
                    daysDiff <= 30L -> "Akan Jatuh Tempo"
                    else -> "Aman"
                }
                
                if (reminder.status != newStatus && reminder.status != "Selesai") {
                    reminder.status = newStatus
                    changed = true
                }
            }
        }
        
        if (changed) {
            storageManager.saveData(fileName, data)
        }
        
        _reminderList.value = data
    }

    fun addReminder(reminder: Reminder) {
        val currentList = _reminderList.value?.toMutableList() ?: mutableListOf()
        currentList.add(reminder)
        _reminderList.value = currentList
        storageManager.saveData(fileName, currentList)
    }

    fun updateReminder(reminder: Reminder) {
        val currentList = _reminderList.value?.toMutableList() ?: mutableListOf()
        val index = currentList.indexOfFirst { it.id == reminder.id }
        if (index != -1) {
            currentList[index] = reminder
            _reminderList.value = currentList
            storageManager.saveData(fileName, currentList)
        }
    }

    fun deleteReminder(reminderId: String) {
        val currentList = _reminderList.value?.toMutableList() ?: mutableListOf()
        currentList.removeAll { it.id == reminderId }
        _reminderList.value = currentList
        storageManager.saveData(fileName, currentList)
    }
}
