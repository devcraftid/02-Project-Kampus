package id.usahacerdas.app.presentation.contact

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.model.Customer
import id.usahacerdas.app.domain.repository.ContactRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class CustomerViewModel @Inject constructor(
    private val contactRepository: ContactRepository
) : ViewModel() {

    private val _customersState = MutableStateFlow<Resource<List<Customer>>>(Resource.Loading())
    val customersState: StateFlow<Resource<List<Customer>>> = _customersState.asStateFlow()

    init {
        getCustomers()
    }

    fun getCustomers() {
        contactRepository.getCustomers().onEach { result ->
            _customersState.value = result
        }.launchIn(viewModelScope)
    }

    fun addCustomer(customer: Customer) {
        contactRepository.addCustomer(customer).onEach { result ->
            if (result is Resource.Success) {
                getCustomers()
            }
        }.launchIn(viewModelScope)
    }
}
