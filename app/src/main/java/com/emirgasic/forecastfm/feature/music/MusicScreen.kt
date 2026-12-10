package com.emirgasic.forecastfm.feature.music

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.navigation.Routes
import com.emirgasic.forecastfm.core.navigation.TabTransitionState
import com.emirgasic.forecastfm.core.onboarding.OnboardingPreferences
import com.emirgasic.forecastfm.core.ui.components.common.LoadingScreen
import com.emirgasic.forecastfm.core.ui.components.common.ScreenTitle
import com.emirgasic.forecastfm.core.ui.components.common.SearchField
import com.emirgasic.forecastfm.core.ui.components.common.SectionTitle
import com.emirgasic.forecastfm.core.ui.components.common.WeatherRecommendationHeader
import com.emirgasic.forecastfm.core.ui.components.music.CompactPlaylistCard
import com.emirgasic.forecastfm.core.ui.components.music.MusicHistoryCard
import com.emirgasic.forecastfm.core.ui.components.music.PlaylistCarousel
import com.emirgasic.forecastfm.core.ui.components.music.RecommendedMusicCard
import com.emirgasic.forecastfm.core.ui.components.music.playlist.MusicRow
import com.emirgasic.forecastfm.core.ui.modifiers.staggeredSlideInFromLeft
import com.emirgasic.forecastfm.core.ui.modifiers.staggeredSlideInFromRight
import com.emirgasic.forecastfm.data.repository.UserRepository
import com.emirgasic.forecastfm.data.repository.YouTubeRepository
import com.emirgasic.forecastfm.di.ServiceLocator
import com.emirgasic.forecastfm.network.user.UserApi
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun MusicScreen(
    mainNavController: NavController,
    rootNavController: NavController,
    tokenManager: TokenManager,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val forecastColors = LocalForecastColors.current

    val viewModel: MusicViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return MusicViewModel(
                    tokenManager = tokenManager,
                    onboardingPrefs = OnboardingPreferences(context),
                    playlistRepository = ServiceLocator.providePlaylistRepository(),
                    locationRepository = ServiceLocator.provideLocationRepository(),
                    weatherRepository = ServiceLocator.provideWeatherRepository(),
                    musicHistoryRepository = ServiceLocator.provideMusicHistoryRepository(),
                    userRepository = UserRepository(UserApi()),
                    youTubeRepository = YouTubeRepository()
                ) as T
            }
        }
    )

    val tracks by viewModel.tracks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val search by viewModel.search.collectAsState()
    val weather by viewModel.weather.collectAsState()
    val weatherPlaylists by viewModel.weatherPlaylists.collectAsState()
    val trendingPlaylists by viewModel.trendingPlaylists.collectAsState()
    val favoritePlaylistIds by viewModel.favoritePlaylistIds.collectAsState()
    val recommendedPlaylist by viewModel.recommendedPlaylist.collectAsState()
    val musicHistory by viewModel.musicHistory.collectAsState()
    val lastPlayed = musicHistory.firstOrNull()?.title ?: "No history"

    val initialDirection = remember { TabTransitionState.direction }
    val slideModifier: (Int) -> Modifier = { index ->
        if (initialDirection == 1) Modifier.staggeredSlideInFromRight(index)
        else Modifier.staggeredSlideInFromLeft(index)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .padding(top = 20.dp, start = 10.dp, end = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = slideModifier(0)) {
                ScreenTitle(title = "Music")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Box(modifier = slideModifier(1)) {
                SearchField(
                    value = search,
                    onValueChange = { viewModel.updateSearch(it) },
                    placeholder = "Search songs..."
                )
            }

            if (search.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .zIndex(10f)
                        .shadow(
                            elevation = 4.dp,
                            shape = RoundedCornerShape(10.dp),
                            ambientColor = forecastColors.shadow.copy(alpha = 0.25f),
                            spotColor = forecastColors.shadow.copy(alpha = 0.4f)
                        )
                        .border(
                            width = 1.dp,
                            color = forecastColors.border,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .background(
                            color = forecastColors.surface,
                            shape = RoundedCornerShape(10.dp)
                        )
                ) {
                    when {
                        isLoading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                LoadingScreen()
                            }
                        }

                        error != null -> {
                            Text(
                                text = error ?: "Unable to load search results",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                        tracks.isEmpty() -> {
                            Text(
                                text = "No results found for '$search'",
                                color = forecastColors.body.copy(alpha = 0.78f),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                        else -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 380.dp),
                                contentPadding = PaddingValues(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(
                                    items = tracks,
                                    key = { it.id?.videoId ?: it.hashCode() }
                                ) { video ->
                                    MusicRow(
                                        title = video.snippet?.title ?: "Unknown",
                                        artist = video.snippet?.channelTitle ?: "Unknown Artist",
                                        duration = 0,
                                        image = video.snippet?.thumbnails?.high?.url
                                            ?: video.snippet?.thumbnails?.medium?.url,
                                        onClick = {
                                            val videoId = video.id?.videoId
                                            if (!videoId.isNullOrBlank()) {
                                                val intent = Intent(
                                                    Intent.ACTION_VIEW,
                                                    Uri.parse("https://www.youtube.com/watch?v=$videoId")
                                                )
                                                context.startActivity(intent)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    item {
                        Box(modifier = slideModifier(2)) {
                            WeatherRecommendationHeader(
                                title = "Today's Vibe",
                                subtitle = weather?.let {
                                    "${it.condition}, ${it.temperature} - Discover new music"
                                } ?: "Loading weather...",
                                icon = painterResource(weather?.icon ?: R.drawable.sun)
                            )
                        }
                    }

                    if (weatherPlaylists.isNotEmpty()) {
                        item {
                            Box(modifier = slideModifier(3)) {
                                PlaylistCarousel(
                                    playlists = weatherPlaylists,
                                    favoritePlaylistIds = favoritePlaylistIds,
                                    onFavoriteClick = { viewModel.toggleFavorite(it) },
                                    onPlayClick = { playlist ->
                                        viewModel.openPlaylist(playlist)
                                        playlist.youtubeUrl?.let { url ->
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                            )
                                        }
                                    },
                                    onClick = { playlist ->
                                        rootNavController.navigate(
                                            Routes.playlistRoute(playlist.id)
                                        )
                                    }
                                )
                            }
                        }
                    }

                    if (trendingPlaylists.isNotEmpty()) {
                        item {
                            Box(modifier = slideModifier(4)) {
                                SectionTitle(
                                    title = "Trending",
                                    icon = painterResource(R.drawable.flame)
                                )
                            }
                        }

                        item {
                            Box(modifier = slideModifier(5)) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(horizontal = 2.dp)
                                ) {
                                    items(
                                        items = trendingPlaylists,
                                        key = { it.id }
                                    ) { playlist ->
                                        CompactPlaylistCard(
                                            title = playlist.title,
                                            genre = playlist.genre,
                                            image = playlist.albumImageUrl,
                                            onClick = {
                                                rootNavController.navigate(
                                                    Routes.playlistRoute(playlist.id)
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Box(modifier = slideModifier(6)) {
                            SectionTitle(
                                title = "Music History",
                                icon = painterResource(R.drawable.ic_nav_music_solid)
                            )
                        }
                    }

                    item {
                        Box(modifier = slideModifier(7)) {
                            MusicHistoryCard(
                                lastPlayed = lastPlayed,
                                onClick = {
                                    rootNavController.navigate(Routes.MusicHistory)
                                }
                            )
                        }
                    }

                    recommendedPlaylist?.let { playlist ->
                        item {
                            Box(modifier = slideModifier(8)) {
                                SectionTitle(
                                    title = "Recommended For You",
                                    icon = painterResource(R.drawable.star)
                                )
                            }
                        }

                        item {
                            Box(modifier = slideModifier(9)) {
                                RecommendedMusicCard(
                                    id = playlist.id,
                                    image = playlist.albumImageUrl,
                                    title = playlist.title,
                                    genre = playlist.genre,
                                    mood = playlist.mood,
                                    likes = playlist.likes.toString(),
                                    onPlayClick = {
                                        viewModel.openPlaylist(playlist)
                                        playlist.youtubeUrl?.let { url ->
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                            )
                                        }
                                    },
                                    onViewPlaylistClick = { id ->
                                        rootNavController.navigate(Routes.playlistRoute(id))
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}