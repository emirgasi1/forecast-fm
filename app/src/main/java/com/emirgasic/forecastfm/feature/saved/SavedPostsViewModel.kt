package com.emirgasic.forecastfm.feature.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.data.repository.SavedPostRepository
import com.emirgasic.forecastfm.network.post.PostResponse
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class SavedPostsViewModel(
    private val tokenManager: TokenManager,
    private val savedPostRepository: SavedPostRepository
) : ViewModel() {

    private val _savedPosts = MutableStateFlow<List<PostResponse>>(emptyList())
    val savedPosts: StateFlow<List<PostResponse>> = _savedPosts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var loadJob: Job? = null

    fun loadSavedPosts() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _isLoading.value = true
            try {
                val userId = tokenManager.getUserId().first() ?: return@launch
                val posts = savedPostRepository.getSavedPostDetails(userId)
                _savedPosts.update { posts }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep existing list or show empty state
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun unsavePost(postId: String) {
        if (postId.isBlank()) return
        viewModelScope.launch {
            try {
                val userId = tokenManager.getUserId().first() ?: return@launch
                savedPostRepository.toggleSavePost(postId, userId, true)
                _savedPosts.update { current -> current.filterNot { it.id == postId } }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Ignore transient unsave failure
            }
        }
    }
}