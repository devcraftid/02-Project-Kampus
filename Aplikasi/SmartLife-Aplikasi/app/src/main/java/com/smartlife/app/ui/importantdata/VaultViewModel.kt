package com.smartlife.app.ui.importantdata

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlife.app.data.model.VaultAlbum
import com.smartlife.app.data.model.VaultMedia
import com.smartlife.app.data.repository.VaultRepository
import kotlinx.coroutines.launch

class VaultViewModel : ViewModel() {

    private val repository = VaultRepository()

    private val _albums = MutableLiveData<List<VaultAlbum>>()
    val albums: LiveData<List<VaultAlbum>> = _albums

    private val _media = MutableLiveData<List<VaultMedia>>()
    val media: LiveData<List<VaultMedia>> = _media

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadAlbums() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _albums.value = repository.getAlbums()
            } catch (e: Exception) {
                _albums.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addAlbum(name: String) {
        viewModelScope.launch {
            try {
                repository.saveAlbum(VaultAlbum(name = name))
                loadAlbums()
            } catch (e: Exception) {
                // handle error
            }
        }
    }

    fun loadMediaByAlbum(albumId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _media.value = repository.getMediaByAlbum(albumId)
            } catch (e: Exception) {
                _media.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadMediaByType(type: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _media.value = repository.getMediaByType(type)
            } catch (e: Exception) {
                _media.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addMedia(media: VaultMedia) {
        viewModelScope.launch {
            try {
                repository.saveMedia(media)
                // Reload
                if (media.albumId != null) {
                    loadMediaByAlbum(media.albumId)
                } else {
                    loadMediaByType(media.type)
                }
            } catch (e: Exception) {
                // handle error
            }
        }
    }

    fun deleteMedia(media: VaultMedia) {
        viewModelScope.launch {
            try {
                repository.deleteMedia(media.id)
                if (media.albumId != null) {
                    loadMediaByAlbum(media.albumId)
                } else {
                    loadMediaByType(media.type)
                }
            } catch (e: Exception) {
                // handle error
            }
        }
    }
}
