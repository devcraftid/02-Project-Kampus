package com.nusapay.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE walletId IN (:walletIds) ORDER BY createdAt DESC")
    suspend fun getTransactionsByWalletIds(walletIds: List<String>): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE walletId IN (:walletIds) ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecentTransactions(walletIds: List<String>, limit: Int): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)
}
