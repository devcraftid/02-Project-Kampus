package id.usahacerdas.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Supplier(
    val id: String,
    val businessId: String,
    val name: String,
    val phone: String? = null,
    val email: String? = null,
    val address: String? = null,
    val createdAt: String? = null
)
