package com.emirgasic.forecastfm.feature.locationdetails.placerecommendation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.data.model.Place
import com.emirgasic.forecastfm.data.repository.PlaceRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val ACTIVITY_CATEGORIES = setOf(
    "park", "garden", "viewpoint", "attraction", "sports_centre", "playground"
)
private val CULTURE_CATEGORIES = setOf(
    "museum", "gallery", "theatre", "arts_centre", "library", "place_of_worship"
)
private val NIGHTLIFE_CATEGORIES = setOf(
    "bar", "pub", "nightclub", "casino"
)
private val SHOP_CATEGORIES = setOf(
    "shop", "supermarket", "marketplace", "clothes", "bakery"
)
private val RESTAURANT_CATEGORIES = setOf(
    "restaurant", "fast_food"
)
private val CAFE_CATEGORIES = setOf(
    "cafe", "internet_cafe"
)
private val OUTDOOR_CATEGORIES = setOf(
    "park", "garden", "viewpoint", "attraction", "camp_site", "picnic_site", "playground"
)
private val ADULT_ONLY_CATEGORIES = setOf(
    "nightclub", "casino", "bar", "pub"
)
private val CLUB_OR_CASINO_CATEGORIES = setOf(
    "nightclub", "casino"
)
private val KID_UNFRIENDLY_CATEGORIES = setOf(
    "playground", "kindergarten"
)
private val COLLEAGUE_FRIENDLY_CATEGORIES = setOf(
    "cafe", "restaurant", "fast_food", "bar", "pub"
)

class PlaceRecommendationViewModel(
    private val placeRepository: PlaceRepository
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

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var loadedVenueId: String? = null
    private var loadJob: Job? = null

    fun loadForVenue(venueId: String, filterByVenue: Boolean = false) {
        if (loadedVenueId == venueId && _allPlaces.value.isNotEmpty()) return
        loadedVenueId = venueId

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _isLoading.value = true
            try {
                val allLocalPlaces = placeRepository.getLocalPlaces().first()
                _allPlaces.value = if (filterByVenue && venueId.isNotBlank()) {
                    allLocalPlaces.filter { it.venueId == venueId }
                } else {
                    allLocalPlaces
                }
                filterRecommendations()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _recommendations.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selectCategory(category: String) {
        val normalized = if (category.equals("All", ignoreCase = true)) "" else category
        _selectedCategory.value = if (_selectedCategory.value.equals(normalized, ignoreCase = true)) {
            ""
        } else {
            normalized
        }
        filterRecommendations()
    }

    fun selectCompanion(companion: String) {
        val normalized = if (companion.equals("Any", ignoreCase = true)) "" else companion
        _selectedCompanion.value = if (_selectedCompanion.value.equals(normalized, ignoreCase = true)) {
            ""
        } else {
            normalized
        }
        filterRecommendations()
    }

    fun selectWeather(weather: String) {
        val normalized = if (weather.equals("Any", ignoreCase = true)) "" else weather
        _selectedWeather.value = if (_selectedWeather.value.equals(normalized, ignoreCase = true)) {
            ""
        } else {
            normalized
        }
        filterRecommendations()
    }

    fun selectAgeGroup(ageGroup: String) {
        val normalized = if (ageGroup.equals("All Ages", ignoreCase = true)) "" else ageGroup
        _selectedAgeGroup.value = if (_selectedAgeGroup.value.equals(normalized, ignoreCase = true)) {
            ""
        } else {
            normalized
        }
        filterRecommendations()
    }

    fun resetFilters() {
        _selectedCategory.value = ""
        _selectedCompanion.value = ""
        _selectedWeather.value = ""
        _selectedAgeGroup.value = ""
        filterRecommendations()
    }

    private fun filterRecommendations() {
        val category = _selectedCategory.value.lowercase()
        val companion = _selectedCompanion.value.lowercase()
        val weather = _selectedWeather.value.lowercase()
        val ageGroup = _selectedAgeGroup.value.lowercase()

        _recommendations.value = _allPlaces.value.filter { place ->
            val cat = place.category.lowercase()

            val categoryMatches = when {
                category.isEmpty() -> true
                category == "activity" -> cat in ACTIVITY_CATEGORIES
                category == "culture" -> cat in CULTURE_CATEGORIES
                category == "nightlife" -> cat in NIGHTLIFE_CATEGORIES
                category == "shop" -> cat in SHOP_CATEGORIES
                category == "restaurant" -> cat in RESTAURANT_CATEGORIES
                category == "cafe" -> cat in CAFE_CATEGORIES
                else -> cat.contains(category)
            }

            val companionMatches = when (companion) {
                "", "alone", "friends" -> true
                "family" -> cat !in ADULT_ONLY_CATEGORIES
                "partner" -> cat !in KID_UNFRIENDLY_CATEGORIES
                "colleagues" -> cat in COLLEAGUE_FRIENDLY_CATEGORIES
                else -> true
            }

            val weatherMatches = when (weather) {
                "", "sunny", "clear", "cloudy" -> true
                "rainy", "snowy" -> cat !in OUTDOOR_CATEGORIES
                else -> true
            }

            val ageGroupMatches = when (ageGroup) {
                "", "adults" -> true
                "teens", "young adults", "seniors" -> cat !in CLUB_OR_CASINO_CATEGORIES
                "all ages" -> cat !in ADULT_ONLY_CATEGORIES
                else -> true
            }

            categoryMatches && companionMatches && weatherMatches && ageGroupMatches
        }
    }
}