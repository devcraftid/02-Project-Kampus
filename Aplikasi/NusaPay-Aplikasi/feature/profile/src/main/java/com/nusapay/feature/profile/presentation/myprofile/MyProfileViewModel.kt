package com.nusapay.feature.profile.presentation.myprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nusapay.core.data.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MyProfileUiState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val isSaved: Boolean = false
)

@HiltViewModel
class MyProfileViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyProfileUiState())
    val uiState: StateFlow<MyProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            val name = userPreferences.userFullName.first()
            val email = userPreferences.userEmail.first()
            val phone = userPreferences.userPhone.first()

            _uiState.update {
                it.copy(name = name, email = email, phone = phone)
            }
        }
    }

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name, isSaved = false) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, isSaved = false) }
    }

    fun onPhoneChange(phone: String) {
        _uiState.update { it.copy(phone = phone, isSaved = false) }
    }

    fun saveProfile() {
        viewModelScope.launch {
            val currentState = _uiState.value
            userPreferences.updateProfile(
                fullName = currentState.name,
                email = currentState.email,
                phone = currentState.phone
            )
            _uiState.update { it.copy(isSaved = true) }
        }
    }
}
