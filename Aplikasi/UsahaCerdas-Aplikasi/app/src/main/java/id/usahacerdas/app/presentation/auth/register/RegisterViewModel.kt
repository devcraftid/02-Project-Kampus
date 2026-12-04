package id.usahacerdas.app.presentation.auth.register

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
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _registerState = MutableStateFlow<Resource<Unit>?>(null)
    val registerState: StateFlow<Resource<Unit>?> = _registerState.asStateFlow()

    fun register(
        fullName: String,
        businessName: String,
        phone: String,
        email: String,
        password: String
    ) {
        if (fullName.isBlank() || businessName.isBlank() || email.isBlank() || password.isBlank()) {
            _registerState.value = Resource.Error("Harap isi semua kolom yang wajib")
            return
        }
        authRepository.register(fullName, businessName, phone, email, password).onEach { result ->
            _registerState.value = result
        }.launchIn(viewModelScope)
    }

    fun resetState() {
        _registerState.value = null
    }
}
