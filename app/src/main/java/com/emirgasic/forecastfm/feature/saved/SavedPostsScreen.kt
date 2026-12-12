package com.emirgasic.forecastfm.feature.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.navigation.Routes
import com.emirgasic.forecastfm.core.ui.components.common.LoadingScreen
import com.emirgasic.forecastfm.core.ui.components.feed.FeedPostCard
import com.emirgasic.forecastfm.di.ServiceLocator
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun SavedPostsScreen(
    navController: NavController,
    tokenManager: TokenManager,
    modifier: Modifier = Modifier,
    viewModel: SavedPostsViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return SavedPostsViewModel(
                    tokenManager = tokenManager,
                    savedPostRepository = ServiceLocator.provideSavedPostRepository()
                ) as T
            }
        }
    )
) {
    val savedPosts by viewModel.savedPosts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val forecastColors = LocalForecastColors.current

    LaunchedEffect(Unit) {
        viewModel.loadSavedPosts()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingScreen()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
            ) {
                item(key = "saved_posts_header") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "← Back",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = forecastColors.title,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(forecastColors.card)
                                    .clickable { navController.popBackStack() }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }

                        Text(
                            text = "Saved Posts",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = forecastColors.title
                        )
                    }
                }

                if (savedPosts.isEmpty()) {
                    item(key = "saved_posts_empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No saved posts yet.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = forecastColors.muted
                            )
                        }
                    }
                } else {
                    items(
                        items = savedPosts,
                        key = { post -> post.id }
                    ) { post ->
                        FeedPostCard(
                            profileImage = "https://picsum.photos/seed/saved/200/200",
                            username = "User",
                            time = post.createdAt,
                            weatherIcon = painterResource(R.drawable.sun),
                            weather = "Sunny",
                            temperature = "22°C",
                            location = "Sarajevo",
                            postImage = post.imageUrl.orEmpty(),
                            playlist = "No playlist",
                            caption = post.caption.orEmpty(),
                            likes = "0",
                            isLiked = false,
                            isSaved = true,
                            onLikeClick = {},
                            onSaveClick = { viewModel.unsavePost(post.id) }
                        )
                    }
                }
            }
        }
    }
}