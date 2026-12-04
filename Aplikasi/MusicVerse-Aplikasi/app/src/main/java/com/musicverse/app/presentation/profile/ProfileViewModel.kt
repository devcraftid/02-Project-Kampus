package com.musicverse.app.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicverse.app.domain.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val isLoading: Boolean = true,
    val profile: UserProfileDto? = null,
    val error: String? = null
)

sealed class ProfileAction {
    object Idle : ProfileAction()
    object Success : ProfileAction()
    data class Error(val message: String) : ProfileAction()
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _action = MutableStateFlow<ProfileAction>(ProfileAction.Idle)
    val action: StateFlow<ProfileAction> = _action.asStateFlow()

    init { loadProfile() }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val userId = authRepository.getCurrentUserId()
            if (userId == null) {
                _uiState.update { it.copy(isLoading = false, error = "Not logged in") }
                return@launch
            }
            val result = userRepository.getUserProfile(userId)
            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false, profile = result.getOrNull()) }
            } else {
                _uiState.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message) }
            }
        }
    }

    fun updateProfile(displayName: String) {
        val userId = authRepository.getCurrentUserId() ?: return
        viewModelScope.launch {
            val result = userRepository.updateUserProfile(userId, displayName)
            if (result.isSuccess) {
                _action.value = ProfileAction.Success
                loadProfile()
            } else {
                _action.value = ProfileAction.Error(result.exceptionOrNull()?.message ?: "Update failed")
            }
        }
    }

    fun resetAction() { _action.value = ProfileAction.Idle }
}
