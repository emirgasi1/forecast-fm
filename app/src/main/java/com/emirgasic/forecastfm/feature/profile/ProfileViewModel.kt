package com.emirgasic.forecastfm.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.data.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val tokenManager: TokenManager,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun loadProfile() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val cachedProfile = profileRepository.getLocalProfile()
            if (cachedProfile != null) {
                _uiState.value = ProfileUiState.Success(cachedProfile)
            } else if (_uiState.value !is ProfileUiState.Success) {
                _uiState.value = ProfileUiState.Loading
            }

            try {
                val userId = tokenManager.getUserId().first()
                    ?: throw IllegalStateException("User not logged in")

                val networkProfile = profileRepository.getProfile(userId)
                _uiState.value = ProfileUiState.Success(networkProfile)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (_uiState.value !is ProfileUiState.Success) {
                    _uiState.value = ProfileUiState.Error(
                        e.message ?: "Failed to load profile"
                    )
                }
            }
        }
    }
}