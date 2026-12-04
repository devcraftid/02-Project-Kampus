package com.musicverse.app.domain.repository

import kotlinx.serialization.Serializable

// ── Artist Data Models ─────────────────────────────────────────────────────
@Serializable
data class ArtistSongDto(
    val id: String,
    val title: String,
    val audio_url: String,
    val cover_url: String? = null,
    val genre: String? = null,
    val duration_seconds: Int? = null,
    val stream_count: Long? = 0,
    val status: String? = "pending",
    val created_at: String? = null
)

@Serializable
data class ArtistAlbumDto(
    val id: String,
    val title: String,
    val cover_url: String? = null,
    val release_date: String? = null,
    val created_at: String? = null
)

@Serializable
data class ArtistProfileDto(
    val id: String,
    val display_name: String? = null,
    val email: String,
    val avatar_url: String? = null,
    val bio: String? = null,
    val banner_url: String? = null,
    val is_verified: Boolean? = false,
    val total_streams: Long? = 0,
    val total_followers: Long? = 0
)

data class ArtistStats(
    val totalSongs: Int,
    val totalStreams: Long,
    val totalFollowers: Long,
    val publishedSongs: Int
)

// ── Repository Interface ───────────────────────────────────────────────────
interface ArtistRepository {
    // Song Management
    suspend fun uploadSong(
        artistId: String,
        title: String,
        genre: String?,
        durationSeconds: Int?,
        audioBytes: ByteArray,
        audioFileName: String,
        coverBytes: ByteArray?,
        coverFileName: String?,
        videoBytes: ByteArray? = null,
        videoFileName: String? = null
    ): Result<Unit>

    suspend fun getMySongs(artistId: String): Result<List<ArtistSongDto>>
    suspend fun deleteSong(songId: String): Result<Unit>
    suspend fun updateSong(songId: String, title: String, genre: String?): Result<Unit>

    // Album Management
    suspend fun getMyAlbums(artistId: String): Result<List<ArtistAlbumDto>>
    suspend fun createAlbum(artistId: String, title: String, releaseDate: String?): Result<Unit>
    suspend fun deleteAlbum(albumId: String): Result<Unit>

    // Artist Profile
    suspend fun getArtistProfile(artistId: String): Result<ArtistProfileDto>
    suspend fun updateProfile(artistId: String, displayName: String, bio: String?): Result<Unit>
    suspend fun updateAvatar(artistId: String, avatarBytes: ByteArray, fileName: String): Result<Unit>

    // Stats
    suspend fun getArtistStats(artistId: String): Result<ArtistStats>
}
