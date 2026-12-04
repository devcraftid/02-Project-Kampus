package com.nusapay.feature.transaction.data.repository

import com.nusapay.domain.model.Wallet
import com.nusapay.domain.repository.TransactionRepository
import com.nusapay.core.database.WalletDao
import com.nusapay.core.database.TransactionDao
import com.nusapay.core.database.TransactionEntity
import com.nusapay.core.database.BeneficiaryDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val walletDao: WalletDao,
    private val transactionDao: TransactionDao,
    private val beneficiaryDao: BeneficiaryDao
) : TransactionRepository {

    override suspend fun getWallets(): Result<List<Wallet>> = withContext(Dispatchers.IO) {
        try {
            var wallets = walletDao.getWalletsByUserId("1")
            
            if (wallets.isEmpty()) {
                val defaultWallets = listOf(
                    com.nusapay.core.database.WalletEntity(id = java.util.UUID.randomUUID().toString(), userId = "1", currencyCode = "IDR", balance = 0.0, isDefault = true),
                    com.nusapay.core.database.WalletEntity(id = java.util.UUID.randomUUID().toString(), userId = "1", currencyCode = "USD", balance = 0.0, isDefault = false),
                    com.nusapay.core.database.WalletEntity(id = java.util.UUID.randomUUID().toString(), userId = "1", currencyCode = "EUR", balance = 0.0, isDefault = false),
                    com.nusapay.core.database.WalletEntity(id = java.util.UUID.randomUUID().toString(), userId = "1", currencyCode = "GBP", balance = 0.0, isDefault = false),
                    com.nusapay.core.database.WalletEntity(id = java.util.UUID.randomUUID().toString(), userId = "1", currencyCode = "JPY", balance = 0.0, isDefault = false),
                    com.nusapay.core.database.WalletEntity(id = java.util.UUID.randomUUID().toString(), userId = "1", currencyCode = "SGD", balance = 0.0, isDefault = false),
                    com.nusapay.core.database.WalletEntity(id = java.util.UUID.randomUUID().toString(), userId = "1", currencyCode = "AUD", balance = 0.0, isDefault = false),
                    com.nusapay.core.database.WalletEntity(id = java.util.UUID.randomUUID().toString(), userId = "1", currencyCode = "MYR", balance = 0.0, isDefault = false),
                    com.nusapay.core.database.WalletEntity(id = java.util.UUID.randomUUID().toString(), userId = "1", currencyCode = "THB", balance = 0.0, isDefault = false)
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
            Result.failure(e)
        }
    }

    override suspend fun getWalletBalance(currencyCode: String): Result<Double> = withContext(Dispatchers.IO) {
        try {
            val wallet = walletDao.getWalletByCurrency("1", currencyCode)
            Result.success(wallet?.balance ?: 0.0)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun findUserByPhone(phone: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val beneficiaries = beneficiaryDao.getAllBeneficiaries().first()
            val found = beneficiaries.find { it.phone == phone }
            if (found != null) {
                Result.success(found.name)
            } else {
                Result.failure(Exception("Pengguna tidak ditemukan di daftar kontak Anda"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTransactions(): Result<List<com.nusapay.domain.model.Transaction>> = withContext(Dispatchers.IO) {
        try {
            val wallets = walletDao.getWalletsByUserId("1")
            if (wallets.isEmpty()) return@withContext Result.success(emptyList())

            val walletIds = wallets.map { it.id }
            val transactions = transactionDao.getTransactionsByWalletIds(walletIds)

            Result.success(transactions.map { entity ->
                com.nusapay.domain.model.Transaction(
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
            Result.failure(e)
        }
    }

    override suspend fun deposit(amount: Double, currencyCode: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val wallet = walletDao.getWalletByCurrency("1", currencyCode)
                ?: throw Exception("Dompet $currencyCode tidak ditemukan")
            
            val newBalance = wallet.balance + amount
            walletDao.updateWallet(wallet.copy(balance = newBalance, updatedAt = System.currentTimeMillis()))
            
            val transaction = TransactionEntity(
                id = UUID.randomUUID().toString(),
                walletId = wallet.id,
                type = "DEPOSIT",
                amount = amount,
                fee = 0.0,
                status = "COMPLETED",
                referenceId = "DEP-${System.currentTimeMillis()}"
            )
            transactionDao.insertTransaction(transaction)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun transfer(targetPhone: String, amount: Double, currencyCode: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val wallet = walletDao.getWalletByCurrency("1", currencyCode)
                ?: throw Exception("Dompet $currencyCode tidak ditemukan")
            
            if (wallet.balance < amount) {
                throw Exception("Saldo tidak mencukupi")
            }
            
            val newBalance = wallet.balance - amount
            walletDao.updateWallet(wallet.copy(balance = newBalance, updatedAt = System.currentTimeMillis()))
            
            val transaction = TransactionEntity(
                id = UUID.randomUUID().toString(),
                walletId = wallet.id,
                type = "TRANSFER",
                amount = amount,
                fee = 0.0,
                status = "COMPLETED",
                referenceId = "TRF-${System.currentTimeMillis()} to $targetPhone"
            )
            transactionDao.insertTransaction(transaction)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun exchange(fromCurrency: String, toCurrency: String, amount: Double): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val fromWallet = walletDao.getWalletByCurrency("1", fromCurrency)
                ?: throw Exception("Dompet $fromCurrency tidak ditemukan")
            
            val toWallet = walletDao.getWalletByCurrency("1", toCurrency)
                ?: throw Exception("Dompet $toCurrency tidak ditemukan")
                
            if (fromWallet.balance < amount) {
                throw Exception("Saldo $fromCurrency tidak mencukupi")
            }
            
            // Dummy exchange rates
            val rate = when {
                fromCurrency == "USD" && toCurrency == "IDR" -> 15000.0
                fromCurrency == "IDR" && toCurrency == "USD" -> 1.0 / 15000.0
                fromCurrency == "EUR" && toCurrency == "IDR" -> 16000.0
                fromCurrency == "IDR" && toCurrency == "EUR" -> 1.0 / 16000.0
                fromCurrency == "GBP" && toCurrency == "IDR" -> 19000.0
                fromCurrency == "IDR" && toCurrency == "GBP" -> 1.0 / 19000.0
                fromCurrency == "JPY" && toCurrency == "IDR" -> 100.0
                fromCurrency == "IDR" && toCurrency == "JPY" -> 1.0 / 100.0
                fromCurrency == "SGD" && toCurrency == "IDR" -> 11000.0
                fromCurrency == "IDR" && toCurrency == "SGD" -> 1.0 / 11000.0
                fromCurrency == "AUD" && toCurrency == "IDR" -> 10000.0
                fromCurrency == "IDR" && toCurrency == "AUD" -> 1.0 / 10000.0
                fromCurrency == "MYR" && toCurrency == "IDR" -> 3200.0
                fromCurrency == "IDR" && toCurrency == "MYR" -> 1.0 / 3200.0
                fromCurrency == "THB" && toCurrency == "IDR" -> 450.0
                fromCurrency == "IDR" && toCurrency == "THB" -> 1.0 / 450.0
                fromCurrency == "USD" && toCurrency == "EUR" -> 0.9
                fromCurrency == "EUR" && toCurrency == "USD" -> 1.1
                else -> 1.0
            }
            
            val convertedAmount = amount * rate
            
            walletDao.updateWallet(fromWallet.copy(balance = fromWallet.balance - amount, updatedAt = System.currentTimeMillis()))
            walletDao.updateWallet(toWallet.copy(balance = toWallet.balance + convertedAmount, updatedAt = System.currentTimeMillis()))
            
            val transaction = TransactionEntity(
                id = UUID.randomUUID().toString(),
                walletId = fromWallet.id,
                type = "EXCHANGE",
                amount = amount,
                fee = 0.0,
                status = "COMPLETED",
                referenceId = "EXC-$fromCurrency-TO-$toCurrency"
            )
            transactionDao.insertTransaction(transaction)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
