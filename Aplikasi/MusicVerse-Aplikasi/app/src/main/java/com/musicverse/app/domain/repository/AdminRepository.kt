package com.musicverse.app.domain.repository

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: String,
    val email: String,
    val display_name: String? = null,
    val role: String? = null,
    val avatar_url: String? = null,
    val is_banned: Boolean? = false
)

@Serializable
data class AdminSongDto(
    val id: String,
    val title: String,
    val artist_id: String? = null,
    val stream_count: Long? = 0,
    val status: String? = "pending"
)

data class SystemStats(
    val totalUsers: Int,
    val totalArtists: Int,
    val totalSongs: Int,
    val totalRevenue: Double = 0.0
)

@Serializable
data class ReportDto(
    val id: String,
    val reporter_id: String,
    val target_id: String,
    val target_type: String,
    val reason: String,
    val status: String,
    val created_at: String
)

@Serializable
data class RevenueDto(
    val id: String,
    val transaction_date: String,
    val amount_usd: Double,
    val source: String
)

@Serializable
data class AnalyticsDto(
    val id: String,
    val snapshot_date: String,
    val active_users: Long,
    val new_signups: Long,
    val total_streams: Long
)

@Serializable
data class SystemSettingDto(
    val setting_key: String,
    val setting_value: String,
    val description: String? = null
)

interface AdminRepository {
    suspend fun getAllUsers(): Result<List<UserDto>>
    suspend fun getAllSongs(): Result<List<AdminSongDto>>
    suspend fun getSystemStats(): Result<SystemStats>
    suspend fun getReports(): Result<List<ReportDto>>
    suspend fun getRevenue(): Result<List<RevenueDto>>
    suspend fun getAnalytics(): Result<List<AnalyticsDto>>
    suspend fun getSystemSettings(): Result<List<SystemSettingDto>>
    suspend fun updateSongStatus(songId: String, status: String): Result<Unit>
}
