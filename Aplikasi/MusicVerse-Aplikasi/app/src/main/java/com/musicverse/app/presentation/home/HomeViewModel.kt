package com.musicverse.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicverse.app.domain.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val trendingSongs: List<SongDto> = emptyList(),
    val newReleases: List<SongDto> = emptyList(),
    val favoriteSongs: List<SongDto> = emptyList(),
    val userProfile: UserProfileDto? = null,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    init { loadHome() }

    fun loadHome() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val userId = authRepository.getCurrentUserId()

            val trending = userRepository.getTrendingSongs().getOrNull() ?: emptyList()
            val releases = userRepository.getNewReleases().getOrNull() ?: emptyList()
            val profile = if (userId != null) userRepository.getUserProfile(userId).getOrNull() else null
            val favs = if (userId != null) userRepository.getFavoriteSongs(userId).getOrNull() ?: emptyList() else emptyList()

            _favoriteIds.value = favs.map { it.id }.toSet()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    trendingSongs = trending,
                    newReleases = releases,
                    favoriteSongs = favs,
                    userProfile = profile
                )
            }
        }
    }

    fun toggleFavorite(songId: String) {
        val userId = authRepository.getCurrentUserId() ?: return
        viewModelScope.launch {
            val isFav = _favoriteIds.value.contains(songId)
            if (isFav) {
                userRepository.unfavoriteSong(userId, songId)
                _favoriteIds.update { it - songId }
            } else {
                userRepository.favoriteSong(userId, songId)
                _favoriteIds.update { it + songId }
            }
        }
    }
}
