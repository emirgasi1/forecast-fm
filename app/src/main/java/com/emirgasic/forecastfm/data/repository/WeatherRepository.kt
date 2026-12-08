package com.emirgasic.forecastfm.data.repository

import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.data.local.datastore.WeatherCacheManager
import com.emirgasic.forecastfm.data.model.Forecast
import com.emirgasic.forecastfm.data.model.Weather
import com.emirgasic.forecastfm.data.model.WeatherData
import com.emirgasic.forecastfm.network.weather.WeatherApi

class WeatherRepository(
    private val weatherApi: WeatherApi = WeatherApi(),
    private val cacheManager: WeatherCacheManager? = null
) {

    @Volatile
    private var hasFetchedInSession: Boolean = false

    suspend fun getWeather(
        location: String,
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean = false,
        onlyOnAppLoad: Boolean = false
    ): WeatherData {
        if (!forceRefresh && cacheManager != null) {
            val cachedData = cacheManager.getCachedWeatherData()
            if (cachedData != null) {
                return refreshIcons(cachedData)
            }
        }

        if (onlyOnAppLoad && hasFetchedInSession && !forceRefresh && cacheManager != null) {
            cacheManager.getLastKnownWeatherData()?.let { lastKnown ->
                return refreshIcons(lastKnown)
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

            hasFetchedInSession = true
            cacheManager?.saveWeatherData(data)

            data
        } catch (e: Exception) {
            val fallback = cacheManager?.getLastKnownWeatherData()
            if (fallback != null) {
                return refreshIcons(fallback)
            }
            throw Exception("No internet and no cached weather available")
        }
    }

    private fun refreshIcons(data: WeatherData): WeatherData {
        return data.copy(
            weather = data.weather.copy(icon = conditionToIcon(data.weather.condition)),
            hourly = data.hourly,
            daily = data.daily.take(5)
        )
    }

    private fun conditionToIcon(condition: String): Int {
        val normalized = condition.trim().lowercase()
        return when {
            normalized.contains("snow") || normalized.contains("sleet") ||
                    normalized.contains("blizzard") || normalized.contains("ice") ->
                R.drawable.snowflake
            normalized.contains("thunder") || normalized.contains("storm") ->
                R.drawable.cloud_rain_wind
            normalized.contains("drizzle") || normalized.contains("rain") || normalized.contains("shower") ->
                R.drawable.cloud_sun_rain
            normalized.contains("partly") || normalized.contains("cloud") ||
                    normalized.contains("overcast") || normalized.contains("mist") || normalized.contains("fog") ->
                R.drawable.cloud_sun
            normalized.contains("sun") || normalized.contains("clear") ->
                R.drawable.sun
            else ->
                R.drawable.cloud_sun
        }
    }
}