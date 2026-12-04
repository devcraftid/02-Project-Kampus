package com.nusapay.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        BeneficiaryEntity::class,
        WalletEntity::class,
        TransactionEntity::class
    ], 
    version = 2, 
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun beneficiaryDao(): BeneficiaryDao
    abstract fun walletDao(): WalletDao
    abstract fun transactionDao(): TransactionDao
}
