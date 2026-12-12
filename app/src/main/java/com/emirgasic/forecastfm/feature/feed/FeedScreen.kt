package com.emirgasic.forecastfm.feature.feed

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.emirgasic.forecastfm.ForecastFmApp
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.navigation.TabTransitionState
import com.emirgasic.forecastfm.core.ui.components.common.LoadingScreen
import com.emirgasic.forecastfm.core.ui.components.common.SectionTitle
import com.emirgasic.forecastfm.core.ui.components.feed.FeedPostCard
import com.emirgasic.forecastfm.core.ui.components.feed.SaveOptionsBottomSheet
import com.emirgasic.forecastfm.core.ui.modifiers.staggeredSlideInFromLeft
import com.emirgasic.forecastfm.core.ui.modifiers.staggeredSlideInFromRight
import com.emirgasic.forecastfm.data.repository.CommentRepository
import com.emirgasic.forecastfm.data.repository.FeedRepository
import com.emirgasic.forecastfm.data.repository.LikeRepository
import com.emirgasic.forecastfm.data.repository.PostRepository
import com.emirgasic.forecastfm.data.repository.UserRepository
import com.emirgasic.forecastfm.di.ServiceLocator
import com.emirgasic.forecastfm.network.comment.CommentApi
import com.emirgasic.forecastfm.network.post.PostApi
import com.emirgasic.forecastfm.network.user.UserApi
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors
import kotlinx.coroutines.delay

@Composable
fun FeedScreen(
    mainNavController: NavController,
    rootNavController: NavController,
    tokenManager: TokenManager,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as ForecastFmApp
    val forecastColors = LocalForecastColors.current

    val viewModel: FeedViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                val userApi = UserApi()
                val userRepository = UserRepository(userApi)
                val postApi = PostApi()
                val postRepository = PostRepository(postApi)
                val playlistRepository = ServiceLocator.providePlaylistRepository()

                val commentApi = CommentApi()
                val commentRepository = CommentRepository(commentApi, userRepository)

                return FeedViewModel(
                    tokenManager = tokenManager,
                    feedRepository = FeedRepository(
                        userRepository = userRepository,
                        postRepository = postRepository,
                        playlistRepository = playlistRepository,
                        commentRepository = commentRepository,
                        feedDao = app.database.feedDao()
                    ),
                    likeRepository = LikeRepository(),
                    savedPostRepository = ServiceLocator.provideSavedPostRepository(),
                    savedOutfitRepository = ServiceLocator.provideSavedOutfitRepository(),
                    outfitRepository = ServiceLocator.provideOutfitRepository(),
                    playlistRepository = playlistRepository
                ) as T
            }
        }
    )

    val uiState by viewModel.uiState.collectAsState()
    val likedPosts by viewModel.likedPosts.collectAsState()
    val savedPosts by viewModel.savedPosts.collectAsState()
    val isLoadingMore by viewModel.isLoadingMore.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadFeed()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    var showSaveSheet by remember { mutableStateOf(false) }
    var selectedPostId by remember { mutableStateOf<String?>(null) }

    var hasPlayedEnterAnim by remember { mutableStateOf(false) }
    LaunchedEffect(uiState) {
        if (uiState is FeedUiState.Success && !hasPlayedEnterAnim) {
            delay(600)
            hasPlayedEnterAnim = true
        }
    }

    val initialDirection = remember { TabTransitionState.direction }
    val slideModifier: (Int) -> Modifier = { index ->
        if (initialDirection == 1) {
            Modifier.staggeredSlideInFromRight(index, baseDelayMs = 80, durationMs = 300)
        } else {
            Modifier.staggeredSlideInFromLeft(index, baseDelayMs = 80, durationMs = 300)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .padding(
                top = 20.dp,
                start = 8.dp,
                end = 8.dp,
                bottom = 10.dp
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            item {
                Box(modifier = if (!hasPlayedEnterAnim) slideModifier(0) else Modifier) {
                    SectionTitle(title = "Feed")
                }
            }

            when (val state = uiState) {
                FeedUiState.Loading -> {
                    item {
                        LoadingScreen()
                    }
                }

                is FeedUiState.Success -> {
                    itemsIndexed(
                        items = state.posts,
                        key = { _, post -> post.id }
                    ) { index, post ->
                        LaunchedEffect(index) {
                            viewModel.onCardVisible(index)
                        }

                        val isLiked = post.id in likedPosts
                        val isSaved = post.id in savedPosts
                        val itemModifier = if (!hasPlayedEnterAnim) slideModifier(index + 1) else Modifier

                        Box(modifier = itemModifier) {
                            FeedPostCard(
                                profileImage = post.user.profileImage,
                                username = post.user.username,
                                time = post.time,
                                weatherIcon = painterResource(R.drawable.sun),
                                weather = post.weather.condition,
                                temperature = post.weather.temperature,
                                location = post.weather.location,
                                postImage = post.image,
                                playlist = post.playlist?.title ?: "No playlist",
                                caption = post.caption,
                                likes = post.likes.toString(),
                                outfitTitle = post.outfitTitle,
                                isLiked = isLiked,
                                isSaved = isSaved,
                                onLikeClick = {
                                    viewModel.toggleLike(post.id)
                                },
                                onCommentClick = {
                                    rootNavController.navigate("comments/${Uri.encode(post.id)}")
                                },
                                onSaveClick = {
                                    selectedPostId = post.id
                                    showSaveSheet = true
                                }
                            )
                        }
                    }

                    if (isLoadingMore) {
                        item(key = "feed_loading_more") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = forecastColors.primary,
                                    strokeWidth = 2.5.dp
                                )
                            }
                        }
                    }

                    item(key = "feed_bottom_spacer") {
                        Spacer(modifier = Modifier.height(76.dp))
                    }
                }

                is FeedUiState.Error -> {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "Couldn't load feed", color = forecastColors.title)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = state.message, color = forecastColors.muted)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.loadFeed() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = forecastColors.primary,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 72.dp)
        )

        if (showSaveSheet && selectedPostId != null) {
            SaveOptionsBottomSheet(
                onDismiss = {
                    showSaveSheet = false
                    selectedPostId = null
                },
                onSavePost = {
                    selectedPostId?.let { postId -> viewModel.savePost(postId) }
                },
                onSavePlaylist = {
                    selectedPostId?.let { postId -> viewModel.savePlaylistFromPost(postId) }
                },
                onSaveStyle = {
                    selectedPostId?.let { postId -> viewModel.saveStyleFromPost(postId) }
                }
            )
        }
    }
}