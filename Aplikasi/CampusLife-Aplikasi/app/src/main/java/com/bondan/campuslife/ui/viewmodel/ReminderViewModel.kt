package com.bondan.campuslife.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bondan.campuslife.data.local.entity.Reminder
import com.bondan.campuslife.data.repository.ReminderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReminderViewModel(private val repository: ReminderRepository) : ViewModel() {

    val allReminders: StateFlow<List<Reminder>> = repository.allReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getRemindersByCategory(kategori: String): StateFlow<List<Reminder>> {
        return repository.getRemindersByCategory(kategori)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }
    
    fun getRemindersByStatus(isSelesai: Boolean): StateFlow<List<Reminder>> {
        return repository.getRemindersByStatus(isSelesai)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun insertReminder(reminder: Reminder, onInserted: (Long) -> Unit) {
        viewModelScope.launch {
            val id = repository.insertReminder(reminder)
            onInserted(id)
        }
    }

    fun updateReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.updateReminder(reminder)
        }
    }

    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
        }
    }

    fun toggleReminderStatus(reminder: Reminder) {
        val updatedReminder = reminder.copy(
            status = !reminder.status,
            updatedAt = System.currentTimeMillis()
        )
        updateReminder(updatedReminder)
    }
    
    fun deleteAllReminders() {
        viewModelScope.launch {
            repository.deleteAllReminders()
        }
    }
}

class ReminderViewModelFactory(private val repository: ReminderRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReminderViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ReminderViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
