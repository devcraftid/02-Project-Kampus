package com.smartlife.app.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

object FirebaseManager {

    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }

    val currentUser get() = auth.currentUser
    val currentUid get() = auth.currentUser?.uid

    fun isLoggedIn() = auth.currentUser != null

    fun userCollection(uid: String) = firestore.collection("users").document(uid)

    fun activitiesCollection(uid: String) =
        firestore.collection("users").document(uid).collection("activities")

    fun remindersCollection(uid: String) =
        firestore.collection("users").document(uid).collection("reminders")

    fun transactionsCollection(uid: String) =
        firestore.collection("users").document(uid).collection("transactions")

    fun notesCollection(uid: String) =
        firestore.collection("users").document(uid).collection("notes")

    fun habitsCollection(uid: String) =
        firestore.collection("users").document(uid).collection("habits")

    fun habitLogsCollection(uid: String) =
        firestore.collection("users").document(uid).collection("habitLogs")

    fun importantDataCollection(uid: String) =
        firestore.collection("users").document(uid).collection("importantData")
}
