package com.emirgasic.forecastfm.feature.map.route

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.network.route.RouteApi
import com.emirgasic.forecastfm.network.route.RouteRequest
import com.emirgasic.forecastfm.network.route.RouteResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RouteState {
    data object Idle : RouteState
    data object Loading : RouteState
    data class Success(val route: RouteResponse) : RouteState
    data class Error(val message: String) : RouteState
}

enum class TravelMode {
    WALKING,
    DRIVING
}

class RouteViewModel(
    private val routeApi: RouteApi
) : ViewModel() {

    private val _state = MutableStateFlow<RouteState>(RouteState.Idle)
    val state: StateFlow<RouteState> = _state.asStateFlow()

    private val _mode = MutableStateFlow(TravelMode.WALKING)
    val mode: StateFlow<TravelMode> = _mode.asStateFlow()

    private val _actualOrigin = MutableStateFlow<Pair<Double, Double>?>(null)
    val actualOrigin: StateFlow<Pair<Double, Double>?> = _actualOrigin.asStateFlow()

    private var currentDestination: Pair<Double, Double>? = null
    private var lastKnownOrigin: Pair<Double, Double>? = null
    private var fetchJob: Job? = null

    fun setOrigin(lat: Double, lng: Double) {
        if (lat == 0.0 && lng == 0.0) return
        val coords = lat to lng
        lastKnownOrigin = coords
        _actualOrigin.value = coords
    }

    fun setMode(
        newMode: TravelMode,
        resolveLocation: suspend () -> Pair<Double, Double>?
    ) {
        if (_mode.value == newMode) return
        _mode.value = newMode

        val dest = currentDestination ?: return
        fetchRoute(
            resolveLocation = resolveLocation,
            destLat = dest.first,
            destLng = dest.second
        )
    }

    fun fetchRoute(
        resolveLocation: suspend () -> Pair<Double, Double>?,
        destLat: Double,
        destLng: Double,
        forceRefreshOrigin: Boolean = false
    ) {
        if (destLat == 0.0 && destLng == 0.0) {
            _state.value = RouteState.Error("Invalid destination coordinates")
            return
        }

        currentDestination = destLat to destLng
        fetchJob?.cancel()

        fetchJob = viewModelScope.launch {
            _state.value = RouteState.Loading

            val origin = if (!forceRefreshOrigin && lastKnownOrigin != null) {
                lastKnownOrigin
            } else {
                resolveLocation()?.also { lastKnownOrigin = it }
            }

            if (origin == null) {
                _state.value = RouteState.Error("Could not get your location")
                return@launch
            }

            _actualOrigin.value = origin

            val request = RouteRequest(
                fromLat = origin.first,
                fromLng = origin.second,
                toLat = destLat,
                toLng = destLng,
                mode = when (_mode.value) {
                    TravelMode.WALKING -> "walking"
                    TravelMode.DRIVING -> "driving"
                }
            )

            try {
                val response = routeApi.getRoute(request)
                _state.value = RouteState.Success(response)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = RouteState.Error(e.message ?: "Route failed")
            }
        }
    }

    fun clearRoute() {
        fetchJob?.cancel()
        fetchJob = null
        _state.value = RouteState.Idle
        currentDestination = null
    }
}