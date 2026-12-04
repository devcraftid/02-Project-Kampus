package id.usahacerdas.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SaleItem(
    val id: String,
    @SerialName("sale_id")
    val saleId: String,
    @SerialName("product_id")
    val productId: String,
    val quantity: Int,
    @SerialName("unit_price")
    val unitPrice: Double,
    val subtotal: Double,
    @SerialName("created_at")
    val createdAt: String? = null
)
