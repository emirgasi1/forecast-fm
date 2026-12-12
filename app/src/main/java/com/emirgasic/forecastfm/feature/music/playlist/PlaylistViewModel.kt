package com.emirgasic.forecastfm.feature.music.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.utils.YouTubeMapper
import com.emirgasic.forecastfm.core.utils.YouTubeUtils
import com.emirgasic.forecastfm.data.model.Playlist
import com.emirgasic.forecastfm.data.recommender.RecommendationScorer
import com.emirgasic.forecastfm.data.repository.PlaylistRepository
import com.emirgasic.forecastfm.network.youtube.YouTubeApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class PlaylistViewModel(
    private val tokenManager: TokenManager,
    private val playlistRepository: PlaylistRepository,
    private val youTubeApi: YouTubeApi
) : ViewModel() {

    private val _uiState = MutableStateFlow<PlaylistUiState>(PlaylistUiState.Loading)
    val uiState: StateFlow<PlaylistUiState> = _uiState.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    private val _similarPlaylists = MutableStateFlow<List<Playlist>>(emptyList())
    val similarPlaylists: StateFlow<List<Playlist>> = _similarPlaylists.asStateFlow()

    private var loadJob: Job? = null
    private var favoriteJob: Job? = null

    fun loadPlaylist(playlistId: String) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = PlaylistUiState.Loading
            _similarPlaylists.value = emptyList()

            try {
                var playlist = playlistRepository.getLocalPlaylistById(playlistId).firstOrNull()
                    ?: playlistRepository.getPlaylist(playlistId)

                var imageUrl = playlist.albumImageUrl
                var songs = playlist.songs

                val youtubePlaylistId = YouTubeUtils.extractPlaylistId(playlist.youtubeUrl)
                if (!youtubePlaylistId.isNullOrBlank()) {
                    val items = try {
                        youTubeApi.getPlaylistItems(youtubePlaylistId)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        emptyList()
                    }

                    if (items.isNotEmpty()) {
                        songs = YouTubeMapper.playlistItemsToMusic(items)
                        if (imageUrl.isNullOrBlank()) {
                            imageUrl = items.firstOrNull()?.thumbnailUrl
                        }
                    }
                }

                val updatedPlaylist = playlist.copy(songs = songs, albumImageUrl = imageUrl)
                _uiState.value = PlaylistUiState.Success(updatedPlaylist)

                val userId = tokenManager.getUserId().first()
                if (userId != null) {
                    val favorites = try {
                        playlistRepository.getFavoritePlaylistIds(userId)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        emptyList()
                    }
                    _isFavorite.value = playlistId in favorites
                } else {
                    _isFavorite.value = false
                }

                loadSimilarPlaylists(updatedPlaylist)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = PlaylistUiState.Error(e.message ?: "Failed to load playlist")
            }
        }
    }

    private suspend fun loadSimilarPlaylists(currentPlaylist: Playlist) {
        try {
            val allPlaylists = playlistRepository.getPlaylists()
            _similarPlaylists.value = RecommendationScorer.rankSimilarPlaylists(
                currentPlaylist = currentPlaylist,
                allPlaylists = allPlaylists,
                take = 3,
                injectDiscovery = true
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            _similarPlaylists.value = emptyList()
        }
    }

    fun toggleFavorite(playlistId: String) {
        favoriteJob?.cancel()
        favoriteJob = viewModelScope.launch {
            val previousState = _isFavorite.value
            val nextState = !previousState

            try {
                val userId = tokenManager.getUserId().first() ?: return@launch
                _isFavorite.value = nextState

                if (previousState) {
                    playlistRepository.unfavoritePlaylist(userId, playlistId)
                } else {
                    playlistRepository.favoritePlaylist(userId, playlistId)
                }
            } catch (e: CancellationException) {
                _isFavorite.value = previousState
                throw e
            } catch (_: Exception) {
                _isFavorite.value = previousState
            }
        }
    }
}