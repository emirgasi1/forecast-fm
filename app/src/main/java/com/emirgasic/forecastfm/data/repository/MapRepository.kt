package com.emirgasic.forecastfm.data.repository



import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.data.model.MapRecommendation

class MapRepository {

    fun getRecommendations(): List<MapRecommendation> {

        return listOf(
            MapRecommendation(
                location = "Baščaršija",
                latitude = 43.8599,
                longitude = 18.4317,
                temperature = "22°C",
                weather = "Sunny",
                weatherIcon = R.drawable.sun,
                music = "Coffee House Vibes",
                outfit = "Light Jacket + Jeans"
            ),

            MapRecommendation(
                location = "Ilidža",
                latitude = 43.8337,
                longitude = 18.3006,
                temperature = "21°C",
                weather = "Cloudy",
                weatherIcon = R.drawable.cloud_rain_wind,
                music = "Relaxing Afternoon",
                outfit = "Hoodie + Sneakers"
            )
        )
    }

    fun getRecommendation(location: String): MapRecommendation? {

        return getRecommendations()
            .find {
                it.location == location
            }
    }
}