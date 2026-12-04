package com.smartlife.app.ui.news

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlife.app.data.model.Article
import com.smartlife.app.data.repository.NewsRepository
import kotlinx.coroutines.launch

class NewsViewModel : ViewModel() {
    private val repository = NewsRepository()

    private val _news = MutableLiveData<List<Article>>()
    val news: LiveData<List<Article>> = _news

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadTopHeadlines(category: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val articles = repository.getTopHeadlines(category)
                val checkedArticles = checkBookmarks(articles)
                _news.value = checkedArticles
            } catch (e: Exception) {
                _error.value = e.message
                _news.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun searchNews(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val articles = repository.searchNews(query)
                val checkedArticles = checkBookmarks(articles)
                _news.value = checkedArticles
            } catch (e: Exception) {
                _error.value = e.message
                _news.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun checkBookmarks(articles: List<Article>): List<Article> {
        val bookmarks = try { repository.getBookmarks() } catch (e: Exception) { emptyList() }
        val bookmarkUrls = bookmarks.mapNotNull { it.url }.toSet()
        
        return articles.map { article ->
            if (bookmarkUrls.contains(article.url)) {
                article.copy(isBookmarked = true)
            } else {
                article
            }
        }
    }

    fun toggleBookmark(article: Article) {
        viewModelScope.launch {
            try {
                repository.toggleBookmark(article)
                // Update local list
                val currentList = _news.value?.toMutableList() ?: return@launch
                val index = currentList.indexOfFirst { it.url == article.url }
                if (index != -1) {
                    val updatedArticle = currentList[index].copy(isBookmarked = !currentList[index].isBookmarked)
                    currentList[index] = updatedArticle
                    _news.value = currentList
                }
            } catch (e: Exception) {
                _error.value = "Gagal memodifikasi bookmark"
            }
        }
    }
}
