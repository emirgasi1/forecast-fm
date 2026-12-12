package com.emirgasic.forecastfm.feature.settings.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.notifications.NotificationPreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotificationsViewModel(
    private val prefs: NotificationPreferences
) : ViewModel() {

    private val _weather = MutableStateFlow(true)
    val weather: StateFlow<Boolean> = _weather.asStateFlow()

    private val _playlist = MutableStateFlow(true)
    val playlist: StateFlow<Boolean> = _playlist.asStateFlow()

    private val _outfit = MutableStateFlow(true)
    val outfit: StateFlow<Boolean> = _outfit.asStateFlow()

    private val _friend = MutableStateFlow(true)
    val friend: StateFlow<Boolean> = _friend.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                prefs.weatherEnabled.collect { enabled -> _weather.update { enabled } }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
        viewModelScope.launch {
            try {
                prefs.playlistEnabled.collect { enabled -> _playlist.update { enabled } }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
        viewModelScope.launch {
            try {
                prefs.outfitEnabled.collect { enabled -> _outfit.update { enabled } }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
        viewModelScope.launch {
            try {
                prefs.friendEnabled.collect { enabled -> _friend.update { enabled } }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    fun setWeather(value: Boolean) {
        _weather.update { value }
        viewModelScope.launch {
            try {
                prefs.setWeather(value)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    fun setPlaylist(value: Boolean) {
        _playlist.update { value }
        viewModelScope.launch {
            try {
                prefs.setPlaylist(value)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    fun setOutfit(value: Boolean) {
        _outfit.update { value }
        viewModelScope.launch {
            try {
                prefs.setOutfit(value)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    fun setFriend(value: Boolean) {
        _friend.update { value }
        viewModelScope.launch {
            try {
                prefs.setFriend(value)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }
}