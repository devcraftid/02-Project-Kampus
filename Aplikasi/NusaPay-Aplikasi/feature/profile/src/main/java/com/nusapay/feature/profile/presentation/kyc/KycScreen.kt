package com.nusapay.feature.profile.presentation.kyc

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KycScreen(
    onNavigateBack: () -> Unit,
    viewModel: KycViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    var idNumber by remember { mutableStateOf("") }
    var idImageUri by remember { mutableStateOf<String?>("dummy_uri") } // Simulated image
    var faceImageUri by remember { mutableStateOf<String?>("dummy_uri") } // Simulated image

    if (uiState.isSuccess) {
        AlertDialog(
            onDismissRequest = { 
                viewModel.resetState()
                onNavigateBack()
            },
            title = { Text("Verifikasi Terkirim") },
            text = { Text("Data KYC Anda berhasil dikirim dan sedang dalam proses peninjauan oleh tim kami.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetState()
                    onNavigateBack()
                }) {
                    Text("OK")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Verifikasi Identitas (KYC)") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Tingkatkan limit transaksi Anda dan nikmati seluruh fitur NusaPay dengan melakukan verifikasi identitas.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))
            
            OutlinedTextField(
                value = idNumber,
                onValueChange = { idNumber = it },
                label = { Text("Nomor Induk Kependudukan (NIK)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Foto KTP", modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            ImagePlaceholder("Ambil Foto KTP")
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Foto Selfie dengan KTP", modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            ImagePlaceholder("Ambil Selfie")

            if (uiState.error != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = uiState.error!!, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = { viewModel.submitKyc(idNumber, idImageUri, faceImageUri) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Kirim Verifikasi")
                }
            }
        }
    }
}

@Composable
fun ImagePlaceholder(label: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .border(2.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .clickable { /* Simulate Camera Action */ },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
        }
    }
}
