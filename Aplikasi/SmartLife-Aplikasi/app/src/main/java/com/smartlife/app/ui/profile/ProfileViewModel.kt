package com.smartlife.app.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlife.app.data.model.User
import com.smartlife.app.data.repository.UserRepository
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {
    private val authRepository = UserRepository()

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _logoutSuccess = MutableLiveData<Boolean>()
    val logoutSuccess: LiveData<Boolean> = _logoutSuccess

    fun loadUserProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val currentUser = authRepository.getCurrentUserProfile()
                _user.value = currentUser
            } catch (e: Exception) {
                _user.value = null
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        authRepository.logout()
        _logoutSuccess.value = true
    }

    fun updateProfilePhoto(photoUrl: String) {
        viewModelScope.launch {
            try {
                authRepository.updateProfile(
                    fullName = _user.value?.fullName ?: "",
                    profession = _user.value?.profession ?: "",
                    photoUrl = photoUrl
                )
                loadUserProfile()
            } catch (_: Exception) {}
        }
    }
}
