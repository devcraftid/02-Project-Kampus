package com.smartlife.app.ui.health

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlife.app.data.model.HealthProfile
import com.smartlife.app.data.model.WaterLog
import com.smartlife.app.data.model.WeightHistory
import com.smartlife.app.data.repository.HealthRepository
import kotlinx.coroutines.launch

class HealthViewModel : ViewModel() {

    private val repository = HealthRepository()

    private val _profile = MutableLiveData<HealthProfile?>()
    val profile: LiveData<HealthProfile?> = _profile

    private val _weightHistory = MutableLiveData<List<WeightHistory>>()
    val weightHistory: LiveData<List<WeightHistory>> = _weightHistory
    
    private val _todayWaterLog = MutableLiveData<WaterLog?>()
    val todayWaterLog: LiveData<WaterLog?> = _todayWaterLog

    private val _exercises = MutableLiveData<List<com.smartlife.app.data.model.ExerciseLog>>()
    val exercises: LiveData<List<com.smartlife.app.data.model.ExerciseLog>> = _exercises

    private val _sleepLogs = MutableLiveData<List<com.smartlife.app.data.model.SleepLog>>()
    val sleepLogs: LiveData<List<com.smartlife.app.data.model.SleepLog>> = _sleepLogs

    private val _healthChecks = MutableLiveData<List<com.smartlife.app.data.model.HealthCheckLog>>()
    val healthChecks: LiveData<List<com.smartlife.app.data.model.HealthCheckLog>> = _healthChecks

    private val _menstrualLogs = MutableLiveData<List<com.smartlife.app.data.model.MenstrualLog>>()
    val menstrualLogs: LiveData<List<com.smartlife.app.data.model.MenstrualLog>> = _menstrualLogs

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadHealthData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _profile.value = repository.getProfile()
                _weightHistory.value = repository.getWeightHistory()
                _todayWaterLog.value = repository.getWaterLogToday()
                _exercises.value = repository.getExercises()
                _sleepLogs.value = repository.getSleepLogs()
                _healthChecks.value = repository.getHealthChecks()
                _menstrualLogs.value = repository.getMenstrualLogs()
            } catch (e: Exception) {
                // Ignore or handle
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveProfile(profile: HealthProfile) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.saveProfile(profile)
                _profile.value = profile
            } catch (e: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addWeightLog(weightKg: Float, heightCm: Float) {
        viewModelScope.launch {
            try {
                val heightM = heightCm / 100f
                val bmi = if (heightM > 0) weightKg / (heightM * heightM) else 0f
                repository.addWeightLog(weightKg, bmi)
                _weightHistory.value = repository.getWeightHistory()
                
                // Update profile with new weight
                val p = _profile.value
                if (p != null) {
                    val updated = p.copy(weightKg = weightKg)
                    repository.saveProfile(updated)
                    _profile.value = updated
                }
            } catch (e: Exception) {
            }
        }
    }

    fun addWaterGlass() {
        viewModelScope.launch {
            try {
                val log = _todayWaterLog.value
                val newGlasses = (log?.totalGlasses ?: 0) + 1
                val target = log?.targetGlasses ?: 8
                repository.updateWaterLogToday(newGlasses, target)
                _todayWaterLog.value = repository.getWaterLogToday()
            } catch (e: Exception) {
            }
        }
    }
    
    fun removeWaterGlass() {
        viewModelScope.launch {
            try {
                val log = _todayWaterLog.value
                val newGlasses = (log?.totalGlasses ?: 0) - 1
                if (newGlasses >= 0) {
                    val target = log?.targetGlasses ?: 8
                    repository.updateWaterLogToday(newGlasses, target)
                    _todayWaterLog.value = repository.getWaterLogToday()
                }
            } catch (e: Exception) {
            }
        }
    }

    fun addExercise(log: com.smartlife.app.data.model.ExerciseLog) {
        viewModelScope.launch {
            try {
                repository.addExercise(log)
                _exercises.value = repository.getExercises()
            } catch (e: Exception) {
            }
        }
    }

    fun addSleepLog(log: com.smartlife.app.data.model.SleepLog) {
        viewModelScope.launch {
            try {
                repository.addSleepLog(log)
                _sleepLogs.value = repository.getSleepLogs()
            } catch (e: Exception) {
            }
        }
    }

    fun addHealthCheck(log: com.smartlife.app.data.model.HealthCheckLog) {
        viewModelScope.launch {
            try {
                repository.addHealthCheck(log)
                _healthChecks.value = repository.getHealthChecks()
            } catch (e: Exception) {
            }
        }
    }

    fun addMenstrualLog(log: com.smartlife.app.data.model.MenstrualLog) {
        viewModelScope.launch {
            try {
                repository.addMenstrualLog(log)
                _menstrualLogs.value = repository.getMenstrualLogs()
            } catch (e: Exception) {
            }
        }
    }
}
