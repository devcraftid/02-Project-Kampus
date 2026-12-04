package id.usahacerdas.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Sale(
    val id: String,
    @SerialName("business_id")
    val businessId: String? = null,
    @SerialName("user_id")
    val userId: String? = null,
    @SerialName("customer_id")
    val customerId: String? = null,
    @SerialName("invoice_number")
    val invoiceNumber: String,
    @SerialName("total_amount")
    val totalAmount: Double = 0.0,
    val discount: Double = 0.0,
    val tax: Double = 0.0,
    @SerialName("payment_method")
    val paymentMethod: String,
    val status: String = "completed",
    val notes: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null
)
