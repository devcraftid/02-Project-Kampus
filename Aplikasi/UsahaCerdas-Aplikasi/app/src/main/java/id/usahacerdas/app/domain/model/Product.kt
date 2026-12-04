package id.usahacerdas.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val id: String,
    @SerialName("business_id")
    val businessId: String? = null,
    @SerialName("category_id")
    val categoryId: String? = null,
    val name: String,
    val sku: String? = null,
    val barcode: String? = null,
    @SerialName("purchase_price")
    val purchasePrice: Double = 0.0,
    @SerialName("selling_price")
    val sellingPrice: Double = 0.0,
    val stock: Int = 0,
    @SerialName("image_url")
    val imageUrl: String? = null,
    val description: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null
)
