package com.nusapay.feature.dashboard.presentation.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    onNavigateBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Transaksi", "Sistem", "Keamanan", "Promo")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifikasi") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Mock data based on tab selected
                val notifications = when(selectedTab) {
                    0 -> listOf(
                        Triple("Deposit Berhasil", "Deposit sebesar Rp 500.000 berhasil ditambahkan.", Icons.Default.NotificationsActive),
                        Triple("Transfer Berhasil", "Anda telah mentransfer Rp 100.000 ke Budi.", Icons.Default.NotificationsActive)
                    )
                    1 -> listOf(
                        Triple("Update Aplikasi", "Versi terbaru NusaPay telah tersedia.", Icons.Default.SystemUpdate),
                        Triple("Maintenance", "Sistem akan maintenance besok pukul 02:00 AM.", Icons.Default.SystemUpdate)
                    )
                    2 -> listOf(
                        Triple("Login Baru", "Perangkat baru login ke akun Anda di Jakarta.", Icons.Default.Security),
                        Triple("Ganti Password", "Password berhasil diubah.", Icons.Default.Security)
                    )
                    else -> listOf(
                        Triple("Cashback 50%", "Dapatkan cashback 50% untuk pembayaran QRIS.", Icons.Default.LocalOffer),
                        Triple("Voucher Diskon", "Voucher diskon Rp 20.000 menanti Anda.", Icons.Default.LocalOffer)
                    )
                }
                
                items(notifications.size) { index ->
                    val notif = notifications[index]
                    NotificationItem(title = notif.first, message = notif.second, icon = notif.third, time = "10:00 AM")
                }
            }
        }
    }
}

@Composable
fun NotificationItem(title: String, message: String, icon: ImageVector, time: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(time, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}
