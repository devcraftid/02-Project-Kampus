package id.usahacerdas.app.presentation.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.repository.AiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject
import id.usahacerdas.app.domain.repository.ProductRepository
import id.usahacerdas.app.domain.repository.ContactRepository
import id.usahacerdas.app.domain.repository.TransactionRepository

data class ChatMessage(val text: String, val isUser: Boolean)

@HiltViewModel
class AiViewModel @Inject constructor(
    private val aiRepository: AiRepository,
    private val productRepository: ProductRepository,
    private val contactRepository: ContactRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(
        listOf(ChatMessage("Halo! Saya AI UsahaCerdas. Ada yang bisa saya bantu hari ini?", false))
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun sendMessage(prompt: String) {
        if (prompt.isBlank()) return

        // Tambahkan pesan user ke list
        val currentMessages = _messages.value.toMutableList()
        currentMessages.add(ChatMessage(prompt, true))
        _messages.value = currentMessages

        viewModelScope.launch {
            _isLoading.value = true
            
            // Ambil data asli dari database dengan toList() agar flow selesai natural (tidak menyebabkan CancellationException di repository)
            val productsResult = productRepository.getProducts().toList().lastOrNull()
            val customersResult = contactRepository.getCustomers().toList().lastOrNull()
            val transactionsResult = transactionRepository.getSales().toList().lastOrNull()
            
            val products = if (productsResult is Resource.Success) productsResult.data ?: emptyList() else emptyList()
            val customers = if (customersResult is Resource.Success) customersResult.data ?: emptyList() else emptyList()
            val transactions = if (transactionsResult is Resource.Success) transactionsResult.data ?: emptyList() else emptyList()
            
            val totalRevenue = transactions.sumOf { it.totalAmount }
            val totalStock = products.sumOf { it.stock }
            
            val businessContext = """
                Berikut adalah data asli bisnis saat ini:
                - Jumlah Total Produk di Katalog: ${products.size} produk
                - Total Keseluruhan Stok Barang: $totalStock
                - Jumlah Total Pelanggan: ${customers.size} orang
                - Jumlah Transaksi Berhasil: ${transactions.size} transaksi
                - Total Pendapatan/Omzet Penjualan: Rp $totalRevenue
            """.trimIndent()
            
            // Gabungkan riwayat percakapan
            val historyBuilder = StringBuilder()
            _messages.value.dropLast(1).forEach { msg ->
                val sender = if (msg.isUser) "User" else "AI"
                historyBuilder.append("$sender: ${msg.text}\n")
            }
            
            val contextData = "Data Bisnis:\n$businessContext\n\nRiwayat Chat Sebelumnya:\n$historyBuilder"

            aiRepository.askBusinessAi(prompt, contextData).onEach { result ->
                when (result) {
                    is Resource.Loading -> { } // Sudah di-handle
                    is Resource.Success -> {
                        _isLoading.value = false
                        val newMessages = _messages.value.toMutableList()
                        newMessages.add(ChatMessage(result.data ?: "", false))
                        _messages.value = newMessages
                    }
                    is Resource.Error -> {
                        _isLoading.value = false
                        val newMessages = _messages.value.toMutableList()
                        newMessages.add(ChatMessage("Maaf, terjadi kesalahan: ${result.message}", false))
                        _messages.value = newMessages
                    }
                }
            }.launchIn(this)
        }
    }
}
