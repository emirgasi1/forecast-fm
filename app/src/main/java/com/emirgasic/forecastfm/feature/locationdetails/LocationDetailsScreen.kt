package com.emirgasic.forecastfm.feature.locationdetails

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.emirgasic.forecastfm.core.navigation.Routes
import com.emirgasic.forecastfm.core.ui.components.locationdetails.LocationHeader
import com.emirgasic.forecastfm.core.ui.components.locationdetails.LocationMusicCard
import com.emirgasic.forecastfm.core.ui.components.locationdetails.LocationOutfitCard
import com.emirgasic.forecastfm.core.ui.components.locationdetails.LocationWeatherCard
import com.emirgasic.forecastfm.core.ui.components.locationdetails.PlaceDiscoveryCard
import com.emirgasic.forecastfm.data.repository.OutfitRepository
import com.emirgasic.forecastfm.di.ServiceLocator
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

private const val TAG = "PlaceRecDebug"

@Composable
fun LocationDetailsScreen(
    navController: NavController,
    locationId: String?,
    modifier: Modifier = Modifier,
    viewModel: LocationDetailsViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return LocationDetailsViewModel(
                    locationRepository = ServiceLocator.provideLocationRepository(),
                    weatherRepository = ServiceLocator.provideWeatherRepository(),
                    playlistRepository = ServiceLocator.providePlaylistRepository(),
                    outfitRepository = OutfitRepository(),
                    placeRepository = ServiceLocator.providePlaceRepository()
                ) as T
            }
        }
    )
) {
    val locationDetails by viewModel.locationDetails.collectAsState()
    val outfits by viewModel.outfits.collectAsState()
    val placesCount by viewModel.placesCount.collectAsState()

    val forecastColors = LocalForecastColors.current

    LaunchedEffect(locationId) {
        if (!locationId.isNullOrBlank()) {
            viewModel.loadLocation(locationId)
        }
    }

    val details = locationDetails

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 12.dp)
    ) {
        if (details == null) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = forecastColors.primary)
                Text(
                    text = "Loading location details...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = forecastColors.muted
                )
            }
            return@Box
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(key = "header") {
                LocationHeader(
                    location = details.location.name,
                    description = details.location.description ?: "Sarajevo location"
                )
            }

            item(key = "weather_title") {
                Text(
                    text = "Current weather",
                    style = MaterialTheme.typography.titleLarge,
                    color = forecastColors.title
                )
            }

            item(key = "weather_card") {
                LocationWeatherCard(
                    weatherIcon = painterResource(details.weather.icon),
                    condition = details.weather.condition,
                    temperature = details.weather.temperature,
                    humidity = details.weather.humidity,
                    wind = details.weather.wind
                )
            }

            item(key = "soundtrack_title") {
                Text(
                    text = "Today's Soundtrack",
                    style = MaterialTheme.typography.titleLarge,
                    color = forecastColors.title
                )
            }

            item(key = "soundtrack_card") {
                val playlist = details.playlist
                if (playlist == null) {
                    Text(
                        text = "No playlist found",
                        style = MaterialTheme.typography.bodyLarge,
                        color = forecastColors.muted
                    )
                } else {
                    LocationMusicCard(
                        playlistTitle = playlist.title,
                        songs = playlist.songs.map { song ->
                            "${song.title} - ${song.artist}"
                        }
                    )
                }
            }

            item(key = "outfits_title") {
                Text(
                    text = "Outfits for this weather",
                    style = MaterialTheme.typography.titleLarge,
                    color = forecastColors.title
                )
            }

            items(outfits.take(2)) { outfit ->
                LocationOutfitCard(
                    imageUrl = outfit.imageUrl,
                    title = outfit.title,
                    weatherCondition = outfit.weatherCondition,
                    season = outfit.season
                )
            }

            item(key = "discovery_card") {
                PlaceDiscoveryCard(
                    location = details.location.name,
                    weatherIcon = painterResource(details.weather.icon),
                    weather = details.weather.condition,
                    temperature = details.weather.temperature,
                    playlist = details.playlist?.title ?: "No playlist",
                    outfit = outfits.firstOrNull()?.title ?: "No outfit",
                    placesCount = placesCount,
                    onChooseClick = {
                        val targetRoute = Routes.placeRecommendationRoute(details.location.id)
                        Log.d(TAG, "LocationDetailsScreen: navigating to '$targetRoute' for location='${details.location.name}'")
                        navController.navigate(targetRoute)
                    }
                )
            }
        }
    }
}