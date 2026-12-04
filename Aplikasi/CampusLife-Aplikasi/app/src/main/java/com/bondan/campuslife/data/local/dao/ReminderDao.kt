package com.bondan.campuslife.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.bondan.campuslife.data.local.entity.Reminder
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: Reminder): Long

    @Update
    suspend fun updateReminder(reminder: Reminder): Int

    @Delete
    suspend fun deleteReminder(reminder: Reminder): Int

    @Query("DELETE FROM reminders")
    suspend fun deleteAllReminders(): Int

    @Query("SELECT * FROM reminders ORDER BY createdAt DESC")
    fun getAllReminders(): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    fun getReminderById(id: Int): Flow<Reminder>

    @Query("SELECT * FROM reminders WHERE kategori = :kategori ORDER BY createdAt DESC")
    fun getRemindersByCategory(kategori: String): Flow<List<Reminder>>
    
    @Query("SELECT * FROM reminders WHERE status = :isSelesai ORDER BY createdAt DESC")
    fun getRemindersByStatus(isSelesai: Boolean): Flow<List<Reminder>>
    
    @Query("SELECT * FROM reminders WHERE tanggal = :tanggal ORDER BY jam ASC")
    fun getRemindersByDate(tanggal: String): Flow<List<Reminder>>
}
