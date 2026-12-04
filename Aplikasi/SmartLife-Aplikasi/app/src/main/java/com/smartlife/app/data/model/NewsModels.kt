package com.smartlife.app.data.model

import com.google.gson.annotations.SerializedName

data class NewsResponse(
    @SerializedName("status") val status: String,
    @SerializedName("totalResults") val totalResults: Int,
    @SerializedName("articles") val articles: List<Article>
)

data class Article(
    @SerializedName("title") val title: String? = "",
    @SerializedName("description") val description: String? = "",
    @SerializedName("url") val url: String? = "",
    @SerializedName("urlToImage") val urlToImage: String? = "",
    @SerializedName("publishedAt") val publishedAt: String? = "",
    @SerializedName("source") val source: Source? = null,
    
    // For Firestore Bookmark purposes
    var id: String = "",
    var isBookmarked: Boolean = false,
    var category: String = ""
) {
    // Zero-argument constructor for Firestore
    constructor() : this("", "", "", "", "", null, "", false, "")
}

data class Source(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = ""
) {
    // Zero-argument constructor for Firestore
    constructor() : this(null, "")
}
