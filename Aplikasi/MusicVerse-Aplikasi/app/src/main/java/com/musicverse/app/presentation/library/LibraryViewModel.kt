package com.musicverse.app.presentation.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicverse.app.domain.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LibraryUiState(
    val isLoading: Boolean = true,
    val playlists: List<PlaylistDto> = emptyList(),
    val favoriteSongs: List<SongDto> = emptyList(),
    val error: String? = null
)

sealed class LibraryAction {
    object Idle : LibraryAction()
    object Success : LibraryAction()
    data class Error(val message: String) : LibraryAction()
}

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    private val _action = MutableStateFlow<LibraryAction>(LibraryAction.Idle)
    val action: StateFlow<LibraryAction> = _action.asStateFlow()

    init { loadLibrary() }

    fun loadLibrary() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val userId = authRepository.getCurrentUserId()
            if (userId == null) {
                _uiState.update { it.copy(isLoading = false, error = "Not logged in") }
                return@launch
            }
            val playlists = userRepository.getUserPlaylists(userId).getOrNull() ?: emptyList()
            val favs = userRepository.getFavoriteSongs(userId).getOrNull() ?: emptyList()
            _uiState.update { it.copy(isLoading = false, playlists = playlists, favoriteSongs = favs) }
        }
    }

    fun createPlaylist(title: String, description: String?) {
        val userId = authRepository.getCurrentUserId() ?: return
        viewModelScope.launch {
            val result = userRepository.createPlaylist(userId, title, description)
            if (result.isSuccess) {
                _action.value = LibraryAction.Success
                loadLibrary()
            } else {
                _action.value = LibraryAction.Error(result.exceptionOrNull()?.message ?: "Failed to create playlist")
            }
        }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch {
            val result = userRepository.deletePlaylist(playlistId)
            if (result.isSuccess) {
                _action.value = LibraryAction.Success
                loadLibrary()
            } else {
                _action.value = LibraryAction.Error(result.exceptionOrNull()?.message ?: "Delete failed")
            }
        }
    }

    fun unfavoriteSong(songId: String) {
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId() ?: return@launch
            userRepository.unfavoriteSong(userId, songId)
            // Optimistic UI update
            _uiState.update { it.copy(favoriteSongs = it.favoriteSongs.filter { s -> s.id != songId }) }
        }
    }

    fun resetAction() { _action.value = LibraryAction.Idle }
}
