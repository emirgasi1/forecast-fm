package com.emirgasic.forecastfm.feature.locationdetails

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.data.model.LocationDetailsUi
import com.emirgasic.forecastfm.data.model.Outfit
import com.emirgasic.forecastfm.data.repository.LocationRepository
import com.emirgasic.forecastfm.data.repository.OutfitRepository
import com.emirgasic.forecastfm.data.repository.PlaceRepository
import com.emirgasic.forecastfm.data.repository.PlaylistRepository
import com.emirgasic.forecastfm.data.repository.WeatherRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val TAG = "PlaceRecDebug"

class LocationDetailsViewModel(
    private val locationRepository: LocationRepository,
    private val weatherRepository: WeatherRepository,
    private val playlistRepository: PlaylistRepository,
    private val outfitRepository: OutfitRepository,
    private val placeRepository: PlaceRepository
) : ViewModel() {

    private val _locationDetails = MutableStateFlow<LocationDetailsUi?>(null)
    val locationDetails: StateFlow<LocationDetailsUi?> = _locationDetails.asStateFlow()

    private val _outfits = MutableStateFlow<List<Outfit>>(emptyList())
    val outfits: StateFlow<List<Outfit>> = _outfits.asStateFlow()

    private val _placesCount = MutableStateFlow(0)
    val placesCount: StateFlow<Int> = _placesCount.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var loadJob: Job? = null

    fun loadLocation(locationId: String) {
        if (locationId.isBlank()) {
            Log.d(TAG, "LocationDetailsViewModel.loadLocation: blank locationId")
            _errorMessage.value = "Invalid location"
            return
        }

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val locations = locationRepository.getLocalLocations().first()
                val location = locations.firstOrNull { it.id == locationId }
                if (location == null) {
                    Log.d(TAG, "LocationDetailsViewModel: location not found for id='$locationId' among ${locations.size} locations")
                    _errorMessage.value = "Location not found"
                    return@launch
                }

                Log.d(TAG, "LocationDetailsViewModel: found location id='${location.id}', name='${location.name}'")

                val weatherData = weatherRepository.getWeather(
                    location = location.name,
                    latitude = location.latitude,
                    longitude = location.longitude
                )

                val allPlaylists = playlistRepository.getLocalPlaylists().first()
                val playlist = allPlaylists.firstOrNull {
                    it.location.equals(location.name, ignoreCase = true) &&
                            it.weather.equals(weatherData.weather.condition, ignoreCase = true)
                } ?: allPlaylists.firstOrNull {
                    it.location.equals(location.name, ignoreCase = true)
                }

                _outfits.value = try {
                    outfitRepository.getOutfitsByWeather(weatherData.weather.condition)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    emptyList()
                }

                val localPlaces = placeRepository.getLocalPlaces().first()
                val matchingPlacesCount = localPlaces.count { it.venueId == location.id }
                _placesCount.value = matchingPlacesCount
                Log.d(
                    TAG,
                    "LocationDetailsViewModel: matchingPlacesCount=$matchingPlacesCount/${localPlaces.size} " +
                            "for location.id='${location.id}', weather='${weatherData.weather.condition}'"
                )

                _locationDetails.value = LocationDetailsUi(
                    location = location,
                    weather = weatherData.weather,
                    playlist = playlist
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.d(TAG, "LocationDetailsViewModel error: ${e.message}", e)
                _errorMessage.value = e.message ?: "Failed to load location details"
            } finally {
                _isLoading.value = false
            }
        }
    }
}