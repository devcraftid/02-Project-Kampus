package com.nusapay.feature.dashboard.data.model

import com.nusapay.domain.model.Transaction
import com.nusapay.domain.model.UserProfile
import com.nusapay.domain.model.Wallet
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    @SerialName("id") val id: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("phone_number") val phoneNumber: String,
    @SerialName("kyc_tier") val kycTier: String
) {
    fun toDomain() = UserProfile(
        id = id,
        fullName = fullName,
        phoneNumber = phoneNumber,
        kycTier = kycTier
    )
}

@Serializable
data class WalletDto(
    @SerialName("id") val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("currency_code") val currencyCode: String,
    @SerialName("balance") val balance: Double,
    @SerialName("is_default") val isDefault: Boolean
) {
    fun toDomain() = Wallet(
        id = id,
        userId = userId,
        currencyCode = currencyCode,
        balance = balance,
        isDefault = isDefault
    )
}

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
    fun toDomain() = Transaction(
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
