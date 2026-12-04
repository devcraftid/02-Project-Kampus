package com.musicverse.app.presentation.artist

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.musicverse.app.domain.repository.*
import com.musicverse.app.navigation.Graph
import com.musicverse.app.presentation.auth.AuthViewModel
import java.util.Calendar

// ── Time-based Greeting ──────────────────────────────────────────────────
private fun getGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11  -> "Good morning"
        in 12..14 -> "Good afternoon"
        in 15..17 -> "Good afternoon"
        in 18..21 -> "Good evening"
        else       -> "Good night"
    }
}

// ── Design Tokens ─────────────────────────────────────────────────────────
private val BgDeep    = Color(0xFF121212)
private val BgCard    = Color(0xFF181818)
private val BgCard2   = Color(0xFF282828)
private val Green     = Color(0xFF1DB954)
private val GreenDim  = Color(0xFF1DB95420)
private val RedAcc    = Color(0xFFE53935)
private val OrangeAcc = Color(0xFFFF9800)
private val BlueAcc   = Color(0xFF448AFF)
private val TextPrim  = Color(0xFFFFFFFF)
private val TextSec   = Color(0xFFB3B3B3)
private val Divider   = Color(0xFF282828)

// ── Bottom Nav Items ──────────────────────────────────────────────────────
private data class ArtistNavItem(val label: String, val icon: ImageVector, val tab: Int)
private val navItems = listOf(
    ArtistNavItem("Dashboard",  Icons.Default.Dashboard,     0),
    ArtistNavItem("Analytics",  Icons.Default.BarChart,      1),
    ArtistNavItem("Catalog",    Icons.Default.LibraryMusic,  2),
    ArtistNavItem("Settings",   Icons.Default.Settings,      3)
)

