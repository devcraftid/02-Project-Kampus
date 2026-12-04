package com.smartlife.app.data.api.weather

import com.smartlife.app.data.model.IpLocationResponse
import com.smartlife.app.data.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

interface WeatherApi {
    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current_weather") currentWeather: Boolean = true,
        @Query("hourly") hourly: String = "temperature_2m,relative_humidity_2m"
    ): WeatherResponse

    // Used to detect user location dynamically based on their IP
    @GET
    suspend fun getIpLocation(@Url url: String = "http://ip-api.com/json/"): IpLocationResponse
}
