package com.nusapay.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallets WHERE userId = :userId")
    suspend fun getWalletsByUserId(userId: String): List<WalletEntity>

    @Query("SELECT * FROM wallets WHERE userId = :userId AND currencyCode = :currencyCode LIMIT 1")
    suspend fun getWalletByCurrency(userId: String, currencyCode: String): WalletEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallet(wallet: WalletEntity)

    @Update
    suspend fun updateWallet(wallet: WalletEntity)
}
