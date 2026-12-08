package com.emirgasic.forecastfm.feature.feed.postdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.data.local.daos.feed.FeedDao
import com.emirgasic.forecastfm.data.repository.LikeRepository
import com.emirgasic.forecastfm.data.repository.SavedPostRepository
import com.emirgasic.forecastfm.network.ApiClient
import com.emirgasic.forecastfm.network.post.PostApi
import com.emirgasic.forecastfm.network.post.PostResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

sealed interface PostDetailUiState {
    data object Loading : PostDetailUiState
    data class Success(val post: PostResponse) : PostDetailUiState
    data class Error(val message: String) : PostDetailUiState
}

class PostDetailViewModel(
    private val postApi: PostApi,
    private val feedDao: FeedDao? = null,
    private val tokenManager: TokenManager? = null,
    private val likeRepository: LikeRepository? = null,
    private val savedPostRepository: SavedPostRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow<PostDetailUiState>(PostDetailUiState.Loading)
    val uiState: StateFlow<PostDetailUiState> = _uiState.asStateFlow()

    private val _isLiked = MutableStateFlow(false)
    val isLiked: StateFlow<Boolean> = _isLiked.asStateFlow()

    private val _isSaved = MutableStateFlow(false)
    val isSaved: StateFlow<Boolean> = _isSaved.asStateFlow()

    private val json = Json { ignoreUnknownKeys = true }

    fun observeSavedState(postId: String) {
        savedPostRepository?.isPostSavedLocally(postId)
            ?.onEach { _isSaved.value = it }
            ?.launchIn(viewModelScope)
    }

    fun loadPost(postId: String) {
        viewModelScope.launch {
            _uiState.value = PostDetailUiState.Loading

            val cachedPost = loadCachedPost(postId)
            if (cachedPost != null) {
                _uiState.value = PostDetailUiState.Success(cachedPost)
            }

            try {
                val post = postApi.getPostById(postId)
                _uiState.value = PostDetailUiState.Success(post)

                try {
                    val userId = tokenManager?.getUserId()?.first()
                    if (userId != null && likeRepository != null) {
                        _isLiked.value = likeRepository.isPostLiked(post.id, userId)
                    }
                } catch (_: Exception) {
                    _isLiked.value = false
                }
            } catch (e: Exception) {
                if (cachedPost == null) {
                    _uiState.value = PostDetailUiState.Error(
                        e.message ?: "Failed to load post"
                    )
                }
            }
        }
    }

    private suspend fun loadCachedPost(postId: String): PostResponse? {
        val dao = feedDao ?: return null
        return try {
            // Use getCachedPosts() from FeedDao and PostEntity.jsonData
            val cachedEntities = dao.getCachedPosts().first()
            val match = cachedEntities.firstOrNull { entity -> entity.id == postId } ?: return null
            json.decodeFromString<PostResponse>(match.jsonData)
        } catch (_: Exception) {
            null
        }
    }

    fun toggleLike(postId: String) {
        viewModelScope.launch {
            val currentState = _uiState.value as? PostDetailUiState.Success ?: return@launch
            val userId = tokenManager?.getUserId()?.first() ?: return@launch
            val wasLiked = _isLiked.value
            val currentLikes = currentState.post.likes ?: 0
            val delta = if (wasLiked) -1 else 1

            _isLiked.value = !wasLiked
            // Use PostResponse.likes instead of likesCount
            _uiState.value = PostDetailUiState.Success(
                currentState.post.copy(likes = (currentLikes + delta).coerceAtLeast(0))
            )

            try {
                if (wasLiked) {
                    likeRepository?.unlikePost(postId, userId)
                } else {
                    likeRepository?.likePost(postId, userId)
                }
            } catch (_: Exception) {
                _isLiked.value = wasLiked
                _uiState.value = PostDetailUiState.Success(currentState.post)
            }
        }
    }

    fun toggleSave(postId: String) {
        viewModelScope.launch {
            val userId = tokenManager?.getUserId()?.first() ?: return@launch
            savedPostRepository?.toggleSavePost(postId, userId, _isSaved.value)
        }
    }

    fun resolveImageUrl(url: String?): String? {
        if (url.isNullOrBlank()) return null
        return if (url.startsWith("http://") || url.startsWith("https://")) {
            url
        } else {
            "${ApiClient.baseUrl()}$url"
        }
    }
}