package com.nusapay.feature.auth.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nusapay.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.nusapay.core.data.UserPreferences
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUIState())
    val uiState: StateFlow<RegisterUIState> = _uiState.asStateFlow()

    fun onFullNameChange(fullName: String) {
        _uiState.update { it.copy(fullName = fullName, error = null) }
    }

    fun onPhoneChange(phone: String) {
        _uiState.update { it.copy(phone = phone, error = null) }
    }

    fun onPinChange(pin: String) {
        _uiState.update { it.copy(pin = pin, error = null) }
    }

    fun register() {
        val currentState = _uiState.value

        if (currentState.fullName.isBlank() || currentState.phone.isBlank() || currentState.pin.isBlank()) {
            _uiState.update { it.copy(error = "Semua field wajib diisi") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authRepository.register(
                fullName = currentState.fullName,
                phone = currentState.phone,
                pin = currentState.pin
            )
            
            if (result.isSuccess) {
                userPreferences.saveUserSession(
                    fullName = currentState.fullName,
                    phone = currentState.phone,
                    pin = currentState.pin
                )
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            } else {
                _uiState.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message ?: "Registrasi gagal") }
            }
        }
    }
}

data class RegisterUIState(
    val fullName: String = "",
    val phone: String = "",
    val pin: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)