// ═════════════════════════════════════════════════════════════════════════════
// ARTIST DASHBOARD SCREEN — Root
// ═════════════════════════════════════════════════════════════════════════════
@Composable
fun ArtistDashboardScreen(
    navController: NavController,
    authViewModel: AuthViewModel = hiltViewModel(),
    artistViewModel: ArtistViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showUploadSheet by remember { mutableStateOf(false) }

    val dashState by artistViewModel.dashboardState.collectAsState()
    val actionState by artistViewModel.actionState.collectAsState()

    // Handle action feedback
    LaunchedEffect(actionState) {
        when (actionState) {
            is ActionState.Success -> {
                Toast.makeText(context, "Done!", Toast.LENGTH_SHORT).show()
                artistViewModel.resetActionState()
            }
            is ActionState.Error -> {
                Toast.makeText(context, (actionState as ActionState.Error).message, Toast.LENGTH_LONG).show()
                artistViewModel.resetActionState()
            }
            else -> {}
        }
    }

    Box(Modifier.fillMaxSize().background(BgDeep)) {
        Column(Modifier.fillMaxSize()) {
            // ── Top Bar ──────────────────────────────────────────────────
            ArtistTopBar(
                title = when (selectedTab) {
                    0 -> "MusicVerse"
                    1 -> "Analytics"
                    2 -> "Song Catalog"
                    3 -> "Settings"
                    else -> "MusicVerse"
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Graph.Auth.route) { popUpTo(0) { inclusive = true } }
                },
                onRefresh = { artistViewModel.loadDashboard() }
            )

            // ── Content ───────────────────────────────────────────────────
            Box(Modifier.weight(1f)) {
                AnimatedContent(targetState = dashState, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "artist_content") { state ->
                    when (state) {
                        is ArtistDashboardState.Loading -> LoadingView()
                        is ArtistDashboardState.Error   -> ErrorView(state.message) { artistViewModel.loadDashboard() }
                        is ArtistDashboardState.Success -> {
                            when (selectedTab) {
                                0 -> ArtistHomeTab(state, onUpload = { showUploadSheet = true })
                                1 -> ArtistAnalyticsTab(state.stats, state.songs)
                                2 -> ArtistCatalogTab(
                                    songs = state.songs,
                                    albums = state.albums,
                                    onDeleteSong = { artistViewModel.deleteSong(it) },
                                    onCreateAlbum = { title, date -> artistViewModel.createAlbum(title, date) },
                                    onDeleteAlbum = { artistViewModel.deleteAlbum(it) }
                                )
                                3 -> ArtistSettingsTab(
                                    profile = state.profile,
                                    onUpdate = { name, bio -> artistViewModel.updateProfile(name, bio) },
                                    onUpdateAvatar = { bytes, name -> artistViewModel.updateAvatar(bytes, name) },
                                    onLogout = {
                                        authViewModel.logout()
                                        navController.navigate(Graph.Auth.route) { popUpTo(0) { inclusive = true } }
                                    },
                                    onSwitchToUser = {
                                        navController.navigate(Graph.User.route)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // ── Bottom Navigation ─────────────────────────────────────────
            ArtistBottomNav(selectedTab = selectedTab, onSelect = { selectedTab = it })
        }

        // ── FAB ───────────────────────────────────────────────────────────
        if (selectedTab == 2) {
            FloatingActionButton(
                onClick = { showUploadSheet = true },
                containerColor = Green,
                contentColor = Color.Black,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 88.dp)
            ) { Icon(Icons.Default.Add, null) }
        }
    }

    // ── Upload Bottom Sheet ───────────────────────────────────────────────
    if (showUploadSheet) {
        UploadSongBottomSheet(
            viewModel = artistViewModel,
            onDismiss = { showUploadSheet = false }
        )
    }
}

// ── Top Bar ───────────────────────────────────────────────────────────────
@Composable
private fun ArtistTopBar(title: String, onLogout: () -> Unit, onRefresh: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(BgDeep).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Green, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, modifier = Modifier.weight(1f))
        IconButton(onClick = onRefresh) { Icon(Icons.Default.Refresh, null, tint = TextSec) }
        IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, null, tint = RedAcc) }
    }
    HorizontalDivider(color = Divider, thickness = 1.dp)
}

// ── Bottom Nav ────────────────────────────────────────────────────────────
@Composable
private fun ArtistBottomNav(selectedTab: Int, onSelect: (Int) -> Unit) {
    HorizontalDivider(color = Divider, thickness = 1.dp)
    Row(
        Modifier.fillMaxWidth().background(BgDeep).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        navItems.forEach { item ->
            val active = item.tab == selectedTab
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(item.tab) }
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Icon(item.icon, null, tint = if (active) Green else TextSec, modifier = Modifier.size(22.dp))
                Spacer(Modifier.height(2.dp))
                Text(item.label, color = if (active) Green else TextSec, fontSize = 10.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

// ── Loading / Error Views ─────────────────────────────────────────────────
@Composable
private fun LoadingView() {
    Box(Modifier.fillMaxSize(), Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Green)
            Spacer(Modifier.height(12.dp))
            Text("Loading your studio...", color = TextSec)
        }
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize(), Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Icon(Icons.Default.ErrorOutline, null, tint = RedAcc, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(12.dp))
            Text(message, color = TextSec, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = Green)) {
                Text("Retry", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// TAB 0 — Artist Home (Dashboard)
// ═════════════════════════════════════════════════════════════════════════════
@Composable
private fun ArtistHomeTab(state: ArtistDashboardState.Success, onUpload: () -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().background(BgDeep),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // ── Greeting ──────────────────────────────────────────────────────
        item {
            Box(
                Modifier.fillMaxWidth().background(
                    Brush.verticalGradient(listOf(Color(0xFF0D2B1A), BgDeep))
                ).padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Column {
                    Text("ARTIST DASHBOARD", color = Green, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("${getGreeting()}, ${state.profile.display_name ?: "Artist"}.", color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
                }
            }
        }

        // ── Quick Stats Row ────────────────────────────────────────────────
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ArtistStatCard("Total Streams", state.stats.totalStreams.toString(), "Real-time", Green, Icons.Default.PlayArrow, Modifier.weight(1f))
                ArtistStatCard("Followers", state.stats.totalFollowers.toString(), "Monthly", BlueAcc, Icons.Default.Group, Modifier.weight(1f))
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ArtistStatCard("Published Songs", state.stats.publishedSongs.toString(), "Catalogue", OrangeAcc, Icons.Default.Album, Modifier.weight(1f))
                ArtistStatCard("Total Songs", state.stats.totalSongs.toString(), "All status", TextSec, Icons.Default.LibraryMusic, Modifier.weight(1f))
            }
        }

        // ── Upload CTA ────────────────────────────────────────────────────
        item {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onUpload,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Add, null, tint = Color.Black)
                Spacer(Modifier.width(8.dp))
                Text("Upload New Song", color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }
        }

        // ── Your Songs (preview) ──────────────────────────────────────────
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Your Songs", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("View All", color = Green, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (state.songs.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(40.dp), Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.MusicNote, null, tint = TextSec, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("No songs uploaded yet.", color = TextSec)
                    }
                }
            }
        } else {
            itemsIndexed(state.songs.take(4)) { index, song ->
                SongRowItem(index + 1, song, showActions = false, onDelete = {})
            }
        }

        // ── Performance Placeholder ────────────────────────────────────────
        item {
            Text("Performance", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp))
        }
        if (state.stats.totalStreams == 0L) {
            item {
                Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BgCard)
                ) {
                    Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.BarChart, null, tint = Green, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("No Data Yet", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Start uploading to see your growth and audience insights.", color = TextSec, textAlign = TextAlign.Center, fontSize = 13.sp)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onUpload, colors = ButtonDefaults.buttonColors(containerColor = Green), shape = RoundedCornerShape(10.dp)) {
                            Text("Explore Insights", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArtistStatCard(
    title: String, value: String, badge: String,
    color: Color, icon: ImageVector, modifier: Modifier = Modifier
) {
    Card(modifier, shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = BgCard)) {
        Column(Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
                Box(
                    Modifier.clip(RoundedCornerShape(6.dp)).background(color.copy(0.15f)).padding(horizontal = 6.dp, vertical = 2.dp)
                ) { Text(badge, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(10.dp))
            Text(value, color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            Text(title, color = TextSec, fontSize = 12.sp)
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// TAB 1 — Analytics
// ═════════════════════════════════════════════════════════════════════════════
@Composable
private fun ArtistAnalyticsTab(stats: ArtistStats, songs: List<ArtistSongDto>) {
    val topSongs = songs.sortedByDescending { it.stream_count ?: 0 }.take(5)

    LazyColumn(
        Modifier.fillMaxSize().background(BgDeep),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                Text("ANALYTICS", color = Green, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                Text("Growth & Audience", color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            }
        }

        // Overview cards
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(BgCard)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("TOTAL STREAMS", color = TextSec, fontSize = 10.sp, letterSpacing = 1.sp)
                        Text(stats.totalStreams.toString(), color = Green, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
                        Text("All-time", color = TextSec, fontSize = 12.sp)
                    }
                }
                Card(Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(BgCard)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("FOLLOWERS", color = TextSec, fontSize = 10.sp, letterSpacing = 1.sp)
                        Text(stats.totalFollowers.toString(), color = BlueAcc, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
                        Text("Total", color = TextSec, fontSize = 12.sp)
                    }
                }
            }
        }

        // Song performance
        item {
            Spacer(Modifier.height(16.dp))
            Text("TOP SONGS BY STREAMS", color = TextSec, fontSize = 11.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        }

        if (topSongs.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(40.dp), Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.BarChart, null, tint = TextSec, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("No analytics data yet.", color = TextSec)
                        Text("Upload songs to track performance.", color = TextSec, fontSize = 12.sp)
                    }
                }
            }
        } else {
            itemsIndexed(topSongs) { idx, song ->
                Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(BgCard)
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("#${idx + 1}", color = Green, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, modifier = Modifier.width(32.dp))
                        Box(Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)).background(BgCard2), Alignment.Center) {
                            Icon(Icons.Default.MusicNote, null, tint = Green, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(song.title, color = TextPrim, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(song.genre ?: "Unknown genre", color = TextSec, fontSize = 12.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${song.stream_count ?: 0}", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("streams", color = TextSec, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Status breakdown
        item {
            Spacer(Modifier.height(16.dp))
            Text("CATALOGUE STATUS", color = TextSec, fontSize = 11.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        }
        item {
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(BgCard)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatusRow("Published (Approved)", songs.count { it.status == "approved" }, Green, songs.size)
                    StatusRow("Pending Review",       songs.count { (it.status ?: "pending") == "pending" }, OrangeAcc, songs.size)
                    StatusRow("Rejected",             songs.count { it.status == "rejected" }, RedAcc, songs.size)
                }
            }
        }
    }
}

@Composable
private fun StatusRow(label: String, count: Int, color: Color, total: Int) {
    val fraction = if (total == 0) 0f else count.toFloat() / total
    Column {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text(label, color = TextPrim, fontSize = 13.sp)
            Text(count.toString(), color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(BgCard2)) {
            Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(color))
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// TAB 2 — Catalog (Songs + Albums)
// ═════════════════════════════════════════════════════════════════════════════
@Composable
private fun ArtistCatalogTab(
    songs: List<ArtistSongDto>,
    albums: List<ArtistAlbumDto>,
    onDeleteSong: (String) -> Unit,
    onCreateAlbum: (String, String?) -> Unit,
    onDeleteAlbum: (String) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var showAlbumDialog by remember { mutableStateOf(false) }

    val filteredSongs = songs.filter { searchQuery.isBlank() || it.title.contains(searchQuery, true) }

    Column(Modifier.fillMaxSize().background(BgDeep)) {
        // Header
        Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text("SYSTEM OVERSIGHT", color = Green, fontSize = 11.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
            Text("Song Management", color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            Text("Review, edit, and organize your music library.", color = TextSec, fontSize = 13.sp)
        }

        // Sub-tabs
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("My Songs", "Albums").forEachIndexed { i, label ->
                val sel = tab == i
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if (sel) GreenDim else BgCard).clickable { tab = i }.padding(vertical = 10.dp),
                    Alignment.Center
                ) { Text(label, color = if (sel) Green else TextSec, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal) }
            }
        }
        Spacer(Modifier.height(8.dp))

        if (tab == 0) {
            // Songs
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search songs...", color = TextSec) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = TextSec) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BgCard, unfocusedContainerColor = BgCard,
                    focusedBorderColor = Green, unfocusedBorderColor = Divider,
                    focusedTextColor = TextPrim, unfocusedTextColor = TextPrim, cursorColor = Green
                ),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            // Stats row
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniStatCard("Total Tracks", songs.size.toString(), Modifier.weight(1f))
                MiniStatCard("Total Streams", songs.sumOf { it.stream_count ?: 0 }.toString(), Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            // Song list
            LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (filteredSongs.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(40.dp), Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.MusicOff, null, tint = TextSec, modifier = Modifier.size(40.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("No songs found.", color = TextSec)
                            }
                        }
                    }
                } else {
                    itemsIndexed(filteredSongs) { idx, song ->
                        SongRowItem(idx + 1, song, showActions = true, onDelete = { onDeleteSong(song.id) })
                    }
                }
            }
        } else {
            // Albums
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("${albums.size} albums", color = TextSec, fontSize = 13.sp)
                Button(
                    onClick = { showAlbumDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Green),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Add, null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New Album", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (albums.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(40.dp), Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Album, null, tint = TextSec, modifier = Modifier.size(40.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("No albums yet.", color = TextSec)
                            }
                        }
                    }
                } else {
                    items(albums) { album ->
                        AlbumCard(album = album, onDelete = { onDeleteAlbum(album.id) })
                    }
                }
            }
        }
    }

    if (showAlbumDialog) {
        CreateAlbumDialog(onCreate = { title, date -> onCreateAlbum(title, date) }, onDismiss = { showAlbumDialog = false })
    }
}

