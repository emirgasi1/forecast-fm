package com.emirgasic.forecastfm.feature.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.emirgasic.forecastfm.core.ui.components.common.LoadingScreen
import com.emirgasic.forecastfm.core.ui.components.common.SectionTitle
import com.emirgasic.forecastfm.core.ui.components.weather.CurrentWeatherCard
import com.emirgasic.forecastfm.core.ui.components.weather.ForecastEntry
import com.emirgasic.forecastfm.core.ui.components.weather.ForecastListCard
import com.emirgasic.forecastfm.core.ui.components.weather.WeatherDetailsCard
import com.emirgasic.forecastfm.di.ServiceLocator
import com.emirgasic.forecastfm.network.location.LocationResponse
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun WeatherScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: WeatherViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return WeatherViewModel(
                    repository = ServiceLocator.provideWeatherRepository(),
                    locationRepository = ServiceLocator.provideLocationRepository()
                ) as T
            }
        }
    )
) {
    var activeLocation by remember { mutableStateOf<LocationResponse?>(null) }

    val weather by viewModel.weather.collectAsState()
    val hourlyForecast by viewModel.hourlyForecast.collectAsState()
    val dailyForecast by viewModel.dailyForecast.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    val forecastColors = LocalForecastColors.current

    fun refreshWeather() {
        val loc = activeLocation
        if (loc != null) {
            viewModel.loadWeather(
                location = loc.name,
                latitude = loc.latitude,
                longitude = loc.longitude
            )
        } else {
            viewModel.loadWeather(
                location = "Sarajevo",
                latitude = 43.8563,
                longitude = 18.4131
            )
        }
    }

    LaunchedEffect(Unit) {
        refreshWeather()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .statusBarsPadding()
            .padding(
                top = 16.dp,
                start = 10.dp,
                end = 10.dp
            )
    ) {
        when (uiState) {
            WeatherUiState.LOADING -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingScreen()
                }
            }

            WeatherUiState.ERROR -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Unable to load weather",
                        color = forecastColors.title,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Please check your connection and try again.",
                        color = forecastColors.muted,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(onClick = { refreshWeather() }) {
                        Text("Retry")
                    }
                }
            }

            WeatherUiState.SUCCESS -> {
                weather?.let { currentWeather ->
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.Start,
                        contentPadding = PaddingValues(bottom = 84.dp)
                    ) {
                        item(key = "today_title") {
                            SectionTitle(title = "Today's Weather")
                        }

                        item(key = "current_weather_card") {
                            CurrentWeatherCard(
                                weatherIcon = painterResource(currentWeather.icon),
                                temperature = currentWeather.temperature,
                                condition = currentWeather.condition,
                                location = currentWeather.location,
                                updated = "Updated just now"
                            )
                        }

                        item(key = "weather_details_card") {
                            WeatherDetailsCard(
                                feelsLike = currentWeather.feelsLike,
                                humidity = currentWeather.humidity,
                                wind = currentWeather.wind,
                                uvIndex = currentWeather.uvIndex,
                                airQuality = currentWeather.airQuality
                            )
                        }

                        item(key = "hourly_title") {
                            SectionTitle(title = "Hourly Forecast")
                        }

                        item(key = "hourly_card") {
                            ForecastListCard(
                                entries = hourlyForecast.map {
                                    ForecastEntry(
                                        title = it.time,
                                        iconRes = it.icon,
                                        temperature = it.temperature
                                    )
                                }
                            )
                        }

                        item(key = "daily_title") {
                            SectionTitle(title = "Next 5 Days")
                        }

                        item(key = "daily_card") {
                            ForecastListCard(
                                entries = dailyForecast.map {
                                    ForecastEntry(
                                        title = it.time,
                                        iconRes = it.icon,
                                        temperature = it.temperature
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}