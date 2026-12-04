package id.usahacerdas.app.presentation.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.model.Product
import id.usahacerdas.app.domain.model.Sale
import id.usahacerdas.app.domain.repository.ProductRepository
import id.usahacerdas.app.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _productsState = MutableStateFlow<Resource<List<Product>>>(Resource.Loading())
    val productsState: StateFlow<Resource<List<Product>>> = _productsState.asStateFlow()

    private val _salesState = MutableStateFlow<Resource<List<Sale>>>(Resource.Loading())
    val salesState: StateFlow<Resource<List<Sale>>> = _salesState.asStateFlow()

    init {
        productRepository.getProducts().onEach { _productsState.value = it }.launchIn(viewModelScope)
        transactionRepository.getSales().onEach { _salesState.value = it }.launchIn(viewModelScope)
    }
}
