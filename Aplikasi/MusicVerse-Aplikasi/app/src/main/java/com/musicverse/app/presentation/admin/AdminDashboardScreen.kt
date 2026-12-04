package com.musicverse.app.presentation.admin

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.musicverse.app.navigation.Graph
import com.musicverse.app.presentation.auth.AuthViewModel
import kotlinx.coroutines.launch

// ── Design Tokens ────────────────────────────────────────────────────────────
private val BgDeep   = Color(0xFF121212)
private val BgCard   = Color(0xFF181818)
private val BgCard2  = Color(0xFF282828)
private val Green    = Color(0xFF1DB954)
private val GreenDim = Color(0xFF1DB95420)
private val RedAcc   = Color(0xFFE53935)
private val OrangeAcc= Color(0xFFFF9800)
private val BlueAcc  = Color(0xFF1976D2)
private val PurpleAcc= Color(0xFF7B1FA2)
private val TextPrim = Color(0xFFFFFFFF)
private val TextSec  = Color(0xFFB3B3B3)
private val Divider  = Color(0xFF282828)

// ── Menu Item Data ────────────────────────────────────────────────────────────
private data class MenuItem(val label: String, val icon: ImageVector)

private val menuItems = listOf(
    MenuItem("Platform Overview", Icons.Default.Dashboard),
    MenuItem("User Management",   Icons.Default.Group),
    MenuItem("Artist Management", Icons.Default.Mic),
    MenuItem("Song Moderation",   Icons.Default.LibraryMusic),
    MenuItem("Reports",           Icons.Default.Flag),
    MenuItem("Revenue",           Icons.Default.AttachMoney),
    MenuItem("Analytics",         Icons.Default.BarChart),
    MenuItem("System Settings",   Icons.Default.Settings)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    navController: NavController,
    authViewModel: AuthViewModel = hiltViewModel(),
    adminViewModel: AdminViewModel = hiltViewModel()
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedLabel by remember { mutableStateOf("Platform Overview") }
    val adminState by adminViewModel.adminState.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AdminDrawer(
                selectedLabel = selectedLabel,
                onSelect = {
                    selectedLabel = it
                    scope.launch { drawerState.close() }
                },
                onSwitchToUser = {
                    navController.navigate(Graph.User.route)
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Graph.Auth.route) { popUpTo(0) { inclusive = true } }
                }
            )
        }
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(BgDeep)
        ) {
            Column(Modifier.fillMaxSize()) {
                // ── Top Bar ─────────────────────────────────────────────────
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(BgDeep)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                        Icon(Icons.Default.Menu, null, tint = TextPrim)
                    }
                    Text(
                        "MusicVerse",
                        color = Green,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        modifier = Modifier.weight(1f).padding(start = 4.dp)
                    )
                    IconButton(onClick = { adminViewModel.loadData() }) {
                        Icon(Icons.Default.Refresh, null, tint = TextSec)
                    }
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GreenDim),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, null, tint = Green, modifier = Modifier.size(20.dp))
                    }
                }
                HorizontalDivider(color = Divider, thickness = 1.dp)

                // ── Body ─────────────────────────────────────────────────────
                AnimatedContent(targetState = adminState, transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                }, label = "admin_content") { state ->
                    when (state) {
                        is AdminState.Loading -> {
                            Box(Modifier.fillMaxSize(), Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = Green)
                                    Spacer(Modifier.height(12.dp))
                                    Text("Loading admin data...", color = TextSec)
                                }
                            }
                        }
                        is AdminState.Error -> {
                            Box(Modifier.fillMaxSize(), Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                                    Icon(Icons.Default.ErrorOutline, null, tint = RedAcc, modifier = Modifier.size(48.dp))
                                    Spacer(Modifier.height(12.dp))
                                    Text(state.message, color = TextSec, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                    Spacer(Modifier.height(16.dp))
                                    Button(onClick = { adminViewModel.loadData() }, colors = ButtonDefaults.buttonColors(containerColor = Green)) {
                                        Text("Retry", color = Color.Black, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        is AdminState.Success -> {
                            when (selectedLabel) {
                                "Platform Overview"  -> SystemOverviewScreen(stats = state.stats, users = state.users, songs = state.songs, reports = state.reports)
                                "User Management"    -> UserManagementScreen(users = state.users.filter { it.role != "artist" })
                                "Artist Management"  -> UserManagementScreen(users = state.users.filter { it.role == "artist" })
                                "Song Moderation"    -> SongModerationScreen(
                                    songs = state.songs,
                                    onUpdateSongStatus = { id, status -> 
                                        adminViewModel.updateSongStatus(id, status) { success, msg ->
                                            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                                "Reports"            -> ReportsComplaintsScreen(reports = state.reports)
                                "Revenue"            -> RevenueManagementScreen(revenue = state.revenue)
                                "Analytics"          -> AnalyticsScreen(analytics = state.analytics, users = state.users, songs = state.songs)
                                "System Settings"    -> SystemSettingsScreen(settings = state.settings)
                                else                 -> PlaceholderAdminScreen(title = selectedLabel)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Navigation Drawer ─────────────────────────────────────────────────────────
@Composable
private fun AdminDrawer(
    selectedLabel: String,
    onSelect: (String) -> Unit,
    onSwitchToUser: () -> Unit,
    onLogout: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(280.dp),
        drawerContainerColor = BgCard
    ) {
        Spacer(Modifier.height(24.dp))
        Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(GreenDim), Alignment.Center) {
                Icon(Icons.Default.AdminPanelSettings, null, tint = Green, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Admin Panel", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("MusicVerse HQ", color = Green, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        HorizontalDivider(color = Divider)
        Spacer(Modifier.height(8.dp))

        menuItems.forEach { item ->
            val selected = item.label == selectedLabel
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) GreenDim else Color.Transparent)
                    .clickable { onSelect(item.label) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(item.icon, null, tint = if (selected) Green else TextSec, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(14.dp))
                Text(item.label, color = if (selected) Green else TextSec, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp)
            }
        }

        Spacer(Modifier.weight(1f))
        HorizontalDivider(color = Divider)
        
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSwitchToUser() }
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Person, null, tint = TextSec, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(14.dp))
            Text("Switch to User Mode", color = TextSec, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE5393510))
                .clickable { onLogout() }
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Logout, null, tint = RedAcc, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(14.dp))
            Text("Log Out", color = RedAcc, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Spacer(Modifier.height(12.dp))
    }
}
