package id.usahacerdas.app.presentation.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.model.Sale
import id.usahacerdas.app.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _salesState = MutableStateFlow<Resource<List<Sale>>>(Resource.Loading())
    val salesState: StateFlow<Resource<List<Sale>>> = _salesState.asStateFlow()

    init {
        getSales()
    }

    fun getSales() {
        transactionRepository.getSales().onEach { result ->
            _salesState.value = result
        }.launchIn(viewModelScope)
    }
}
