package com.nusapay.feature.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit, // Probably not used anymore for BottomNav
    onNavigateToLogin: () -> Unit,
    onNavigateToSecurity: () -> Unit,
    onNavigateToKyc: () -> Unit,
    onNavigateToReferral: () -> Unit,
    onNavigateToWallets: () -> Unit,
    onNavigateToMyProfile: () -> Unit,
    onNavigateToMyInfo: () -> Unit,
    onNavigateToBeneficiary: () -> Unit,
    onNavigateToRewards: () -> Unit,
    onNavigateToLanguage: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToTerms: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onNavigateToLogin()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Akun Saya") }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                // Profile Header
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = uiState.userProfile?.fullName ?: "Memuat...",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = uiState.userProfile?.phoneNumber ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Badge(containerColor = if (uiState.userProfile?.kycTier == "VERIFIED") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error) {
                                Text(if (uiState.userProfile?.kycTier == "VERIFIED") "Verified" else "Basic", modifier = Modifier.padding(4.dp))
                            }
                        }
                    }
                }

                item { Divider(modifier = Modifier.padding(vertical = 8.dp)) }

                // Menus
                item { ProfileMenuGroup("Akun") }
                item { ProfileMenuItem(Icons.Default.PersonOutline, "Profil Saya", onClick = onNavigateToMyProfile) }
                item { ProfileMenuItem(Icons.Default.Info, "My Info", onClick = onNavigateToMyInfo) }
                item { ProfileMenuItem(Icons.Default.AccountBalanceWallet, "Wallet Saya", onClick = onNavigateToWallets) }
                item { ProfileMenuItem(Icons.Default.Group, "Beneficiary", onClick = onNavigateToBeneficiary) }

                item { Divider(modifier = Modifier.padding(vertical = 8.dp)) }
                
                item { ProfileMenuGroup("Promo & Reward") }
                item { ProfileMenuItem(Icons.Default.CardGiftcard, "Referral", onClick = onNavigateToReferral) }
                item { ProfileMenuItem(Icons.Default.StarOutline, "Rewards", onClick = onNavigateToRewards) }

                item { Divider(modifier = Modifier.padding(vertical = 8.dp)) }

                item { ProfileMenuGroup("Pengaturan") }
                item { ProfileMenuItem(Icons.Default.Security, "Keamanan", onClick = onNavigateToSecurity) }
                item { ProfileMenuItem(Icons.Default.VerifiedUser, "KYC", onClick = onNavigateToKyc) }
                item { ProfileMenuItem(Icons.Default.Language, "Bahasa", onClick = onNavigateToLanguage) }

                item { Divider(modifier = Modifier.padding(vertical = 8.dp)) }

                item { ProfileMenuGroup("Pusat Bantuan") }
                item { ProfileMenuItem(Icons.Default.HelpOutline, "Bantuan", onClick = onNavigateToHelp) }
                item { ProfileMenuItem(Icons.Default.PrivacyTip, "Kebijakan Privasi", onClick = onNavigateToPrivacy) }
                item { ProfileMenuItem(Icons.Default.Description, "Syarat & Ketentuan", onClick = onNavigateToTerms) }

                item { Spacer(modifier = Modifier.height(24.dp)) }

                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        OutlinedButton(onClick = viewModel::logout, modifier = Modifier.fillMaxWidth()) {
                            Text("Logout", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileMenuGroup(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
fun ProfileMenuItem(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}