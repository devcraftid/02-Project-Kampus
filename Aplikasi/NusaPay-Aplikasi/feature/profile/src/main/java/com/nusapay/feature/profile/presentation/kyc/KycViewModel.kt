package com.nusapay.feature.profile.presentation.kyc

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
class KycViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(KycUIState())
    val uiState: StateFlow<KycUIState> = _uiState.asStateFlow()

    fun submitKyc(idNumber: String, idImageUri: String?, faceImageUri: String?) {
        if (idNumber.isBlank() || idImageUri == null || faceImageUri == null) {
            _uiState.update { it.copy(error = "Mohon lengkapi semua data KYC Anda") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            // Simulasi upload data dan proses verifikasi (karena belum ada tabel KYC di Supabase)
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
        _uiState.update { KycUIState() }
    }
}

data class KycUIState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)
