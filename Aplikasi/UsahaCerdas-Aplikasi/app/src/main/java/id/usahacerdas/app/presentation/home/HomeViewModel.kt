package id.usahacerdas.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.repository.ProductRepository
import id.usahacerdas.app.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _totalSalesToday = MutableStateFlow(0.0)
    val totalSalesToday: StateFlow<Double> = _totalSalesToday.asStateFlow()

    private val _totalSalesMonth = MutableStateFlow(0.0)
    val totalSalesMonth: StateFlow<Double> = _totalSalesMonth.asStateFlow()

    private val _transactionCount = MutableStateFlow(0)
    val transactionCount: StateFlow<Int> = _transactionCount.asStateFlow()

    private val _totalProducts = MutableStateFlow(0)
    val totalProducts: StateFlow<Int> = _totalProducts.asStateFlow()

    private val _lowStockCount = MutableStateFlow(0)
    val lowStockCount: StateFlow<Int> = _lowStockCount.asStateFlow()

    init {
        fetchDashboardData()
    }

    private fun fetchDashboardData() {
        productRepository.getProducts().onEach { result ->
            if (result is Resource.Success) {
                val products = result.data ?: emptyList()
                _totalProducts.value = products.size
                _lowStockCount.value = products.count { it.stock < 5 }
            }
        }.launchIn(viewModelScope)

        transactionRepository.getSales().onEach { result ->
            if (result is Resource.Success) {
                val sales = result.data ?: emptyList()
                _transactionCount.value = sales.size

                val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val sdfMonth = SimpleDateFormat("yyyy-MM", Locale.getDefault())
                val today = sdfDate.format(Date())
                val thisMonth = sdfMonth.format(Date())

                // Handling ISO format from Supabase (e.g. 2023-10-01T12:00:00Z)
                _totalSalesToday.value = sales.filter { 
                    it.createdAt?.startsWith(today) == true 
                }.sumOf { it.totalAmount }

                _totalSalesMonth.value = sales.filter { 
                    it.createdAt?.startsWith(thisMonth) == true 
                }.sumOf { it.totalAmount }
            }
        }.launchIn(viewModelScope)
    }
}
