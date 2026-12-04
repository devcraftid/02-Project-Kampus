package com.nusapay.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey
    val id: String,
    val walletId: String,
    val type: String, // "DEPOSIT", "WITHDRAWAL", "TRANSFER", "EXCHANGE"
    val amount: Double,
    val fee: Double,
    val status: String, // "COMPLETED", "PENDING", "FAILED"
    val referenceId: String?,
    val createdAt: Long = System.currentTimeMillis()
)
