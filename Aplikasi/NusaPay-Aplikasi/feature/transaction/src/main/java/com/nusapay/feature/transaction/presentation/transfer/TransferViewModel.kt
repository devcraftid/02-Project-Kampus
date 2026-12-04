package com.nusapay.feature.transaction.presentation.transfer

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
class TransferViewModel @Inject constructor(
    private val repository: TransactionRepository,
    private val notificationHelper: com.nusapay.core.util.NotificationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransferUIState())
    val uiState: StateFlow<TransferUIState> = _uiState.asStateFlow()

    fun onPhoneChange(phone: String) {
        _uiState.update { it.copy(targetPhone = phone, error = null, targetName = null) }
        
        // Auto-search user when phone length is sufficient (misal > 10 digit)
        if (phone.length >= 10) {
            searchUser(phone)
        }
    }

    fun onAmountChange(amount: String) {
        _uiState.update { it.copy(amount = amount, error = null) }
    }

    fun onCurrencyChange(currency: String) {
        _uiState.update { it.copy(currencyCode = currency) }
    }

    private fun searchUser(phone: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true) }
            val result = repository.findUserByPhone(phone)
            if (result.isSuccess) {
                _uiState.update { it.copy(isSearching = false, targetName = result.getOrNull()) }
            } else {
                _uiState.update { it.copy(isSearching = false, targetName = null) }
            }
        }
    }

    fun processTransfer() {
        val amountDouble = _uiState.value.amount.toDoubleOrNull()
        if (amountDouble == null || amountDouble <= 0) {
            _uiState.update { it.copy(error = "Nominal tidak valid") }
            return
        }

        if (_uiState.value.targetName == null) {
            _uiState.update { it.copy(error = "Tujuan transfer tidak ditemukan") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = repository.transfer(_uiState.value.targetPhone, amountDouble, _uiState.value.currencyCode)
            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                // Tampilkan notifikasi
                notificationHelper.showTransferNotification(
                    title = "Transfer Berhasil",
                    message = "Anda berhasil mengirim ${_uiState.value.currencyCode} ${amountDouble} ke ${_uiState.value.targetName ?: _uiState.value.targetPhone}."
                )
            } else {
                _uiState.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message ?: "Transfer gagal") }
            }
        }
    }
    
    fun resetState() {
        _uiState.update { TransferUIState() }
    }
}

data class TransferUIState(
    val targetPhone: String = "",
    val targetName: String? = null,
    val amount: String = "",
    val currencyCode: String = "IDR",
    val isSearching: Boolean = false,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)
