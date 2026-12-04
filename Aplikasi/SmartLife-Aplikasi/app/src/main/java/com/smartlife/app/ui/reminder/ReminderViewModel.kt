package com.smartlife.app.ui.reminder

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlife.app.data.model.Reminder
import com.smartlife.app.data.repository.ReminderRepository
import kotlinx.coroutines.launch

class ReminderViewModel : ViewModel() {
    private val repository = ReminderRepository()

    private val _reminders = MutableLiveData<List<Reminder>>()
    val reminders: LiveData<List<Reminder>> = _reminders

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadReminders() {
        viewModelScope.launch {
            _isLoading.value = true
            try { _reminders.value = repository.getAllReminders() }
            catch (e: Exception) { _reminders.value = emptyList() }
            finally { _isLoading.value = false }
        }
    }

    fun addReminder(reminder: Reminder) {
        viewModelScope.launch {
            try { repository.addReminder(reminder); loadReminders() }
            catch (e: Exception) { }
        }
    }

    fun updateReminder(reminder: Reminder) {
        viewModelScope.launch {
            try { repository.updateReminder(reminder); loadReminders() }
            catch (e: Exception) { }
        }
    }

    fun deleteReminder(reminderId: String) {
        viewModelScope.launch {
            try { repository.deleteReminder(reminderId); loadReminders() }
            catch (e: Exception) { }
        }
    }
}
