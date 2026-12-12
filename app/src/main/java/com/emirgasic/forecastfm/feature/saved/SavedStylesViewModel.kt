package com.emirgasic.forecastfm.feature.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.utils.resolveImageUrlOr
import com.emirgasic.forecastfm.data.model.Outfit
import com.emirgasic.forecastfm.data.repository.SavedOutfitRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SavedStylesViewModel(
    private val tokenManager: TokenManager,
    private val savedOutfitRepository: SavedOutfitRepository
) : ViewModel() {

    private val _savedStyles = MutableStateFlow<List<Outfit>>(emptyList())
    val savedStyles: StateFlow<List<Outfit>> = _savedStyles.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var loadJob: Job? = null

    fun loadSavedStyles() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _isLoading.value = true
            try {
                val userId = tokenManager.getUserId().first() ?: return@launch
                val responses = savedOutfitRepository.getSavedOutfits(userId)
                val mapped = responses.map { response ->
                    val fullImageUrl = resolveImageUrlOr(response.imageUrl, response.imageUrl)
                    Outfit(
                        id = response.id,
                        imageUrl = fullImageUrl,
                        title = response.title,
                        weatherCondition = response.weatherCondition,
                        season = response.season,
                        likes = response.likes,
                        storeName = response.storeName,
                        storeAddress = response.storeAddress,
                        price = response.price,
                        storePhone = response.storePhone,
                        productUrl = response.productUrl
                    )
                }
                _savedStyles.update { mapped }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep existing list or show empty state
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun unsaveStyle(outfitId: String) {
        if (outfitId.isBlank()) return
        viewModelScope.launch {
            try {
                val userId = tokenManager.getUserId().first() ?: return@launch
                savedOutfitRepository.toggleSaveOutfit(outfitId, userId, true)
                _savedStyles.update { current -> current.filterNot { it.id == outfitId } }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Ignore transient unsave failure
            }
        }
    }
}