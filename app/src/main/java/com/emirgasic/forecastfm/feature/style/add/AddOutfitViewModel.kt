package com.emirgasic.forecastfm.feature.style.add

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.network.outfit.OutfitApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddOutfitState(
    val imageUri: Uri? = null,
    val title: String = "",
    val weatherCondition: String = "",
    val season: String = "",
    val storeName: String = "",
    val storeAddress: String = "",
    val price: String = "",
    val storePhone: String = "",
    val productUrl: String = "",
    val isUploading: Boolean = false,
    val error: String? = null
) {
    val canSubmit: Boolean
        get() = imageUri != null &&
                title.isNotBlank() &&
                weatherCondition.isNotBlank() &&
                season.isNotBlank()
}

class AddOutfitViewModel(
    private val tokenManager: TokenManager,
    private val outfitApi: OutfitApi
) : ViewModel() {

    private val _state = MutableStateFlow(AddOutfitState())
    val state: StateFlow<AddOutfitState> = _state.asStateFlow()

    private val _createdOutfitId = MutableStateFlow<String?>(null)
    val createdOutfitId: StateFlow<String?> = _createdOutfitId.asStateFlow()

    private var submitJob: Job? = null

    fun setImage(uri: Uri) {
        _state.update { it.copy(imageUri = uri, error = null) }
    }

    fun setTitle(value: String) {
        _state.update { it.copy(title = value, error = null) }
    }

    fun setWeatherCondition(value: String) {
        _state.update { it.copy(weatherCondition = value, error = null) }
    }

    fun setSeason(value: String) {
        _state.update { it.copy(season = value, error = null) }
    }

    fun setStoreName(value: String) {
        _state.update { it.copy(storeName = value) }
    }

    fun setStoreAddress(value: String) {
        _state.update { it.copy(storeAddress = value) }
    }

    fun setPrice(value: String) {
        _state.update { it.copy(price = value) }
    }

    fun setStorePhone(value: String) {
        _state.update { it.copy(storePhone = value) }
    }

    fun setProductUrl(value: String) {
        _state.update { it.copy(productUrl = value) }
    }

    fun submit(
        uploadImage: suspend (Uri) -> String,
        onSuccess: () -> Unit
    ) {
        val currentState = _state.value
        val imageUri = currentState.imageUri ?: return
        if (!currentState.canSubmit || currentState.isUploading || submitJob?.isActive == true) {
            return
        }

        submitJob = viewModelScope.launch {
            _state.update { it.copy(isUploading = true, error = null) }
            try {
                val userId = tokenManager.getUserId().first()
                    ?: throw IllegalStateException("User not logged in")

                Log.d("AddOutfitDebug", "Uploading image...")
                val uploadedUrl = uploadImage(imageUri)
                Log.d("AddOutfitDebug", "Image uploaded: $uploadedUrl")

                val created = outfitApi.createOutfit(
                    userId = userId,
                    imageUrl = uploadedUrl,
                    title = currentState.title.trim(),
                    weatherCondition = currentState.weatherCondition.trim(),
                    season = currentState.season.trim(),
                    storeName = currentState.storeName.trim().ifBlank { null },
                    storeAddress = currentState.storeAddress.trim().ifBlank { null },
                    price = currentState.price.trim().ifBlank { null },
                    storePhone = currentState.storePhone.trim().ifBlank { null },
                    productUrl = currentState.productUrl.trim().ifBlank { null }
                )
                Log.d("AddOutfitDebug", "Outfit created with ID: ${created.id}")

                _createdOutfitId.value = created.id
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(error = e.message ?: "Failed to add outfit")
                }
            } finally {
                _state.update { it.copy(isUploading = false) }
            }
        }
    }
}