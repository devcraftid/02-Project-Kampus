package com.smartlife.app.ui.activity

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlife.app.data.model.Activity
import com.smartlife.app.data.repository.ActivityRepository
import kotlinx.coroutines.launch

class ActivityViewModel : ViewModel() {

    private val repository = ActivityRepository()

    private val _activities = MutableLiveData<List<Activity>>()
    val activities: LiveData<List<Activity>> = _activities

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var currentFilter = "all"
    private var allActivities = listOf<Activity>()

    fun loadActivities() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                allActivities = repository.getAllActivities()
                applyFilter(currentFilter)
                _error.value = null
            } catch (e: Exception) {
                allActivities = emptyList()
                applyFilter(currentFilter)
                _error.value = "Gagal memuat aktivitas: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun applyFilter(filter: String) {
        currentFilter = filter
        _activities.value = when (filter) {
            "todo" -> allActivities.filter { it.status != "Selesai" }
            "done" -> allActivities.filter { it.status == "Selesai" }
            "high" -> allActivities.filter { it.priority == "Tinggi" }
            else -> allActivities
        }
    }

    fun searchActivities(query: String) {
        _activities.value = allActivities.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
        }
    }

    fun addActivity(activity: Activity) {
        viewModelScope.launch {
            try {
                repository.addActivity(activity)
                loadActivities()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun updateActivity(activity: Activity) {
        viewModelScope.launch {
            try {
                repository.updateActivity(activity)
                loadActivities()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun deleteActivity(activityId: String) {
        viewModelScope.launch {
            try {
                repository.deleteActivity(activityId)
                loadActivities()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun updateActivityStatus(activityId: String, isDone: Boolean) {
        viewModelScope.launch {
            try {
                val status = if (isDone) "Selesai" else "Belum Dimulai"
                repository.updateStatus(activityId, status)
                loadActivities()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}
