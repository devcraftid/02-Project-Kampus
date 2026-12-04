package com.vehicare.app.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.vehicare.app.models.SimData
import com.vehicare.app.storage.JsonStorageManager

class SimViewModel(application: Application) : AndroidViewModel(application) {

    private val storageManager = JsonStorageManager(application)
    private val fileName = "sim.json"

    private val _simList = MutableLiveData<List<SimData>>()
    val simList: LiveData<List<SimData>> = _simList

    init {
        loadSimData()
    }

    private fun loadSimData() {
        val data = storageManager.loadData<SimData>(fileName)
        _simList.value = data
    }

    fun addSim(sim: SimData) {
        val currentList = _simList.value?.toMutableList() ?: mutableListOf()
        currentList.add(sim)
        _simList.value = currentList
        storageManager.saveData(fileName, currentList)
    }

    fun updateSim(sim: SimData) {
        val currentList = _simList.value?.toMutableList() ?: return
        val index = currentList.indexOfFirst { it.id == sim.id }
        if (index != -1) {
            currentList[index] = sim
            _simList.value = currentList
            storageManager.saveData(fileName, currentList)
        }
    }

    fun deleteSim(sim: SimData) {
        val currentList = _simList.value?.toMutableList() ?: return
        currentList.removeIf { it.id == sim.id }
        _simList.value = currentList
        storageManager.saveData(fileName, currentList)
    }
}
