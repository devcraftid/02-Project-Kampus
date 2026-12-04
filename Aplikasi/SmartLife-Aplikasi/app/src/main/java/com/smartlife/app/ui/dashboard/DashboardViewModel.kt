package com.smartlife.app.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlife.app.data.model.Activity
import com.smartlife.app.data.model.Habit
import com.smartlife.app.data.model.HabitLog
import com.smartlife.app.data.model.Reminder
import com.smartlife.app.data.repository.ActivityRepository
import com.smartlife.app.data.repository.FinanceRepository
import com.smartlife.app.data.repository.HabitRepository
import com.smartlife.app.data.repository.ReminderRepository
import com.smartlife.app.data.repository.NewsRepository
import com.smartlife.app.data.repository.UserRepository
import kotlinx.coroutines.launch
import java.util.Calendar

class DashboardViewModel : ViewModel() {

    private val activityRepository = ActivityRepository()
    private val reminderRepository = ReminderRepository()
    private val financeRepository = FinanceRepository()
    private val habitRepository = HabitRepository()
    private val userRepository = UserRepository()
    private val newsRepository = NewsRepository()
    private val weatherRepository = com.smartlife.app.data.repository.WeatherRepository()

    private val _userName = MutableLiveData<String>()
    val userName: LiveData<String> = _userName

    private val _weatherData = MutableLiveData<com.smartlife.app.data.model.WeatherResponse?>()
    val weatherData: LiveData<com.smartlife.app.data.model.WeatherResponse?> = _weatherData
    
    private val _weatherDesc = MutableLiveData<String>()
    val weatherDesc: LiveData<String> = _weatherDesc

    private val _topNews = MutableLiveData<List<com.smartlife.app.data.model.Article>>()
    val topNews: LiveData<List<com.smartlife.app.data.model.Article>> = _topNews

    private val _todayActivities = MutableLiveData<List<Activity>>()
    val todayActivities: LiveData<List<Activity>> = _todayActivities

    private val _nextReminder = MutableLiveData<Reminder?>()
    val nextReminder: LiveData<Reminder?> = _nextReminder

    private val _totalBalance = MutableLiveData<Double>()
    val totalBalance: LiveData<Double> = _totalBalance

    private val _monthlyIncome = MutableLiveData<Double>()
    val monthlyIncome: LiveData<Double> = _monthlyIncome

    private val _monthlyExpense = MutableLiveData<Double>()
    val monthlyExpense: LiveData<Double> = _monthlyExpense

    private val _habits = MutableLiveData<List<Habit>>()
    val habits: LiveData<List<Habit>> = _habits

    private val _todayLogs = MutableLiveData<List<HabitLog>>()
    val todayLogs: LiveData<List<HabitLog>> = _todayLogs

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadDashboardData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // User name
                val user = userRepository.getCurrentUserProfile()
                _userName.value = user?.fullName?.split(" ")?.firstOrNull() ?: "Pengguna"

                // Activities - get recent pending activities instead of just today's
                val allActs = activityRepository.getAllActivities()
                val pendingActs = allActs.filter { it.status != "Selesai" }.take(5)
                _todayActivities.value = pendingActs

                // Reminder
                _nextReminder.value = reminderRepository.getNextReminder()

                // Finance
                val cal = Calendar.getInstance()
                val year = cal.get(Calendar.YEAR)
                val month = cal.get(Calendar.MONTH) + 1
                _totalBalance.value = financeRepository.getTotalBalance()
                _monthlyIncome.value = financeRepository.getMonthlyIncome(year, month)
                _monthlyExpense.value = financeRepository.getMonthlyExpense(year, month)

                // Habits
                _habits.value = habitRepository.getAllHabits()
                _todayLogs.value = habitRepository.getTodayLogs()

                // News
                try {
                    val newsList = newsRepository.getTopHeadlines()
                    _topNews.value = newsList.take(5) // Limit to 5 for dashboard
                } catch (e: Exception) {
                    _topNews.value = emptyList()
                }

                // Weather
                try {
                    val wData = weatherRepository.getWeather()
                    _weatherData.value = wData.first
                    _weatherDesc.value = weatherRepository.getWeatherDescription(wData.first.currentWeather?.weathercode)
                } catch (e: Exception) {
                    _weatherData.value = null
                    _weatherDesc.value = "Gagal memuat cuaca"
                }

            } catch (e: Exception) {
                // Set default empty states so UI doesn't remain blank
                if (_userName.value == null) _userName.value = "Pengguna"
                _todayActivities.value = emptyList()
                _nextReminder.value = null
                _totalBalance.value = 0.0
                _monthlyIncome.value = 0.0
                _monthlyExpense.value = 0.0
                _habits.value = emptyList()
                _todayLogs.value = emptyList()
                _topNews.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateActivityStatus(activityId: String, isDone: Boolean) {
        viewModelScope.launch {
            try {
                val status = if (isDone) "Selesai" else "Belum Dimulai"
                activityRepository.updateStatus(activityId, status)
                // Refresh with pending activities
                val allActs = activityRepository.getAllActivities()
                val pendingActs = allActs.filter { it.status != "Selesai" }.take(5)
                _todayActivities.value = pendingActs
            } catch (e: Exception) { /* ignore */ }
        }
    }
}
