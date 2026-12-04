package com.musicverse.app.presentation.artist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicverse.app.domain.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── Upload State ──────────────────────────────────────────────────────────
sealed class UploadState {
    object Idle : UploadState()
    object Loading : UploadState()
    object Success : UploadState()
    data class Error(val message: String) : UploadState()
}

// ── Artist Dashboard State ─────────────────────────────────────────────────
sealed class ArtistDashboardState {
    object Loading : ArtistDashboardState()
    data class Success(
        val profile: ArtistProfileDto,
        val stats: ArtistStats,
        val songs: List<ArtistSongDto>,
        val albums: List<ArtistAlbumDto>
    ) : ArtistDashboardState()
    data class Error(val message: String) : ArtistDashboardState()
}

// ── Action State (for CRUD feedback) ─────────────────────────────────────
sealed class ActionState {
    object Idle : ActionState()
    object Loading : ActionState()
    object Success : ActionState()
    data class Error(val message: String) : ActionState()
}

@HiltViewModel
class ArtistViewModel @Inject constructor(
    private val artistRepository: ArtistRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uploadState = MutableStateFlow<UploadState>(UploadState.Idle)
    val uploadState: StateFlow<UploadState> = _uploadState.asStateFlow()

    private val _dashboardState = MutableStateFlow<ArtistDashboardState>(ArtistDashboardState.Loading)
    val dashboardState: StateFlow<ArtistDashboardState> = _dashboardState.asStateFlow()

    private val _actionState = MutableStateFlow<ActionState>(ActionState.Idle)
    val actionState: StateFlow<ActionState> = _actionState.asStateFlow()

    init {
        loadDashboard()
    }

    // ── Load All Data ──────────────────────────────────────────────────────
    fun loadDashboard() {
        viewModelScope.launch {
            _dashboardState.value = ArtistDashboardState.Loading
            val artistId = authRepository.getCurrentUserId()
            if (artistId == null) {
                _dashboardState.value = ArtistDashboardState.Error("Not logged in.")
                return@launch
            }

            val profileResult = artistRepository.getArtistProfile(artistId)
            val statsResult   = artistRepository.getArtistStats(artistId)
            val songsResult   = artistRepository.getMySongs(artistId)
            val albumsResult  = artistRepository.getMyAlbums(artistId)

            if (profileResult.isSuccess && statsResult.isSuccess && songsResult.isSuccess) {
                _dashboardState.value = ArtistDashboardState.Success(
                    profile = profileResult.getOrNull()!!,
                    stats   = statsResult.getOrNull()!!,
                    songs   = songsResult.getOrNull()!!,
                    albums  = albumsResult.getOrNull() ?: emptyList()
                )
            } else {
                val err = profileResult.exceptionOrNull()?.message
                    ?: statsResult.exceptionOrNull()?.message
                    ?: "Failed to load data."
                _dashboardState.value = ArtistDashboardState.Error(err)
            }
        }
    }

    // ── Upload Song ────────────────────────────────────────────────────────
    fun uploadSong(
        title: String,
        genre: String?,
        durationSeconds: Int?,
        audioBytes: ByteArray?,
        audioFileName: String?,
        coverBytes: ByteArray?,
        coverFileName: String?,
        videoBytes: ByteArray? = null,
        videoFileName: String? = null
    ) {
        if (title.isBlank() || audioBytes == null || audioFileName == null) {
            _uploadState.value = UploadState.Error("Title and Audio file are required.")
            return
        }
        _uploadState.value = UploadState.Loading
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId()
            if (userId == null) {
                _uploadState.value = UploadState.Error("User not logged in.")
                return@launch
            }
            val result = artistRepository.uploadSong(
                artistId = userId,
                title = title,
                genre = genre,
                durationSeconds = durationSeconds,
                audioBytes = audioBytes,
                audioFileName = audioFileName,
                coverBytes = coverBytes,
                coverFileName = coverFileName,
                videoBytes = videoBytes,
                videoFileName = videoFileName
            )
            if (result.isSuccess) {
                _uploadState.value = UploadState.Success
                loadDashboard() // Refresh data
            } else {
                _uploadState.value = UploadState.Error(result.exceptionOrNull()?.message ?: "Upload failed.")
            }
        }
    }

    // ── Delete Song ────────────────────────────────────────────────────────
    fun deleteSong(songId: String) {
        _actionState.value = ActionState.Loading
        viewModelScope.launch {
            val result = artistRepository.deleteSong(songId)
            if (result.isSuccess) {
                _actionState.value = ActionState.Success
                loadDashboard()
            } else {
                _actionState.value = ActionState.Error(result.exceptionOrNull()?.message ?: "Delete failed.")
            }
        }
    }

    // ── Update Song ────────────────────────────────────────────────────────
    fun updateSong(songId: String, title: String, genre: String?) {
        _actionState.value = ActionState.Loading
        viewModelScope.launch {
            val result = artistRepository.updateSong(songId, title, genre)
            if (result.isSuccess) {
                _actionState.value = ActionState.Success
                loadDashboard()
            } else {
                _actionState.value = ActionState.Error(result.exceptionOrNull()?.message ?: "Update failed.")
            }
        }
    }

    // ── Create Album ───────────────────────────────────────────────────────
    fun createAlbum(title: String, releaseDate: String?) {
        if (title.isBlank()) {
            _actionState.value = ActionState.Error("Album title is required.")
            return
        }
        _actionState.value = ActionState.Loading
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId() ?: run {
                _actionState.value = ActionState.Error("Not logged in.")
                return@launch
            }
            val result = artistRepository.createAlbum(userId, title, releaseDate)
            if (result.isSuccess) {
                _actionState.value = ActionState.Success
                loadDashboard()
            } else {
                _actionState.value = ActionState.Error(result.exceptionOrNull()?.message ?: "Failed.")
            }
        }
    }

    // ── Delete Album ───────────────────────────────────────────────────────
    fun deleteAlbum(albumId: String) {
        _actionState.value = ActionState.Loading
        viewModelScope.launch {
            val result = artistRepository.deleteAlbum(albumId)
            if (result.isSuccess) {
                _actionState.value = ActionState.Success
                loadDashboard()
            } else {
                _actionState.value = ActionState.Error(result.exceptionOrNull()?.message ?: "Delete failed.")
            }
        }
    }

    // ── Update Profile ─────────────────────────────────────────────────────
    fun updateProfile(displayName: String, bio: String?) {
        _actionState.value = ActionState.Loading
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId() ?: run {
                _actionState.value = ActionState.Error("Not logged in.")
                return@launch
            }
            val result = artistRepository.updateProfile(userId, displayName, bio)
            if (result.isSuccess) {
                _actionState.value = ActionState.Success
                loadDashboard()
            } else {
                _actionState.value = ActionState.Error(result.exceptionOrNull()?.message ?: "Update failed.")
            }
        }
    }

    // ── Update Profile Photo ───────────────────────────────────────────────
    fun updateAvatar(avatarBytes: ByteArray, fileName: String) {
        _actionState.value = ActionState.Loading
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId() ?: run {
                _actionState.value = ActionState.Error("Not logged in.")
                return@launch
            }
            val result = artistRepository.updateAvatar(userId, avatarBytes, fileName)
            if (result.isSuccess) {
                _actionState.value = ActionState.Success
                loadDashboard() // Refresh to show new avatar
            } else {
                _actionState.value = ActionState.Error(result.exceptionOrNull()?.message ?: "Avatar upload failed.")
            }
        }
    }

    fun resetUploadState()  { _uploadState.value  = UploadState.Idle }
    fun resetActionState()  { _actionState.value  = ActionState.Idle }
}

