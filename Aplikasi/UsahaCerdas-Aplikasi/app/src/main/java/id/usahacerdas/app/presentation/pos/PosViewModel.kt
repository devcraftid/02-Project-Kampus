package id.usahacerdas.app.presentation.pos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.model.Product
import id.usahacerdas.app.domain.model.Sale
import id.usahacerdas.app.domain.model.SaleItem
import id.usahacerdas.app.domain.repository.ProductRepository
import id.usahacerdas.app.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class PosViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _productsState = MutableStateFlow<Resource<List<Product>>>(Resource.Loading())
    val productsState: StateFlow<Resource<List<Product>>> = _productsState.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _discount = MutableStateFlow(0.0)
    val discount: StateFlow<Double> = _discount.asStateFlow()

    private val _taxPercent = MutableStateFlow(0.0) // e.g. 11%

    val subtotal = _cartItems.map { items ->
        items.sumOf { it.product.sellingPrice * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val totalAmount = combine(subtotal, _discount, _taxPercent) { sub, disc, tax ->
        val afterDiscount = sub - disc
        val taxAmount = afterDiscount * (tax / 100.0)
        afterDiscount + taxAmount
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    private val _checkoutState = MutableStateFlow<Resource<Unit>?>(null)
    val checkoutState: StateFlow<Resource<Unit>?> = _checkoutState.asStateFlow()

    init {
        loadProducts()
    }

    fun loadProducts() {
        productRepository.getProducts().onEach {
            _productsState.value = it
        }.launchIn(viewModelScope)
    }

    fun addToCart(product: Product) {
        val currentItems = _cartItems.value.toMutableList()
        val existingItemIndex = currentItems.indexOfFirst { it.product.id == product.id }
        
        if (existingItemIndex != -1) {
            val existing = currentItems[existingItemIndex]
            val newQuantity = existing.quantity + 1
            if (newQuantity <= product.stock) {
                currentItems[existingItemIndex] = existing.copy(quantity = newQuantity)
            }
        } else {
            if (product.stock >= 1) {
                currentItems.add(CartItem(product, 1))
            }
        }
        _cartItems.value = currentItems
    }

    fun updateQuantity(product: Product, newQuantity: Int) {
        val currentItems = _cartItems.value.toMutableList()
        val index = currentItems.indexOfFirst { it.product.id == product.id }
        
        if (index != -1) {
            if (newQuantity <= 0) {
                currentItems.removeAt(index)
            } else if (newQuantity <= product.stock) {
                val existing = currentItems[index]
                currentItems[index] = existing.copy(quantity = newQuantity)
            }
            _cartItems.value = currentItems
        }
    }

    fun setDiscount(amount: Double) {
        _discount.value = amount
    }

    fun checkout(paymentMethod: String) {
        viewModelScope.launch {
            _checkoutState.value = Resource.Loading()
            try {
                if (_cartItems.value.isEmpty()) {
                    _checkoutState.value = Resource.Error("Keranjang masih kosong")
                    return@launch
                }

                // Generate Dummy IDs since we are bypassing Auth for this demo flow
                val businessId = UUID.randomUUID().toString()
                val userId = UUID.randomUUID().toString()

                val sale = Sale(
                    id = UUID.randomUUID().toString(),
                    businessId = businessId,
                    userId = userId,
                    invoiceNumber = "INV-${System.currentTimeMillis()}",
                    totalAmount = totalAmount.value,
                    discount = _discount.value,
                    tax = 0.0,
                    paymentMethod = paymentMethod
                )

                val saleItems = _cartItems.value.map {
                    SaleItem(
                        id = UUID.randomUUID().toString(),
                        saleId = "", // Will be assigned in repository
                        productId = it.product.id,
                        quantity = it.quantity,
                        unitPrice = it.product.sellingPrice,
                        subtotal = it.product.sellingPrice * it.quantity
                    )
                }

                transactionRepository.createSale(sale, saleItems).collect { result ->
                    _checkoutState.value = result
                    if (result is Resource.Success) {
                        // Clear cart
                        _cartItems.value = emptyList()
                        _discount.value = 0.0
                    }
                }
            } catch (e: Exception) {
                _checkoutState.value = Resource.Error(e.message ?: "Gagal checkout")
            }
        }
    }

    fun resetCheckoutState() {
        _checkoutState.value = null
    }
}

data class CartItem(
    val product: Product,
    val quantity: Int
)
