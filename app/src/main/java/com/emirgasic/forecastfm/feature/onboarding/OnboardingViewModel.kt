package com.emirgasic.forecastfm.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.onboarding.OnboardingPreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingState(
    val currentStep: Int = 1,
    val ageGroup: String? = null,
    val companions: Set<String> = emptySet(),
    val weatherPrefs: Set<String> = emptySet(),
    val musicGenres: Set<String> = emptySet(),
    val placeCategories: Set<String> = emptySet(),
    val moods: Set<String> = emptySet()
)

class OnboardingViewModel(
    private val prefs: OnboardingPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    val totalSteps = 6

    private var saveJob: Job? = null

    fun setAgeGroup(value: String) {
        _state.update { current -> current.copy(ageGroup = value) }
    }

    fun toggleCompanion(value: String) {
        _state.update { current ->
            current.copy(companions = toggleInSet(current.companions, value))
        }
    }

    fun toggleWeather(value: String) {
        _state.update { current ->
            current.copy(weatherPrefs = toggleInSet(current.weatherPrefs, value))
        }
    }

    fun toggleMusicGenre(value: String) {
        _state.update { current ->
            current.copy(musicGenres = toggleInSet(current.musicGenres, value))
        }
    }

    fun togglePlaceCategory(value: String) {
        _state.update { current ->
            current.copy(placeCategories = toggleInSet(current.placeCategories, value))
        }
    }

    fun toggleMood(value: String) {
        _state.update { current ->
            current.copy(moods = toggleInSet(current.moods, value))
        }
    }

    fun next() {
        _state.update { current ->
            if (current.currentStep < totalSteps) {
                current.copy(currentStep = current.currentStep + 1)
            } else {
                current
            }
        }
    }

    fun back() {
        _state.update { current ->
            if (current.currentStep > 1) {
                current.copy(currentStep = current.currentStep - 1)
            } else {
                current
            }
        }
    }

    fun isCurrentStepValid(): Boolean {
        val current = _state.value
        return when (current.currentStep) {
            1 -> current.ageGroup != null
            2 -> current.companions.isNotEmpty()
            3 -> current.weatherPrefs.isNotEmpty()
            4 -> current.musicGenres.isNotEmpty()
            5 -> current.placeCategories.isNotEmpty()
            6 -> current.moods.isNotEmpty()
            else -> true
        }
    }

    fun finish(onDone: () -> Unit) {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            try {
                val snapshot = _state.value
                snapshot.ageGroup?.let { prefs.setAgeGroup(it) }
                prefs.setCompanions(snapshot.companions)
                prefs.setWeatherPrefs(snapshot.weatherPrefs)
                prefs.setMusicGenres(snapshot.musicGenres)
                prefs.setPlaceCategories(snapshot.placeCategories)
                prefs.setMoods(snapshot.moods)
                prefs.markCompleted()
                onDone()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    fun skip(onDone: () -> Unit) {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            try {
                prefs.markCompleted()
                onDone()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    private fun toggleInSet(source: Set<String>, item: String): Set<String> {
        return if (item in source) source - item else source + item
    }
}