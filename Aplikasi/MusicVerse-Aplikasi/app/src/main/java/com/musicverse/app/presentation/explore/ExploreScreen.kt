package com.musicverse.app.presentation.explore

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.musicverse.app.navigation.Screen
import com.musicverse.app.ui.components.BottomNavigationBar

// ── Design Tokens ─────────────────────────────────────────────────────────
private val BgDeep   = Color(0xFF121212)
private val BgCard   = Color(0xFF181818)
private val BgCard2  = Color(0xFF282828)
private val Green    = Color(0xFF1DB954)
private val TextPrim = Color(0xFFFFFFFF)
private val TextSec  = Color(0xFFB3B3B3)
private val Divider  = Color(0xFF282828)

private data class GenreItem(val name: String, val color: Color, val icon: String)
private val genres = listOf(
    GenreItem("Pop",        Color(0xFF4C51F7), "🎤"),
    GenreItem("Rock",       Color(0xFFE13300), "🎸"),
    GenreItem("Hip-Hop",    Color(0xFF1E3264), "🎧"),
    GenreItem("Jazz",       Color(0xFFE88124), "🎷"),
    GenreItem("Electronic", Color(0xFF006450), "🎛️"),
    GenreItem("Latin",      Color(0xFF8C1932), "💃"),
    GenreItem("Chill",      Color(0xFF477D95), "🌊"),
    GenreItem("Country",    Color(0xFFE1118C), "🤠"),
    GenreItem("R&B",        Color(0xFF7B2D8B), "🎵"),
    GenreItem("Classical",  Color(0xFF5A4E44), "🎻")
)

@Composable
fun ExploreScreen(
    navController: NavController,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedGenre by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = BgDeep,
        bottomBar = {
            BottomNavigationBar(
                currentRoute = Screen.Explore.route,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true; restoreState = true
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().background(BgDeep).padding(padding),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // Header
            item {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                    Text("Explore", color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
                    Text("Discover new music by genre", color = TextSec, fontSize = 14.sp)
                }
            }

            // Selected genre results
            if (selectedGenre != null) {
                item {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        Arrangement.SpaceBetween, Alignment.CenterVertically
                    ) {
                        Text("$selectedGenre songs", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        TextButton(onClick = { selectedGenre = null; viewModel.searchByGenre("__clear__") }) {
                            Text("Clear", color = Green, fontSize = 13.sp)
                        }
                    }
                }
                if (uiState.isLoading) {
                    item { Box(Modifier.fillMaxWidth().padding(40.dp), Alignment.Center) { CircularProgressIndicator(color = Green) } }
                } else if (uiState.results.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(40.dp), Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.MusicOff, null, tint = TextSec, modifier = Modifier.size(40.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("No $selectedGenre songs found yet.", color = TextSec, fontSize = 14.sp)
                            }
                        }
                    }
                } else {
                    items(uiState.results) { song ->
                        Card(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable {
                                navController.navigate(Screen.Player.createRoute(song.id))
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(BgCard)
                        ) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(BgCard2)) {
                                    if (song.cover_url != null) {
                                        AsyncImage(model = song.cover_url, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                    } else {
                                        Box(Modifier.fillMaxSize(), Alignment.Center) {
                                            Icon(Icons.Default.MusicNote, null, tint = Green, modifier = Modifier.size(22.dp))
                                        }
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(song.title, color = TextPrim, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${song.genre ?: "—"} • ${song.stream_count ?: 0} plays", color = TextSec, fontSize = 12.sp)
                                }
                                Icon(Icons.Default.PlayArrow, null, tint = Green)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }

            // Browse all genres grid
            item {
                Text("Browse all", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
            }
            item {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    modifier = Modifier.height(((genres.size / 2 + genres.size % 2) * 110).dp),
                    userScrollEnabled = false
                ) {
                    items(genres) { genre ->
                        Box(
                            Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(8.dp))
                                .background(genre.color).clickable {
                                    selectedGenre = genre.name
                                    viewModel.searchByGenre(genre.name)
                                }.padding(12.dp)
                        ) {
                            Text(genre.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(genre.icon, modifier = Modifier.align(Alignment.BottomEnd), fontSize = 28.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchScreen(
    navController: NavController,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("Top Results") }
    val filters = listOf("Top Results", "Songs", "Artists", "Albums")

    LaunchedEffect(query) {
        viewModel.search(query)
    }

    Scaffold(
        containerColor = BgDeep,
        bottomBar = {
            BottomNavigationBar(
                currentRoute = Screen.Search.route,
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
            // Top bar
            Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                Text("Search", color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
                Spacer(Modifier.height(12.dp))
                // Search field
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("What do you want to listen to?", color = TextSec) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = TextSec) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) { Icon(Icons.Default.Clear, null, tint = TextSec) }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = BgCard, unfocusedContainerColor = BgCard,
                        focusedBorderColor = Green, unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = TextPrim, unfocusedTextColor = TextPrim, cursorColor = Green
                    )
                )
                // Filter chips
                if (query.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filters) { filter ->
                            val active = filter == activeFilter
                            FilterChip(
                                selected = active,
                                onClick = { activeFilter = filter },
                                label = { Text(filter, fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Green, selectedLabelColor = Color.Black,
                                    containerColor = BgCard, labelColor = TextSec
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true, selected = active,
                                    selectedBorderColor = Green, borderColor = BgCard2
                                )
                            )
                        }
                    }
                }
            }

            // Results
            if (query.isEmpty()) {
                // Browse by genre in search too
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(span = { GridItemSpan(2) }) {
                        Text("Browse all", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    items(genres) { genre ->
                        Box(
                            Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(12.dp))
                                .background(genre.color).clickable {
                                    query = genre.name
                                }.padding(14.dp)
                        ) {
                            Text(genre.name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            Text(genre.icon, modifier = Modifier.align(Alignment.BottomEnd), fontSize = 28.sp)
                        }
                    }
                }
            } else if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = Green) }
            } else if (uiState.results.isEmpty()) {
                Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, null, tint = TextSec, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("No results found for \"$query\"", color = TextPrim, fontWeight = FontWeight.Bold)
                        Text("Check spelling or try different keywords.", color = TextSec, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Text("${uiState.results.size} results for \"$query\"", color = TextSec, fontSize = 13.sp)
                        Spacer(Modifier.height(4.dp))
                    }
                    items(uiState.results) { song ->
                        Card(
                            Modifier.fillMaxWidth().clickable { navController.navigate(Screen.Player.createRoute(song.id)) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(BgCard)
                        ) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(52.dp).clip(RoundedCornerShape(8.dp)).background(BgCard2)) {
                                    if (song.cover_url != null) {
                                        AsyncImage(model = song.cover_url, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                    } else {
                                        Box(Modifier.fillMaxSize(), Alignment.Center) {
                                            Icon(Icons.Default.MusicNote, null, tint = Green)
                                        }
                                    }
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(song.title, color = TextPrim, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${song.genre ?: "Music"} • ${song.stream_count ?: 0} plays", color = TextSec, fontSize = 12.sp)
                                }
                                Icon(Icons.Default.ChevronRight, null, tint = TextSec)
                            }
                        }
                    }
                }
            }
        }
    }
}
