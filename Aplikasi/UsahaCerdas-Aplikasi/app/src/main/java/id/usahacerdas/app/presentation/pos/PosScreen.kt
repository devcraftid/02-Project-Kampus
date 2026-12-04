package id.usahacerdas.app.presentation.pos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.model.Product

import androidx.compose.material.icons.filled.QrCodeScanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(
    onNavigateBack: () -> Unit,
    onNavigateToScanner: () -> Unit = {},
    barcodeResult: String? = null,
    viewModel: PosViewModel = hiltViewModel()
) {
    val productsState by viewModel.productsState.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val subtotal by viewModel.subtotal.collectAsState()
    val total by viewModel.totalAmount.collectAsState()
    val checkoutState by viewModel.checkoutState.collectAsState()

    var showPaymentDialog by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(checkoutState) {
        if (checkoutState is Resource.Success) {
            viewModel.resetCheckoutState()
            showPaymentDialog = false
            android.widget.Toast.makeText(context, "Transaksi Berhasil!", android.widget.Toast.LENGTH_SHORT).show()
            onNavigateBack()
        } else if (checkoutState is Resource.Error) {
            showPaymentDialog = false
            val errorMsg = (checkoutState as Resource.Error).message
            android.widget.Toast.makeText(context, "Gagal: $errorMsg", android.widget.Toast.LENGTH_LONG).show()
            viewModel.resetCheckoutState()
        }
    }

    LaunchedEffect(barcodeResult) {
        if (!barcodeResult.isNullOrEmpty()) {
            val result = productsState
            if (result is Resource.Success) {
                val product = result.data?.find { it.barcode == barcodeResult }
                if (product != null) {
                    viewModel.addToCart(product)
                } else {
                    android.widget.Toast.makeText(context, "Produk dengan barcode $barcodeResult tidak ditemukan", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Point of Sale") },
                actions = {
                    IconButton(onClick = { viewModel.loadProducts() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = onNavigateToScanner) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan Barcode")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal", style = MaterialTheme.typography.bodyLarge)
                        Text("Rp $subtotal", style = MaterialTheme.typography.bodyLarge)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Tagihan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Rp $total", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showPaymentDialog = true },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        enabled = cartItems.isNotEmpty() && checkoutState !is Resource.Loading
                    ) {
                        if (checkoutState is Resource.Loading) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Pilih Pembayaran")
                        }
                    }
                }
            }
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Kiri: Daftar Produk
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(8.dp)
            ) {
                when (val result = productsState) {
                    is Resource.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    is Resource.Error -> Text(result.message ?: "Error", color = MaterialTheme.colorScheme.error)
                    is Resource.Success -> {
                        LazyColumn {
                            items(result.data ?: emptyList()) { product ->
                                PosProductItem(product = product, onClick = { viewModel.addToCart(product) })
                            }
                        }
                    }
                }
            }

            // Kanan: Keranjang
            Divider(modifier = Modifier.fillMaxHeight().width(1.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(8.dp)
            ) {
                if (cartItems.isEmpty()) {
                    Text(
                        "Keranjang Kosong",
                        modifier = Modifier.align(Alignment.Center),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn {
                        items(cartItems) { item ->
                            CartItemRow(
                                item = item,
                                onIncrease = { viewModel.updateQuantity(item.product, item.quantity + 1) },
                                onDecrease = { viewModel.updateQuantity(item.product, item.quantity - 1) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPaymentDialog) {
        AlertDialog(
            onDismissRequest = { showPaymentDialog = false },
            title = { Text("Pilih Metode Pembayaran") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaymentMethodButton("Tunai", onClick = { viewModel.checkout("Tunai") })
                    PaymentMethodButton("Transfer Bank", onClick = { viewModel.checkout("Transfer") })
                    PaymentMethodButton("QRIS Dinamis", onClick = { viewModel.checkout("QRIS") })
                }
            },
            confirmButton = {
                TextButton(onClick = { showPaymentDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
fun PosProductItem(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(product.name, style = MaterialTheme.typography.titleMedium)
            Text("Rp ${product.sellingPrice}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun CartItemRow(item: CartItem, onIncrease: () -> Unit, onDecrease: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(item.product.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            Text("Rp ${item.product.sellingPrice}", style = MaterialTheme.typography.bodyMedium)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDecrease) {
                Icon(Icons.Default.Remove, contentDescription = "Kurang")
            }
            Text("${item.quantity}", modifier = Modifier.padding(horizontal = 8.dp))
            IconButton(onClick = onIncrease) {
                Icon(Icons.Default.Add, contentDescription = "Tambah")
            }
        }
    }
}

@Composable
fun PaymentMethodButton(name: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
    ) {
        Text(name, fontSize = MaterialTheme.typography.titleMedium.fontSize)
    }
}
