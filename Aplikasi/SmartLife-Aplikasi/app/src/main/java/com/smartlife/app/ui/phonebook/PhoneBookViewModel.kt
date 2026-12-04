package com.smartlife.app.ui.phonebook

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlife.app.data.model.Contact
import com.smartlife.app.data.repository.ContactRepository
import kotlinx.coroutines.launch

class PhoneBookViewModel : ViewModel() {
    private val repository = ContactRepository()

    private val _contacts = MutableLiveData<List<Contact>>()
    val contacts: LiveData<List<Contact>> = _contacts

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadContacts() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _contacts.value = repository.getContacts()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            _isLoading.value = false
        }
    }

    fun addContact(contact: Contact) {
        viewModelScope.launch {
            try {
                repository.addContact(contact)
                loadContacts()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateContact(contact: Contact) {
        viewModelScope.launch {
            try {
                repository.updateContact(contact)
                loadContacts()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteContact(id: String) {
        viewModelScope.launch {
            try {
                repository.deleteContact(id)
                loadContacts()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
