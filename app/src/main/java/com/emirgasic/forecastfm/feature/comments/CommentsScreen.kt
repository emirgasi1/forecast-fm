package com.emirgasic.forecastfm.feature.comments

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.ui.components.common.SectionTitle
import com.emirgasic.forecastfm.core.ui.components.feed.comment.CommentCard
import com.emirgasic.forecastfm.core.ui.components.feed.comment.CommentInputField
import com.emirgasic.forecastfm.data.repository.CommentRepository
import com.emirgasic.forecastfm.data.repository.UserRepository
import com.emirgasic.forecastfm.network.comment.CommentApi
import com.emirgasic.forecastfm.network.user.UserApi
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun CommentsScreen(
    navController: NavController,
    postId: String,
    tokenManager: TokenManager,
    modifier: Modifier = Modifier,
    viewModel: CommentsViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                val userRepository = UserRepository(UserApi())
                val commentRepository = CommentRepository(
                    commentApi = CommentApi(),
                    userRepository = userRepository
                )
                return CommentsViewModel(
                    tokenManager = tokenManager,
                    commentRepository = commentRepository
                ) as T
            }
        }
    )
) {
    val forecastColors = LocalForecastColors.current
    val likedComments by viewModel.likedComments.collectAsState()
    val comments by viewModel.comments.collectAsState()
    var commentText by remember { mutableStateOf("") }

    LaunchedEffect(postId) {
        if (postId.isNotBlank()) {
            viewModel.loadComments(postId)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = forecastColors.background,
        bottomBar = {
            CommentInputField(
                value = commentText,
                onValueChange = { commentText = it },
                onSendClick = {
                    val trimmed = commentText.trim()
                    if (trimmed.isNotEmpty() && postId.isNotBlank()) {
                        viewModel.addComment(
                            postId = postId,
                            text = trimmed
                        )
                        commentText = ""
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(forecastColors.background)
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "comments_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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

                    SectionTitle(
                        title = if (comments.isNotEmpty()) "Comments (${comments.size})" else "Comments"
                    )
                }
            }

            if (comments.isEmpty()) {
                item(key = "comments_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No comments yet. Start the conversation.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = forecastColors.muted
                        )
                    }
                }
            } else {
                items(
                    items = comments,
                    key = { it.id }
                ) { comment ->
                    CommentCard(
                        profileImage = comment.user.profileImage,
                        username = comment.user.username,
                        time = comment.time,
                        comment = comment.text,
                        likes = comment.likes.toString(),
                        isLiked = comment.id in likedComments,
                        onLikeClick = {
                            viewModel.toggleLike(comment.id)
                        }
                    )
                }
            }
        }
    }
}