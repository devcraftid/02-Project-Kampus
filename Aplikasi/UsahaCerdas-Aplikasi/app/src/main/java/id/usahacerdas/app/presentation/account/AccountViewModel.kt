package id.usahacerdas.app.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.model.Business
import id.usahacerdas.app.domain.model.User
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AccountProfile(
    val user: User,
    val business: Business
)

@HiltViewModel
class AccountViewModel @Inject constructor(
    private val auth: Auth,
    private val postgrest: Postgrest
) : ViewModel() {

    private val _profileState = MutableStateFlow<Resource<AccountProfile>>(Resource.Loading())
    val profileState: StateFlow<Resource<AccountProfile>> = _profileState.asStateFlow()

    init {
        fetchProfile()
    }

    fun fetchProfile() {
        viewModelScope.launch {
            _profileState.value = Resource.Loading()
            try {
                val uid = auth.currentUserOrNull()?.id ?: throw Exception("User not logged in")
                
                // Fetch user
                val user = postgrest.from("users").select {
                    filter { eq("id", uid) }
                }.decodeSingle<User>()
                
                // Fetch business
                val businessId = user.businessId ?: throw Exception("Business ID not found in profile")
                val business = postgrest.from("businesses").select {
                    filter { eq("id", businessId) }
                }.decodeSingle<Business>()
                
                _profileState.value = Resource.Success(AccountProfile(user, business))
            } catch (e: Exception) {
                _profileState.value = Resource.Error(e.message ?: "Gagal memuat profil")
            }
        }
    }
}
