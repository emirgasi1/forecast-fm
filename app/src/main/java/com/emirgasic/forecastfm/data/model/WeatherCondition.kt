package com.emirgasic.forecastfm.data.model

import androidx.annotation.DrawableRes
import com.emirgasic.forecastfm.R

enum class WeatherCondition(
    val displayName: String,
    @DrawableRes val iconRes: Int
) {
    SUNNY("Sunny", R.drawable.sun),
    PARTLY_CLOUDY("Partly Cloudy", R.drawable.cloud_sun),
    CLOUDY("Cloudy", R.drawable.cloud_sun),
    FOGGY("Foggy", R.drawable.cloud_fog),
    DRIZZLE("Drizzle", R.drawable.cloud_sun_rain),
    RAIN("Rain", R.drawable.cloud_rain_wind),
    SNOW("Snow", R.drawable.snowflake),
    THUNDERSTORM("Thunderstorm", R.drawable.cloud_rain_wind),
    UNKNOWN("Weather", R.drawable.sun);

    val bucket: Bucket
        get() = when (this) {
            SUNNY -> Bucket.SUNNY
            PARTLY_CLOUDY, CLOUDY, FOGGY -> Bucket.CLOUDY
            DRIZZLE, RAIN, THUNDERSTORM -> Bucket.RAIN
            SNOW -> Bucket.SNOW
            UNKNOWN -> Bucket.ALL
        }

    enum class Bucket { SUNNY, CLOUDY, RAIN, SNOW, ALL }

    companion object {
        fun from(raw: String?): WeatherCondition =
            when (raw?.trim()?.lowercase()) {
                "sunny", "clear" -> SUNNY
                "partly cloudy" -> PARTLY_CLOUDY
                "cloudy", "overcast" -> CLOUDY
                "foggy", "fog", "mist" -> FOGGY
                "drizzle", "light rain" -> DRIZZLE
                "rain", "heavy rain", "showers" -> RAIN
                "snow", "light snow", "heavy snow" -> SNOW
                "thunderstorm", "storm" -> THUNDERSTORM
                else -> UNKNOWN
            }
    }
}