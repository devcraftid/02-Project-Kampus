package com.smartlife.app.ui.importantdata

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlife.app.data.model.ImportantDocument
import com.smartlife.app.data.repository.ImportantDataRepository
import kotlinx.coroutines.launch

class ImportantDataViewModel : ViewModel() {
    private val repository = ImportantDataRepository()

    private val _documents = MutableLiveData<List<ImportantDocument>>()
    val documents: LiveData<List<ImportantDocument>> = _documents

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadDocuments() {
        viewModelScope.launch {
            _isLoading.value = true
            try { 
                _documents.value = repository.getAllDocuments() 
                _error.value = null
            }
            catch (e: Exception) { 
                _documents.value = emptyList() 
                _error.value = "Gagal memuat: ${e.message}"
            }
            finally { _isLoading.value = false }
        }
    }

    fun addDocument(document: ImportantDocument) {
        viewModelScope.launch {
            try { 
                repository.saveDocument(document)
                _error.value = null
                loadDocuments() 
            }
            catch (e: Exception) {
                _error.value = "Gagal menyimpan: ${e.message}"
            }
        }
    }

    fun updateDocument(document: ImportantDocument) {
        viewModelScope.launch {
            try { 
                repository.saveDocument(document)
                _error.value = null
                loadDocuments() 
            }
            catch (e: Exception) {
                _error.value = "Gagal menyimpan: ${e.message}"
            }
        }
    }

    fun deleteDocument(id: String) {
        viewModelScope.launch {
            try { 
                repository.deleteDocument(id)
                _error.value = null
                loadDocuments() 
            }
            catch (e: Exception) {
                _error.value = "Gagal menghapus: ${e.message}"
            }
        }
    }
}
