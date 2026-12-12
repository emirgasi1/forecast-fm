package com.emirgasic.forecastfm.feature.feed.postdetail

import android.net.Uri
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.emirgasic.forecastfm.ForecastFmApp
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.ui.components.common.LoadingScreen
import com.emirgasic.forecastfm.core.ui.components.feed.FeedPostCard
import com.emirgasic.forecastfm.core.utils.formatIsoDateTime
import com.emirgasic.forecastfm.data.repository.LikeRepository
import com.emirgasic.forecastfm.di.ServiceLocator
import com.emirgasic.forecastfm.network.post.PostApi
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun PostDetailScreen(
    navController: NavController,
    postId: String?,
    modifier: Modifier = Modifier,
    viewModel: PostDetailViewModel? = null
) {
    val context = LocalContext.current
    val app = context.applicationContext as ForecastFmApp
    val forecastColors = LocalForecastColors.current

    val resolvedViewModel: PostDetailViewModel = viewModel ?: viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return PostDetailViewModel(
                    postApi = PostApi(),
                    feedDao = app.database.feedDao(),
                    tokenManager = TokenManager(context),
                    likeRepository = LikeRepository(),
                    savedPostRepository = ServiceLocator.provideSavedPostRepository()
                ) as T
            }
        }
    )

    val uiState by resolvedViewModel.uiState.collectAsState()
    val isLiked by resolvedViewModel.isLiked.collectAsState()
    val isSaved by resolvedViewModel.isSaved.collectAsState()

    LaunchedEffect(postId) {
        if (!postId.isNullOrBlank()) {
            resolvedViewModel.observeSavedState(postId)
            resolvedViewModel.loadPost(postId)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        when (val state = uiState) {
            PostDetailUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingScreen()
                }
            }

            is PostDetailUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Couldn't load post",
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
                        onClick = {
                            if (!postId.isNullOrBlank()) {
                                resolvedViewModel.loadPost(postId)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = forecastColors.primary,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Retry")
                    }
                }
            }

            is PostDetailUiState.Success -> {
                val post = state.post
                val imageUrl = resolvedViewModel.resolveImageUrl(post.imageUrl) ?: ""
                Log.d("PostDetailImg", "raw=${post.imageUrl} -> resolved=$imageUrl")

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 8.dp,
                        end = 8.dp,
                        top = 12.dp,
                        bottom = 32.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "post_detail_back") {
                        Text(
                            text = "← Back",
                            color = forecastColors.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(forecastColors.card)
                                .clickable { navController.popBackStack() }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }

                    item(key = "post_detail_card_${post.id}") {
                        FeedPostCard(
                            profileImage = "",
                            username = "User",
                            time = formatIsoDateTime(post.createdAt),
                            weatherIcon = painterResource(R.drawable.sun),
                            weather = "",
                            temperature = "",
                            location = "",
                            postImage = imageUrl,
                            playlist = "No playlist",
                            caption = post.caption ?: "",
                            likes = (post.likes ?: 0).toString(),
                            outfitTitle = post.outfitTitle,
                            isLiked = isLiked,
                            isSaved = isSaved,
                            onLikeClick = { resolvedViewModel.toggleLike(post.id) },
                            onCommentClick = {
                                navController.navigate("comments/${Uri.encode(post.id)}")
                            },
                            onSaveClick = { resolvedViewModel.toggleSave(post.id) }
                        )
                    }
                }
            }
        }
    }
}