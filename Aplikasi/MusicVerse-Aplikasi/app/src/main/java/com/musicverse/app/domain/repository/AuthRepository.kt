package com.musicverse.app.domain.repository

import io.github.jan.supabase.gotrue.user.UserInfo

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<UserInfo>
    suspend fun register(email: String, password: String, name: String, role: String): Result<UserInfo>
    suspend fun logout()
    fun isUserLoggedIn(): Boolean
    fun getCurrentUserId(): String?
    fun getCurrentUser(): UserInfo?
    suspend fun getUserRole(userId: String): String
}
