package com.emirgasic.forecastfm.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.data.model.FeedPost
import com.emirgasic.forecastfm.data.repository.FeedRepository
import com.emirgasic.forecastfm.data.repository.LikeRepository
import com.emirgasic.forecastfm.data.repository.OutfitRepository
import com.emirgasic.forecastfm.data.repository.PlaylistRepository
import com.emirgasic.forecastfm.data.repository.SavedOutfitRepository
import com.emirgasic.forecastfm.data.repository.SavedPostRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

private const val INITIAL_VISIBLE_POSTS = 2
private const val REVEAL_STEP_POSTS = 1

class FeedViewModel(
    private val tokenManager: TokenManager,
    private val feedRepository: FeedRepository,
    private val likeRepository: LikeRepository,
    private val savedPostRepository: SavedPostRepository,
    private val savedOutfitRepository: SavedOutfitRepository,
    private val outfitRepository: OutfitRepository,
    private val playlistRepository: PlaylistRepository
) : ViewModel() {

    private var allPosts: List<FeedPost> = emptyList()
    private var visibleCount: Int = INITIAL_VISIBLE_POSTS
    private var loadMoreJob: Job? = null

    private val _likedPosts = MutableStateFlow<Set<String>>(emptySet())
    private val _savedPosts = MutableStateFlow<Set<String>>(emptySet())
    val savedPosts: StateFlow<Set<String>> = _savedPosts.asStateFlow()
    val likedPosts: StateFlow<Set<String>> = _likedPosts.asStateFlow()

    private val _savedPlaylists = MutableStateFlow<Set<String>>(emptySet())
    val savedPlaylists: StateFlow<Set<String>> = _savedPlaylists.asStateFlow()

    private val _savedOutfits = MutableStateFlow<Set<String>>(emptySet())
    val savedOutfits: StateFlow<Set<String>> = _savedOutfits.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _uiState = MutableStateFlow<FeedUiState>(FeedUiState.Loading)
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    init {
        savedPostRepository.getSavedPostIds()
            .onEach { ids ->
                _savedPosts.value = ids.toSet()
            }
            .launchIn(viewModelScope)

        savedOutfitRepository.getSavedOutfitIds()
            .onEach { ids ->
                _savedOutfits.value = ids.toSet()
            }
            .launchIn(viewModelScope)

        playlistRepository.getSavedPlaylistIds()
            .onEach { ids ->
                _savedPlaylists.value = ids.toSet()
            }
            .launchIn(viewModelScope)

        feedRepository.getLocalFeed()
            .onEach { localPosts: List<FeedPost> ->
                allPosts = localPosts
                if (localPosts.isNotEmpty()) {
                    emitVisiblePosts()
                }
            }
            .launchIn(viewModelScope)
    }

    private fun emitVisiblePosts() {
        val cappedCount = visibleCount
            .coerceAtLeast(INITIAL_VISIBLE_POSTS)
            .coerceAtMost(allPosts.size)
        _uiState.value = FeedUiState.Success(posts = allPosts.take(cappedCount))
    }

    fun loadFeed() {
        viewModelScope.launch {
            visibleCount = INITIAL_VISIBLE_POSTS
            _isLoadingMore.value = false

            if (allPosts.isEmpty()) {
                _uiState.value = FeedUiState.Loading
            }

            try {
                val userId = tokenManager.getUserId().first()
                    ?: throw Exception("User not logged in")

                feedRepository.syncFeedFromApi(userId)

                val posts: List<FeedPost> = feedRepository.getLocalFeed().first()
                allPosts = posts
                if (posts.isNotEmpty()) {
                    emitVisiblePosts()
                }

                val likedSet = mutableSetOf<String>()
                posts.forEach { post: FeedPost ->
                    try {
                        if (likeRepository.isPostLiked(post.id, userId)) {
                            likedSet.add(post.id)
                        }
                    } catch (_: Exception) {
                    }
                }
                _likedPosts.value = likedSet

                try {
                    playlistRepository.syncFavoritePlaylistsFromApi(userId)
                } catch (_: Exception) {
                }
            } catch (e: Exception) {
                if (allPosts.isEmpty()) {
                    _uiState.value = FeedUiState.Error(e.message ?: "Failed to load feed")
                }
            }
        }
    }

    /**
     * Reveals the next post card once the user reaches the 2nd card (index 1)
     * or nears the end of currently displayed cards.
     */
    fun onCardVisible(index: Int) {
        val currentVisible = (_uiState.value as? FeedUiState.Success)?.posts?.size ?: return
        if (visibleCount >= allPosts.size) return
        if (index < currentVisible - 1) return
        if (loadMoreJob?.isActive == true) return

        loadMoreJob = viewModelScope.launch {
            _isLoadingMore.value = true
            try {
                delay(250L)
                visibleCount = (visibleCount + REVEAL_STEP_POSTS).coerceAtMost(allPosts.size)
                emitVisiblePosts()
            } finally {
                _isLoadingMore.value = false
            }
        }
    }

    fun toggleLike(postId: String) {
        viewModelScope.launch {
            try {
                val userId = tokenManager.getUserId().first()
                    ?: throw Exception("User not logged in")

                val wasLiked = _likedPosts.value.contains(postId)

                _likedPosts.value = if (wasLiked) {
                    _likedPosts.value - postId
                } else {
                    _likedPosts.value + postId
                }

                allPosts = allPosts.map { post: FeedPost ->
                    if (post.id == postId) {
                        post.copy(likes = if (wasLiked) post.likes - 1 else post.likes + 1)
                    } else {
                        post
                    }
                }
                if (_uiState.value is FeedUiState.Success) {
                    emitVisiblePosts()
                }

                if (wasLiked) {
                    likeRepository.unlikePost(postId, userId)
                } else {
                    likeRepository.likePost(postId, userId)
                }
            } catch (_: Exception) {
                loadFeed()
            }
        }
    }

    fun savePost(postId: String) {
        viewModelScope.launch {
            try {
                val userId = tokenManager.getUserId().first() ?: throw Exception("User not logged in")
                val isCurrentlySaved = _savedPosts.value.contains(postId)
                savedPostRepository.toggleSavePost(postId, userId, isCurrentlySaved)
                _events.emit(if (isCurrentlySaved) "Post removed from saved" else "Post saved")
            } catch (_: Exception) {
                _events.emit("Couldn't save post")
            }
        }
    }

    fun savePlaylistFromPost(postId: String) {
        viewModelScope.launch {
            try {
                val userId = tokenManager.getUserId().first() ?: throw Exception("User not logged in")
                val post: FeedPost? = allPosts.find { it.id == postId }
                val playlist = post?.playlist ?: return@launch
                val isCurrentlySaved = _savedPlaylists.value.contains(playlist.id)

                if (isCurrentlySaved) {
                    _savedPlaylists.value = _savedPlaylists.value - playlist.id
                    playlistRepository.unfavoritePlaylist(userId, playlist.id)
                    _events.emit("Playlist removed from saved")
                } else {
                    _savedPlaylists.value = _savedPlaylists.value + playlist.id
                    playlistRepository.favoritePlaylist(userId, playlist.id)
                    _events.emit("Playlist saved")
                }
            } catch (_: Exception) {
                val post: FeedPost? = allPosts.find { it.id == postId }
                post?.playlist?.let { playlist ->
                    if (_savedPlaylists.value.contains(playlist.id)) {
                        _savedPlaylists.value = _savedPlaylists.value - playlist.id
                    } else {
                        _savedPlaylists.value = _savedPlaylists.value + playlist.id
                    }
                }
                _events.emit("Couldn't save playlist (check connection)")
            }
        }
    }

    fun saveStyleFromPost(postId: String) {
        viewModelScope.launch {
            try {
                val userId = tokenManager.getUserId().first() ?: throw Exception("User not logged in")
                val post: FeedPost? = allPosts.find { it.id == postId }
                val outfitId = post?.outfitId
                if (outfitId.isNullOrBlank()) return@launch

                val isCurrentlySaved = _savedOutfits.value.contains(outfitId)
                savedOutfitRepository.toggleSaveOutfit(outfitId, userId, isCurrentlySaved)
                _events.emit(if (isCurrentlySaved) "Style removed from saved" else "Style saved")
            } catch (_: Exception) {
                _events.emit("Couldn't save style")
            }
        }
    }
}