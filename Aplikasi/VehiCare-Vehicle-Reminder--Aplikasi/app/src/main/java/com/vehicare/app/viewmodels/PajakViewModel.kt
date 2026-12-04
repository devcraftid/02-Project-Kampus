package com.vehicare.app.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.vehicare.app.models.Pajak
import com.vehicare.app.storage.JsonStorageManager

class PajakViewModel(application: Application) : AndroidViewModel(application) {

    private val storageManager = JsonStorageManager(application)
    private val fileName = "pajak.json"

    private val _pajakList = MutableLiveData<List<Pajak>>()
    val pajakList: LiveData<List<Pajak>> get() = _pajakList

    init {
        loadData()
    }

    private fun loadData() {
        val data = storageManager.loadData<Pajak>(fileName)
        _pajakList.value = data
    }

    fun addPajak(pajak: Pajak) {
        val currentList = _pajakList.value?.toMutableList() ?: mutableListOf()
        currentList.add(pajak)
        _pajakList.value = currentList
        storageManager.saveData(fileName, currentList)
    }

    fun deletePajak(pajakId: String) {
        val currentList = _pajakList.value?.toMutableList() ?: mutableListOf()
        currentList.removeAll { it.id == pajakId }
        _pajakList.value = currentList
        storageManager.saveData(fileName, currentList)
    }

    fun updatePajak(pajak: Pajak) {
        val currentList = _pajakList.value?.toMutableList() ?: mutableListOf()
        val index = currentList.indexOfFirst { it.id == pajak.id }
        if (index != -1) {
            currentList[index] = pajak
            _pajakList.value = currentList
            storageManager.saveData(fileName, currentList)
        }
    }
}
