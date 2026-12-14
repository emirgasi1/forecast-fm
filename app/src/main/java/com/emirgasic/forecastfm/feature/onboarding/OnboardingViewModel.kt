package com.emirgasic.forecastfm.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.onboarding.OnboardingPreferences
import com.emirgasic.forecastfm.core.onboarding.OnboardingPreferencesSnapshot
import com.emirgasic.forecastfm.data.repository.PreferencesResult
import com.emirgasic.forecastfm.data.repository.UserPreferencesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingState(
    val currentStep: Int = 1,
    val ageGroup: String? = null,
    val companions: Set<String> = emptySet(),
    val weatherPrefs: Set<String> = emptySet(),
    val musicGenres: Set<String> = emptySet(),
    val placeCategories: Set<String> = emptySet(),
    val moods: Set<String> = emptySet(),
    val isSyncing: Boolean = false,
    val syncError: String? = null
)

class OnboardingViewModel(
    private val prefs: OnboardingPreferences,
    private val tokenManager: TokenManager? = null,
    private val preferencesRepository: UserPreferencesRepository = UserPreferencesRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    val totalSteps = 6

    private var saveJob: Job? = null

    fun setAgeGroup(value: String) {
        _state.update { current ->
            current.copy(ageGroup = value, syncError = null)
        }
    }

    fun toggleCompanion(value: String) {
        _state.update { current ->
            current.copy(
                companions = toggleInSet(current.companions, value),
                syncError = null
            )
        }
    }

    fun toggleWeather(value: String) {
        _state.update { current ->
            current.copy(
                weatherPrefs = toggleInSet(current.weatherPrefs, value),
                syncError = null
            )
        }
    }

    fun toggleMusicGenre(value: String) {
        _state.update { current ->
            current.copy(
                musicGenres = toggleInSet(current.musicGenres, value),
                syncError = null
            )
        }
    }

    fun togglePlaceCategory(value: String) {
        _state.update { current ->
            current.copy(
                placeCategories = toggleInSet(current.placeCategories, value),
                syncError = null
            )
        }
    }

    fun toggleMood(value: String) {
        _state.update { current ->
            current.copy(
                moods = toggleInSet(current.moods, value),
                syncError = null
            )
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
        persistSnapshot(completed = true, onDone = onDone)
    }

    fun skip(onDone: () -> Unit) {
        persistSnapshot(completed = true, onDone = onDone)
    }

    fun clearSyncError() {
        _state.update { it.copy(syncError = null) }
    }

    private fun persistSnapshot(completed: Boolean, onDone: () -> Unit) {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            _state.update { it.copy(isSyncing = true, syncError = null) }
            try {
                val current = _state.value
                val snapshot = OnboardingPreferencesSnapshot(
                    ageGroup = current.ageGroup,
                    companions = current.companions,
                    weatherPrefs = current.weatherPrefs,
                    musicGenres = current.musicGenres,
                    placeCategories = current.placeCategories,
                    moods = current.moods,
                    onboardingCompleted = completed
                )

                prefs.applySnapshot(snapshot)

                val userId = tokenManager?.getUserId()?.first()
                if (!userId.isNullOrBlank()) {
                    when (val result = preferencesRepository.savePreferences(userId, snapshot)) {
                        is PreferencesResult.Success -> Unit
                        is PreferencesResult.Error -> {
                            _state.update { it.copy(syncError = result.message) }
                        }
                    }
                }

                _state.update { it.copy(isSyncing = false) }
                onDone()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isSyncing = false,
                        syncError = e.message ?: "Failed to save preferences"
                    )
                }
            }
        }
    }

    private fun toggleInSet(source: Set<String>, item: String): Set<String> =
        if (item in source) source - item else source + item
}