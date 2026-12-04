package com.nusapay.feature.dashboard.data.repository

import com.nusapay.domain.model.Transaction
import com.nusapay.domain.model.UserProfile
import com.nusapay.domain.model.Wallet
import com.nusapay.domain.repository.DashboardRepository
import com.nusapay.core.database.WalletDao
import com.nusapay.core.database.TransactionDao
import com.nusapay.core.data.UserPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class DashboardRepositoryImpl @Inject constructor(
    private val walletDao: WalletDao,
    private val transactionDao: TransactionDao,
    private val userPreferences: UserPreferences
) : DashboardRepository {

    override suspend fun getUserProfile(): Result<UserProfile> = withContext(Dispatchers.IO) {
        try {
            val fullName = userPreferences.userFullName.first()
            val phone = userPreferences.userPhone.first()
            
            Result.success(UserProfile(id = "1", fullName = fullName, phoneNumber = phone, kycTier = "VERIFIED"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getWallets(): Result<List<Wallet>> = withContext(Dispatchers.IO) {
        try {
            var wallets = walletDao.getWalletsByUserId("1")
            
            // Auto-seed wallets if none exist
            if (wallets.isEmpty()) {
                val defaultWallets = listOf(
                    com.nusapay.core.database.WalletEntity(id = java.util.UUID.randomUUID().toString(), userId = "1", currencyCode = "IDR", balance = 0.0, isDefault = true),
                    com.nusapay.core.database.WalletEntity(id = java.util.UUID.randomUUID().toString(), userId = "1", currencyCode = "USD", balance = 0.0, isDefault = false),
                    com.nusapay.core.database.WalletEntity(id = java.util.UUID.randomUUID().toString(), userId = "1", currencyCode = "EUR", balance = 0.0, isDefault = false)
                )
                defaultWallets.forEach { walletDao.insertWallet(it) }
                wallets = walletDao.getWalletsByUserId("1")
            }
            
            Result.success(wallets.map { entity ->
                Wallet(
                    id = entity.id,
                    userId = entity.userId,
                    currencyCode = entity.currencyCode,
                    balance = entity.balance,
                    isDefault = entity.isDefault
                )
            })
        } catch (e: Exception) {
            Result.success(emptyList())
        }
    }

    override suspend fun getRecentTransactions(): Result<List<Transaction>> = withContext(Dispatchers.IO) {
        try {
            val wallets = walletDao.getWalletsByUserId("1")
            if (wallets.isEmpty()) return@withContext Result.success(emptyList())

            val walletIds = wallets.map { it.id }
            val transactions = transactionDao.getRecentTransactions(walletIds, 5)

            Result.success(transactions.map { entity ->
                Transaction(
                    id = entity.id,
                    walletId = entity.walletId,
                    type = entity.type,
                    amount = entity.amount,
                    fee = entity.fee,
                    status = entity.status,
                    referenceId = entity.referenceId,
                    createdAt = java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.getDefault()).format(java.util.Date(entity.createdAt))
                )
            })
        } catch (e: Exception) {
            Result.success(emptyList())
        }
    }
}
