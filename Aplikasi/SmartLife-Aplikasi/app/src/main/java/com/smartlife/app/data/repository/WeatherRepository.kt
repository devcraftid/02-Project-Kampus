package com.smartlife.app.data.repository

import com.smartlife.app.data.api.weather.WeatherApiClient
import com.smartlife.app.data.model.WeatherResponse

class WeatherRepository {
    suspend fun getWeather(): Pair<WeatherResponse, String> {
        return try {
            // Coba dapatkan lokasi dari IP (http://ip-api.com/json/)
            val ipLocation = WeatherApiClient.instance.getIpLocation()
            val lat = ipLocation.lat ?: -6.2088 // Default Jakarta
            val lon = ipLocation.lon ?: 106.8456
            val city = ipLocation.city ?: "Jakarta"
            
            val response = WeatherApiClient.instance.getWeather(latitude = lat, longitude = lon)
            Pair(response, city)
        } catch (e: Exception) {
            // Jika ip-api gagal (karena cleartext HTTP diblokir atau error), fallback ke Jakarta
            val response = WeatherApiClient.instance.getWeather(latitude = -6.2088, longitude = 106.8456)
            Pair(response, "Jakarta (Fallback)")
        }
    }

    fun getActivitySuggestion(weatherCode: Int?, temperature: Double?): String {
        if (weatherCode == null || temperature == null) return "Data cuaca tidak lengkap."
        
        // WMO Weather interpretation codes
        // 0: Clear sky
        // 1, 2, 3: Mainly clear, partly cloudy, and overcast
        // 45, 48: Fog and depositing rime fog
        // 51, 53, 55: Drizzle: Light, moderate, and dense intensity
        // 56, 57: Freezing Drizzle: Light and dense intensity
        // 61, 63, 65: Rain: Slight, moderate and heavy intensity
        // 66, 67: Freezing Rain: Light and heavy intensity
        // 71, 73, 75: Snow fall: Slight, moderate, and heavy intensity
        // 77: Snow grains
        // 80, 81, 82: Rain showers: Slight, moderate, and violent
        // 85, 86: Snow showers slight and heavy
        // 95: Thunderstorm: Slight or moderate
        // 96, 99: Thunderstorm with slight and heavy hail

        return when (weatherCode) {
            0, 1, 2 -> {
                if (temperature > 30) "Cuaca sangat cerah dan panas. Jangan lupa tabir surya dan minum banyak air!"
                else if (temperature > 20) "Cuaca cerah yang luar biasa! Waktu yang tepat untuk jalan pagi atau olahraga di luar."
                else "Cuaca sejuk dan cerah, cocok untuk aktivitas di luar."
            }
            3 -> "Berawan. Enak untuk bersantai di luar ruangan tanpa terik matahari."
            45, 48 -> "Berkabut. Hati-hati jika sedang berkendara."
            51, 53, 55, 56, 57 -> "Gerimis ringan. Cocok untuk minum kopi sambil mendengarkan musik."
            61, 63, 65, 66, 67, 80, 81, 82 -> "Hujan turun! Tetap di dalam rumah, baca buku atau tonton film favoritmu."
            95, 96, 99 -> "Hujan petir! Jauhi area terbuka dan cabut alat elektronik yang tidak perlu."
            else -> "Cuaca kurang menentu, selalu sedia payung sebelum hujan!"
        }
    }
    
    fun getWeatherDescription(code: Int?): String {
        return when(code) {
            0 -> "Cerah"
            1, 2 -> "Cerah Berawan"
            3 -> "Mendung"
            45, 48 -> "Berkabut"
            51, 53, 55, 56, 57 -> "Gerimis"
            61, 63, 65, 66, 67, 80, 81, 82 -> "Hujan"
            71, 73, 75, 77, 85, 86 -> "Salju"
            95, 96, 99 -> "Hujan Petir"
            else -> "Tidak diketahui"
        }
    }
}
