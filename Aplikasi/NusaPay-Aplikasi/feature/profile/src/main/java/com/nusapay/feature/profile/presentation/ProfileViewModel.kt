package com.nusapay.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nusapay.domain.model.UserProfile
import com.nusapay.domain.repository.AuthRepository
import com.nusapay.domain.repository.DashboardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val dashboardRepository: DashboardRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUIState())
    val uiState: StateFlow<ProfileUIState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = dashboardRepository.getUserProfile()
            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false, userProfile = result.getOrNull()) }
            } else {
                _uiState.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message) }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = authRepository.logout()
            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false, isLoggedOut = true) }
            } else {
                _uiState.update { it.copy(isLoading = false, error = "Logout gagal") }
            }
        }
    }
}

data class ProfileUIState(
    val userProfile: UserProfile? = null,
    val isLoading: Boolean = false,
    val isLoggedOut: Boolean = false,
    val error: String? = null
)
