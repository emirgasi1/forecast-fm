package com.emirgasic.forecastfm.feature.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.emirgasic.forecastfm.core.ui.components.profile.FavoritePlaylistCard
import com.emirgasic.forecastfm.core.ui.components.profile.ProfileHeader
import com.emirgasic.forecastfm.core.ui.components.profile.ProfilePostCard
import com.emirgasic.forecastfm.core.ui.components.profile.ProfileStatsCard
import com.emirgasic.forecastfm.core.ui.modifiers.staggeredFallIn
import com.emirgasic.forecastfm.di.ServiceLocator
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun ProfileScreen(
    mainNavController: NavController,
    rootNavController: NavController,
    modifier: Modifier = Modifier,
    tokenManager: TokenManager,
    viewModel: ProfileViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return ProfileViewModel(
                    tokenManager = tokenManager,
                    profileRepository = ServiceLocator.provideProfileRepository()
                ) as T
            }
        }
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val forecastColors = LocalForecastColors.current

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .padding(top = 20.dp, start = 10.dp, end = 10.dp)
    ) {
        when (val state = uiState) {
            ProfileUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingScreen()
                }
            }

            is ProfileUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Couldn't load profile",
                        color = forecastColors.title,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = state.message,
                        color = forecastColors.muted,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.loadProfile() }
                    ) {
                        Text("Retry")
                    }
                }
            }

            is ProfileUiState.Success -> {
                val profileData = state.profile
                val postRows = profileData.profilePosts.take(6).chunked(2)

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    item(key = "profile_top_bar") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .staggeredFallIn(index = 0),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Profile",
                                color = forecastColors.title,
                                style = MaterialTheme.typography.headlineSmall
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            IconButton(
                                onClick = {
                                    rootNavController.navigate(Routes.Settings)
                                }
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.settings),
                                    contentDescription = "Settings",
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    item(key = "profile_header") {
                        Box(modifier = Modifier.staggeredFallIn(index = 1)) {
                            ProfileHeader(
                                image = profileData.profileImage,
                                username = profileData.username,
                                bio = profileData.bio
                            )
                        }
                    }

                    item(key = "profile_stats") {
                        Box(modifier = Modifier.staggeredFallIn(index = 2)) {
                            ProfileStatsCard(
                                likes = profileData.likes.toString(),
                                saved = profileData.saved.toString(),
                                posts = profileData.posts.toString()
                            )
                        }
                    }

                    item(key = "favorite_playlists_title") {
                        Box(modifier = Modifier.staggeredFallIn(index = 3)) {
                            SectionTitle(title = "Favorite Playlist")
                        }
                    }

                    itemsIndexed(
                        items = profileData.favoritePlaylists,
                        key = { index, playlist -> "playlist_${index}_$playlist" }
                    ) { index, playlist ->
                        Box(modifier = Modifier.staggeredFallIn(index = 4 + index)) {
                            FavoritePlaylistCard(
                                icon = painterResource(R.drawable.ic_nav_music_solid),
                                playlist = playlist
                            )
                        }
                    }

                    item(key = "posts_section_header") {
                        val nextIndex = 4 + profileData.favoritePlaylists.size
                        Box(modifier = Modifier.staggeredFallIn(index = nextIndex)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                SectionTitle(title = "Posts")

                                Spacer(modifier = Modifier.width(4.dp))

                                IconButton(
                                    onClick = {
                                        mainNavController.navigate(Routes.NewPost)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add Photo",
                                        tint = forecastColors.primary
                                    )
                                }
                            }
                        }
                    }

                    itemsIndexed(
                        items = postRows,
                        key = { rowIndex, rowPosts ->
                            "post_row_${rowIndex}_${rowPosts.joinToString("_") { it.id }}"
                        }
                    ) { rowIndex, rowPosts ->
                        val nextIndex = 5 + profileData.favoritePlaylists.size + rowIndex

                        Box(modifier = Modifier.staggeredFallIn(index = nextIndex)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                rowPosts.forEach { post ->
                                    ProfilePostCard(
                                        modifier = Modifier.weight(1f),
                                        title = post.caption,
                                        imageUrl = post.imageUrl,
                                        onClick = {
                                            rootNavController.navigate(Routes.postDetailRoute(post.id))
                                        }
                                    )
                                }

                                if (rowPosts.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}