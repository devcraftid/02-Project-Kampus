package com.nusapay.feature.transaction.presentation.deposit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nusapay.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DepositViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DepositUIState())
    val uiState: StateFlow<DepositUIState> = _uiState.asStateFlow()

    fun onAmountChange(amount: String) {
        _uiState.update { it.copy(amount = amount, error = null) }
    }

    fun onCurrencyChange(currency: String) {
        _uiState.update { it.copy(currencyCode = currency) }
    }

    fun processDeposit() {
        val amountDouble = _uiState.value.amount.toDoubleOrNull()
        if (amountDouble == null || amountDouble <= 0) {
            _uiState.update { it.copy(error = "Nominal tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = repository.deposit(amountDouble, _uiState.value.currencyCode)
            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            } else {
                _uiState.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message ?: "Deposit gagal") }
            }
        }
    }
    
    fun resetState() {
        _uiState.update { DepositUIState() }
    }
}

data class DepositUIState(
    val amount: String = "",
    val currencyCode: String = "IDR",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)
