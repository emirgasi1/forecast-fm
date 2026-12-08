package com.emirgasic.forecastfm.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.data.repository.FeedRepository
import com.emirgasic.forecastfm.data.repository.LikeRepository
import com.emirgasic.forecastfm.data.repository.OutfitRepository
import com.emirgasic.forecastfm.data.repository.PlaylistRepository
import com.emirgasic.forecastfm.data.repository.SavedOutfitRepository
import com.emirgasic.forecastfm.data.repository.SavedPostRepository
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

class FeedViewModel(
    private val tokenManager: TokenManager,
    private val feedRepository: FeedRepository,
    private val likeRepository: LikeRepository,
    private val savedPostRepository: SavedPostRepository,
    private val savedOutfitRepository: SavedOutfitRepository,
    private val outfitRepository: OutfitRepository,
    private val playlistRepository: PlaylistRepository
) : ViewModel() {

    private val _likedPosts = MutableStateFlow<Set<String>>(emptySet())
    private val _savedPosts = MutableStateFlow<Set<String>>(emptySet())
    val savedPosts: StateFlow<Set<String>> = _savedPosts.asStateFlow()
    val likedPosts: StateFlow<Set<String>> = _likedPosts.asStateFlow()

    private val _savedPlaylists = MutableStateFlow<Set<String>>(emptySet())
    val savedPlaylists: StateFlow<Set<String>> = _savedPlaylists.asStateFlow()

    private val _savedOutfits = MutableStateFlow<Set<String>>(emptySet())
    val savedOutfits: StateFlow<Set<String>> = _savedOutfits.asStateFlow()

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

        // Observe Room flow for saved playlists so UI updates reactively and works offline
        playlistRepository.getSavedPlaylistIds()
            .onEach { ids ->
                _savedPlaylists.value = ids.toSet()
            }
            .launchIn(viewModelScope)

        feedRepository.getLocalFeed()
            .onEach { localPosts ->
                if (localPosts.isNotEmpty()) {
                    _uiState.value = FeedUiState.Success(localPosts)
                }
            }
            .launchIn(viewModelScope)
    }

    fun loadFeed() {
        viewModelScope.launch {
            if ((_uiState.value as? FeedUiState.Success)?.posts.isNullOrEmpty()) {
                _uiState.value = FeedUiState.Loading
            }

            try {
                val userId = tokenManager.getUserId().first()
                    ?: throw Exception("User not logged in")

                feedRepository.syncFeedFromApi(userId)

                val posts = feedRepository.getLocalFeed().first()
                val likedSet = mutableSetOf<String>()
                posts.forEach { post ->
                    try {
                        if (likeRepository.isPostLiked(post.id, userId)) {
                            likedSet.add(post.id)
                        }
                    } catch (_: Exception) {}
                }
                _likedPosts.value = likedSet

                // Sync remote favorite playlist IDs into Room instead of only setting in-memory state
                try {
                    playlistRepository.syncFavoritePlaylistsFromApi(userId)
                } catch (_: Exception) {}

            } catch (e: Exception) {
                if ((_uiState.value as? FeedUiState.Success)?.posts.isNullOrEmpty()) {
                    _uiState.value = FeedUiState.Error(e.message ?: "Failed to load feed")
                }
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

                val currentState = _uiState.value
                if (currentState is FeedUiState.Success) {
                    val updatedPosts = currentState.posts.map { post ->
                        if (post.id == postId) {
                            post.copy(likes = if (wasLiked) post.likes - 1 else post.likes + 1)
                        } else post
                    }
                    _uiState.value = FeedUiState.Success(updatedPosts)
                }

                if (wasLiked) {
                    likeRepository.unlikePost(postId, userId)
                } else {
                    likeRepository.likePost(postId, userId)
                }

            } catch (e: Exception) {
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
            } catch (e: Exception) {
                _events.emit("Couldn't save post")
            }
        }
    }

    fun savePlaylistFromPost(postId: String) {
        viewModelScope.launch {
            try {
                val userId = tokenManager.getUserId().first() ?: throw Exception("User not logged in")
                val state = _uiState.value
                if (state is FeedUiState.Success) {
                    val post = state.posts.find { it.id == postId }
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
                }
            } catch (e: Exception) {
                val post = (_uiState.value as? FeedUiState.Success)?.posts?.find { it.id == postId }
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
                val state = _uiState.value
                if (state is FeedUiState.Success) {
                    val post = state.posts.find { it.id == postId }
                    val outfitId = post?.outfitId
                    if (outfitId.isNullOrBlank()) return@launch

                    val isCurrentlySaved = _savedOutfits.value.contains(outfitId)
                    savedOutfitRepository.toggleSaveOutfit(outfitId, userId, isCurrentlySaved)
                    _events.emit(if (isCurrentlySaved) "Style removed from saved" else "Style saved")
                }
            } catch (e: Exception) {
                _events.emit("Couldn't save style")
            }
        }
    }
}