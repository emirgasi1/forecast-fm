package com.emirgasic.forecastfm.data.repository

import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.data.local.datastore.WeatherCacheManager
import com.emirgasic.forecastfm.data.model.Forecast
import com.emirgasic.forecastfm.data.model.Weather
import com.emirgasic.forecastfm.data.model.WeatherData
import com.emirgasic.forecastfm.network.weather.WeatherApi
import kotlin.math.roundToInt

class WeatherRepository(
    private val weatherApi: WeatherApi = WeatherApi(),
    private val cacheManager: WeatherCacheManager? = null
) {

    suspend fun getWeather(
        location: String,
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean = false
    ): WeatherData {

        if (!forceRefresh && cacheManager != null) {
            val cachedData = cacheManager.getCachedWeatherData()
            if (cachedData != null) {
                return cachedData
            }
        }

        return try {
            val response = weatherApi.getWeather(
                location = location,
                latitude = latitude,
                longitude = longitude
            )

            val weather = Weather(
                location = response.location,
                temperature = response.temperature,
                condition = response.condition,
                feelsLike = response.feelsLike,
                humidity = response.humidity,
                wind = response.wind,
                uvIndex = response.uvIndex,
                airQuality = response.airQuality,
                icon = conditionToIcon(response.condition)
            )

            val hourly = response.hourly.map { forecast ->
                Forecast(
                    time = forecast.time,
                    icon = conditionToIcon(forecast.condition),
                    temperature = forecast.temperature
                )
            }

            val daily = response.daily.take(5).map { forecast ->
                Forecast(
                    time = forecast.time,
                    icon = conditionToIcon(forecast.condition),
                    temperature = forecast.temperature
                )
            }

            val data = WeatherData(weather = weather, hourly = hourly, daily = daily)

            cacheManager?.saveWeatherData(data)

            data

        } catch (e: Exception) {
            val fallback = cacheManager?.getLastKnownWeatherData()
            if (fallback != null) {
                return fallback
            }
            throw Exception("No internet and no cached weather available")
        }
    }

    private fun conditionToIcon(condition: String): Int {
        val normalized = condition.trim().lowercase()
        return when {
            normalized.contains("thunder") || normalized.contains("storm") ->
                R.drawable.cloud_rain_wind
            normalized.contains("drizzle") || normalized.contains("rain") || normalized.contains("shower") ->
                R.drawable.cloud_rain_wind
            normalized.contains("partly") ->
                R.drawable.cloud_sun_rain
            normalized.contains("cloud") || normalized.contains("overcast") || normalized.contains("mist") || normalized.contains("fog") ->
                R.drawable.cloud_sun
            normalized.contains("sun") || normalized.contains("clear") ->
                R.drawable.sun
            else ->
                R.drawable.cloud_sun
        }
    }
}