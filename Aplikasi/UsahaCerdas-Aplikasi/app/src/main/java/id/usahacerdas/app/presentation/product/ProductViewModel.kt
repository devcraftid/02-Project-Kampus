package id.usahacerdas.app.presentation.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.model.Product
import id.usahacerdas.app.domain.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class ProductViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _productsState = MutableStateFlow<Resource<List<Product>>>(Resource.Loading())
    val productsState: StateFlow<Resource<List<Product>>> = _productsState.asStateFlow()

    init {
        getProducts()
    }

    fun getProducts() {
        productRepository.getProducts().onEach { result ->
            _productsState.value = result
        }.launchIn(viewModelScope)
    }

    fun deleteProduct(id: String) {
        productRepository.deleteProduct(id).onEach { result ->
            if (result is Resource.Success) {
                getProducts() // Refresh list
            }
        }.launchIn(viewModelScope)
    }

    private val _addProductState = MutableStateFlow<Resource<Unit>?>(null)
    val addProductState: StateFlow<Resource<Unit>?> = _addProductState.asStateFlow()

    fun addProduct(product: Product) {
        productRepository.addProduct(product).onEach { result ->
            _addProductState.value = result
            if (result is Resource.Success) {
                getProducts() // Refresh the list
            }
        }.launchIn(viewModelScope)
    }

    fun resetAddProductState() {
        _addProductState.value = null
    }
}
