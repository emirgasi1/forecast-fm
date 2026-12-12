package com.emirgasic.forecastfm.feature.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.data.model.Playlist
import com.emirgasic.forecastfm.data.repository.PlaylistRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SavedPlaylistsViewModel(
    private val tokenManager: TokenManager,
    private val playlistRepository: PlaylistRepository
) : ViewModel() {

    private val _savedPlaylists = MutableStateFlow<List<Playlist>>(emptyList())
    val savedPlaylists: StateFlow<List<Playlist>> = _savedPlaylists.asStateFlow()

    private val _favoritePlaylistIds = MutableStateFlow<Set<String>>(emptySet())
    val favoritePlaylistIds: StateFlow<Set<String>> = _favoritePlaylistIds.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var loadJob: Job? = null

    fun loadSavedPlaylists() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _isLoading.value = true
            try {
                val userId = tokenManager.getUserId().first() ?: return@launch
                val playlists = playlistRepository.getFavoritePlaylists(userId)
                _savedPlaylists.update { playlists }
                _favoritePlaylistIds.update { playlists.map { item -> item.id }.toSet() }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun unsavePlaylist(playlistId: String) {
        if (playlistId.isBlank()) return
        viewModelScope.launch {
            try {
                val userId = tokenManager.getUserId().first() ?: return@launch
                playlistRepository.unfavoritePlaylist(userId, playlistId)
                _savedPlaylists.update { current -> current.filterNot { it.id == playlistId } }
                _favoritePlaylistIds.update { current -> current - playlistId }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    @Suppress("UNUSED_PARAMETER")
    fun openPlaylist(playlist: Playlist) {
    }
}