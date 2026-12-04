package com.smartlife.app.data.api

import com.smartlife.app.data.model.NewsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApi {
    @GET("top-headlines/category/{category}/us.json")
    suspend fun getTopHeadlines(
        @retrofit2.http.Path("category") category: String
    ): NewsResponse

    @GET("top-headlines/category/general/us.json")
    suspend fun getGeneralNews(): NewsResponse
}
