package com.nusapay.feature.profile.presentation.myinfo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyInfoScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCategory: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Info") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            item { InfoMenuItem(Icons.Default.AccountBalance, "Mutasi Rekening", onClick = { onNavigateToCategory("mutasi_rekening") }) }
            item { InfoMenuItem(Icons.Default.Receipt, "Statement Akun", onClick = { onNavigateToCategory("statement_akun") }) }
            item { InfoMenuItem(Icons.Default.PieChart, "Ringkasan Keuangan", onClick = { onNavigateToCategory("ringkasan_keuangan") }) }
            item { Divider(modifier = Modifier.padding(horizontal = 16.dp)) }
            
            item { InfoMenuItem(Icons.Default.Login, "Riwayat Login", onClick = { onNavigateToCategory("riwayat_login") }) }
            item { InfoMenuItem(Icons.Default.Devices, "Riwayat Perangkat", onClick = { onNavigateToCategory("riwayat_perangkat") }) }
            item { InfoMenuItem(Icons.Default.Security, "Riwayat Keamanan", onClick = { onNavigateToCategory("riwayat_keamanan") }) }
            item { Divider(modifier = Modifier.padding(horizontal = 16.dp)) }

            item { InfoMenuItem(Icons.Default.VerifiedUser, "Riwayat KYC", onClick = { onNavigateToCategory("riwayat_kyc") }) }
            item { InfoMenuItem(Icons.Default.GroupAdd, "Riwayat Referral", onClick = { onNavigateToCategory("riwayat_referral") }) }
            item { InfoMenuItem(Icons.Default.Star, "Riwayat Reward", onClick = { onNavigateToCategory("riwayat_reward") }) }
        }
    }
}

@Composable
fun InfoMenuItem(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
