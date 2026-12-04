package com.musicverse.app.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicverse.app.domain.repository.PlaylistDto
import com.musicverse.app.domain.repository.SongDto
import com.musicverse.app.domain.repository.UserRepository
import com.musicverse.app.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    val audioPlayerManager: AudioPlayerManager
) : ViewModel() {

    val songState: StateFlow<SongDto?> = audioPlayerManager.currentSong
    val isPlaying: StateFlow<Boolean> = audioPlayerManager.isPlaying
    val progress: StateFlow<Float> = audioPlayerManager.progress
    val duration: StateFlow<Float> = audioPlayerManager.duration

    private val _lyrics = MutableStateFlow<List<Pair<Float, String>>>(emptyList())
    val lyrics: StateFlow<List<Pair<Float, String>>> = _lyrics.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    private val _playlists = MutableStateFlow<List<PlaylistDto>>(emptyList())
    val playlists: StateFlow<List<PlaylistDto>> = _playlists.asStateFlow()

    private val _toast = MutableSharedFlow<String>()
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    init {
        // Auto-refetch lyrics when the current song changes (e.g. via skip buttons)
        viewModelScope.launch {
            audioPlayerManager.currentSong.collect { song ->
                if (song != null) {
                    val artistName = song.artist_id?.let { userRepository.getUserProfile(it).getOrNull()?.display_name } ?: ""
                    fetchLyrics(song.title, artistName)
                    checkFavoriteStatus(song.id)
                }
            }
        }
    }

    fun loadSong(songId: String) {
        viewModelScope.launch {
            // Check if already playing this exact song
            if (audioPlayerManager.currentSong.value?.id == songId) {
                // Still re-check favorite in case user navigated away and back
                checkFavoriteStatus(songId)
                // Also load playlists if not done yet
                loadPlaylists()
                return@launch
            }

            val result = userRepository.getAllApprovedSongs()
            if (result.isSuccess) {
                val songs = result.getOrNull() ?: emptyList()
                val index = songs.indexOfFirst { it.id == songId }
                if (index != -1) {
                    audioPlayerManager.playPlaylist(songs, index)
                    // lyrics + favorite will be fetched by the init collector above
                }
            }
        }
    }

    private fun checkFavoriteStatus(songId: String) {
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId() ?: return@launch
            val result = userRepository.isFavorite(userId, songId)
            if (result.isSuccess) {
                _isFavorite.value = result.getOrNull() ?: false
            }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId() ?: return@launch
            val currentSongId = songState.value?.id ?: return@launch
            
            if (_isFavorite.value) {
                userRepository.unfavoriteSong(userId, currentSongId)
                _isFavorite.value = false
                _toast.emit("Dihapus dari Liked Songs")
            } else {
                userRepository.favoriteSong(userId, currentSongId)
                _isFavorite.value = true
                _toast.emit("Ditambahkan ke Liked Songs ❤️")
            }
        }
    }

    fun loadPlaylists() {
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId() ?: return@launch
            val result = userRepository.getUserPlaylists(userId)
            if (result.isSuccess) {
                _playlists.value = result.getOrNull() ?: emptyList()
            }
        }
    }

    fun addToPlaylist(playlistId: String) {
        viewModelScope.launch {
            val currentSongId = songState.value?.id ?: return@launch
            userRepository.addSongToPlaylist(playlistId, currentSongId)
            _toast.emit("Berhasil ditambahkan ke playlist")
        }
    }

    private fun fetchLyrics(title: String, artistName: String = "") {
        viewModelScope.launch {
            _lyrics.value = listOf(0f to "Mencari lirik...")
            
            val result = withContext(Dispatchers.IO) {
                try {
                    val query = URLEncoder.encode("$title $artistName".trim(), "UTF-8")
                    val url = URL("https://lrclib.net/api/search?q=$query")
                    val connection = url.openConnection() as HttpURLConnection
                    connection.requestMethod = "GET"
                    connection.connectTimeout = 5000
                    connection.readTimeout = 5000

                    if (connection.responseCode == 200) {
                        val response = connection.inputStream.bufferedReader().use { it.readText() }
                        val jsonArray = JSONArray(response)
                        
                        var syncedLyrics: String? = null
                        for (i in 0 until jsonArray.length()) {
                            val item = jsonArray.getJSONObject(i)
                            if (item.has("syncedLyrics") && !item.isNull("syncedLyrics")) {
                                syncedLyrics = item.getString("syncedLyrics")
                                if (syncedLyrics.isNotBlank()) break
                            }
                        }
                        
                        if (!syncedLyrics.isNullOrBlank()) {
                            parseLrc(syncedLyrics)
                        } else {
                            listOf(0f to "Lirik tersinkronisasi tidak ditemukan.")
                        }
                    } else {
                        listOf(0f to "Gagal mengambil lirik.")
                    }
                } catch (e: Exception) {
                    listOf(0f to "Gagal mengambil lirik: ${e.localizedMessage}")
                }
            }
            
            _lyrics.value = result
        }
    }

    private fun parseLrc(lrcContent: String): List<Pair<Float, String>> {
        val parsedLyrics = mutableListOf<Pair<Float, String>>()
        val regex = Regex("\\[(\\d{1,3}):(\\d{1,2})(?:\\.(\\d{1,3}))?\\](.*)")
        
        lrcContent.lines().forEach { line ->
            val matchResult = regex.find(line)
            if (matchResult != null) {
                val minutes = matchResult.groups[1]?.value?.toFloat() ?: 0f
                val seconds = matchResult.groups[2]?.value?.toFloat() ?: 0f
                val fractionStr = matchResult.groups[3]?.value ?: "0"
                val fraction = if (fractionStr.length == 2) fractionStr.toFloat() * 10 
                               else if (fractionStr.length == 1) fractionStr.toFloat() * 100 
                               else fractionStr.toFloat()
                val text = matchResult.groups[4]?.value ?: ""
                
                val timeMs = (minutes * 60 * 1000) + (seconds * 1000) + fraction
                
                if (text.isNotBlank()) {
                    parsedLyrics.add(timeMs to text.trim())
                }
            }
        }
        
        return if (parsedLyrics.isNotEmpty()) parsedLyrics else listOf(0f to "Format lirik tidak didukung.")
    }

    fun togglePlayPause() {
        if (isPlaying.value) {
            audioPlayerManager.pause()
        } else {
            audioPlayerManager.resume()
        }
    }

    fun seekTo(position: Float) {
        audioPlayerManager.seekTo(position.toInt())
    }
}
