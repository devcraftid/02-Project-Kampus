package com.bondan.campuslife.data.repository

import com.bondan.campuslife.data.local.dao.ReminderDao
import com.bondan.campuslife.data.local.entity.Reminder
import kotlinx.coroutines.flow.Flow

class ReminderRepository(private val reminderDao: ReminderDao) {

    val allReminders: Flow<List<Reminder>> = reminderDao.getAllReminders()

    fun getReminderById(id: Int): Flow<Reminder> {
        return reminderDao.getReminderById(id)
    }
    
    fun getRemindersByCategory(kategori: String): Flow<List<Reminder>> {
        return reminderDao.getRemindersByCategory(kategori)
    }
    
    fun getRemindersByStatus(isSelesai: Boolean): Flow<List<Reminder>> {
        return reminderDao.getRemindersByStatus(isSelesai)
    }

    fun getRemindersByDate(tanggal: String): Flow<List<Reminder>> {
        return reminderDao.getRemindersByDate(tanggal)
    }

    suspend fun insertReminder(reminder: Reminder): Long {
        return reminderDao.insertReminder(reminder)
    }

    suspend fun updateReminder(reminder: Reminder) {
        reminderDao.updateReminder(reminder)
    }

    suspend fun deleteReminder(reminder: Reminder) {
        reminderDao.deleteReminder(reminder)
    }
    
    suspend fun deleteAllReminders() {
        reminderDao.deleteAllReminders()
    }
}
