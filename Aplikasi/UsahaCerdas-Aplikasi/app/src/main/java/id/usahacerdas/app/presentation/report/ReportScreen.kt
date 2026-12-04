package id.usahacerdas.app.presentation.report

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.ListAlt
import kotlinx.coroutines.launch
import id.usahacerdas.app.core.utils.ExportUtils
import androidx.compose.runtime.rememberCoroutineScope

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.model.Product
import id.usahacerdas.app.domain.model.Sale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    viewModel: ReportViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    val productsState by viewModel.productsState.collectAsState()
    val salesState by viewModel.salesState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Laporan Bisnis") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ReportCard(
                title = "Laporan Penjualan", 
                description = "Grafik dan data penjualan harian/bulanan",
                onExportPdf = {
                    coroutineScope.launch {
                        val sales = if (salesState is Resource.Success) (salesState as Resource.Success<List<Sale>>).data ?: emptyList() else emptyList()
                        val totalSales = sales.sumOf { it.totalAmount }
                        val transactionCount = sales.size
                        val avg = if (transactionCount > 0) totalSales / transactionCount else 0.0

                        ExportUtils.exportToPdf(
                            context = context,
                            title = "Laporan Penjualan",
                            content = listOf(
                                "Laporan Penjualan Keseluruhan",
                                "-----------------------------",
                                "Total Penjualan: Rp $totalSales",
                                "Jumlah Transaksi: $transactionCount",
                                "Rata-rata Transaksi: Rp $avg"
                            )
                        )
                    }
                },
                onExportCsv = {
                    coroutineScope.launch {
                        val sales = if (salesState is Resource.Success) (salesState as Resource.Success<List<Sale>>).data ?: emptyList() else emptyList()
                        val data = sales.map { listOf(it.createdAt ?: "-", it.invoiceNumber, it.totalAmount.toString()) }
                        ExportUtils.exportToCsv(
                            context = context,
                            title = "Laporan_Penjualan",
                            headers = listOf("Tanggal", "No. Transaksi", "Total (Rp)"),
                            data = data
                        )
                    }
                }
            )
            ReportCard(
                title = "Laporan Stok Produk", 
                description = "Mutasi stok masuk, keluar, dan sisa",
                onExportPdf = { 
                    coroutineScope.launch {
                        val products = if (productsState is Resource.Success) (productsState as Resource.Success<List<Product>>).data ?: emptyList() else emptyList()
                        val content = mutableListOf("Laporan Stok Produk", "-----------------------------")
                        products.forEach { 
                            content.add("${it.name} - Stok: ${it.stock} - Harga: Rp ${it.sellingPrice}")
                        }
                        ExportUtils.exportToPdf(context, "Laporan Stok", content)
                    }
                },
                onExportCsv = { 
                    coroutineScope.launch {
                        val products = if (productsState is Resource.Success) (productsState as Resource.Success<List<Product>>).data ?: emptyList() else emptyList()
                        val data = products.map { listOf(it.name, it.sku ?: "-", it.stock.toString(), it.purchasePrice.toString(), it.sellingPrice.toString()) }
                        ExportUtils.exportToCsv(context, "Laporan_Stok", listOf("Nama", "SKU", "Stok", "Harga Modal", "Harga Jual"), data)
                    }
                }
            )
            ReportCard(
                title = "Laporan Keuangan", 
                description = "Arus kas, pengeluaran, dan pendapatan",
                onExportPdf = { 
                    coroutineScope.launch {
                        ExportUtils.exportToPdf(context, "Laporan Keuangan", listOf("Arus Kas", "-----------------------------", "Belum ada data keuangan lanjutan."))
                    }
                },
                onExportCsv = { 
                    coroutineScope.launch {
                        ExportUtils.exportToCsv(context, "Laporan_Keuangan", listOf("Tanggal", "Keterangan", "Nominal"), emptyList())
                    }
                }
            )
            ReportCard(
                title = "Laporan Pelanggan", 
                description = "Data transaksi per pelanggan",
                onExportPdf = { 
                    coroutineScope.launch {
                        ExportUtils.exportToPdf(context, "Laporan Pelanggan", listOf("Data Pelanggan", "-----------------------------", "Belum ada data pelanggan terkait transaksi."))
                    }
                },
                onExportCsv = { 
                    coroutineScope.launch {
                        ExportUtils.exportToCsv(context, "Laporan_Pelanggan", listOf("Nama", "No. HP", "Total Transaksi"), emptyList())
                    }
                }
            )
        }
    }
}

@Composable
fun ReportCard(
    title: String, 
    description: String,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.BarChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(text = description, style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onExportCsv) {
                Icon(Icons.Default.ListAlt, contentDescription = "Export CSV", tint = MaterialTheme.colorScheme.secondary)
            }
            IconButton(onClick = onExportPdf) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
