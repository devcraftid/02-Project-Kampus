package id.usahacerdas.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductCategory(
    val id: String,
    @SerialName("business_id")
    val businessId: String? = null,
    val name: String,
    val description: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null
)
