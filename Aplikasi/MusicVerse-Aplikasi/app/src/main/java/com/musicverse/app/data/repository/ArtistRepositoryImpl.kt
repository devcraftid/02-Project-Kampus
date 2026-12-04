package com.musicverse.app.data.repository

import com.musicverse.app.domain.repository.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID
import javax.inject.Inject

class ArtistRepositoryImpl @Inject constructor(
    private val supabase: SupabaseClient
) : ArtistRepository {

    // ── Insert DTOs ────────────────────────────────────────────────────────
    @Serializable
    private data class SongInsertDto(
        val artist_id: String,
        val title: String,
        val audio_url: String,
        val cover_url: String? = null,
        val video_url: String? = null,
        val genre: String? = null,
        val duration_seconds: Int? = null,
        val status: String = "approved"
    )

    @Serializable
    private data class AlbumInsertDto(
        val artist_id: String,
        val title: String,
        val release_date: String? = null
    )

    // ── Song Management ────────────────────────────────────────────────────
    override suspend fun uploadSong(
        artistId: String,
        title: String,
        genre: String?,
        durationSeconds: Int?,
        audioBytes: ByteArray,
        audioFileName: String,
        coverBytes: ByteArray?,
        coverFileName: String?,
        videoBytes: ByteArray?,
        videoFileName: String?
    ): Result<Unit> {
        return try {
            val audioPath = "${UUID.randomUUID()}_$audioFileName"
            supabase.storage["songs"].upload(audioPath, audioBytes)
            val audioUrl = supabase.storage["songs"].publicUrl(audioPath)

            var coverUrl: String? = null
            if (coverBytes != null && coverFileName != null) {
                val coverPath = "${UUID.randomUUID()}_$coverFileName"
                supabase.storage["covers"].upload(coverPath, coverBytes)
                coverUrl = supabase.storage["covers"].publicUrl(coverPath)
            }

            var videoUrl: String? = null
            if (videoBytes != null && videoFileName != null) {
                val videoPath = "${UUID.randomUUID()}_$videoFileName"
                supabase.storage["videos"].upload(videoPath, videoBytes)
                videoUrl = supabase.storage["videos"].publicUrl(videoPath)
            }

            supabase.postgrest["songs"].insert(
                SongInsertDto(
                    artist_id = artistId,
                    title = title,
                    audio_url = audioUrl,
                    cover_url = coverUrl,
                    video_url = videoUrl,
                    genre = genre,
                    duration_seconds = durationSeconds ?: 0
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    override suspend fun getMySongs(artistId: String): Result<List<ArtistSongDto>> {
        return try {
            val songs = supabase.postgrest["songs"]
                .select {
                    filter { eq("artist_id", artistId) }
                }
                .decodeList<ArtistSongDto>()
            Result.success(songs)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    override suspend fun deleteSong(songId: String): Result<Unit> {
        return try {
            supabase.postgrest["songs"].delete {
                filter { eq("id", songId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateSong(songId: String, title: String, genre: String?): Result<Unit> {
        return try {
            supabase.postgrest["songs"].update(
                buildJsonObject {
                    put("title", title)
                    if (genre != null) put("genre", genre)
                }
            ) {
                filter { eq("id", songId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Album Management ──────────────────────────────────────────────────
    override suspend fun getMyAlbums(artistId: String): Result<List<ArtistAlbumDto>> {
        return try {
            val albums = supabase.postgrest["albums"]
                .select {
                    filter { eq("artist_id", artistId) }
                }
                .decodeList<ArtistAlbumDto>()
            Result.success(albums)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    override suspend fun createAlbum(artistId: String, title: String, releaseDate: String?): Result<Unit> {
        return try {
            supabase.postgrest["albums"].insert(
                AlbumInsertDto(
                    artist_id = artistId,
                    title = title,
                    release_date = releaseDate
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteAlbum(albumId: String): Result<Unit> {
        return try {
            supabase.postgrest["albums"].delete {
                filter { eq("id", albumId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Artist Profile ────────────────────────────────────────────────────
    override suspend fun getArtistProfile(artistId: String): Result<ArtistProfileDto> {
        return try {
            // Join profiles + artists tables
            val profile = supabase.postgrest["profiles"]
                .select(
                    columns = Columns.raw("id, display_name, email, avatar_url, artists(bio, banner_url, is_verified, total_streams, total_followers)")
                ) {
                    filter { eq("id", artistId) }
                }
                .decodeSingleOrNull<ProfileWithArtistDto>()

            if (profile != null) {
                Result.success(
                    ArtistProfileDto(
                        id = profile.id,
                        display_name = profile.display_name,
                        email = profile.email,
                        avatar_url = profile.avatar_url,
                        bio = profile.artists?.bio,
                        banner_url = profile.artists?.banner_url,
                        is_verified = profile.artists?.is_verified,
                        total_streams = profile.artists?.total_streams,
                        total_followers = profile.artists?.total_followers
                    )
                )
            } else {
                // Fallback: just profiles
                val fallback = supabase.postgrest["profiles"]
                    .select { filter { eq("id", artistId) } }
                    .decodeSingleOrNull<BasicProfileDto>()
                Result.success(
                    ArtistProfileDto(
                        id = artistId,
                        display_name = fallback?.display_name,
                        email = fallback?.email ?: "",
                        avatar_url = fallback?.avatar_url
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    override suspend fun updateProfile(artistId: String, displayName: String, bio: String?): Result<Unit> {
        return try {
            supabase.postgrest["profiles"].update(
                buildJsonObject { put("display_name", displayName) }
            ) {
                filter { eq("id", artistId) }
            }
            if (bio != null) {
                supabase.postgrest["artists"].update(
                    buildJsonObject { put("bio", bio) }
                ) {
                    filter { eq("id", artistId) }
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateAvatar(artistId: String, avatarBytes: ByteArray, fileName: String): Result<Unit> {
        return try {
            val path = "avatars/${artistId}_$fileName"
            supabase.storage["avatars"].upload(path, avatarBytes, upsert = true)
            val url = supabase.storage["avatars"].publicUrl(path)
            supabase.postgrest["profiles"].update(
                buildJsonObject { put("avatar_url", url) }
            ) {
                filter { eq("id", artistId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    // ── Stats ─────────────────────────────────────────────────────────────
    override suspend fun getArtistStats(artistId: String): Result<ArtistStats> {
        return try {
            val songs = getMySongs(artistId).getOrNull() ?: emptyList()
            val totalStreams = songs.sumOf { it.stream_count ?: 0 }
            val published = songs.count { it.status == "approved" }

            val profile = getArtistProfile(artistId).getOrNull()

            Result.success(
                ArtistStats(
                    totalSongs = songs.size,
                    totalStreams = totalStreams,
                    totalFollowers = profile?.total_followers ?: 0,
                    publishedSongs = published
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

// ── Helper DTOs for join query ─────────────────────────────────────────────
@Serializable
private data class ArtistTableDto(
    val bio: String? = null,
    val banner_url: String? = null,
    val is_verified: Boolean? = false,
    val total_streams: Long? = 0,
    val total_followers: Long? = 0
)

@Serializable
private data class ProfileWithArtistDto(
    val id: String,
    val display_name: String? = null,
    val email: String,
    val avatar_url: String? = null,
    val artists: ArtistTableDto? = null
)

@Serializable
private data class BasicProfileDto(
    val id: String? = null,
    val display_name: String? = null,
    val email: String? = null,
    val avatar_url: String? = null
)
