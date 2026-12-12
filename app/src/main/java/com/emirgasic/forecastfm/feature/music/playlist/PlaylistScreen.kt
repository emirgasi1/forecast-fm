package com.emirgasic.forecastfm.feature.music.playlist

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.navigation.Routes
import com.emirgasic.forecastfm.core.ui.components.common.LoadingScreen
import com.emirgasic.forecastfm.core.ui.components.common.SectionTitle
import com.emirgasic.forecastfm.core.ui.components.music.playlist.ExternalMusicLinkCard
import com.emirgasic.forecastfm.core.ui.components.music.playlist.MusicRow
import com.emirgasic.forecastfm.core.ui.components.music.playlist.PlaylistHeaderCard
import com.emirgasic.forecastfm.core.ui.components.music.playlist.PlaylistTagCard
import com.emirgasic.forecastfm.core.ui.components.music.playlist.SimilarPlaylistCard
import com.emirgasic.forecastfm.di.ServiceLocator
import com.emirgasic.forecastfm.feature.weather.WeatherViewModel
import com.emirgasic.forecastfm.network.playlist.PlaylistApi
import com.emirgasic.forecastfm.network.youtube.YouTubeApi
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors
import com.emirgasic.forecastfm.utils.TagIconMapper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

@Composable
fun PlaylistScreen(
    navController: NavController,
    playlistId: String?,
    tokenManager: TokenManager,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val forecastColors = LocalForecastColors.current

    val viewModel: PlaylistViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return PlaylistViewModel(
                    tokenManager = tokenManager,
                    playlistRepository = ServiceLocator.providePlaylistRepository(),
                    youTubeApi = YouTubeApi()
                ) as T
            }
        }
    )

    val weatherViewModel: WeatherViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return WeatherViewModel(
                    repository = ServiceLocator.provideWeatherRepository(),
                    locationRepository = ServiceLocator.provideLocationRepository()
                ) as T
            }
        }
    )

    val uiState by viewModel.uiState.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()
    val similarPlaylists by viewModel.similarPlaylists.collectAsState()
    val weather by weatherViewModel.weather.collectAsState()

    val locationRepository = remember { ServiceLocator.provideLocationRepository() }
    val loadedPlaylistLocation = (uiState as? PlaylistUiState.Success)?.playlist?.location

    fun openExternalUrl(url: String?) {
        if (url.isNullOrBlank()) return
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    }

    LaunchedEffect(playlistId) {
        playlistId?.let {
            viewModel.loadPlaylist(it)
        }
    }

    LaunchedEffect(loadedPlaylistLocation) {
        val targetLocationName = loadedPlaylistLocation ?: return@LaunchedEffect
        try {
            val locations = locationRepository.getLocalLocations().first()

            val matchedLocation = locations.firstOrNull { it.name == targetLocationName }
                ?: locations.firstOrNull { it.name.equals(targetLocationName, ignoreCase = true) }
                ?: locations.firstOrNull {
                    it.name.contains(targetLocationName, ignoreCase = true) ||
                            targetLocationName.contains(it.name, ignoreCase = true)
                }
                ?: locations.firstOrNull()

            matchedLocation?.let {
                weatherViewModel.loadWeather(
                    location = it.name,
                    latitude = it.latitude,
                    longitude = it.longitude
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    when (val state = uiState) {
        PlaylistUiState.Loading -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(forecastColors.background),
                contentAlignment = Alignment.Center
            ) {
                LoadingScreen()
            }
        }

        is PlaylistUiState.Error -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(forecastColors.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = state.message,
                        color = forecastColors.body,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Button(
                        onClick = {
                            playlistId?.let {
                                viewModel.loadPlaylist(it)
                            }
                        }
                    ) {
                        Text("Retry")
                    }
                }
            }
        }

        is PlaylistUiState.Success -> {
            val playlist = state.playlist

            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(forecastColors.background)
                    .statusBarsPadding()
                    .padding(top = 16.dp, start = 10.dp, end = 10.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    item(key = "playlist_header") {
                        PlaylistHeaderCard(
                            album = playlist.albumImageUrl,
                            title = playlist.title,
                            genre = playlist.genre,
                            mood = playlist.mood,
                            weatherIcon = painterResource(weather?.icon ?: R.drawable.sun),
                            weather = weather?.condition ?: playlist.weather,
                            temperature = weather?.temperature ?: playlist.temperature,
                            locationIcon = painterResource(R.drawable.ic_nav_map_solid),
                            location = playlist.location,
                            isFavorite = isFavorite,
                            onFavoriteClick = {
                                viewModel.toggleFavorite(playlist.id)
                            }
                        )
                    }

                    item(key = "songs_title") {
                        SectionTitle(title = "Songs")
                    }

                    items(
                        items = playlist.songs.take(3),
                        key = { song -> "song_${song.id}" }
                    ) { song ->
                        MusicRow(
                            title = song.title,
                            artist = song.artist,
                            duration = song.duration,
                            image = song.albumImageUrl,
                            onClick = {
                                openExternalUrl("https://www.youtube.com/watch?v=${song.id}")
                            }
                        )
                    }

                    if (playlist.bestFor.isNotEmpty()) {
                        item(key = "best_for_spacer") {
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        item(key = "best_for_title") {
                            SectionTitle(title = "Best For")
                        }

                        items(
                            items = playlist.bestFor,
                            key = { tag -> "tag_$tag" }
                        ) { tag ->
                            PlaylistTagCard(
                                icon = painterResource(TagIconMapper.getIconForTag(tag)),
                                title = tag
                            )
                        }
                    }

                    item(key = "would_you_rather_spacer") {
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    item(key = "would_you_rather_title") {
                        SectionTitle(title = "Would You Rather")
                    }

                    item(key = "external_youtube_link") {
                        ExternalMusicLinkCard(
                            icon = painterResource(R.drawable.play),
                            title = "Open in YouTube",
                            onClick = {
                                openExternalUrl(playlist.youtubeUrl)
                            }
                        )
                    }

                    if (similarPlaylists.isNotEmpty()) {
                        item(key = "similar_spacer") {
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        item(key = "similar_title") {
                            SectionTitle(title = "Similar Playlists")
                        }

                        items(
                            items = similarPlaylists,
                            key = { similar -> "similar_${similar.id}" }
                        ) { similarPlaylist ->
                            SimilarPlaylistCard(
                                albumUrl = similarPlaylist.albumImageUrl,
                                title = similarPlaylist.title,
                                genre = similarPlaylist.genre,
                                mood = similarPlaylist.mood,
                                locationIcon = painterResource(R.drawable.ic_nav_map_solid),
                                location = similarPlaylist.location,
                                onClick = {
                                    navController.navigate(
                                        Routes.playlistRoute(similarPlaylist.id)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}