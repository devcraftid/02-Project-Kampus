package com.nusapay.domain.model

data class UserProfile(
    val id: String,
    val fullName: String,
    val phoneNumber: String,
    val kycTier: String
)

data class Wallet(
    val id: String,
    val userId: String,
    val currencyCode: String,
    val balance: Double,
    val isDefault: Boolean
)

data class Transaction(
    val id: String,
    val walletId: String,
    val type: String,
    val amount: Double,
    val fee: Double,
    val status: String,
    val referenceId: String?,
    val createdAt: String
)
