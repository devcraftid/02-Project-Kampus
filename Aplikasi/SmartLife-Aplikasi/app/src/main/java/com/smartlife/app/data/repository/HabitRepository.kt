package com.smartlife.app.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.Query
import com.smartlife.app.data.firebase.FirebaseManager
import com.smartlife.app.data.model.Habit
import com.smartlife.app.data.model.HabitLog
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

class HabitRepository {

    private val uid get() = FirebaseManager.currentUid ?: throw Exception("User not logged in")
    private val habitsCol get() = FirebaseManager.habitsCollection(uid)
    private val logsCol get() = FirebaseManager.habitLogsCollection(uid)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    suspend fun getAllHabits(): List<Habit> {
        val results = habitsCol
            .whereEqualTo("active", true)
            .get()
            .await()
            .toObjects(Habit::class.java)
        return results.sortedBy { it.createdAt }
    }

    suspend fun addHabit(habit: Habit): String {
        val docRef = habitsCol.document()
        val newHabit = habit.copy(id = docRef.id)
        docRef.set(newHabit).await()
        return docRef.id
    }

    suspend fun updateHabit(habit: Habit) {
        habitsCol.document(habit.id).set(habit).await()
    }

    suspend fun deleteHabit(habitId: String) {
        habitsCol.document(habitId).update("active", false).await()
    }

    suspend fun getTodayLogs(): List<HabitLog> {
        val today = dateFormat.format(Date())
        return logsCol
            .whereEqualTo("date", today)
            .get()
            .await()
            .toObjects(HabitLog::class.java)
    }

    suspend fun getLogForHabitToday(habitId: String): HabitLog? {
        val today = dateFormat.format(Date())
        return logsCol
            .whereEqualTo("habitId", habitId)
            .whereEqualTo("date", today)
            .limit(1)
            .get()
            .await()
            .toObjects(HabitLog::class.java)
            .firstOrNull()
    }

    suspend fun logHabit(habitId: String, count: Int, targetPerDay: Int) {
        val today = dateFormat.format(Date())
        val existingLog = getLogForHabitToday(habitId)

        if (existingLog != null) {
            logsCol.document(existingLog.id)
                .update(
                    "count", count,
                    "completed", count >= targetPerDay
                ).await()
        } else {
            val docRef = logsCol.document()
            val log = HabitLog(
                id = docRef.id,
                habitId = habitId,
                date = today,
                count = count,
                completed = count >= targetPerDay,
                createdAt = Timestamp.now()
            )
            docRef.set(log).await()
        }
    }

    suspend fun getStreakForHabit(habitId: String): Int {
        val results = logsCol
            .whereEqualTo("habitId", habitId)
            .whereEqualTo("completed", true)
            .get()
            .await()
            .toObjects(HabitLog::class.java)
        
        val logs = results.sortedByDescending { it.date }.take(30)

        var streak = 0
        val cal = Calendar.getInstance()
        for (i in logs.indices) {
            val expectedDate = dateFormat.format(cal.time)
            if (logs[i].date == expectedDate) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return streak
    }
}
