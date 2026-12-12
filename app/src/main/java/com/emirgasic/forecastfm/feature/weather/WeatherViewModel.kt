package com.emirgasic.forecastfm.feature.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.data.model.Forecast
import com.emirgasic.forecastfm.data.model.Weather
import com.emirgasic.forecastfm.data.recommender.HomeRecommender
import com.emirgasic.forecastfm.data.repository.LocationRepository
import com.emirgasic.forecastfm.data.repository.WeatherRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class WeatherViewModel(
    private val repository: WeatherRepository,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _weather = MutableStateFlow<Weather?>(null)
    val weather: StateFlow<Weather?> = _weather.asStateFlow()

    private val _hourlyForecast = MutableStateFlow<List<Forecast>>(emptyList())
    val hourlyForecast: StateFlow<List<Forecast>> = _hourlyForecast.asStateFlow()

    private val _dailyForecast = MutableStateFlow<List<Forecast>>(emptyList())
    val dailyForecast: StateFlow<List<Forecast>> = _dailyForecast.asStateFlow()

    private val _uiState = MutableStateFlow(WeatherUiState.LOADING)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private var hasLoadedOnce = false
    private var lastLocation: Triple<String, Double, Double>? = null
    private var loadJob: Job? = null

    init {
        loadDefaultWeather()
    }

    private fun loadDefaultWeather() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            try {
                val locations = locationRepository.getLocalLocations().first()
                if (locations.isEmpty()) {
                    if (_weather.value == null) {
                        _uiState.value = WeatherUiState.ERROR
                    }
                    return@launch
                }

                val target = HomeRecommender.pickNearestLocation(
                    locations = locations,
                    userLat = null,
                    userLng = null
                )

                fetchWeather(
                    location = target.name,
                    latitude = target.latitude,
                    longitude = target.longitude,
                    forceRefresh = false
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (_weather.value == null) {
                    _uiState.value = WeatherUiState.ERROR
                }
            }
        }
    }

    fun loadWeather(
        location: String,
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean = false
    ) {
        lastLocation = Triple(location, latitude, longitude)

        if (hasLoadedOnce && !forceRefresh && _weather.value != null) {
            _uiState.value = WeatherUiState.SUCCESS
            return
        }

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            fetchWeather(
                location = location,
                latitude = latitude,
                longitude = longitude,
                forceRefresh = forceRefresh
            )
        }
    }

    private suspend fun fetchWeather(
        location: String,
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean
    ) {
        if (_weather.value == null) {
            _uiState.value = WeatherUiState.LOADING
        }

        try {
            val weatherData = repository.getWeather(
                location = location,
                latitude = latitude,
                longitude = longitude,
                forceRefresh = forceRefresh,
                onlyOnAppLoad = !forceRefresh
            )

            _weather.value = weatherData.weather
            _hourlyForecast.value = weatherData.hourly
            _dailyForecast.value = weatherData.daily
            hasLoadedOnce = true
            _uiState.value = WeatherUiState.SUCCESS
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            if (_weather.value != null) {
                _uiState.value = WeatherUiState.SUCCESS
            } else {
                _uiState.value = WeatherUiState.ERROR
            }
        }
    }

    fun retry() {
        val loc = lastLocation
        if (loc != null) {
            loadWeather(loc.first, loc.second, loc.third, forceRefresh = true)
        } else {
            loadDefaultWeather()
        }
    }
}