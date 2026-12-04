package com.musicverse.app.presentation.home

import android.widget.Toast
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
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.musicverse.app.domain.repository.SongDto
import com.musicverse.app.navigation.Screen
import com.musicverse.app.presentation.player.PlayerViewModel
import com.musicverse.app.ui.components.BottomNavigationBar
import com.musicverse.app.ui.components.MiniPlayer
import java.util.Calendar

// ── Design Tokens ─────────────────────────────────────────────────────────
private val BgDeep   = Color(0xFF121212)
private val BgCard   = Color(0xFF181818)
private val BgCard2  = Color(0xFF282828)
private val Green    = Color(0xFF1DB954)
private val TextPrim = Color(0xFFFFFFFF)
private val TextSec  = Color(0xFFB3B3B3)
private val Divider  = Color(0xFF282828)

private fun getGreeting(): String = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 5..11  -> "Good morning"
    in 12..17 -> "Good afternoon"
    in 18..21 -> "Good evening"
    else       -> "Good night"
}

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val playerViewModel: PlayerViewModel = hiltViewModel()

    Scaffold(
        containerColor = BgDeep,
        bottomBar = {
            Column {
                MiniPlayer(
                    audioPlayerManager = playerViewModel.audioPlayerManager,
                    onNavigateToPlayer = {
                        val currentSongId = playerViewModel.audioPlayerManager.currentSong.value?.id
                        if (currentSongId != null) {
                            navController.navigate(Screen.Player.createRoute(currentSongId))
                        }
                    }
                )
                BottomNavigationBar(
                    currentRoute = Screen.Home.route,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true; restoreState = true
                        }
                    }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(BgDeep).padding(padding),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // ── Header ────────────────────────────────────────────────────
            item {
                Box(
                    Modifier.fillMaxWidth().background(
                        Brush.verticalGradient(listOf(Color(0xFF2B3A41), BgDeep))
                    ).padding(horizontal = 16.dp, vertical = 24.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text(getGreeting(), color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Icon(Icons.Default.Refresh, null, tint = TextPrim, modifier = Modifier.size(24.dp).clickable { viewModel.loadHome() })
                            Icon(Icons.Default.Search, null, tint = TextPrim, modifier = Modifier.size(24.dp).clickable { navController.navigate(Screen.Search.route) })
                            Icon(Icons.Default.Settings, null, tint = TextPrim, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }

            // ── Grid "Good Afternoon" ─────────────────────────────────────────
            if (!uiState.isLoading && uiState.newReleases.isNotEmpty()) {
                item {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        val items = uiState.newReleases.take(6)
                        for (i in items.indices step 2) {
                            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SpotifyGridCard(song = items[i], modifier = Modifier.weight(1f)) { navController.navigate(Screen.Player.createRoute(items[i].id)) }
                                if (i + 1 < items.size) {
                                    SpotifyGridCard(song = items[i+1], modifier = Modifier.weight(1f)) { navController.navigate(Screen.Player.createRoute(items[i+1].id)) }
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }

            // ── Trending Songs ────────────────────────────────────────────
            item {
                HomeSectionHeader("Trending Songs", onSeeAll = { navController.navigate(Screen.Explore.route) })
            }
            if (uiState.isLoading) {
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(4) { SkeletonSongCard() }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            } else if (uiState.trendingSongs.isEmpty()) {
                item {
                    EmptySectionBox("No trending songs yet")
                    Spacer(Modifier.height(24.dp))
                }
            } else {
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(uiState.trendingSongs.take(8)) { song ->
                            SongCard(
                                song = song,
                                isFavorite = favoriteIds.contains(song.id),
                                onClick = { navController.navigate(Screen.Player.createRoute(song.id)) },
                                onFavorite = { viewModel.toggleFavorite(song.id) }
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }

            // ── New Releases ──────────────────────────────────────────────
            item {
                HomeSectionHeader("New Releases", onSeeAll = { navController.navigate(Screen.Explore.route) })
            }
            if (uiState.isLoading) {
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(4) { SkeletonSongCard() }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            } else if (uiState.newReleases.isEmpty()) {
                item {
                    EmptySectionBox("No new releases found\nCheck back later for new music discoveries.")
                    Spacer(Modifier.height(24.dp))
                }
            } else {
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(uiState.newReleases) { song ->
                            SongCard(
                                song = song,
                                isFavorite = favoriteIds.contains(song.id),
                                onClick = { navController.navigate(Screen.Player.createRoute(song.id)) },
                                onFavorite = { viewModel.toggleFavorite(song.id) }
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }

            // ── Liked Songs ───────────────────────────────────────────────
            if (uiState.favoriteSongs.isNotEmpty()) {
                item {
                    HomeSectionHeader("Liked Songs", onSeeAll = { navController.navigate(Screen.Library.route) })
                }
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(uiState.favoriteSongs.take(6)) { song ->
                            SongCard(
                                song = song,
                                isFavorite = true,
                                onClick = { navController.navigate(Screen.Player.createRoute(song.id)) },
                                onFavorite = { viewModel.toggleFavorite(song.id) }
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeSectionHeader(title: String, onSeeAll: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        Arrangement.SpaceBetween, Alignment.CenterVertically
    ) {
        Text(title, color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    }
}

@Composable
fun SongCard(song: SongDto, isFavorite: Boolean, onClick: () -> Unit, onFavorite: () -> Unit) {
    Column(Modifier.width(140.dp).clickable(onClick = onClick)) {
        Box(Modifier.size(140.dp).background(Color(0xFF282828))) {
            if (song.cover_url != null) {
                AsyncImage(model = song.cover_url, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(song.title, color = TextPrim, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(song.genre ?: "Music", color = TextSec, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SkeletonSongCard() {
    Column(Modifier.width(140.dp)) {
        Box(Modifier.size(140.dp).clip(RoundedCornerShape(12.dp)).background(BgCard2))
        Spacer(Modifier.height(8.dp))
        Box(Modifier.width(100.dp).height(12.dp).clip(RoundedCornerShape(4.dp)).background(BgCard2))
        Spacer(Modifier.height(4.dp))
        Box(Modifier.width(60.dp).height(10.dp).clip(RoundedCornerShape(4.dp)).background(BgCard2))
    }
}

@Composable
private fun EmptySectionBox(message: String) {
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(12.dp)).background(BgCard).padding(32.dp),
        Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.MusicOff, null, tint = TextSec, modifier = Modifier.size(36.dp))
            Spacer(Modifier.height(8.dp))
            Text(message, color = TextSec, fontSize = 13.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(text = "SEE ALL", color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SpotifyGridCard(song: SongDto, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF282828))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (song.cover_url != null) {
            AsyncImage(model = song.cover_url, contentDescription = null, modifier = Modifier.size(56.dp), contentScale = ContentScale.Crop)
        } else {
            Box(Modifier.size(56.dp).background(Color.DarkGray))
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = song.title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(end = 8.dp)
        )
    }
}
