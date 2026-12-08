package com.emirgasic.forecastfm.feature.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.navigation.Routes
import com.emirgasic.forecastfm.core.onboarding.OnboardingPreferences
import com.emirgasic.forecastfm.core.ui.components.common.ForecastItem
import com.emirgasic.forecastfm.core.ui.components.common.LoadingScreen
import com.emirgasic.forecastfm.core.ui.components.common.SectionTitle
import com.emirgasic.forecastfm.core.ui.components.common.WeatherCard
import com.emirgasic.forecastfm.core.ui.components.home.PlaylistCard
import com.emirgasic.forecastfm.core.ui.modifiers.staggeredFallIn
import com.emirgasic.forecastfm.data.repository.HomeRepository
import com.emirgasic.forecastfm.di.ServiceLocator
import com.emirgasic.forecastfm.feature.map.LocationManager
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun HomeScreen(
    mainNavController: NavController,
    rootNavController: NavController,
    tokenManager: TokenManager,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val forecastColors = LocalForecastColors.current

    val viewModel: HomeViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return HomeViewModel(
                    tokenManager = tokenManager,
                    onboardingPrefs = OnboardingPreferences(context),
                    homeRepository = HomeRepository(),
                    locationRepository = ServiceLocator.provideLocationRepository(),
                    weatherRepository = ServiceLocator.provideWeatherRepository(),
                    playlistRepository = ServiceLocator.providePlaylistRepository()
                ) as T
            }
        }
    )

    val uiState by viewModel.uiState.collectAsState()

    val locationManager = remember { LocationManager(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.loadHome(null, null)
        }
    }

    LaunchedEffect(Unit) {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            val location = locationManager.getCurrentLocation()
            if (location != null) {
                viewModel.loadHome(location.latitude, location.longitude)
            } else {
                viewModel.loadHome(null, null)
            }
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    when (val state = uiState) {

        HomeUiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(forecastColors.background),
                contentAlignment = Alignment.Center
            ) {
                LoadingScreen()
            }
        }

        is HomeUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(forecastColors.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = state.message,
                        color = forecastColors.body,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Button(
                        onClick = { viewModel.loadHome(null, null) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = forecastColors.accent,
                            contentColor = forecastColors.surface
                        )
                    ) {
                        Text(
                            text = "Retry",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        is HomeUiState.Success -> {
            val home = state.home
            val forecastDaysCount = home.forecast.size.coerceAtLeast(1)

            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(color = forecastColors.background)
            ) {
                LazyColumn(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Top,
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 96.dp
                    ),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Spacer(modifier = Modifier.height(32.dp))

                        Row(
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .staggeredFallIn(index = 0)
                        ) {
                            Text(
                                text = home.greeting,
                                color = forecastColors.body,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                painter = painterResource(home.weather.icon),
                                contentDescription = "${home.weather.condition} weather",
                                tint = forecastColors.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = home.weather.location,
                            color = forecastColors.title,
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.staggeredFallIn(index = 1)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Box(modifier = Modifier.staggeredFallIn(index = 2)) {
                            WeatherCard(
                                temperature = home.weather.temperature,
                                weather = home.weather.condition,
                                feelsLike = home.weather.feelsLike,
                                humidity = home.weather.humidity,
                                wind = home.weather.wind
                            )
                        }

                        Spacer(modifier = Modifier.height(26.dp))

                        Box(modifier = Modifier.staggeredFallIn(index = 3)) {
                            SectionTitle(
                                title = if (forecastDaysCount == 5) "5-day Forecast"
                                else "$forecastDaysCount-day Forecast"
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .staggeredFallIn(index = 4)
                                .shadow(
                                    elevation = 4.dp,
                                    shape = MaterialTheme.shapes.medium,
                                    ambientColor = forecastColors.shadow.copy(alpha = 0.25f),
                                    spotColor = forecastColors.shadow.copy(alpha = 0.4f)
                                ),
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, forecastColors.border),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            colors = CardDefaults.cardColors(containerColor = forecastColors.card),
                            onClick = { rootNavController.navigate(Routes.Weather) }
                        ) {
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                items(home.forecast) { forecast ->
                                    ForecastItem(
                                        icon = forecast.icon,
                                        day = forecast.time,
                                        temperature = forecast.temperature
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(26.dp))

                        Box(modifier = Modifier.staggeredFallIn(index = 5)) {
                            SectionTitle(title = "Today's Soundtrack")
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            home.playlists.forEachIndexed { index, playlist ->
                                Box(modifier = Modifier.staggeredFallIn(index = 6 + index)) {
                                    PlaylistCard(
                                        title = playlist.title,
                                        genre = playlist.genre,
                                        artwork = playlist.albumImageUrl,
                                        likes = playlist.likes.toString(),
                                        onClick = {
                                            rootNavController.navigate(
                                                Routes.playlistRoute(playlist.id)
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
    }
}