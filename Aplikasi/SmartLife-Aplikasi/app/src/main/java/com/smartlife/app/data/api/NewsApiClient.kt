package com.smartlife.app.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NewsApiClient {
    private const val BASE_URL = "https://saurav.tech/NewsAPI/"
    
    // API Key tidak diperlukan untuk saurav.tech
    const val API_KEY = ""

    val instance: NewsApi by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        retrofit.create(NewsApi::class.java)
    }
}
