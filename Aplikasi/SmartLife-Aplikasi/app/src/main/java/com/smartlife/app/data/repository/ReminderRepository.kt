package com.smartlife.app.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.Query
import com.smartlife.app.data.firebase.FirebaseManager
import com.smartlife.app.data.model.Reminder
import kotlinx.coroutines.tasks.await

class ReminderRepository {

    private val uid get() = FirebaseManager.currentUid ?: throw Exception("User not logged in")
    private val collection get() = FirebaseManager.remindersCollection(uid)

    suspend fun getAllReminders(): List<Reminder> {
        return collection
            .orderBy("dateTime", Query.Direction.ASCENDING)
            .get()
            .await()
            .toObjects(Reminder::class.java)
    }

    suspend fun getUpcomingReminders(limit: Int = 3): List<Reminder> {
        val now = Timestamp.now()
        val results = collection
            .whereGreaterThan("dateTime", now)
            .get()
            .await()
            .toObjects(Reminder::class.java)
        
        return results.filter { it.isActive }.sortedBy { it.dateTime?.seconds }.take(limit)
    }

    suspend fun getNextReminder(): Reminder? {
        val results = getUpcomingReminders(1)
        return results.firstOrNull()
    }

    suspend fun addReminder(reminder: Reminder): String {
        val docRef = collection.document()
        val newReminder = reminder.copy(id = docRef.id)
        docRef.set(newReminder).await()
        return docRef.id
    }

    suspend fun updateReminder(reminder: Reminder) {
        collection.document(reminder.id).set(reminder).await()
    }

    suspend fun deleteReminder(reminderId: String) {
        collection.document(reminderId).delete().await()
    }

    suspend fun setActive(reminderId: String, isActive: Boolean) {
        collection.document(reminderId).update("isActive", isActive).await()
    }
}
