package com.vehicare.app.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.vehicare.app.models.Kendaraan
import com.vehicare.app.storage.JsonStorageManager

class KendaraanViewModel(application: Application) : AndroidViewModel(application) {

    private val storageManager = JsonStorageManager(application)
    private val fileName = "kendaraan.json"

    private val _kendaraanList = MutableLiveData<List<Kendaraan>>()
    val kendaraanList: LiveData<List<Kendaraan>> get() = _kendaraanList

    init {
        loadData()
    }

    private fun loadData() {
        val data = storageManager.loadData<Kendaraan>(fileName)
        _kendaraanList.value = data
    }

    fun addKendaraan(kendaraan: Kendaraan) {
        val currentList = _kendaraanList.value?.toMutableList() ?: mutableListOf()
        currentList.add(kendaraan)
        _kendaraanList.value = currentList
        storageManager.saveData(fileName, currentList)
    }

    fun updateKendaraan(kendaraan: Kendaraan) {
        val currentList = _kendaraanList.value?.toMutableList() ?: mutableListOf()
        val index = currentList.indexOfFirst { it.id == kendaraan.id }
        if (index != -1) {
            currentList[index] = kendaraan
            _kendaraanList.value = currentList
            storageManager.saveData(fileName, currentList)
        }
    }

    fun deleteKendaraan(kendaraanId: String) {
        val currentList = _kendaraanList.value?.toMutableList() ?: mutableListOf()
        currentList.removeAll { it.id == kendaraanId }
        _kendaraanList.value = currentList
        storageManager.saveData(fileName, currentList)
    }
}
