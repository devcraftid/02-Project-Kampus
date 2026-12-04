package com.nusapay.feature.transaction.data.model

import com.nusapay.domain.model.Transaction
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TransactionDto(
    @SerialName("id") val id: String,
    @SerialName("wallet_id") val walletId: String,
    @SerialName("type") val type: String,
    @SerialName("amount") val amount: Double,
    @SerialName("fee") val fee: Double,
    @SerialName("status") val status: String,
    @SerialName("reference_id") val referenceId: String? = null,
    @SerialName("created_at") val createdAt: String
) {
    fun toDomain(): Transaction = Transaction(
        id = id,
        walletId = walletId,
        type = type,
        amount = amount,
        fee = fee,
        status = status,
        referenceId = referenceId,
        createdAt = createdAt
    )
}
