package com.musicverse.app.domain.repository

import kotlinx.serialization.Serializable

// ── DTOs ──────────────────────────────────────────────────────────────────
@Serializable
data class SongDto(
    val id: String,
    val title: String,
    val audio_url: String,
    val cover_url: String? = null,
    val genre: String? = null,
    val duration_seconds: Int? = null,
    val stream_count: Long? = 0,
    val artist_id: String? = null,
    val video_url: String? = null,
    val created_at: String? = null
)

@Serializable
data class PlaylistDto(
    val id: String,
    val title: String,
    val description: String? = null,
    val cover_url: String? = null,
    val is_public: Boolean = true,
    val owner_id: String? = null,
    val created_at: String? = null
)

@Serializable
data class UserProfileDto(
    val id: String,
    val display_name: String? = null,
    val email: String? = null,
    val avatar_url: String? = null,
    val role: String? = "user"
)

// ── Repository ─────────────────────────────────────────────────────────────
interface UserRepository {
    // Songs
    suspend fun getAllApprovedSongs(): Result<List<SongDto>>
    suspend fun getNewReleases(): Result<List<SongDto>>
    suspend fun getTrendingSongs(): Result<List<SongDto>>
    suspend fun searchSongs(query: String): Result<List<SongDto>>
    suspend fun getSongsByGenre(genre: String): Result<List<SongDto>>
    suspend fun incrementStreamCount(songId: String): Result<Unit>
    suspend fun favoriteSong(userId: String, songId: String): Result<Unit>
    suspend fun unfavoriteSong(userId: String, songId: String): Result<Unit>
    suspend fun getFavoriteSongs(userId: String): Result<List<SongDto>>
    suspend fun isFavorite(userId: String, songId: String): Result<Boolean>

    // Playlists
    suspend fun getUserPlaylists(userId: String): Result<List<PlaylistDto>>
    suspend fun createPlaylist(userId: String, title: String, description: String?): Result<Unit>
    suspend fun deletePlaylist(playlistId: String): Result<Unit>
    suspend fun addSongToPlaylist(playlistId: String, songId: String): Result<Unit>
    suspend fun removeSongFromPlaylist(playlistId: String, songId: String): Result<Unit>
    suspend fun getPlaylistSongs(playlistId: String): Result<List<SongDto>>

    // Profile
    suspend fun getUserProfile(userId: String): Result<UserProfileDto>
    suspend fun updateUserProfile(userId: String, displayName: String): Result<Unit>
}
