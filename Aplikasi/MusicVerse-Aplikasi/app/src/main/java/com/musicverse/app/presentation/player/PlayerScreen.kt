@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.musicverse.app.presentation.player

import android.content.Intent
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.musicverse.app.ui.components.SkeletonLoader
import com.musicverse.app.ui.theme.SpotifyGreen
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    navController: NavController,
    songId: String?,
    viewModel: PlayerViewModel = hiltViewModel()
) {
    val song by viewModel.songState.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val duration by viewModel.duration.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val lyrics by viewModel.lyrics.collectAsState()

    val context = LocalContext.current
    var showLyrics by remember { mutableStateOf(false) }
    var isFullScreen by remember { mutableStateOf(false) }
    var showPlaylistSheet by remember { mutableStateOf(false) }

    // Auto-scroll state for lyrics
    val lyricsListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val isLoadingLyrics = lyrics.size == 1 && lyrics[0].second == "Mencari lirik..."
    val hasLyrics = !isLoadingLyrics && lyrics.isNotEmpty() && 
                    lyrics[0].second != "Lirik tersinkronisasi tidak ditemukan." &&
                    lyrics[0].second != "Gagal mengambil lirik." &&
                    lyrics[0].second != "Format lirik tidak didukung."
    
    val activeIndex = if (hasLyrics) {
        lyrics.indexOfLast { progress >= it.first }.coerceAtLeast(0)
    } else 0

    // Collect toast messages
    LaunchedEffect(Unit) {
        viewModel.toast.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    // Auto-scroll to active lyric line
    LaunchedEffect(activeIndex) {
        if (showLyrics && hasLyrics && activeIndex > 0) {
            coroutineScope.launch {
                lyricsListState.animateScrollToItem(
                    index = (activeIndex - 2).coerceAtLeast(0)
                )
            }
        }
    }

    LaunchedEffect(songId) {
        if (songId != null) {
            viewModel.loadSong(songId)
            viewModel.loadPlaylists()
        }
    }

    // Video player for background
    val videoUrl = song?.video_url
    val videoPlayer = if (videoUrl != null) {
        remember(videoUrl) {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(videoUrl))
                prepare()
                playWhenReady = true
                repeatMode = ExoPlayer.REPEAT_MODE_ALL
                volume = 0f // Muted — audio comes from MusicService
            }
        }
    } else null

    DisposableEffect(videoUrl) {
        onDispose { videoPlayer?.release() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
    ) {
        // ── Video Background (only in lyrics mode) ─────────────────────────
        if (showLyrics && videoUrl != null && videoPlayer != null) {
            AndroidView<PlayerView>(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = videoPlayer
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            // Dark overlay for readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCC000000))
            )
        }

        // ── Main Player Content ─────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Top Bar
            AnimatedVisibility(
                visible = !isFullScreen,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Minimize",
                            tint = Color.White
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "PLAYING FROM PLAYLIST",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFB3B3B3),
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = song?.title ?: "...",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    IconButton(onClick = {
                        showLyrics = !showLyrics
                        if (!showLyrics) isFullScreen = false
                    }) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Toggle Lyrics",
                            tint = if (showLyrics) SpotifyGreen else Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (isFullScreen) 0.dp else 16.dp))

            // ── Cover Art or Lyrics ─────────────────────────────────────────
            Crossfade(
                targetState = showLyrics,
                modifier = if (isFullScreen)
                    Modifier.fillMaxWidth().weight(1f)
                else
                    Modifier.fillMaxWidth().aspectRatio(1f),
                label = "cover_lyrics"
            ) { isLyricsMode ->
                if (isLyricsMode) {
                    // ── LYRICS VIEW ──────────────────────────────────────────
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .let {
                                if (videoUrl == null) it
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF1A1A2E))
                                else it  // transparent over video
                            }
                            .clickable { isFullScreen = !isFullScreen }
                    ) {
                        when {
                            isLoadingLyrics -> {
                                CircularProgressIndicator(
                                    color = SpotifyGreen,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                            !hasLyrics -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center).padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Default.MusicOff, null, tint = Color(0xFFB3B3B3), modifier = Modifier.size(40.dp))
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        lyrics.firstOrNull()?.second ?: "Lirik tidak tersedia",
                                        color = Color(0xFFB3B3B3),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                            else -> {
                                LazyColumn(
                                    state = lyricsListState,
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    itemsIndexed(lyrics) { index, (time, text) ->
                                        val isActive = index == activeIndex
                                        val textAlpha by animateFloatAsState(
                                            targetValue = if (isActive) 1f else 0.45f,
                                            animationSpec = tween(300),
                                            label = "lyric_alpha"
                                        )
                                        val textSize by animateFloatAsState(
                                            targetValue = if (isActive) 22f else 17f,
                                            animationSpec = tween(300),
                                            label = "lyric_size"
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { viewModel.seekTo(time) }
                                                .padding(vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = text,
                                                color = if (isActive) Color.White else Color.White.copy(alpha = textAlpha),
                                                fontSize = textSize.sp,
                                                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Medium,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier
                                                    .weight(1f, fill = false)
                                                    .padding(end = if (isActive) 8.dp else 0.dp)
                                            )
                                            if (isActive) {
                                                IconButton(
                                                    onClick = {
                                                        val shareIntent = Intent().apply {
                                                            action = Intent.ACTION_SEND
                                                            putExtra(
                                                                Intent.EXTRA_TEXT,
                                                                "♪ \"$text\" ♪\n\n— Mendengarkan ${song?.title} di MusicVerse"
                                                            )
                                                            type = "text/plain"
                                                        }
                                                        context.startActivity(Intent.createChooser(shareIntent, "Bagikan Lirik via"))
                                                    },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Share,
                                                        contentDescription = "Share",
                                                        tint = SpotifyGreen,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    item { Spacer(Modifier.height(60.dp)) }
                                }
                            }
                        }
                    }
                } else {
                    // ── COVER ART ────────────────────────────────────────────
                    if (song?.cover_url != null) {
                        AsyncImage(
                            model = song?.cover_url,
                            contentDescription = "Cover Art",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        SkeletonLoader(
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
            }

            // ── Controls (hidden when fullscreen lyrics) ────────────────────
            AnimatedVisibility(
                visible = !isFullScreen,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(24.dp))

                    // Song Info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song?.title ?: "Loading...",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = song?.genre ?: "Music",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFB3B3B3)
                            )
                        }
                        Row {
                            IconButton(onClick = { showPlaylistSheet = true }) {
                                Icon(
                                    imageVector = Icons.Default.PlaylistAdd,
                                    contentDescription = "Add to Playlist",
                                    tint = Color.White
                                )
                            }
                            IconButton(onClick = { viewModel.toggleFavorite() }) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Like",
                                    tint = if (isFavorite) SpotifyGreen else Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Progress Bar
                    Slider(
                        value = if (duration > 0) (progress / duration).coerceIn(0f, 1f) else 0f,
                        onValueChange = {
                            if (duration > 0) viewModel.seekTo(it * duration)
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = SpotifyGreen,
                            inactiveTrackColor = Color(0xFF404040)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val currentMins = (progress / 1000).toInt() / 60
                        val currentSecs = (progress / 1000).toInt() % 60
                        val durationMins = (duration / 1000).toInt() / 60
                        val durationSecs = (duration / 1000).toInt() % 60
                        Text(
                            String.format("%d:%02d", currentMins, currentSecs),
                            color = Color(0xFFB3B3B3),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            String.format("%d:%02d", durationMins, durationSecs),
                            color = Color(0xFFB3B3B3),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Playback Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { /* Shuffle */ }) {
                            Icon(
                                Icons.Default.Shuffle,
                                contentDescription = "Shuffle",
                                tint = Color(0xFFB3B3B3),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(onClick = { viewModel.audioPlayerManager.skipPrevious() }) {
                            Icon(
                                Icons.Default.SkipPrevious,
                                contentDescription = "Previous",
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        // Play/Pause button
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable { viewModel.togglePlayPause() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.Black,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        IconButton(onClick = { viewModel.audioPlayerManager.skipNext() }) {
                            Icon(
                                Icons.Default.SkipNext,
                                contentDescription = "Next",
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        IconButton(onClick = { /* Repeat */ }) {
                            Icon(
                                Icons.Default.Repeat,
                                contentDescription = "Repeat",
                                tint = Color(0xFFB3B3B3),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    // ── Add to Playlist Bottom Sheet ─────────────────────────────────────────
    if (showPlaylistSheet) {
        AddToPlaylistSheet(
            playlists = playlists,
            song = song,
            onAddToPlaylist = { playlistId ->
                viewModel.addToPlaylist(playlistId)
                showPlaylistSheet = false
            },
            onDismiss = { showPlaylistSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddToPlaylistSheet(
    playlists: List<com.musicverse.app.domain.repository.PlaylistDto>,
    song: com.musicverse.app.domain.repository.SongDto?,
    onAddToPlaylist: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF282828)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text(
                text = "Tambahkan ke Playlist",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            if (playlists.isEmpty()) {
                Text(
                    text = "Belum ada playlist. Buat di Library!",
                    color = Color(0xFFB3B3B3),
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                playlists.forEach { playlist ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAddToPlaylist(playlist.id) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF181818)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (playlist.cover_url != null) {
                                AsyncImage(
                                    model = playlist.cover_url,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(Icons.Default.MusicNote, null, tint = SpotifyGreen, modifier = Modifier.size(22.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = playlist.title,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    HorizontalDivider(color = Color(0xFF404040), thickness = 0.5.dp)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
