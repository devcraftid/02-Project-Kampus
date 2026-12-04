package com.musicverse.app.data.repository

import com.musicverse.app.domain.repository.AdminRepository
import com.musicverse.app.domain.repository.AdminSongDto
import com.musicverse.app.domain.repository.SystemStats
import com.musicverse.app.domain.repository.UserDto
import com.musicverse.app.domain.repository.ReportDto
import com.musicverse.app.domain.repository.RevenueDto
import com.musicverse.app.domain.repository.AnalyticsDto
import com.musicverse.app.domain.repository.SystemSettingDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

class AdminRepositoryImpl @Inject constructor(
    private val supabase: SupabaseClient
) : AdminRepository {

    override suspend fun getAllUsers(): Result<List<UserDto>> {
        return try {
            val users = supabase.postgrest["profiles"]
                .select()
                .decodeList<UserDto>()
            Result.success(users)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    override suspend fun getAllSongs(): Result<List<AdminSongDto>> {
        return try {
            val songs = supabase.postgrest["songs"]
                .select()
                .decodeList<AdminSongDto>()
            Result.success(songs)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    override suspend fun getSystemStats(): Result<SystemStats> {
        return try {
            val users = getAllUsers().getOrNull() ?: emptyList()
            val songs = getAllSongs().getOrNull() ?: emptyList()
            
            val totalUsers = users.count { it.role == "user" }
            val totalArtists = users.count { it.role == "artist" }
            
            Result.success(
                SystemStats(
                    totalUsers = totalUsers,
                    totalArtists = totalArtists,
                    totalSongs = songs.size
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getReports(): Result<List<ReportDto>> {
        return try {
            val res = supabase.postgrest["reports"].select().decodeList<ReportDto>()
            Result.success(res)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getRevenue(): Result<List<RevenueDto>> {
        return try {
            val res = supabase.postgrest["revenue"].select().decodeList<RevenueDto>()
            Result.success(res)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getAnalytics(): Result<List<AnalyticsDto>> {
        return try {
            val res = supabase.postgrest["analytics"].select().decodeList<AnalyticsDto>()
            Result.success(res)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getSystemSettings(): Result<List<SystemSettingDto>> {
        return try {
            val res = supabase.postgrest["system_settings"].select().decodeList<SystemSettingDto>()
            Result.success(res)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun updateSongStatus(songId: String, status: String): Result<Unit> {
        return try {
            supabase.postgrest["songs"].update(
                buildJsonObject {
                    put("status", status)
                }
            ) {
                filter { eq("id", songId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
