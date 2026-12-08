package com.emirgasic.forecastfm.core.ui.components.admin

import com.emirgasic.forecastfm.data.model.WeatherCondition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AdminWeatherOverride {
    private val _forcedWeather = MutableStateFlow<WeatherCondition?>(null)
    val forcedWeather: StateFlow<WeatherCondition?> = _forcedWeather.asStateFlow()

    fun setOverride(condition: WeatherCondition?) {
        _forcedWeather.value = condition
    }
}