package id.usahacerdas.app.presentation.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<Resource<Unit>?>(null)
    val loginState: StateFlow<Resource<Unit>?> = _loginState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = Resource.Error("Email dan password tidak boleh kosong")
            return
        }
        authRepository.login(email, password).onEach { result ->
            _loginState.value = result
        }.launchIn(viewModelScope)
    }

    fun resetState() {
        _loginState.value = null
    }

    private val _resetPasswordState = MutableStateFlow<Resource<Unit>?>(null)
    val resetPasswordState: StateFlow<Resource<Unit>?> = _resetPasswordState.asStateFlow()

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            _resetPasswordState.value = Resource.Error("Email tidak boleh kosong")
            return
        }
        authRepository.resetPassword(email).onEach { result ->
            _resetPasswordState.value = result
        }.launchIn(viewModelScope)
    }

    fun resetPasswordState() {
        _resetPasswordState.value = null
    }
}
