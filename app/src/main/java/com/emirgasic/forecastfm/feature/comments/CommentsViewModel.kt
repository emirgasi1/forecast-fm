package com.emirgasic.forecastfm.feature.comments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.data.model.Comment
import com.emirgasic.forecastfm.data.model.User
import com.emirgasic.forecastfm.data.repository.CommentRepository
import com.emirgasic.forecastfm.network.ApiClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class CommentsViewModel(
    private val tokenManager: TokenManager,
    private val commentRepository: CommentRepository
) : ViewModel() {

    private val _likedComments = MutableStateFlow<Set<String>>(emptySet())
    val likedComments: StateFlow<Set<String>> = _likedComments.asStateFlow()

    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var loadJob: Job? = null

    fun loadComments(postId: String) {
        if (postId.isBlank()) return

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val commentResponses = commentRepository.getComments(postId)
                val userCache = mutableMapOf<String, User>()

                val mapped = commentResponses.map { response ->
                    val user = userCache.getOrPut(response.userId) {
                        resolveUser(response.userId)
                    }

                    Comment(
                        id = response.id,
                        user = user,
                        text = response.text,
                        time = formatDate(response.createdAt),
                        likes = response.likes
                    )
                }

                _comments.value = mapped
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _comments.value = emptyList()
                _errorMessage.value = e.message ?: "Failed to load comments"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addComment(postId: String, text: String) {
        val trimmed = text.trim()
        if (postId.isBlank() || trimmed.isEmpty() || _isSubmitting.value) return

        viewModelScope.launch {
            _isSubmitting.value = true
            _errorMessage.value = null
            try {
                val userId = tokenManager.getUserId().first()
                    ?: throw IllegalStateException("User not logged in")

                val response = commentRepository.createCommentWithUserId(
                    userId = userId,
                    postId = postId,
                    text = trimmed
                )

                val user = resolveUser(userId)

                val newComment = Comment(
                    id = response.id,
                    user = user,
                    text = response.text,
                    time = formatDate(response.createdAt),
                    likes = response.likes
                )

                _comments.update { current -> current + newComment }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to post comment"
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun toggleLike(commentId: String) {
        if (commentId.isBlank()) return

        viewModelScope.launch {
            try {
                val userId = tokenManager.getUserId().first() ?: return@launch
                val currentlyLiked = commentId in _likedComments.value

                val newCount = if (currentlyLiked) {
                    commentRepository.unlikeComment(commentId, userId)
                } else {
                    commentRepository.likeComment(commentId, userId)
                }

                _likedComments.update { current ->
                    if (currentlyLiked) current - commentId else current + commentId
                }

                _comments.update { current ->
                    current.map { item ->
                        if (item.id == commentId) item.copy(likes = newCount) else item
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to update like"
            }
        }
    }

    private suspend fun resolveUser(userId: String): User {
        val userResponse = try {
            commentRepository.getUserForComment(userId)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }

        val username = userResponse?.username?.takeIf { it.isNotBlank() } ?: "User"
        return User(
            id = userId,
            username = username,
            bio = userResponse?.bio ?: "",
            profileImage = buildProfileImage(
                username = username,
                rawUrl = userResponse?.profileImageUrl
            ),
            favoriteLocation = userResponse?.favoriteLocation ?: "",
            likes = 0,
            posts = 0,
            saved = 0
        )
    }

    private fun buildProfileImage(username: String, rawUrl: String?): String {
        val cleanedPath = rawUrl?.trim()?.trimStart('/')
        return if (!cleanedPath.isNullOrBlank()) {
            val base = ApiClient.baseUrl().trimEnd('/')
            "$base/$cleanedPath"
        } else {
            "https://picsum.photos/seed/$username/200/200"
        }
    }

    private fun formatDate(iso: String): String {
        return try {
            val instant = Instant.parse(iso)
            DateTimeFormatter
                .ofPattern("d MMM yyyy")
                .withZone(ZoneId.systemDefault())
                .format(instant)
        } catch (_: Exception) {
            iso
        }
    }
}