@Composable
private fun MiniStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(BgCard)) {
        Column(Modifier.padding(12.dp)) {
            Text(label, color = TextSec, fontSize = 11.sp)
            Text(value, color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
        }
    }
}

@Composable
private fun SongRowItem(num: Int, song: ArtistSongDto, showActions: Boolean, onDelete: () -> Unit) {
    var showMenu by remember { mutableStateOf(false) }
    val statusColor = when (song.status) {
        "approved" -> Green; "rejected" -> RedAcc; else -> OrangeAcc
    }
    val statusLabel = when (song.status) {
        "approved" -> "LIVE"; "rejected" -> "REJECTED"; else -> "DRAFT"
    }

    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(BgCard)
    ) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (num < 10) "0$num" else "$num", color = TextSec, fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp), fontSize = 13.sp)
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)).background(BgCard2), Alignment.Center) {
                Icon(Icons.Default.MusicNote, null, tint = Green, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(song.title, color = TextPrim, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${song.genre ?: "—"} • ${song.duration_seconds?.let { "${it / 60}:${"%02d".format(it % 60)}" } ?: "—"}", color = TextSec, fontSize = 12.sp)
            }
            Box(
                Modifier.clip(RoundedCornerShape(6.dp)).background(statusColor.copy(0.18f)).padding(horizontal = 8.dp, vertical = 4.dp)
            ) { Text(statusLabel, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold) }

            if (showActions) {
                Box {
                    IconButton(onClick = { showMenu = true }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.MoreVert, null, tint = TextSec, modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier.background(BgCard2)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Delete Song", color = RedAcc) },
                            onClick = { showMenu = false; onDelete() },
                            leadingIcon = { Icon(Icons.Default.Delete, null, tint = RedAcc) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlbumCard(album: ArtistAlbumDto, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(BgCard)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(50.dp).clip(RoundedCornerShape(10.dp)).background(BgCard2), Alignment.Center) {
                Icon(Icons.Default.Album, null, tint = OrangeAcc, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(album.title, color = TextPrim, fontWeight = FontWeight.Bold)
                Text(album.release_date ?: "No release date", color = TextSec, fontSize = 12.sp)
            }
            IconButton(onClick = onDelete, modifier = Modifier.background(RedAcc.copy(0.12f), RoundedCornerShape(8.dp))) {
                Icon(Icons.Default.Delete, null, tint = RedAcc, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun CreateAlbumDialog(onCreate: (String, String?) -> Unit, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var releaseDate by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgCard2,
        title = { Text("New Album", color = TextPrim, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Album Title", color = TextSec) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Green, unfocusedBorderColor = Divider,
                        focusedTextColor = TextPrim, unfocusedTextColor = TextPrim, cursorColor = Green
                    )
                )
                OutlinedTextField(
                    value = releaseDate,
                    onValueChange = { releaseDate = it },
                    label = { Text("Release Date (YYYY-MM-DD, optional)", color = TextSec) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Green, unfocusedBorderColor = Divider,
                        focusedTextColor = TextPrim, unfocusedTextColor = TextPrim, cursorColor = Green
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) { onCreate(title, releaseDate.ifBlank { null }); onDismiss() } },
                colors = ButtonDefaults.buttonColors(containerColor = Green)
            ) { Text("Create", color = Color.Black, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSec) } }
    )
}

// ═════════════════════════════════════════════════════════════════════════════
// TAB 3 — Settings
// ═════════════════════════════════════════════════════════════════════════════
@Composable
private fun ArtistSettingsTab(
    profile: ArtistProfileDto,
    onUpdate: (String, String?) -> Unit,
    onUpdateAvatar: (ByteArray, String) -> Unit,
    onLogout: () -> Unit,
    onSwitchToUser: () -> Unit
) {
    val context = LocalContext.current
    var displayName by remember { mutableStateOf(profile.display_name ?: "") }
    var bio by remember { mutableStateOf(profile.bio ?: "") }
    var editMode by remember { mutableStateOf(false) }
    var avatarUri by remember { mutableStateOf<Uri?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        avatarUri = uri
        uri?.let {
            val bytes = context.contentResolver.openInputStream(it)?.use { s -> s.readBytes() }
            val fileName = "avatar_${System.currentTimeMillis()}.jpg"
            if (bytes != null) onUpdateAvatar(bytes, fileName)
        }
    }

    LazyColumn(
        Modifier.fillMaxSize().background(BgDeep),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                Text("SETTINGS", color = Green, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                Text("Artist Profile", color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            }
        }

        // Avatar
        item {
            Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), Alignment.Center) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        Modifier.size(96.dp).clip(CircleShape).background(GreenDim).border(2.dp, Green, CircleShape),
                        Alignment.Center
                    ) {
                        if (avatarUri != null) {
                            coil.compose.AsyncImage(
                                model = avatarUri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        } else if (profile.avatar_url != null) {
                            coil.compose.AsyncImage(
                                model = profile.avatar_url,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        } else {
                            Text(
                                (profile.display_name ?: "A").take(1).uppercase(),
                                color = Green,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 36.sp
                            )
                        }
                    }
                    // Camera button
                    Box(
                        Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Green)
                            .clickable { avatarPicker.launch("image/*") },
                        Alignment.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
        item {
            Text(profile.email, color = TextSec, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp))
        }
        if (profile.is_verified == true) {
            item {
                Row(Modifier.fillMaxWidth(), Arrangement.Center, Alignment.CenterVertically) {
                    Icon(Icons.Default.Verified, null, tint = BlueAcc, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Verified Artist", color = BlueAcc, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }

        // Edit form
        item {
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(BgCard)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("Profile Info", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        TextButton(onClick = { editMode = !editMode }) {
                            Text(if (editMode) "Cancel" else "Edit", color = Green, fontWeight = FontWeight.Bold)
                        }
                    }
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
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { if (editMode) bio = it },
                        label = { Text("Bio", color = TextSec) },
                        enabled = editMode,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Green, unfocusedBorderColor = Divider,
                            focusedTextColor = TextPrim, unfocusedTextColor = TextPrim,
                            disabledTextColor = TextSec, disabledBorderColor = Divider, cursorColor = Green
                        )
                    )
                    if (editMode) {
                        Button(
                            onClick = { onUpdate(displayName, bio.ifBlank { null }); editMode = false },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Green),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Save Changes", color = Color.Black, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }

        // Stats summary
        item { Spacer(Modifier.height(16.dp)) }
        item {
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(BgCard)) {
                Column(Modifier.padding(18.dp)) {
                    Text("Account Stats", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(12.dp))
                    SettingRow("Role", "Artist")
                    SettingRow("Total Followers", profile.total_followers?.toString() ?: "0")
                    SettingRow("Total Streams", profile.total_streams?.toString() ?: "0")
                    SettingRow("Verification Status", if (profile.is_verified == true) "✓ Verified" else "Not Verified")
                }
            }
        }

        // Switch to User Mode
        item { Spacer(Modifier.height(16.dp)) }
        item {
            Button(
                onClick = onSwitchToUser,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BgCard),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Person, null, tint = TextPrim)
                Spacer(Modifier.width(8.dp))
                Text("Switch to User Mode", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        // Logout
        item { Spacer(Modifier.height(16.dp)) }
        item {
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RedAcc.copy(0.15f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Logout, null, tint = RedAcc)
                Spacer(Modifier.width(8.dp))
                Text("Log Out", color = RedAcc, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun SettingRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), Arrangement.SpaceBetween) {
        Text(label, color = TextSec, fontSize = 14.sp)
        Text(value, color = TextPrim, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
    HorizontalDivider(color = Divider, thickness = 0.5.dp)
}

// ═════════════════════════════════════════════════════════════════════════════
// UPLOAD SONG BOTTOM SHEET
// ═════════════════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadSongBottomSheet(viewModel: ArtistViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("") }
    var audioUri by remember { mutableStateOf<Uri?>(null) }
    var coverUri by remember { mutableStateOf<Uri?>(null) }
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    val uploadState by viewModel.uploadState.collectAsState()

    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> audioUri = uri }
    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> coverUri = uri }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> videoUri = uri }

    LaunchedEffect(uploadState) {
        when (uploadState) {
            is UploadState.Success -> {
                Toast.makeText(context, "Song uploaded successfully!", Toast.LENGTH_LONG).show()
                viewModel.resetUploadState()
                onDismiss()
            }
            is UploadState.Error -> {
                Toast.makeText(context, (uploadState as UploadState.Error).message, Toast.LENGTH_LONG).show()
                viewModel.resetUploadState()
            }
            else -> {}
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = BgCard2,
        dragHandle = { Box(Modifier.padding(vertical = 12.dp).width(40.dp).height(4.dp).clip(CircleShape).background(Divider)) }
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Upload New Song", color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Text("Fill in the details and select your audio file.", color = TextSec, fontSize = 13.sp)

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Song Title *", color = TextSec) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Green, unfocusedBorderColor = Divider,
                    focusedTextColor = TextPrim, unfocusedTextColor = TextPrim, cursorColor = Green
                )
            )

            OutlinedTextField(
                value = genre,
                onValueChange = { genre = it },
                label = { Text("Genre (optional)", color = TextSec) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Green, unfocusedBorderColor = Divider,
                    focusedTextColor = TextPrim, unfocusedTextColor = TextPrim, cursorColor = Green
                )
            )

            // Audio picker
            Button(
                onClick = { audioPicker.launch("audio/*") },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (audioUri != null) GreenDim else BgCard),
                border = BorderStroke(1.dp, if (audioUri != null) Green else Divider)
            ) {
                Icon(Icons.Default.AudioFile, null, tint = if (audioUri != null) Green else TextSec)
                Spacer(Modifier.width(8.dp))
                Text(if (audioUri != null) "✓ Audio Selected" else "Select Audio File (MP3) *", color = if (audioUri != null) Green else TextSec, fontWeight = FontWeight.Medium)
            }

            // Video picker (optional — for lyrics background)
            Button(
                onClick = { videoPicker.launch("video/*") },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (videoUri != null) GreenDim else BgCard),
                border = BorderStroke(1.dp, if (videoUri != null) Green else Divider)
            ) {
                Icon(Icons.Default.VideoFile, null, tint = if (videoUri != null) Green else TextSec)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (videoUri != null) "✓ Video Dipilih" else "Pilih Video Latar Lirik (MP4, Opsional)",
                    color = if (videoUri != null) Green else TextSec,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }

            // Cover picker
            Button(
                onClick = { coverPicker.launch("image/*") },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (coverUri != null) GreenDim else BgCard),
                border = BorderStroke(1.dp, if (coverUri != null) Green else Divider)
            ) {
                Icon(Icons.Default.Image, null, tint = if (coverUri != null) Green else TextSec)
                Spacer(Modifier.width(8.dp))
                Text(if (coverUri != null) "✓ Cover Image Selected" else "Select Cover Image (Optional)", color = if (coverUri != null) Green else TextSec, fontWeight = FontWeight.Medium)
            }

            // Upload button
            if (uploadState is UploadState.Loading) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Green)
                    Spacer(Modifier.height(8.dp))
                    Text("Uploading to Supabase...", color = TextSec)
                }
            } else {
                Button(
                    onClick = {
                        val contentResolver = context.contentResolver
                        val audioBytes = audioUri?.let { contentResolver.openInputStream(it)?.use { s -> s.readBytes() } }
                        val coverBytes = coverUri?.let { contentResolver.openInputStream(it)?.use { s -> s.readBytes() } }
                        val videoBytes = videoUri?.let { contentResolver.openInputStream(it)?.use { s -> s.readBytes() } }
                        val audioFileName = audioUri?.lastPathSegment ?: "audio_${System.currentTimeMillis()}.mp3"
                        val coverFileName = coverUri?.lastPathSegment ?: "cover_${System.currentTimeMillis()}.jpg"
                        val videoFileName = videoUri?.lastPathSegment ?: "video_${System.currentTimeMillis()}.mp4"
                        viewModel.uploadSong(
                            title = title,
                            genre = genre.ifBlank { null },
                            durationSeconds = null,
                            audioBytes = audioBytes,
                            audioFileName = audioFileName,
                            coverBytes = coverBytes,
                            coverFileName = coverFileName,
                            videoBytes = videoBytes,
                            videoFileName = if (videoUri != null) videoFileName else null
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Green)
                ) {
                    Icon(Icons.Default.CloudUpload, null, tint = Color.Black)
                    Spacer(Modifier.width(8.dp))
                    Text("Upload Song", color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
            }
        }
    }
}
