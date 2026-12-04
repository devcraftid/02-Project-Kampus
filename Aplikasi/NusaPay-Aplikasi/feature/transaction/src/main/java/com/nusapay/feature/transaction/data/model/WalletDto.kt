package com.nusapay.feature.transaction.data.model

import com.nusapay.domain.model.Wallet
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WalletDto(
    @SerialName("id") val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("currency_code") val currencyCode: String,
    @SerialName("balance") val balance: Double,
    @SerialName("is_default") val isDefault: Boolean
) {
    fun toDomain(): Wallet = Wallet(
        id = id,
        userId = userId,
        currencyCode = currencyCode,
        balance = balance,
        isDefault = isDefault
    )
}
