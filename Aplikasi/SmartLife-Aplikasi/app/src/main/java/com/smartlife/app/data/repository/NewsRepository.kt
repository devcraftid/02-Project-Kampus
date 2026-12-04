package com.smartlife.app.data.repository

import com.google.firebase.firestore.Query
import com.smartlife.app.data.api.NewsApiClient
import com.smartlife.app.data.firebase.FirebaseManager
import com.smartlife.app.data.model.Article
import kotlinx.coroutines.tasks.await
import java.util.UUID

class NewsRepository {
    private val uid get() = FirebaseManager.currentUid ?: throw Exception("User not logged in")
    private val bookmarksCol get() = FirebaseManager.firestore.collection("users").document(uid).collection("newsBookmarks")

    suspend fun getTopHeadlines(category: String? = null): List<Article> {
        val response = if (category.isNullOrEmpty()) {
            NewsApiClient.instance.getGeneralNews()
        } else {
            NewsApiClient.instance.getTopHeadlines(category = category)
        }
        return response.articles
    }

    suspend fun searchNews(query: String): List<Article> {
        // saurav.tech does not support search directly.
        // We will fetch general news and filter it locally.
        val response = NewsApiClient.instance.getGeneralNews()
        val allArticles = response.articles
        val lowerQuery = query.lowercase()
        return allArticles.filter { article ->
            (article.title?.lowercase()?.contains(lowerQuery) == true) ||
            (article.description?.lowercase()?.contains(lowerQuery) == true)
        }
    }

    suspend fun getBookmarks(): List<Article> {
        return bookmarksCol
            .orderBy("publishedAt", Query.Direction.DESCENDING)
            .get()
            .await()
            .toObjects(Article::class.java)
    }

    suspend fun toggleBookmark(article: Article): Boolean {
        // Cari apakah artikel sudah di-bookmark berdasarkan URL (karena API tidak memberikan ID unik)
        val existing = bookmarksCol.whereEqualTo("url", article.url).get().await()
        if (existing.isEmpty) {
            val docRef = bookmarksCol.document()
            val savedArticle = article.copy(id = docRef.id, isBookmarked = true)
            docRef.set(savedArticle).await()
            return true // Berhasil ditambah
        } else {
            for (doc in existing.documents) {
                doc.reference.delete().await()
            }
            return false // Berhasil dihapus
        }
    }
    
    suspend fun isBookmarked(url: String?): Boolean {
        if (url.isNullOrEmpty()) return false
        val existing = bookmarksCol.whereEqualTo("url", url).get().await()
        return !existing.isEmpty
    }
}
