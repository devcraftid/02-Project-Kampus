package com.smartlife.app.data.repository

import com.google.firebase.firestore.SetOptions
import com.smartlife.app.data.firebase.FirebaseManager
import com.smartlife.app.data.model.User
import kotlinx.coroutines.tasks.await

class UserRepository {

    private val auth = FirebaseManager.auth
    private val firestore = FirebaseManager.firestore

    suspend fun register(fullName: String, email: String, password: String): User {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: throw Exception("Registration failed")
        val user = User(uid = uid, fullName = fullName, email = email)
        firestore.collection("users").document(uid).set(user).await()
        return user
    }

    suspend fun login(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    suspend fun sendPasswordResetEmail(email: String) {
        auth.sendPasswordResetEmail(email).await()
    }

    suspend fun getCurrentUserProfile(): User? {
        val uid = auth.currentUser?.uid ?: return null
        return firestore.collection("users").document(uid)
            .get().await()
            .toObject(User::class.java)
    }

    suspend fun updateProfile(fullName: String, profession: String = "", photoUrl: String = "") {
        val uid = auth.currentUser?.uid ?: throw Exception("Not logged in")
        val updates = mutableMapOf<String, Any>("fullName" to fullName, "profession" to profession)
        if (photoUrl.isNotEmpty()) updates["photoUrl"] = photoUrl
        firestore.collection("users").document(uid)
            .set(updates, SetOptions.merge()).await()

    }

    suspend fun changePassword(currentPassword: String, newPassword: String) {
        val user = auth.currentUser ?: throw Exception("Not logged in")
        val email = user.email ?: throw Exception("No email")
        // Re-authenticate
        val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(email, currentPassword)
        user.reauthenticate(credential).await()
        user.updatePassword(newPassword).await()
    }

    fun logout() {
        auth.signOut()
    }
}
