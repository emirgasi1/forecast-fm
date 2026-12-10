package com.emirgasic.forecastfm.feature.map

import android.Manifest
import android.location.Location
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.emirgasic.forecastfm.data.model.Place
import com.emirgasic.forecastfm.feature.weather.WeatherViewModel
import com.emirgasic.forecastfm.network.location.LocationResponse
import org.maplibre.compose.camera.CameraAnimation
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.map.MapState
import org.maplibre.spatialk.geojson.Position

@Composable
internal fun MapScreenEffects(
    mapState: MapState,
    mapAlpha: Animatable<Float, AnimationVector1D>,
    hasLocationPermission: Boolean,
    locationPermissionLauncher: ManagedActivityResultLauncher<Array<String>, Map<String, Boolean>>,
    locationManager: LocationManager,
    viewModel: MapViewModel,
    weatherViewModel: WeatherViewModel,
    selectedLocation: LocationResponse?,
    selectedPlace: Place?,
    weatherCondition: String?,
    mapMode: String,
    onUserLocationUpdated: (Location) -> Unit
) {
    LaunchedEffect(Unit) {
        mapAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
        if (!hasLocationPermission) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(selectedLocation) {
        selectedLocation?.let { location ->
            weatherViewModel.loadWeather(
                location = location.name,
                latitude = location.latitude,
                longitude = location.longitude
            )

            if (mapMode == "NEIGHBORHOOD") {
                mapState.animateCamera(
                    update = CameraUpdate(
                        center = Position(longitude = location.longitude, latitude = location.latitude),
                        zoom = 14.0
                    ),
                    animation = CameraAnimation.Ease.Standard
                )
            }
        }
    }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            val location = locationManager.getCurrentLocation()
            location?.let {
                if (it.latitude != 0.0 && it.longitude != 0.0) {
                    onUserLocationUpdated(it)
                    if (mapMode == "USER") {
                        viewModel.selectNearestLocation(it.latitude, it.longitude)
                        mapState.animateCamera(
                            update = CameraUpdate(
                                center = Position(latitude = it.latitude, longitude = it.longitude),
                                zoom = 14.0
                            ),
                            animation = CameraAnimation.Ease.Standard
                        )
                    }
                }
            }
        }
    }

    LaunchedEffect(weatherCondition, selectedLocation?.id) {
        viewModel.onWeatherOrLocationChanged(
            weatherCondition = weatherCondition,
            locationId = selectedLocation?.id
        )
    }

    LaunchedEffect(selectedPlace) {
        selectedPlace?.let { place ->
            mapState.animateCamera(
                update = CameraUpdate(
                    center = Position(longitude = place.longitude, latitude = place.latitude),
                    zoom = 15.0
                ),
                animation = CameraAnimation.Ease.Standard
            )
        }
    }
}