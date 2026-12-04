package com.vehicare.app.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.vehicare.app.models.Servis
import com.vehicare.app.storage.JsonStorageManager

class ServisViewModel(application: Application) : AndroidViewModel(application) {

    private val storageManager = JsonStorageManager(application)
    private val fileName = "servis.json"

    private val _servisList = MutableLiveData<List<Servis>>()
    val servisList: LiveData<List<Servis>> get() = _servisList

    init {
        loadData()
    }

    private fun loadData() {
        val data = storageManager.loadData<Servis>(fileName)
        _servisList.value = data
    }

    fun addServis(servis: Servis) {
        val currentList = _servisList.value?.toMutableList() ?: mutableListOf()
        currentList.add(servis)
        _servisList.value = currentList
        storageManager.saveData(fileName, currentList)
    }

    fun deleteServis(servisId: String) {
        val currentList = _servisList.value?.toMutableList() ?: mutableListOf()
        currentList.removeAll { it.id == servisId }
        _servisList.value = currentList
        storageManager.saveData(fileName, currentList)
    }

    fun updateServis(servis: Servis) {
        val currentList = _servisList.value?.toMutableList() ?: mutableListOf()
        val index = currentList.indexOfFirst { it.id == servis.id }
        if (index != -1) {
            currentList[index] = servis
            _servisList.value = currentList
            storageManager.saveData(fileName, currentList)
        }
    }
}
