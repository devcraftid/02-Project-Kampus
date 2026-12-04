package com.nusapay.feature.transaction.presentation.withdraw

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import javax.inject.Inject

@HiltViewModel
class WithdrawViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(WithdrawUIState())
    val uiState: StateFlow<WithdrawUIState> = _uiState.asStateFlow()

    fun onAmountChange(amount: String) {
        _uiState.update { it.copy(amount = amount, error = null) }
    }

    fun onBankAccountChange(account: String) {
        _uiState.update { it.copy(bankAccount = account, error = null) }
    }
    
    fun onBankNameChange(bank: String) {
        _uiState.update { it.copy(bankName = bank, error = null) }
    }

    fun processWithdraw() {
        val amountDouble = _uiState.value.amount.toDoubleOrNull()
        if (amountDouble == null || amountDouble <= 0) {
            _uiState.update { it.copy(error = "Nominal tidak valid") }
            return
        }
        
        if (_uiState.value.bankAccount.isBlank() || _uiState.value.bankName.isBlank()) {
            _uiState.update { it.copy(error = "Mohon lengkapi detail bank Anda") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            // Simulasi proses penarikan dana
            delay(2000)
            
            _uiState.update { 
                it.copy(
                    isLoading = false, 
                    isSuccess = true,
                    error = null
                ) 
            }
        }
    }
    
    fun resetState() {
        _uiState.update { WithdrawUIState() }
    }
}

data class WithdrawUIState(
    val amount: String = "",
    val bankName: String = "",
    val bankAccount: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)
