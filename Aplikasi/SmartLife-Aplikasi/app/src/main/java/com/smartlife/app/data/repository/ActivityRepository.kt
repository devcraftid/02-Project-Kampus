package com.smartlife.app.data.repository

import com.google.firebase.firestore.Query
import com.smartlife.app.data.firebase.FirebaseManager
import com.smartlife.app.data.model.Activity
import kotlinx.coroutines.tasks.await

class ActivityRepository {

    private val uid get() = FirebaseManager.currentUid ?: throw Exception("User not logged in")
    private val collection get() = FirebaseManager.activitiesCollection(uid)

    suspend fun getAllActivities(): List<Activity> {
        return collection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()
            .toObjects(Activity::class.java)
    }

    suspend fun getTodayActivities(): List<Activity> {
        val now = java.util.Calendar.getInstance()
        now.set(java.util.Calendar.HOUR_OF_DAY, 0)
        now.set(java.util.Calendar.MINUTE, 0)
        now.set(java.util.Calendar.SECOND, 0)
        val startOfDay = com.google.firebase.Timestamp(now.time)

        now.set(java.util.Calendar.HOUR_OF_DAY, 23)
        now.set(java.util.Calendar.MINUTE, 59)
        now.set(java.util.Calendar.SECOND, 59)
        val endOfDay = com.google.firebase.Timestamp(now.time)

        return collection
            .whereGreaterThanOrEqualTo("deadline", startOfDay)
            .whereLessThanOrEqualTo("deadline", endOfDay)
            .get()
            .await()
            .toObjects(Activity::class.java)
    }

    suspend fun addActivity(activity: Activity): String {
        val docRef = collection.document()
        val newActivity = activity.copy(id = docRef.id)
        docRef.set(newActivity).await()
        return docRef.id
    }

    suspend fun updateActivity(activity: Activity) {
        collection.document(activity.id).set(activity).await()
    }

    suspend fun deleteActivity(activityId: String) {
        collection.document(activityId).delete().await()
    }

    suspend fun updateStatus(activityId: String, status: String) {
        collection.document(activityId).update("status", status).await()
    }
}
