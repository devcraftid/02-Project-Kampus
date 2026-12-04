package com.nusapay.feature.auth.data.repository

import com.nusapay.domain.repository.AuthRepository
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.gotrue.providers.builtin.OTP
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.put
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val supabaseAuth: Auth
) : AuthRepository {

    override suspend fun sendOtp(phone: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            supabaseAuth.signInWith(OTP) {
                this.phone = phone
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verifyOtp(phone: String, otp: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            supabaseAuth.verifyPhoneOtp(
                type = io.github.jan.supabase.gotrue.OtpType.Phone.SMS,
                phone = phone,
                token = otp
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun login(phone: String, pin: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // Karena ini simulasi menggunakan Email provider Supabase, 
            // kita menggunakan email dummy + phone number sbg identitas utama sementara
            val fakeEmail = "$phone@nusapay.id"
            supabaseAuth.signInWith(Email) {
                this.email = fakeEmail
                this.password = pin
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(fullName: String, phone: String, pin: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val fakeEmail = "$phone@nusapay.id"
            supabaseAuth.signUpWith(Email) {
                this.email = fakeEmail
                this.password = pin
                this.data = kotlinx.serialization.json.buildJsonObject {
                    put("full_name", fullName)
                    put("phone", phone)
                    put("pin_hash", pin)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            supabaseAuth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun isUserLoggedIn(): Boolean {
        return supabaseAuth.currentSessionOrNull() != null
    }
}
