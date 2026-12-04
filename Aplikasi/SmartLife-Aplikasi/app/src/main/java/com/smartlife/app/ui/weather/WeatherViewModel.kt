package com.smartlife.app.ui.weather

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlife.app.data.model.WeatherResponse
import com.smartlife.app.data.repository.WeatherRepository
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {
    private val repository = WeatherRepository()

    private val _weatherData = MutableLiveData<Pair<WeatherResponse, String>>()
    val weatherData: LiveData<Pair<WeatherResponse, String>> = _weatherData
    
    private val _suggestion = MutableLiveData<String>()
    val suggestion: LiveData<String> = _suggestion

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    fun loadWeather() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val data = repository.getWeather()
                _weatherData.value = data
                
                val current = data.first.currentWeather
                val sugg = repository.getActivitySuggestion(current?.weathercode, current?.temperature)
                _suggestion.value = sugg
                
            } catch (e: Exception) {
                _error.value = "Gagal memuat data cuaca: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun getWeatherDesc(code: Int?) = repository.getWeatherDescription(code)
}
