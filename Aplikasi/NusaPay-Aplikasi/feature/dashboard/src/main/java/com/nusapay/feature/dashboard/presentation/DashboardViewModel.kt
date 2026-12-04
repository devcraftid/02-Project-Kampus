package com.nusapay.feature.dashboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nusapay.domain.model.Transaction
import com.nusapay.domain.model.UserProfile
import com.nusapay.domain.repository.DashboardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.nusapay.core.data.UserPreferences
import javax.inject.Inject

data class DashboardUiState(
    val isLoading: Boolean = true,
    val user: UserProfile? = null,
    val totalBalance: Double = 0.0,
    val transactions: List<Transaction> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val dashboardRepository: DashboardRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        fetchDashboardData()
    }

    fun fetchDashboardData() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            userPreferences.userFullName.collect { fullName ->
                _uiState.update { it.copy(user = UserProfile(id = "1", fullName = fullName, phoneNumber = "", kycTier = "VERIFIED")) }
            }
        }
        viewModelScope.launch {
            val walletsResult = dashboardRepository.getWallets()
            val transactionsResult = dashboardRepository.getRecentTransactions()

            if (walletsResult.isSuccess && transactionsResult.isSuccess) {
                val wallets = walletsResult.getOrNull() ?: emptyList()
                val transactions = transactionsResult.getOrNull() ?: emptyList()

                // Calculate balance: we'll just sum IDR wallet or default wallet for now
                val defaultWallet = wallets.find { it.isDefault } ?: wallets.firstOrNull()
                val balance = defaultWallet?.balance ?: 0.0

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        totalBalance = balance,
                        transactions = transactions
                    )
                }
            } else {
                val error = walletsResult.exceptionOrNull()?.message
                    ?: transactionsResult.exceptionOrNull()?.message
                    ?: "Unknown error occurred"

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = error
                    )
                }
            }
        }
    }
}
