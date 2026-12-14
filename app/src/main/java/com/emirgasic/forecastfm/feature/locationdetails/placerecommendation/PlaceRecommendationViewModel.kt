package com.emirgasic.forecastfm.feature.locationdetails.placerecommendation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.onboarding.OnboardingPreferences
import com.emirgasic.forecastfm.core.onboarding.OnboardingPreferencesSnapshot
import com.emirgasic.forecastfm.data.model.Place
import com.emirgasic.forecastfm.data.repository.PlaceRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val TAG = "PlaceRecDebug"

class PlaceRecommendationViewModel(
    private val placeRepository: PlaceRepository,
    private val onboardingPreferences: OnboardingPreferences? = null
) : ViewModel() {

    private val _allPlaces = MutableStateFlow<List<Place>>(emptyList())

    private val _recommendations = MutableStateFlow<List<Place>>(emptyList())
    val recommendations: StateFlow<List<Place>> = _recommendations.asStateFlow()

    private val _selectedCategory = MutableStateFlow("")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedCompanion = MutableStateFlow("")
    val selectedCompanion: StateFlow<String> = _selectedCompanion.asStateFlow()

    private val _selectedWeather = MutableStateFlow("")
    val selectedWeather: StateFlow<String> = _selectedWeather.asStateFlow()

    private val _selectedAgeGroup = MutableStateFlow("")
    val selectedAgeGroup: StateFlow<String> = _selectedAgeGroup.asStateFlow()

    private val _hasAppliedSavedPreferences = MutableStateFlow(false)
    val hasAppliedSavedPreferences: StateFlow<Boolean> = _hasAppliedSavedPreferences.asStateFlow()

    private val _activePreferenceSummary = MutableStateFlow<String?>(null)
    val activePreferenceSummary: StateFlow<String?> = _activePreferenceSummary.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var loadedVenueId: String? = null
    private var loadJob: Job? = null
    private var savedSnapshot: OnboardingPreferencesSnapshot? = null

    fun loadForVenue(venueId: String, filterByVenue: Boolean = false) {
        if (loadedVenueId == venueId && _allPlaces.value.isNotEmpty()) return
        loadedVenueId = venueId

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _isLoading.value = true
            try {
                val snapshot = try {
                    onboardingPreferences?.readSnapshot()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.d(TAG, "readSnapshot() error: ${e.message}")
                    null
                }

                savedSnapshot = snapshot
                _hasAppliedSavedPreferences.value = snapshot?.onboardingCompleted == true
                _activePreferenceSummary.value = buildSummary(snapshot)

                val localPlaces = placeRepository.getLocalPlaces().first()
                val scoped = if (filterByVenue && venueId.isNotBlank()) {
                    val matched = localPlaces.filter { it.venueId == venueId }
                    Log.d(TAG, "Filtering by venueId='$venueId': matched=${matched.size}/${localPlaces.size}")
                    matched.ifEmpty { localPlaces }
                } else {
                    localPlaces
                }

                _allPlaces.value = scoped
                recompute()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.d(TAG, "loadForVenue error: ${e.message}")
                _recommendations.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun applySavedPreferences() {
        val snapshot = savedSnapshot ?: return
        _hasAppliedSavedPreferences.value = snapshot.onboardingCompleted
        _activePreferenceSummary.value = buildSummary(snapshot)
        resetFilters()
    }

    fun reasonFor(placeId: String): String = PlaceRecommendationRanker.reasonForPlace(placeId)

    fun selectCategory(category: String) {
        val norm = if (category.equals("All", ignoreCase = true)) "" else category
        _selectedCategory.value = if (_selectedCategory.value.equals(norm, ignoreCase = true)) "" else norm
        recompute()
    }

    fun selectCompanion(companion: String) {
        val norm = if (companion.equals("Any", ignoreCase = true)) "" else companion
        _selectedCompanion.value = if (_selectedCompanion.value.equals(norm, ignoreCase = true)) "" else norm
        recompute()
    }

    fun selectWeather(weather: String) {
        val norm = if (weather.equals("Any", ignoreCase = true)) "" else weather
        _selectedWeather.value = if (_selectedWeather.value.equals(norm, ignoreCase = true)) "" else norm
        recompute()
    }

    fun selectAgeGroup(ageGroup: String) {
        val norm = if (ageGroup.equals("All Ages", ignoreCase = true)) "" else ageGroup
        _selectedAgeGroup.value = if (_selectedAgeGroup.value.equals(norm, ignoreCase = true)) "" else norm
        recompute()
    }

    fun resetFilters() {
        _selectedCategory.value = ""
        _selectedCompanion.value = ""
        _selectedWeather.value = ""
        _selectedAgeGroup.value = ""
        recompute()
    }

    private fun buildSummary(snapshot: OnboardingPreferencesSnapshot?): String? {
        if (snapshot == null || !snapshot.onboardingCompleted) return null
        val items = buildList {
            snapshot.placeCategories.firstOrNull()?.takeIf { it.isNotBlank() }?.let { add(it) }
            snapshot.moods.firstOrNull()?.takeIf { it.isNotBlank() }?.let { add(it) }
            snapshot.musicGenres.firstOrNull()?.takeIf { it.isNotBlank() }?.let { add(it) }
        }
        return if (items.isEmpty()) "Personalized ranking active" else items.joinToString(" · ")
    }

    private fun recompute() {
        val result: RankedPlaceResult = PlaceRecommendationRanker.rank(
            allPlaces = _allPlaces.value,
            snapshot = savedSnapshot,
            category = _selectedCategory.value,
            companion = _selectedCompanion.value,
            weather = _selectedWeather.value,
            ageGroup = _selectedAgeGroup.value
        )
        _recommendations.value = result.places
        Log.d(
            TAG,
            "ranked=${result.places.size}/${_allPlaces.value.size}, " +
                    "filters=[cat='${_selectedCategory.value}', comp='${_selectedCompanion.value}', " +
                    "weather='${_selectedWeather.value}', age='${_selectedAgeGroup.value}'], " +
                    "top3=${result.places.take(3).map { "${it.name}(${it.category})" }}"
        )
    }
}