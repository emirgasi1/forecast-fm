package com.emirgasic.forecastfm.feature.map.route

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.core.theme.AppTheme
import com.emirgasic.forecastfm.core.theme.ThemeManager
import com.emirgasic.forecastfm.core.ui.components.route.ModeChip
import com.emirgasic.forecastfm.core.ui.components.route.RouteMap
import com.emirgasic.forecastfm.core.utils.PolylineDecoder
import com.emirgasic.forecastfm.core.utils.RouteFormatter
import com.emirgasic.forecastfm.feature.map.LocationManager
import com.emirgasic.forecastfm.network.route.RouteApi
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

private const val DEFAULT_SARAJEVO_LAT = 43.8563
private const val DEFAULT_SARAJEVO_LNG = 18.4131

@Composable
fun RouteScreen(
    navController: NavController,
    destinationLat: Double,
    destinationLng: Double,
    originLat: Double,
    originLng: Double,
    modifier: Modifier = Modifier,
    viewModel: RouteViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return RouteViewModel(RouteApi()) as T
            }
        }
    )
) {
    val context = LocalContext.current
    val forecastColors = LocalForecastColors.current
    val state by viewModel.state.collectAsState()
    val mode by viewModel.mode.collectAsState()
    val actualOrigin by viewModel.actualOrigin.collectAsState()
    val selectedTheme by ThemeManager.selectedTheme.collectAsState()

    val locationManager = remember(context) { LocationManager(context) }

    val styleJson = remember(selectedTheme) {
        val resolved = if (selectedTheme == AppTheme.AUTO) {
            ThemeManager.resolveTheme()
        } else {
            selectedTheme
        }
        val resId = when (resolved) {
            AppTheme.MORNING -> R.raw.map_style_morning
            AppTheme.AFTERNOON -> R.raw.map_style_afternoon
            AppTheme.NIGHT -> R.raw.map_style_night
            AppTheme.AUTO -> R.raw.map_style_morning
        }
        context.resources.openRawResource(resId)
            .bufferedReader()
            .use { it.readText() }
    }

    val fallbackOrigin: Pair<Double, Double> = remember(actualOrigin, originLat, originLng) {
        actualOrigin
            ?: if (originLat != 0.0 && originLng != 0.0) {
                originLat to originLng
            } else {
                DEFAULT_SARAJEVO_LAT to DEFAULT_SARAJEVO_LNG
            }
    }

    val resolveOrigin: suspend () -> Pair<Double, Double>? = remember(
        locationManager,
        fallbackOrigin
    ) {
        {
            locationManager.getCurrentLocation()?.let { it.latitude to it.longitude }
                ?: fallbackOrigin
        }
    }

    val triggerRouteFetch: () -> Unit = {
        viewModel.fetchRoute(
            resolveLocation = resolveOrigin,
            destLat = destinationLat,
            destLng = destinationLng
        )
    }

    LaunchedEffect(destinationLat, destinationLng, originLat, originLng) {
        if (originLat != 0.0 && originLng != 0.0) {
            viewModel.setOrigin(originLat, originLng)
        }
        triggerRouteFetch()
    }

    val routePoints = remember(state) {
        (state as? RouteState.Success)
            ?.let { PolylineDecoder.decode(it.route.geometry) }
            ?: emptyList()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
    ) {
        RouteMap(
            routePoints = routePoints,
            originLat = actualOrigin?.first ?: fallbackOrigin.first,
            originLng = actualOrigin?.second ?: fallbackOrigin.second,
            destinationLat = destinationLat,
            destinationLng = destinationLng,
            styleJson = styleJson,
            routeColor = forecastColors.primary
        )

        Text(
            text = "← Back",
            style = MaterialTheme.typography.titleMedium,
            color = forecastColors.title,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(forecastColors.card)
                .clickable {
                    navController.popBackStack()
                }
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(forecastColors.surface)
                .navigationBarsPadding()
                .padding(20.dp)
        ) {
            when (val s = state) {
                RouteState.Idle, RouteState.Loading -> {
                    Text(
                        text = "Loading route...",
                        color = forecastColors.muted,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                is RouteState.Error -> {
                    Text(
                        text = s.message,
                        color = forecastColors.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = triggerRouteFetch) {
                        Text("Retry", color = forecastColors.title)
                    }
                }

                is RouteState.Success -> {
                    Text(
                        text = RouteFormatter.formatDistance(s.route.distanceMeters),
                        style = MaterialTheme.typography.headlineMedium,
                        color = forecastColors.title
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "About ${RouteFormatter.formatDuration(s.route.durationSeconds)}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = forecastColors.muted
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ModeChip(
                    text = "Walk",
                    selected = mode == TravelMode.WALKING,
                    onClick = {
                        viewModel.setMode(
                            newMode = TravelMode.WALKING,
                            resolveLocation = resolveOrigin
                        )
                    }
                )
                ModeChip(
                    text = "Drive",
                    selected = mode == TravelMode.DRIVING,
                    onClick = {
                        viewModel.setMode(
                            newMode = TravelMode.DRIVING,
                            resolveLocation = resolveOrigin
                        )
                    }
                )
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    val navMode = if (mode == TravelMode.WALKING) "w" else "d"
                    val gmmIntentUri = Uri.parse(
                        "google.navigation:q=$destinationLat,$destinationLng&mode=$navMode"
                    )
                    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                        setPackage("com.google.android.apps.maps")
                    }

                    try {
                        context.startActivity(mapIntent)
                    } catch (_: ActivityNotFoundException) {
                        val fallback = Uri.parse(
                            "geo:$destinationLat,$destinationLng?q=$destinationLat,$destinationLng"
                        )
                        context.startActivity(Intent(Intent.ACTION_VIEW, fallback))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = forecastColors.primary,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Navigate",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}