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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.musicverse.app.domain.repository.*
import com.musicverse.app.navigation.Screen
import com.musicverse.app.presentation.player.AudioPlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── Design Tokens ──────────────────────────────────────────────────────────────
private val BgDeep   = Color(0xFF121212)
private val BgCard   = Color(0xFF181818)
private val BgCard2  = Color(0xFF282828)
private val Green    = Color(0xFF1DB954)
private val RedAcc   = Color(0xFFE53935)
private val TextPrim = Color(0xFFFFFFFF)
private val TextSec  = Color(0xFFB3B3B3)

// ── ViewModel ──────────────────────────────────────────────────────────────────
data class PlaylistDetailUiState(
    val isLoading: Boolean = true,
    val playlist: PlaylistDto? = null,
    val songs: List<SongDto> = emptyList(),
    val favoriteSongIds: Set<String> = emptySet(),
    val error: String? = null
)

@HiltViewModel
class PlaylistDetailViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    val audioPlayerManager: AudioPlayerManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlaylistDetailUiState())
    val uiState: StateFlow<PlaylistDetailUiState> = _uiState.asStateFlow()

    private val _toast = MutableSharedFlow<String>()
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    fun loadPlaylist(playlistId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val userId = authRepository.getCurrentUserId()
            val songs = userRepository.getPlaylistSongs(playlistId).getOrNull() ?: emptyList()
            val favIds = if (userId != null) {
                userRepository.getFavoriteSongs(userId).getOrNull()
                    ?.map { it.id }?.toSet() ?: emptySet()
            } else emptySet()
            _uiState.update { it.copy(isLoading = false, songs = songs, favoriteSongIds = favIds) }
        }
    }

    fun playSong(song: SongDto) {
        val songs = _uiState.value.songs
        val index = songs.indexOfFirst { it.id == song.id }
        if (index != -1) {
            audioPlayerManager.playPlaylist(songs, index)
        }
    }

    fun toggleFavorite(songId: String) {
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId() ?: return@launch
            val isFav = _uiState.value.favoriteSongIds.contains(songId)
            if (isFav) {
                userRepository.unfavoriteSong(userId, songId)
                _uiState.update { it.copy(favoriteSongIds = it.favoriteSongIds - songId) }
                _toast.emit("Dihapus dari Liked Songs")
            } else {
                userRepository.favoriteSong(userId, songId)
                _uiState.update { it.copy(favoriteSongIds = it.favoriteSongIds + songId) }
                _toast.emit("Ditambahkan ke Liked Songs ❤️")
            }
        }
    }

    fun removeSongFromPlaylist(playlistId: String, songId: String) {
        viewModelScope.launch {
            userRepository.removeSongFromPlaylist(playlistId, songId)
            _uiState.update { it.copy(songs = it.songs.filter { s -> s.id != songId }) }
            _toast.emit("Lagu dihapus dari playlist")
        }
    }
}

// ── Screen ────────────────────────────────────────────────────────────────────
@Composable
fun PlaylistDetailScreen(
    navController: NavController,
    playlistId: String?,
    viewModel: PlaylistDetailViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(playlistId) {
        if (playlistId != null) viewModel.loadPlaylist(playlistId)
    }

    LaunchedEffect(Unit) {
        viewModel.toast.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        containerColor = BgDeep,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrim)
                }
                Text(
                    text = "Playlist",
                    color = TextPrim,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                CircularProgressIndicator(color = Green)
            }
        } else if (uiState.songs.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                    Icon(Icons.Default.MusicNote, null, tint = TextSec, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(16.dp))
                    Text("Playlist Kosong", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Tambahkan lagu ke playlist ini dari halaman Player.",
                        color = TextSec,
                        fontSize = 14.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().background(BgDeep).padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("${uiState.songs.size} lagu", color = TextSec, fontSize = 13.sp)
                        }
                        // Play All button
                        Button(
                            onClick = {
                                if (uiState.songs.isNotEmpty()) {
                                    viewModel.playSong(uiState.songs.first())
                                    navController.navigate(Screen.Player.createRoute(uiState.songs.first().id))
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Green),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, null, tint = Color.Black)
                            Spacer(Modifier.width(4.dp))
                            Text("Play All", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                itemsIndexed(uiState.songs) { idx, song ->
                    val isFav = uiState.favoriteSongIds.contains(song.id)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = BgCard)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.playSong(song)
                                    navController.navigate(Screen.Player.createRoute(song.id))
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Index
                            Text(
                                "${idx + 1}",
                                color = TextSec,
                                modifier = Modifier.width(24.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            // Cover
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BgCard2)
                            ) {
                                if (song.cover_url != null) {
                                    AsyncImage(
                                        model = song.cover_url,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                                        Icon(Icons.Default.MusicNote, null, tint = Green, modifier = Modifier.size(24.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            // Title & genre
                            Column(Modifier.weight(1f)) {
                                Text(
                                    song.title,
                                    color = TextPrim,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    buildString {
                                        append(song.genre ?: "Music")
                                        song.duration_seconds?.let {
                                            append(" • ${it / 60}:${"${it % 60}".padStart(2, '0')}")
                                        }
                                    },
                                    color = TextSec,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            // Like button
                            IconButton(
                                onClick = { viewModel.toggleFavorite(song.id) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = if (isFav) "Unlike" else "Like",
                                    tint = if (isFav) RedAcc else TextSec,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            // Remove from playlist button
                            IconButton(
                                onClick = { playlistId?.let { viewModel.removeSongFromPlaylist(it, song.id) } },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.RemoveCircleOutline,
                                    contentDescription = "Remove from playlist",
                                    tint = TextSec,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(32.dp)) }
            }
        }
    }
}
