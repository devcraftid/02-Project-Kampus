package com.musicverse.app.data.repository

import com.musicverse.app.domain.repository.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val supabase: SupabaseClient
) : UserRepository {

    @Serializable
    private data class FavoriteInsertDto(val user_id: String, val song_id: String)

    @Serializable
    private data class PlaylistInsertDto(
        val owner_id: String,
        val title: String,
        val description: String? = null,
        val is_public: Boolean = true
    )

    @Serializable
    private data class PlaylistSongInsertDto(val playlist_id: String, val song_id: String)

    // ── Songs ──────────────────────────────────────────────────────────────
    override suspend fun getAllApprovedSongs(): Result<List<SongDto>> = runCatching {
        supabase.postgrest["songs"].select().decodeList()
    }

    override suspend fun getNewReleases(): Result<List<SongDto>> = runCatching {
        supabase.postgrest["songs"].select {
            limit(10)
        }.decodeList<SongDto>().sortedByDescending { it.created_at }
    }

    override suspend fun getTrendingSongs(): Result<List<SongDto>> = runCatching {
        supabase.postgrest["songs"].select {
            limit(20)
        }.decodeList<SongDto>().sortedByDescending { it.stream_count ?: 0 }
    }

    override suspend fun searchSongs(query: String): Result<List<SongDto>> = runCatching {
        supabase.postgrest["songs"].select {
            filter {
                ilike("title", "%$query%")
            }
        }.decodeList()
    }

    override suspend fun getSongsByGenre(genre: String): Result<List<SongDto>> = runCatching {
        supabase.postgrest["songs"].select {
            filter {
                eq("status", "approved")
                eq("genre", genre)
            }
        }.decodeList()
    }

    override suspend fun incrementStreamCount(songId: String): Result<Unit> = runCatching {
        // Use RPC or raw update — simple increment approach
        supabase.postgrest.rpc("increment_stream_count", buildJsonObject { put("song_id_param", songId) })
        Unit
    }

    override suspend fun favoriteSong(userId: String, songId: String): Result<Unit> = runCatching {
        supabase.postgrest["user_favorites"].insert(
            FavoriteInsertDto(user_id = userId, song_id = songId)
        )
        Unit
    }

    override suspend fun unfavoriteSong(userId: String, songId: String): Result<Unit> = runCatching {
        supabase.postgrest["user_favorites"].delete {
            filter {
                eq("user_id", userId)
                eq("song_id", songId)
            }
        }
        Unit
    }

    override suspend fun getFavoriteSongs(userId: String): Result<List<SongDto>> = runCatching {
        @Serializable
        data class FavWithSongDto(val songs: SongDto)
        val favs = supabase.postgrest["user_favorites"]
            .select(columns = Columns.raw("songs(*)")) {
                filter { eq("user_id", userId) }
            }.decodeList<FavWithSongDto>()
        favs.map { it.songs }
    }

    override suspend fun isFavorite(userId: String, songId: String): Result<Boolean> = runCatching {
        @Serializable
        data class CountDto(val count: Long)
        val result = supabase.postgrest["user_favorites"].select(
            columns = Columns.raw("count(*)")
        ) {
            filter {
                eq("user_id", userId)
                eq("song_id", songId)
            }
        }.decodeSingleOrNull<CountDto>()
        (result?.count ?: 0L) > 0L
    }

    // ── Playlists ──────────────────────────────────────────────────────────
    override suspend fun getUserPlaylists(userId: String): Result<List<PlaylistDto>> = runCatching {
        supabase.postgrest["playlists"].select {
            filter { eq("owner_id", userId) }
        }.decodeList()
    }

    override suspend fun createPlaylist(userId: String, title: String, description: String?): Result<Unit> = runCatching {
        supabase.postgrest["playlists"].insert(
            PlaylistInsertDto(owner_id = userId, title = title, description = description)
        )
        Unit
    }

    override suspend fun deletePlaylist(playlistId: String): Result<Unit> = runCatching {
        supabase.postgrest["playlists"].delete {
            filter { eq("id", playlistId) }
        }
        Unit
    }

    override suspend fun addSongToPlaylist(playlistId: String, songId: String): Result<Unit> = runCatching {
        supabase.postgrest["playlist_songs"].insert(
            PlaylistSongInsertDto(playlist_id = playlistId, song_id = songId)
        )
        Unit
    }

    override suspend fun removeSongFromPlaylist(playlistId: String, songId: String): Result<Unit> = runCatching {
        supabase.postgrest["playlist_songs"].delete {
            filter {
                eq("playlist_id", playlistId)
                eq("song_id", songId)
            }
        }
        Unit
    }

    override suspend fun getPlaylistSongs(playlistId: String): Result<List<SongDto>> = runCatching {
        @Serializable
        data class PlaylistSongDto(val songs: SongDto)
        val rows = supabase.postgrest["playlist_songs"]
            .select(columns = Columns.raw("songs(*)")) {
                filter { eq("playlist_id", playlistId) }
            }.decodeList<PlaylistSongDto>()
        rows.map { it.songs }
    }

    // ── Profile ────────────────────────────────────────────────────────────
    override suspend fun getUserProfile(userId: String): Result<UserProfileDto> = runCatching {
        supabase.postgrest["profiles"].select {
            filter { eq("id", userId) }
        }.decodeSingle()
    }

    override suspend fun updateUserProfile(userId: String, displayName: String): Result<Unit> = runCatching {
        supabase.postgrest["profiles"].update(
            buildJsonObject { put("display_name", displayName) }
        ) {
            filter { eq("id", userId) }
        }
        Unit
    }
}
