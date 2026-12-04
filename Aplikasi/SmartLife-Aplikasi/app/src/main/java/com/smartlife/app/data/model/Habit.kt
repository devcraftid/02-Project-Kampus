package com.smartlife.app.data.model

import com.google.firebase.Timestamp

data class Habit(
    val id: String = "",
    val name: String = "",
    val type: String = "Custom",    // Minum Air, Olahraga, Membaca, Belajar, Tidur, Custom
    val targetPerDay: Int = 1,
    val unit: String = "kali",      // kali, gelas, menit, jam
    @get:com.google.firebase.firestore.PropertyName("active")
    @set:com.google.firebase.firestore.PropertyName("active")
    var active: Boolean = true,
    val createdAt: Timestamp = Timestamp.now()
)

data class HabitLog(
    val id: String = "",
    val habitId: String = "",
    val date: String = "",          // yyyy-MM-dd format
    val count: Int = 0,
    @get:com.google.firebase.firestore.PropertyName("completed")
    @set:com.google.firebase.firestore.PropertyName("completed")
    var completed: Boolean = false,
    val createdAt: Timestamp = Timestamp.now()
)
