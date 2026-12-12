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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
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

    private var loadJob: Job? = null
    private var observeSavedJob: Job? = null

    fun observeSavedState(postId: String) {
        if (postId.isBlank()) return
        observeSavedJob?.cancel()
        observeSavedJob = savedPostRepository?.isPostSavedLocally(postId)
            ?.onEach { isSavedLocally -> _isSaved.value = isSavedLocally }
            ?.launchIn(viewModelScope)
    }

    fun loadPost(postId: String) {
        if (postId.isBlank()) {
            _uiState.value = PostDetailUiState.Error("Invalid post")
            return
        }

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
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
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    _isLiked.value = false
                }
            } catch (e: CancellationException) {
                throw e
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
            val cachedEntities = dao.getCachedPosts().first()
            val match = cachedEntities.firstOrNull { entity -> entity.id == postId } ?: return null
            json.decodeFromString<PostResponse>(match.jsonData)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    fun toggleLike(postId: String) {
        if (postId.isBlank()) return

        viewModelScope.launch {
            val currentState = _uiState.value as? PostDetailUiState.Success ?: return@launch
            val userId = tokenManager?.getUserId()?.first() ?: return@launch
            val originalPost = currentState.post
            val wasLiked = _isLiked.value
            val currentLikes = originalPost.likes ?: 0
            val delta = if (wasLiked) -1 else 1
            val updatedLikes = (currentLikes + delta).coerceAtLeast(0)

            _isLiked.value = !wasLiked
            _uiState.update { current ->
                if (current is PostDetailUiState.Success && current.post.id == originalPost.id) {
                    PostDetailUiState.Success(current.post.copy(likes = updatedLikes))
                } else {
                    current
                }
            }

            try {
                if (wasLiked) {
                    likeRepository?.unlikePost(postId, userId)
                } else {
                    likeRepository?.likePost(postId, userId)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _isLiked.value = wasLiked
                _uiState.update { current ->
                    if (current is PostDetailUiState.Success && current.post.id == originalPost.id) {
                        PostDetailUiState.Success(originalPost)
                    } else {
                        current
                    }
                }
            }
        }
    }

    fun toggleSave(postId: String) {
        if (postId.isBlank()) return

        viewModelScope.launch {
            try {
                val userId = tokenManager?.getUserId()?.first() ?: return@launch
                savedPostRepository?.toggleSavePost(postId, userId, _isSaved.value)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    fun resolveImageUrl(url: String?): String? {
        val trimmed = url?.trim()
        if (trimmed.isNullOrBlank()) return null
        return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            val base = ApiClient.baseUrl().trimEnd('/')
            val path = trimmed.trimStart('/')
            "$base/$path"
        }
    }
}