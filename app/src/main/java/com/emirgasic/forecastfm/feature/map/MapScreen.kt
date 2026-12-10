package com.emirgasic.forecastfm.feature.map

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.emirgasic.forecastfm.ForecastFmApp
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.core.navigation.Routes
import com.emirgasic.forecastfm.core.onboarding.OnboardingPreferences
import com.emirgasic.forecastfm.core.theme.AppTheme
import com.emirgasic.forecastfm.core.theme.ThemeManager
import com.emirgasic.forecastfm.core.ui.components.common.ScreenTitle
import com.emirgasic.forecastfm.core.ui.components.map.ExpandMapButton
import com.emirgasic.forecastfm.core.ui.components.map.LocationDropdown
import com.emirgasic.forecastfm.core.ui.components.map.LocationRecommendationCard
import com.emirgasic.forecastfm.core.ui.components.place.PlaceCard
import com.emirgasic.forecastfm.core.ui.modifiers.staggeredFallIn
import com.emirgasic.forecastfm.data.repository.BusStationRepository
import com.emirgasic.forecastfm.data.repository.LocationRepository
import com.emirgasic.forecastfm.data.repository.OutfitRepository
import com.emirgasic.forecastfm.data.repository.PlaceRepository
import com.emirgasic.forecastfm.di.ServiceLocator
import com.emirgasic.forecastfm.feature.weather.WeatherViewModel
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors
import kotlinx.coroutines.launch
import org.maplibre.compose.camera.CameraAnimation
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    mainNavController: NavController,
    rootNavController: NavController,
    modifier: Modifier = Modifier,
    weatherViewModel: WeatherViewModel = viewModel(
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
    val context = LocalContext.current
    val app = context.applicationContext as ForecastFmApp
    val forecastColors = LocalForecastColors.current

    val viewModel: MapViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return MapViewModel(
                    onboardingPrefs = OnboardingPreferences(context),
                    locationRepository = LocationRepository(locationDao = app.database.locationDao()),
                    outfitRepository = OutfitRepository(),
                    placeRepository = PlaceRepository(placeDao = app.database.placeDao()),
                    playlistRepository = ServiceLocator.providePlaylistRepository(),
                    busStationRepository = BusStationRepository()
                ) as T
            }
        }
    )

    var userLocation by remember { mutableStateOf<Location?>(null) }
    val weather by weatherViewModel.weather.collectAsState()
    val selectedTheme by ThemeManager.selectedTheme.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    val styleJson = remember(selectedTheme) {
        val resolved = if (selectedTheme == AppTheme.AUTO) ThemeManager.resolveTheme() else selectedTheme
        val resId = when (resolved) {
            AppTheme.MORNING -> R.raw.map_style_morning
            AppTheme.AFTERNOON -> R.raw.map_style_afternoon
            AppTheme.NIGHT -> R.raw.map_style_night
            AppTheme.AUTO -> R.raw.map_style_morning
        }
        context.resources.openRawResource(resId).bufferedReader().use { it.readText() }
    }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val locationManager = remember { LocationManager(context) }

    val outfits by viewModel.outfits.collectAsState()
    val locations by viewModel.locations.collectAsState()
    val selectedLocation by viewModel.selectedLocation.collectAsState()

    val filteredPlaces by viewModel.filteredPlaces.collectAsState()
    val selectedPlace by viewModel.selectedPlace.collectAsState()
    val markers by viewModel.filteredMarkers.collectAsState()

    val playlistMap by viewModel.playlistMap.collectAsState()
    val venueFilter by viewModel.venueCategoryFilter.collectAsState()

    var expanded by remember { mutableStateOf(false) }
    var placesExpanded by remember { mutableStateOf(false) }
    var mapMode by remember { mutableStateOf("USER") }

    val locationNames = remember(locations) { locations.take(50).map { it.name } }
    val placeNames = remember(filteredPlaces) { filteredPlaces.take(50).map { it.name } }

    val userLocationJson = remember(userLocation) {
        userLocation?.let { loc ->
            """{"type":"FeatureCollection","features":[{"type":"Feature","geometry":{"type":"Point","coordinates":[${loc.longitude},${loc.latitude}]},"properties":{}}]}"""
        }
    }

    val markersJson = remember(markers) {
        if (markers.isEmpty()) {
            null
        } else {
            val features = markers.joinToString(",") { marker ->
                val safeName = marker.name.replace("\"", "\\\"")
                """{"type":"Feature","properties":{"id":"${marker.id}","name":"$safeName","type":"${marker.type}"},"geometry":{"type":"Point","coordinates":[${marker.longitude},${marker.latitude}]}}"""
            }
            """{"type":"FeatureCollection","features":[$features]}"""
        }
    }

    val selectedPlaceJson = remember(selectedPlace) {
        selectedPlace?.let { place ->
            """{"type":"FeatureCollection","features":[{"type":"Feature","properties":{},"geometry":{"type":"Point","coordinates":[${place.longitude},${place.latitude}]}}]}"""
        }
    }

    val mapState = rememberMapState(
        baseStyle = BaseStyle.Json(styleJson),
        initialCameraPosition = CameraPosition(
            center = Position(latitude = 43.8563, longitude = 18.4131),
            zoom = 12.0
        )
    ) {
        userLocationJson?.let { locJson ->
            CircleLayer(
                id = "user-location-marker",
                source = rememberGeoJsonSource(data = GeoJsonData.JsonString(locJson)),
                radius = const(8.dp),
                color = const(Color.Blue),
                strokeWidth = const(3.dp),
                strokeColor = const(Color.White),
                strokeOpacity = const(1f)
            )
        }

        markersJson?.let { allJson ->
            CircleLayer(
                id = "all-markers-layer",
                source = rememberGeoJsonSource(data = GeoJsonData.JsonString(allJson)),
                radius = const(8.dp),
                color = const(Color(0xFF9C27B0)),
                strokeWidth = const(2.dp),
                strokeColor = const(Color.White),
                strokeOpacity = const(1f),
                onClick = { features ->
                    val props = features.firstOrNull()?.properties ?: return@CircleLayer ClickResult.Pass
                    val markerName = props["name"]?.toString()?.removeSurrounding("\"")
                    val markerType = props["type"]?.toString()?.removeSurrounding("\"")
                    if (markerName != null) {
                        when (markerType) {
                            "venue" -> locations.firstOrNull { it.name == markerName }?.let { viewModel.selectLocation(it) }
                            "place" -> filteredPlaces.firstOrNull { it.name == markerName }?.let { viewModel.selectPlace(it) }
                        }
                    }
                    ClickResult.Pass
                }
            )
        }

        selectedPlaceJson?.let { selJson ->
            CircleLayer(
                id = "selected-marker-layer",
                source = rememberGeoJsonSource(data = GeoJsonData.JsonString(selJson)),
                radius = const(14.dp),
                color = const(Color(0xFFE53935)),
                strokeWidth = const(3.dp),
                strokeColor = const(Color.White),
                strokeOpacity = const(1f)
            )
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    val mapAlpha = remember { Animatable(0f) }

    MapScreenEffects(
        mapState = mapState,
        mapAlpha = mapAlpha,
        hasLocationPermission = hasLocationPermission,
        locationPermissionLauncher = locationPermissionLauncher,
        locationManager = locationManager,
        viewModel = viewModel,
        weatherViewModel = weatherViewModel,
        selectedLocation = selectedLocation,
        selectedPlace = selectedPlace,
        weatherCondition = weather?.condition,
        mapMode = mapMode,
        onUserLocationUpdated = { userLocation = it }
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .padding(top = 20.dp, start = 10.dp, bottom = 10.dp, end = 10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredFallIn(index = 0),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScreenTitle(title = "Map")
                IconButton(
                    onClick = {
                        mapMode = "USER"
                        coroutineScope.launch {
                            val targetLocation = userLocation ?: if (hasLocationPermission) {
                                locationManager.getCurrentLocation()?.also { userLocation = it }
                            } else {
                                null
                            }
                            targetLocation?.let { loc ->
                                viewModel.selectNearestLocation(loc.latitude, loc.longitude)
                                mapState.animateCamera(
                                    update = CameraUpdate(
                                        center = Position(longitude = loc.longitude, latitude = loc.latitude),
                                        zoom = 14.0
                                    ),
                                    animation = CameraAnimation.Ease.Standard
                                )
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "My location",
                        tint = forecastColors.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .graphicsLayer { alpha = mapAlpha.value }
            ) {
                MaplibreMap(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    state = mapState
                )

                ExpandMapButton(
                    icon = Icons.Default.Fullscreen,
                    contentDescription = "Expand map",
                    onClick = { rootNavController.navigate(Routes.FullMap) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .staggeredFallIn(index = 1),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    null to "All",
                    "Food & Drink" to "Food & Drink",
                    "Bars & Nightlife" to "Nightlife",
                    "Shopping" to "Shopping",
                    "Parks & Nature" to "Parks"
                ).forEach { (value, label) ->
                    FilterChip(
                        selected = venueFilter == value,
                        onClick = { viewModel.setVenueCategoryFilter(value) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = forecastColors.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.background
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(modifier = Modifier.staggeredFallIn(index = 2)) {
                LocationDropdown(
                    selectedLocation = selectedLocation?.name ?: "",
                    locations = locationNames,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    onLocationSelected = { name ->
                        mapMode = "NEIGHBORHOOD"
                        locations.firstOrNull { it.name == name }?.let { viewModel.selectLocation(it) }
                        expanded = false
                    },
                    placeholder = "Select neighborhood"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(modifier = Modifier.staggeredFallIn(index = 3)) {
                LocationDropdown(
                    selectedLocation = selectedPlace?.name ?: "",
                    locations = placeNames,
                    expanded = placesExpanded,
                    onExpandedChange = { placesExpanded = it },
                    onLocationSelected = { name ->
                        filteredPlaces.firstOrNull { it.name == name }?.let { viewModel.selectPlace(it) }
                        placesExpanded = false
                    },
                    placeholder = "Select place or venue"
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            selectedLocation?.let { location ->
                Box(modifier = Modifier.staggeredFallIn(index = 4)) {
                    LocationRecommendationCard(
                        location = location.name,
                        weatherIcon = painterResource(weather?.icon ?: R.drawable.sun),
                        temperature = weather?.temperature ?: "--°C",
                        weather = weather?.condition ?: "Weather unavailable",
                        music = playlistMap[location.id] ?: "Today's Soundtrack",
                        outfit = outfits.firstOrNull()?.title ?: "Recommended Outfit",
                        onViewDetailsClick = {
                            rootNavController.navigate(Routes.locationDetailsRoute(location.id))
                        }
                    )
                }
            }

            selectedPlace?.let { place ->
                Spacer(modifier = Modifier.height(12.dp))
                Box(modifier = Modifier.staggeredFallIn(index = 5)) {
                    PlaceCard(
                        name = place.name,
                        category = place.category,
                        openingHours = place.openingHours,
                        onViewPlaceClick = { rootNavController.navigate(Routes.placeInfoRoute(place.id)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(84.dp))
        }
    }
}