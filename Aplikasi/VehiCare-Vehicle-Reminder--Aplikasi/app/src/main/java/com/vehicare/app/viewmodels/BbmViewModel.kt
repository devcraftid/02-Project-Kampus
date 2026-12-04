package com.vehicare.app.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.vehicare.app.models.BBM
import com.vehicare.app.storage.JsonStorageManager

class BbmViewModel(application: Application) : AndroidViewModel(application) {

    private val storageManager = JsonStorageManager(application)
    private val fileName = "bbm.json"

    private val _bbmList = MutableLiveData<List<BBM>>()
    val bbmList: LiveData<List<BBM>> get() = _bbmList

    init {
        loadData()
    }

    private fun loadData() {
        val data = storageManager.loadData<BBM>(fileName)
        _bbmList.value = data
    }

    fun addBbm(bbm: BBM) {
        val currentList = _bbmList.value?.toMutableList() ?: mutableListOf()
        currentList.add(bbm)
        _bbmList.value = currentList
        storageManager.saveData(fileName, currentList)
    }

    fun updateBbm(bbm: BBM) {
        val currentList = _bbmList.value?.toMutableList() ?: mutableListOf()
        val index = currentList.indexOfFirst { it.id == bbm.id }
        if (index != -1) {
            currentList[index] = bbm
            _bbmList.value = currentList
            storageManager.saveData(fileName, currentList)
        }
    }

    fun deleteBbm(bbmId: String) {
        val currentList = _bbmList.value?.toMutableList() ?: mutableListOf()
        currentList.removeAll { it.id == bbmId }
        _bbmList.value = currentList
        storageManager.saveData(fileName, currentList)
    }
}
