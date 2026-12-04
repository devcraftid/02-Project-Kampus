package com.nusapay.domain.repository

import com.nusapay.domain.model.Transaction
import com.nusapay.domain.model.UserProfile
import com.nusapay.domain.model.Wallet

interface DashboardRepository {
    suspend fun getUserProfile(): Result<UserProfile>
    suspend fun getWallets(): Result<List<Wallet>>
    suspend fun getRecentTransactions(): Result<List<Transaction>>
}
