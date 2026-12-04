package com.nusapay.domain.repository

interface AuthRepository {
    suspend fun sendOtp(phone: String): Result<Unit>
    suspend fun verifyOtp(phone: String, otp: String): Result<Unit>
    suspend fun login(phone: String, pin: String): Result<Unit>
    suspend fun register(fullName: String, phone: String, pin: String): Result<Unit>
    suspend fun logout(): Result<Unit>
    fun isUserLoggedIn(): Boolean
}
