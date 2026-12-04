package id.usahacerdas.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    @SerialName("business_id")
    val businessId: String? = null,
    @SerialName("full_name")
    val fullName: String,
    val phone: String? = null,
    val role: String = "admin",
    @SerialName("avatar_url")
    val avatarUrl: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null
)
