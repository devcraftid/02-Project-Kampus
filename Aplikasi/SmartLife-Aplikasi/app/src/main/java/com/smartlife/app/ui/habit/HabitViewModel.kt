package com.smartlife.app.ui.habit

import androidx.lifecycle.*
import com.smartlife.app.data.model.Habit
import com.smartlife.app.data.model.HabitLog
import com.smartlife.app.data.repository.HabitRepository
import kotlinx.coroutines.launch

class HabitViewModel : ViewModel() {
    private val repository = HabitRepository()
    private val _habits = MutableLiveData<List<Habit>>()
    val habits: LiveData<List<Habit>> = _habits
    private val _todayLogs = MutableLiveData<List<HabitLog>>()
    val todayLogs: LiveData<List<HabitLog>> = _todayLogs
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadHabits() {
        viewModelScope.launch {
            _isLoading.value = true
            try { _habits.value = repository.getAllHabits(); _todayLogs.value = repository.getTodayLogs() }
            catch (_: Exception) {}
            _isLoading.value = false
        }
    }

    fun addHabit(habit: Habit) { viewModelScope.launch { try { repository.addHabit(habit); loadHabits() } catch (_: Exception) {} } }
    fun updateHabit(habit: Habit) { viewModelScope.launch { try { repository.updateHabit(habit); loadHabits() } catch (_: Exception) {} } }
    fun deleteHabit(id: String) { viewModelScope.launch { try { repository.deleteHabit(id); loadHabits() } catch (_: Exception) {} } }
    fun logHabit(habitId: String, count: Int, target: Int) { viewModelScope.launch { try { repository.logHabit(habitId, count, target); _todayLogs.value = repository.getTodayLogs() } catch (_: Exception) {} } }
}
