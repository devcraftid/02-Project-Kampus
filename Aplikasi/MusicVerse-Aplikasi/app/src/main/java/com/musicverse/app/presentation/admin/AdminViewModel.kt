package com.musicverse.app.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicverse.app.domain.repository.AdminRepository
import com.musicverse.app.domain.repository.AdminSongDto
import com.musicverse.app.domain.repository.SystemStats
import com.musicverse.app.domain.repository.UserDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.musicverse.app.domain.repository.ReportDto
import com.musicverse.app.domain.repository.RevenueDto
import com.musicverse.app.domain.repository.AnalyticsDto
import com.musicverse.app.domain.repository.SystemSettingDto

sealed class AdminState {
    object Loading : AdminState()
    data class Success(
        val stats: SystemStats,
        val users: List<UserDto>,
        val songs: List<AdminSongDto>,
        val reports: List<ReportDto>,
        val revenue: List<RevenueDto>,
        val analytics: List<AnalyticsDto>,
        val settings: List<SystemSettingDto>
    ) : AdminState()
    data class Error(val message: String) : AdminState()
}

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _adminState = MutableStateFlow<AdminState>(AdminState.Loading)
    val adminState: StateFlow<AdminState> = _adminState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _adminState.value = AdminState.Loading
            
            val statsResult = adminRepository.getSystemStats()
            val usersResult = adminRepository.getAllUsers()
            val songsResult = adminRepository.getAllSongs()
            val reportsResult = adminRepository.getReports()
            val revenueResult = adminRepository.getRevenue()
            val analyticsResult = adminRepository.getAnalytics()
            val settingsResult = adminRepository.getSystemSettings()

            if (statsResult.isSuccess && usersResult.isSuccess && songsResult.isSuccess) {
                _adminState.value = AdminState.Success(
                    stats = statsResult.getOrNull()!!,
                    users = usersResult.getOrNull()!!,
                    songs = songsResult.getOrNull()!!,
                    reports = reportsResult.getOrNull() ?: emptyList(),
                    revenue = revenueResult.getOrNull() ?: emptyList(),
                    analytics = analyticsResult.getOrNull() ?: emptyList(),
                    settings = settingsResult.getOrNull() ?: emptyList()
                )
            } else {
                val errorMsg = statsResult.exceptionOrNull()?.message 
                    ?: usersResult.exceptionOrNull()?.message 
                    ?: songsResult.exceptionOrNull()?.message 
                    ?: "Failed to load admin data."
                _adminState.value = AdminState.Error("Failed: $errorMsg")
            }
        }
    }

    fun updateSongStatus(songId: String, status: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = adminRepository.updateSongStatus(songId, status)
            if (result.isSuccess) {
                loadData() // Reload data to reflect changes
                onResult(true, "Status lagu berhasil diubah menjadi: $status")
            } else {
                val err = result.exceptionOrNull()?.localizedMessage ?: "Unknown error"
                onResult(false, "Gagal mengubah status: $err")
            }
        }
    }
}
