package id.usahacerdas.app.domain.repository

import id.usahacerdas.app.core.utils.Resource
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun login(email: String, password: String): Flow<Resource<Unit>>
    fun register(
        fullName: String,
        businessName: String,
        phone: String,
        email: String,
        password: String
    ): Flow<Resource<Unit>>
    fun logout(): Flow<Resource<Unit>>
    fun resetPassword(email: String): Flow<Resource<Unit>>
    fun isUserLoggedIn(): Boolean
}
