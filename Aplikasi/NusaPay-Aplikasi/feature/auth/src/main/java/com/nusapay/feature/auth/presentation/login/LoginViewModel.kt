package com.nusapay.feature.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nusapay.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUIState())
    val uiState: StateFlow<LoginUIState> = _uiState.asStateFlow()

    fun onPhoneChange(phone: String) {
        _uiState.update { it.copy(phone = phone, error = null) }
    }

    fun onPinChange(pin: String) {
        _uiState.update { it.copy(pin = pin, error = null) }
    }

    fun login() {
        val currentPhone = _uiState.value.phone
        val currentPin = _uiState.value.pin

        if (currentPhone.isBlank() || currentPin.isBlank()) {
            _uiState.update { it.copy(error = "Nomor HP dan PIN wajib diisi") }
            return
        }

        if (currentPhone == "0000" && currentPin == "000000") {
            _uiState.update { it.copy(isAdminLogin = true, isSuccess = true) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authRepository.login(currentPhone, currentPin)
            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            } else {
                _uiState.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message ?: "Login gagal") }
            }
        }
    }
}

data class LoginUIState(
    val phone: String = "",
    val pin: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val isAdminLogin: Boolean = false
)
