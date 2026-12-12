package com.emirgasic.forecastfm.feature.settings.edit_profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.data.repository.ProfileRepository
import com.emirgasic.forecastfm.data.repository.UserRepository
import com.emirgasic.forecastfm.network.location.LocationApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditProfileUiState(
    val username: String = "",
    val bio: String = "",
    val profileImageUrl: String = "",
    val favoriteLocation: String = "",
    val locations: List<String> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val savedMessage: String? = null,
    val error: String? = null
)

class EditProfileViewModel(
    private val tokenManager: TokenManager,
    private val profileRepository: ProfileRepository,
    private val userRepository: UserRepository,
    private val locationApi: LocationApi
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    private var currentUserId: String? = null
    private var loadProfileJob: Job? = null
    private var loadLocationsJob: Job? = null

    fun loadProfile() {
        loadProfileJob?.cancel()
        loadProfileJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val userId = tokenManager.getUserId().first()
                    ?: throw IllegalStateException("User not logged in")
                currentUserId = userId

                val userResponse = userRepository.getUser(userId)
                    ?: throw IllegalStateException("User not found")

                _uiState.update {
                    it.copy(
                        username = userResponse.username,
                        bio = userResponse.bio.orEmpty(),
                        profileImageUrl = userResponse.profileImageUrl.orEmpty(),
                        favoriteLocation = userResponse.favoriteLocation.orEmpty(),
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load profile"
                    )
                }
            }
        }
    }

    fun loadLocations() {
        loadLocationsJob?.cancel()
        loadLocationsJob = viewModelScope.launch {
            try {
                val locations = locationApi.getLocations()
                _uiState.update {
                    it.copy(locations = locations.map { loc -> loc.name })
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    fun updateUsername(value: String) {
        _uiState.update { it.copy(username = value, error = null) }
    }

    fun updateBio(value: String) {
        _uiState.update { it.copy(bio = value, error = null) }
    }

    fun updateLocation(value: String) {
        _uiState.update { it.copy(favoriteLocation = value, error = null) }
    }


    fun uploadImage(
        imageUri: String,
        uploadImage: suspend (userId: String, imageUri: String) -> String?
    ) {
        if (imageUri.isBlank() || _uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null, savedMessage = null) }
            try {
                val userId = currentUserId ?: tokenManager.getUserId().first()?.also {
                    currentUserId = it
                } ?: throw IllegalStateException("User not logged in")

                val uploadedUrl = uploadImage(userId, imageUri)
                if (uploadedUrl != null) {
                    val currentUsername = _uiState.value.username
                    runCatching {
                        tokenManager.updateAccountProfile(
                            userId = userId,
                            username = currentUsername,
                            profileImageUrl = uploadedUrl
                        )
                    }

                    _uiState.update {
                        it.copy(
                            profileImageUrl = uploadedUrl,
                            isSaving = false,
                            savedMessage = "Image uploaded",
                            error = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            error = "Image upload failed"
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = e.message ?: "Image upload failed"
                    )
                }
            }
        }
    }

    fun saveProfile() {
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null, savedMessage = null) }
            try {
                val userId = currentUserId ?: tokenManager.getUserId().first()?.also {
                    currentUserId = it
                } ?: throw IllegalStateException("User not logged in")

                val snapshot = _uiState.value
                val success = profileRepository.updateProfile(
                    userId = userId,
                    username = snapshot.username,
                    bio = snapshot.bio,
                    favoriteLocation = snapshot.favoriteLocation
                )

                if (success) {
                    runCatching {
                        tokenManager.updateAccountProfile(
                            userId = userId,
                            username = snapshot.username,
                            profileImageUrl = snapshot.profileImageUrl
                        )
                    }
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            savedMessage = "Profile saved",
                            error = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            error = "Failed to save profile"
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = e.message ?: "Failed to save profile"
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(savedMessage = null, error = null) }
    }
}