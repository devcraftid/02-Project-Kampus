package com.musicverse.app.presentation.profile

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.musicverse.app.navigation.Graph
import com.musicverse.app.navigation.Screen
import com.musicverse.app.presentation.auth.AuthViewModel
import com.musicverse.app.ui.components.BottomNavigationBar

private val BgDeep   = Color(0xFF0A0A0F)
private val BgCard   = Color(0xFF131318)
private val BgCard2  = Color(0xFF1A1A22)
private val Green    = Color(0xFF1DB954)
private val GreenDim = Color(0xFF1DB95420)
private val RedAcc   = Color(0xFFE53935)
private val TextPrim = Color(0xFFFFFFFF)
private val TextSec  = Color(0xFF8A8A9A)
private val Divider  = Color(0xFF1E1E2E)

@Composable
fun ProfileScreen(
    navController: NavController,
    authViewModel: AuthViewModel = hiltViewModel(),
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val action by viewModel.action.collectAsState()
    var editMode by remember { mutableStateOf(false) }
    var displayName by remember { mutableStateOf("") }

    // Keep displayName in sync when profile loads
    LaunchedEffect(uiState.profile) {
        uiState.profile?.let { displayName = it.display_name ?: "" }
    }

    LaunchedEffect(action) {
        when (action) {
            is ProfileAction.Success -> { Toast.makeText(context, "Profile updated!", Toast.LENGTH_SHORT).show(); viewModel.resetAction(); editMode = false }
            is ProfileAction.Error -> { Toast.makeText(context, (action as ProfileAction.Error).message, Toast.LENGTH_LONG).show(); viewModel.resetAction() }
            else -> {}
        }
    }

    Scaffold(
        containerColor = BgDeep,
        bottomBar = {
            BottomNavigationBar(
                currentRoute = Screen.Profile.route,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true; restoreState = true
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().background(BgDeep).padding(padding).verticalScroll(rememberScrollState())
        ) {
            // ── Hero Banner ─────────────────────────────────────────────────
            Box(
                Modifier.fillMaxWidth().height(200.dp).background(
                    Brush.verticalGradient(listOf(Color(0xFF0D2B1A), BgDeep))
                )
            ) {
                Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                    // Avatar
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            Modifier.size(88.dp).clip(CircleShape).background(GreenDim).border(3.dp, Green, CircleShape),
                            Alignment.Center
                        ) {
                            if (uiState.profile?.avatar_url != null) {
                                AsyncImage(
                                    model = uiState.profile!!.avatar_url,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(
                                    (uiState.profile?.display_name ?: "U").take(1).uppercase(),
                                    color = Green, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp
                                )
                            }
                        }
                    }
                }
                // Edit / Actions row top-right
                Row(Modifier.align(Alignment.TopEnd).padding(16.dp)) {
                    IconButton(onClick = { viewModel.loadProfile() }) {
                        Icon(Icons.Default.Refresh, null, tint = TextSec)
                    }
                }
            }

            // ── Profile Info ─────────────────────────────────────────────────
            Column(Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(8.dp))
                if (uiState.isLoading) {
                    CircularProgressIndicator(color = Green, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        uiState.profile?.display_name ?: "User",
                        color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp
                    )
                    Text(uiState.profile?.email ?: "", color = TextSec, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    // Role badge
                    val role = uiState.profile?.role ?: "user"
                    Box(
                        Modifier.clip(RoundedCornerShape(6.dp)).background(GreenDim).padding(horizontal = 10.dp, vertical = 4.dp)
                    ) { Text(role.replaceFirstChar { it.uppercase() }, color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                }
                Spacer(Modifier.height(20.dp))
            }

            HorizontalDivider(color = Divider, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(16.dp))

            // ── Edit Profile Card ─────────────────────────────────────────────
            Card(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(BgCard)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("Profile Info", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        TextButton(onClick = { editMode = !editMode }) {
                            Text(if (editMode) "Cancel" else "Edit", color = Green, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { if (editMode) displayName = it },
                        label = { Text("Display Name", color = TextSec) },
                        enabled = editMode,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Green, unfocusedBorderColor = Divider,
                            focusedTextColor = TextPrim, unfocusedTextColor = TextPrim,
                            disabledTextColor = TextSec, disabledBorderColor = Divider, cursorColor = Green
                        )
                    )
                    if (editMode) {
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.updateProfile(displayName) },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Green),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Save Changes", color = Color.Black, fontWeight = FontWeight.Bold) }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Menu Items ────────────────────────────────────────────────────
            Card(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(BgCard)
            ) {
                Column(Modifier.padding(8.dp)) {
                    ProfileMenuItem(Icons.Default.FavoriteBorder, "Liked Songs", "Your saved songs") {
                        navController.navigate(Screen.Library.route)
                    }
                    HorizontalDivider(color = Divider, modifier = Modifier.padding(horizontal = 8.dp))
                    ProfileMenuItem(Icons.Default.QueueMusic, "My Playlists", "Manage your playlists") {
                        navController.navigate(Screen.Library.route)
                    }
                    HorizontalDivider(color = Divider, modifier = Modifier.padding(horizontal = 8.dp))
                    ProfileMenuItem(Icons.Default.Explore, "Explore Music", "Discover new songs") {
                        navController.navigate(Screen.Explore.route)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Log Out ────────────────────────────────────────────────────────
            Button(
                onClick = {
                    authViewModel.logout()
                    navController.navigate(Graph.Auth.route) { popUpTo(0) { inclusive = true } }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RedAcc.copy(0.15f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Logout, null, tint = RedAcc)
                Spacer(Modifier.width(8.dp))
                Text("Log Out", color = RedAcc, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ProfileMenuItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(GreenDim), Alignment.Center) {
            Icon(icon, null, tint = Green, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrim, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = TextSec, fontSize = 12.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = TextSec, modifier = Modifier.size(20.dp))
    }
}
