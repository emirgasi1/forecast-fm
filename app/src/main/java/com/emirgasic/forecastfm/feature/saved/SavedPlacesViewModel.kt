package com.emirgasic.forecastfm.feature.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.data.model.Place
import com.emirgasic.forecastfm.data.repository.PlaceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class SavedPlacesViewModel(
    placeRepository: PlaceRepository
) : ViewModel() {

    val savedPlaces: StateFlow<List<Place>> = combine(
        placeRepository.getSavedPlaces(),
        placeRepository.getLocalPlaces()
    ) { savedIds, allPlaces ->
        val savedIdSet = savedIds.toSet()
        allPlaces.filter { place -> place.id in savedIdSet }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )
}