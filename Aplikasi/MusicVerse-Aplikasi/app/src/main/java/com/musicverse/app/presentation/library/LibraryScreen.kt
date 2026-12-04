package com.musicverse.app.presentation.library

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.musicverse.app.domain.repository.*
import com.musicverse.app.navigation.Screen
import com.musicverse.app.ui.components.BottomNavigationBar

private val BgDeep   = Color(0xFF121212)
private val BgCard   = Color(0xFF181818)
private val BgCard2  = Color(0xFF282828)
private val Green    = Color(0xFF1DB954)
private val GreenDim = Color(0xFF1DB95420)
private val RedAcc   = Color(0xFFE53935)
private val TextPrim = Color(0xFFFFFFFF)
private val TextSec  = Color(0xFFB3B3B3)
private val Divider  = Color(0xFF282828)

@Composable
fun LibraryScreen(
    navController: NavController,
    viewModel: LibraryViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val action by viewModel.action.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(action) {
        when (action) {
            is LibraryAction.Success -> { Toast.makeText(context, "Done!", Toast.LENGTH_SHORT).show(); viewModel.resetAction() }
            is LibraryAction.Error -> { Toast.makeText(context, (action as LibraryAction.Error).message, Toast.LENGTH_LONG).show(); viewModel.resetAction() }
            else -> {}
        }
    }

    Scaffold(
        containerColor = BgDeep,
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = Green, contentColor = Color.Black
                ) { Icon(Icons.Default.Add, null) }
            }
        },
        bottomBar = {
            BottomNavigationBar(
                currentRoute = Screen.Library.route,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true; restoreState = true
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().background(BgDeep).padding(padding)) {
            // Header
            Column(Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                Text("Your Library", color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
                Text("Your playlists and saved songs", color = TextSec, fontSize = 14.sp)
            }

            // Tabs
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Playlists", "Liked Songs").forEachIndexed { i, label ->
                    val active = selectedTab == i
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                            .background(if (active) GreenDim else BgCard)
                            .border(1.dp, if (active) Green else Color.Transparent, RoundedCornerShape(10.dp))
                            .clickable { selectedTab = i }
                            .padding(vertical = 10.dp),
                        Alignment.Center
                    ) { Text(label, color = if (active) Green else TextSec, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp) }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = Green) }
            } else if (selectedTab == 0) {
                // PLAYLISTS
                if (uiState.playlists.isEmpty()) {
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                            Icon(Icons.Default.LibraryMusic, null, tint = TextSec, modifier = Modifier.size(56.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("No playlists yet", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Create your first playlist to organize your music.", color = TextSec, textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontSize = 14.sp)
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = { showCreateDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = Green), shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Default.Add, null, tint = Color.Black)
                                Spacer(Modifier.width(8.dp))
                                Text("Create Playlist", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(uiState.playlists) { playlist ->
                            PlaylistCard(
                                playlist = playlist,
                                onDelete = { viewModel.deletePlaylist(playlist.id) },
                                onClick = { navController.navigate(Screen.PlaylistDetail.createRoute(playlist.id)) }
                            )
                        }
                    }
                }
            } else {
                // LIKED SONGS
                if (uiState.favoriteSongs.isEmpty()) {
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                            Icon(Icons.Default.FavoriteBorder, null, tint = TextSec, modifier = Modifier.size(56.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("No liked songs yet", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Tap the heart icon on any song to save it here.", color = TextSec, textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontSize = 14.sp)
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = { navController.navigate(Screen.Explore.route) }, colors = ButtonDefaults.buttonColors(containerColor = Green), shape = RoundedCornerShape(12.dp)) {
                                Text("Explore Music", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            // Liked songs header card
                            Card(
                                Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF4C1D95))
                            ) {
                                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF7C3AED)), Alignment.Center) {
                                        Icon(Icons.Default.Favorite, null, tint = Color.White, modifier = Modifier.size(32.dp))
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column {
                                        Text("Liked Songs", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                                        Text("${uiState.favoriteSongs.size} songs", color = Color.White.copy(0.7f), fontSize = 13.sp)
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                        itemsIndexed(uiState.favoriteSongs) { idx, song ->
                            Card(
                                Modifier.fillMaxWidth().clickable { navController.navigate(Screen.Player.createRoute(song.id)) },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(BgCard)
                            ) {
                                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${idx + 1}", color = TextSec, modifier = Modifier.width(24.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(BgCard2)) {
                                        if (song.cover_url != null) AsyncImage(model = song.cover_url, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                        else Box(Modifier.fillMaxSize(), Alignment.Center) { Icon(Icons.Default.MusicNote, null, tint = Green, modifier = Modifier.size(22.dp)) }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(song.title, color = TextPrim, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${song.genre ?: "—"} • ${song.duration_seconds?.let { "${it / 60}:${"%02d".format(it % 60)}" } ?: "--:--"}", color = TextSec, fontSize = 12.sp)
                                    }
                                    // Interactive unlike button
                                    IconButton(
                                        onClick = { viewModel.unfavoriteSong(song.id) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Favorite,
                                            null,
                                            tint = RedAcc,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreatePlaylistDialog(onCreate = { title, desc -> viewModel.createPlaylist(title, desc) }, onDismiss = { showCreateDialog = false })
    }
}

@Composable
private fun PlaylistCard(playlist: PlaylistDto, onDelete: () -> Unit, onClick: () -> Unit) {
    var showMenu by remember { mutableStateOf(false) }
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(BgCard)
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)).background(BgCard2)) {
                if (playlist.cover_url != null) {
                    AsyncImage(model = playlist.cover_url, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Icon(Icons.Default.QueueMusic, null, tint = Green, modifier = Modifier.size(28.dp))
                    }
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(playlist.title, color = TextPrim, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(playlist.description?.takeIf { it.isNotBlank() } ?: "Playlist", color = TextSec, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box {
                IconButton(onClick = { showMenu = true }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.MoreVert, null, tint = TextSec, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }, modifier = Modifier.background(BgCard2)) {
                    DropdownMenuItem(
                        text = { Text("Delete Playlist", color = RedAcc) },
                        onClick = { showMenu = false; onDelete() },
                        leadingIcon = { Icon(Icons.Default.Delete, null, tint = RedAcc) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CreatePlaylistDialog(onCreate: (String, String?) -> Unit, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgCard2,
        title = { Text("New Playlist", color = TextPrim, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Playlist Name *", color = TextSec) }, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Green, unfocusedBorderColor = Divider, focusedTextColor = TextPrim, unfocusedTextColor = TextPrim, cursorColor = Green)
                )
                OutlinedTextField(
                    value = description, onValueChange = { description = it },
                    label = { Text("Description (optional)", color = TextSec) }, maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Green, unfocusedBorderColor = Divider, focusedTextColor = TextPrim, unfocusedTextColor = TextPrim, cursorColor = Green)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) { onCreate(title, description.ifBlank { null }); onDismiss() } },
                colors = ButtonDefaults.buttonColors(containerColor = Green)
            ) { Text("Create", color = Color.Black, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSec) } }
    )
}
