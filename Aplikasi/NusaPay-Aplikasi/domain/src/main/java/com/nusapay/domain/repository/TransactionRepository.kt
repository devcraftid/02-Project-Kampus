package com.nusapay.domain.repository

interface TransactionRepository {
    suspend fun getWallets(): Result<List<com.nusapay.domain.model.Wallet>>
    suspend fun getWalletBalance(currencyCode: String): Result<Double>
    
    suspend fun findUserByPhone(phone: String): Result<String> // Returns full name
    
    suspend fun getTransactions(): Result<List<com.nusapay.domain.model.Transaction>>
    
    suspend fun deposit(amount: Double, currencyCode: String): Result<Unit>
    suspend fun transfer(targetPhone: String, amount: Double, currencyCode: String): Result<Unit>
    suspend fun exchange(fromCurrency: String, toCurrency: String, amount: Double): Result<Unit>
}
