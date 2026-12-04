package com.nusapay.feature.transaction.presentation.exchange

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
class ExchangeViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExchangeUIState())
    val uiState: StateFlow<ExchangeUIState> = _uiState.asStateFlow()

    fun onAmountChange(amount: String) {
        _uiState.update { it.copy(amount = amount, error = null) }
        calculateEstimate(amount, _uiState.value.fromCurrency, _uiState.value.toCurrency)
    }

    fun onFromCurrencyChange(currency: String) {
        _uiState.update { it.copy(fromCurrency = currency, error = null) }
        calculateEstimate(_uiState.value.amount, currency, _uiState.value.toCurrency)
    }

    fun onToCurrencyChange(currency: String) {
        _uiState.update { it.copy(toCurrency = currency, error = null) }
        calculateEstimate(_uiState.value.amount, _uiState.value.fromCurrency, currency)
    }

    private fun calculateEstimate(amountStr: String, from: String, to: String) {
        val amount = amountStr.toDoubleOrNull() ?: 0.0
        val rate = when {
            from == "USD" && to == "IDR" -> 15000.0
            from == "IDR" && to == "USD" -> 1.0 / 15000.0
            from == "EUR" && to == "IDR" -> 16000.0
            from == "IDR" && to == "EUR" -> 1.0 / 16000.0
            else -> 1.0
        }
        val estimate = amount * rate
        _uiState.update { it.copy(estimatedResult = estimate) }
    }

    fun processExchange() {
        val amountDouble = _uiState.value.amount.toDoubleOrNull()
        if (amountDouble == null || amountDouble <= 0) {
            _uiState.update { it.copy(error = "Nominal tidak valid") }
            return
        }

        if (_uiState.value.fromCurrency == _uiState.value.toCurrency) {
            _uiState.update { it.copy(error = "Mata uang asal dan tujuan tidak boleh sama") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = repository.exchange(
                _uiState.value.fromCurrency,
                _uiState.value.toCurrency,
                amountDouble
            )
            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            } else {
                _uiState.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message ?: "Tukar uang gagal") }
            }
        }
    }
    
    fun resetState() {
        _uiState.update { ExchangeUIState() }
    }
}

data class ExchangeUIState(
    val amount: String = "",
    val fromCurrency: String = "IDR",
    val toCurrency: String = "USD",
    val estimatedResult: Double = 0.0,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)
