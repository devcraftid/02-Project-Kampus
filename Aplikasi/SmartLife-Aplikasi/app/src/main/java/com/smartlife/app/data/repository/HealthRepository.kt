package com.smartlife.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.smartlife.app.data.firebase.FirebaseManager
import com.smartlife.app.data.model.HealthProfile
import com.smartlife.app.data.model.WaterLog
import com.smartlife.app.data.model.WeightHistory
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

class HealthRepository {

    private val uid get() = FirebaseManager.currentUid ?: throw Exception("User not logged in")
    private val db = FirebaseFirestore.getInstance()
    private val userDoc get() = db.collection("users").document(uid)
    
    private val profileCol get() = userDoc.collection("healthProfile")
    private val weightCol get() = userDoc.collection("healthWeight")
    private val waterCol get() = userDoc.collection("healthWater")
    
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // --- HEALTH PROFILE ---
    suspend fun getProfile(): HealthProfile? {
        return profileCol.document("main").get().await().toObject(HealthProfile::class.java)
    }

    suspend fun saveProfile(profile: HealthProfile) {
        val newProfile = profile.copy(id = "main")
        profileCol.document("main").set(newProfile).await()
    }

    // --- WEIGHT HISTORY ---
    suspend fun getWeightHistory(): List<WeightHistory> {
        val results = weightCol.get().await().toObjects(WeightHistory::class.java)
        return results.sortedByDescending { it.date }
    }

    suspend fun addWeightLog(weight: Float, bmi: Float) {
        val date = dateFormat.format(Date())
        
        // Cek apakah hari ini sudah ada, jika ada update
        val existing = weightCol.whereEqualTo("date", date).get().await().toObjects(WeightHistory::class.java).firstOrNull()
        
        if (existing != null) {
            val updated = existing.copy(weightKg = weight, bmi = bmi, createdAt = com.google.firebase.Timestamp.now())
            weightCol.document(existing.id).set(updated).await()
        } else {
            val docRef = weightCol.document()
            val log = WeightHistory(id = docRef.id, weightKg = weight, date = date, bmi = bmi)
            docRef.set(log).await()
        }
    }

    // --- WATER TRACKER ---
    suspend fun getWaterLogToday(): WaterLog? {
        val date = dateFormat.format(Date())
        return waterCol.whereEqualTo("date", date).get().await().toObjects(WaterLog::class.java).firstOrNull()
    }
    
    suspend fun getWaterHistory(): List<WaterLog> {
        val results = waterCol.get().await().toObjects(WaterLog::class.java)
        return results.sortedByDescending { it.date }
    }

    suspend fun updateWaterLogToday(glasses: Int, target: Int = 8) {
        val date = dateFormat.format(Date())
        val existing = getWaterLogToday()
        
        if (existing != null) {
            waterCol.document(existing.id).update("totalGlasses", glasses, "targetGlasses", target).await()
        } else {
            val docRef = waterCol.document()
            val log = WaterLog(id = docRef.id, date = date, totalGlasses = glasses, targetGlasses = target)
            docRef.set(log).await()
        }
    }

    // --- EXERCISE ---
    private val exerciseCol get() = userDoc.collection("healthExercise")
    
    suspend fun getExercises(): List<com.smartlife.app.data.model.ExerciseLog> {
        val results = exerciseCol.get().await().toObjects(com.smartlife.app.data.model.ExerciseLog::class.java)
        return results.sortedByDescending { it.date }
    }
    
    suspend fun addExercise(log: com.smartlife.app.data.model.ExerciseLog) {
        val docRef = exerciseCol.document()
        docRef.set(log.copy(id = docRef.id)).await()
    }

    // --- SLEEP ---
    private val sleepCol get() = userDoc.collection("healthSleep")
    
    suspend fun getSleepLogs(): List<com.smartlife.app.data.model.SleepLog> {
        val results = sleepCol.get().await().toObjects(com.smartlife.app.data.model.SleepLog::class.java)
        return results.sortedByDescending { it.date }
    }
    
    suspend fun addSleepLog(log: com.smartlife.app.data.model.SleepLog) {
        val docRef = sleepCol.document()
        docRef.set(log.copy(id = docRef.id)).await()
    }

    // --- HEALTH CHECKS ---
    private val checkCol get() = userDoc.collection("healthCheck")
    
    suspend fun getHealthChecks(): List<com.smartlife.app.data.model.HealthCheckLog> {
        val results = checkCol.get().await().toObjects(com.smartlife.app.data.model.HealthCheckLog::class.java)
        return results.sortedByDescending { it.date }
    }
    
    suspend fun addHealthCheck(log: com.smartlife.app.data.model.HealthCheckLog) {
        val docRef = checkCol.document()
        docRef.set(log.copy(id = docRef.id)).await()
    }
    // --- MENSTRUAL & PREGNANCY ---
    private val menstrualCol get() = userDoc.collection("healthMenstrual")
    
    suspend fun getMenstrualLogs(): List<com.smartlife.app.data.model.MenstrualLog> {
        val results = menstrualCol.get().await().toObjects(com.smartlife.app.data.model.MenstrualLog::class.java)
        return results.sortedByDescending { it.startDate }
    }
    
    suspend fun addMenstrualLog(log: com.smartlife.app.data.model.MenstrualLog) {
        val docRef = menstrualCol.document()
        docRef.set(log.copy(id = docRef.id)).await()
    }
}
