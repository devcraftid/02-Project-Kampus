package id.usahacerdas.app.data.repository

import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.model.Business
import id.usahacerdas.app.domain.model.User
import id.usahacerdas.app.domain.repository.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
    private val auth: Auth,
    private val postgrest: Postgrest
) : AuthRepository {

    override fun login(email: String, password: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "An error occurred during login"))
        }
    }

    override fun register(
        fullName: String,
        businessName: String,
        phone: String,
        email: String,
        password: String
    ): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            // 1. Register Auth User
            val authUser = auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }

            val uid = auth.currentUserOrNull()?.id ?: throw Exception("Failed to get User ID")

            // 2. Create Business
            val business = Business(
                id = "", // Supabase will generate this or we can generate a UUID. Let Supabase generate it. Wait, the class needs an id if we don't make it optional.
                // It's better to omit id, but Kotlin Serialization requires all fields.
                // Let's create a DTO for insertion.
                ownerId = uid,
                name = businessName,
                phone = phone,
                email = email
            )
            // Note: Since we are using PostgREST, we can insert without ID if we use a specific DTO or a map.
            val businessMap = mapOf(
                "owner_id" to uid,
                "name" to businessName,
                "phone" to phone,
                "email" to email
            )
            
            val businessResult = postgrest.from("businesses").insert(businessMap) {
                select()
            }.decodeSingle<Business>()

            // 3. Create App User Profile
            val userMap = mapOf(
                "id" to uid,
                "business_id" to businessResult.id,
                "full_name" to fullName,
                "phone" to phone,
                "role" to "admin"
            )
            postgrest.from("users").insert(userMap)

            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "An error occurred during registration"))
        }
    }

    override fun logout(): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            auth.signOut()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to logout"))
        }
    }

    override fun resetPassword(email: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            auth.resetPasswordForEmail(email)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to send reset password email"))
        }
    }

    override fun isUserLoggedIn(): Boolean {
        return auth.currentUserOrNull() != null
    }
}
