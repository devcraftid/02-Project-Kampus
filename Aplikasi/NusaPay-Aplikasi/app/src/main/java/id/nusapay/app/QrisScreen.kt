package id.nusapay.app

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.nusapay.feature.profile.presentation.beneficiary.BeneficiaryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrisScreen(
    onNavigateToMyQr: () -> Unit,
    onNavigateToRequestQr: () -> Unit,
    beneficiaryViewModel: BeneficiaryViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scanLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {
            val scannedText = result.contents
            // Assume the scanned text is a phone number, add to friends
            beneficiaryViewModel.addBeneficiary("Teman Baru (QR)", scannedText)
            Toast.makeText(context, "Berhasil menyimpan: $scannedText", Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("QRIS & Pembayaran") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Pilih Metode Pembayaran QR",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            QrisActionCard(
                icon = Icons.Default.CameraAlt,
                title = "Scan QR",
                description = "Scan QRIS Merchant atau pengguna lain untuk transfer/bayar.",
                onClick = { 
                    val options = ScanOptions()
                    options.setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                    options.setPrompt("Arahkan kamera ke QR Code")
                    options.setCameraId(0) // Use specific camera
                    options.setBeepEnabled(true)
                    options.setBarcodeImageEnabled(true)
                    scanLauncher.launch(options)
                }
            )
            
            QrisActionCard(
                icon = Icons.Default.AccountBox,
                title = "Tampilkan QR Saya",
                description = "Tampilkan QR personal atau merchant untuk menerima dana.",
                onClick = onNavigateToMyQr
            )
            
            QrisActionCard(
                icon = Icons.Default.AddBox,
                title = "Generate QR",
                description = "Buat QR khusus untuk request pembayaran dengan nominal spesifik.",
                onClick = onNavigateToRequestQr
            )
        }
    }
}

@Composable
fun QrisActionCard(icon: ImageVector, title: String, description: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
