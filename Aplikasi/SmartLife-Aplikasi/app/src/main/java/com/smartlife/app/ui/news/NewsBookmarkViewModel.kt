package com.smartlife.app.ui.news

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlife.app.data.model.Article
import com.smartlife.app.data.repository.NewsRepository
import kotlinx.coroutines.launch

class NewsBookmarkViewModel : ViewModel() {
    private val repository = NewsRepository()

    private val _bookmarks = MutableLiveData<List<Article>>()
    val bookmarks: LiveData<List<Article>> = _bookmarks

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadBookmarks() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val list = repository.getBookmarks()
                _bookmarks.value = list.map { it.copy(isBookmarked = true) }
            } catch (e: Exception) {
                _error.value = "Gagal memuat bookmark"
                _bookmarks.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun removeBookmark(article: Article) {
        viewModelScope.launch {
            try {
                repository.toggleBookmark(article) // Will remove it since it exists
                loadBookmarks()
            } catch (e: Exception) {
                _error.value = "Gagal menghapus bookmark"
            }
        }
    }
}
