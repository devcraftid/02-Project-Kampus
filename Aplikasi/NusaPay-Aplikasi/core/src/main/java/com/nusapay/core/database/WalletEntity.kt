package com.nusapay.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val currencyCode: String,
    val balance: Double,
    val isDefault: Boolean,
    val updatedAt: Long = System.currentTimeMillis()
)
