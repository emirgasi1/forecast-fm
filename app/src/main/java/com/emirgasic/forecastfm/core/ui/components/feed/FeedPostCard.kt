package com.emirgasic.forecastfm.core.ui.components.feed

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.toBitmap
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private suspend fun isTopLeftBright(bitmap: Bitmap): Boolean = withContext(Dispatchers.Default) {
    val width = bitmap.width
    val height = bitmap.height
    if (width <= 0 || height <= 0) return@withContext false

    val sampleWidth = (width * 0.45f).toInt().coerceAtLeast(1).coerceAtMost(width)
    val sampleHeight = (height * 0.25f).toInt().coerceAtLeast(1).coerceAtMost(height)

    val softwareRegion: Bitmap = try {
        val region = Bitmap.createBitmap(bitmap, 0, 0, sampleWidth, sampleHeight)
        if (region.config == Bitmap.Config.HARDWARE) {
            val converted = region.copy(Bitmap.Config.ARGB_8888, false)
            region.recycle()
            converted ?: return@withContext false
        } else {
            region
        }
    } catch (_: Exception) {
        return@withContext false
    }

    try {
        val stepX = (softwareRegion.width / 12).coerceAtLeast(1)
        val stepY = (softwareRegion.height / 8).coerceAtLeast(1)

        var totalLuminance = 0.0
        var count = 0

        var y = 0
        while (y < softwareRegion.height) {
            var x = 0
            while (x < softwareRegion.width) {
                val pixel = softwareRegion.getPixel(x, y)
                val r = android.graphics.Color.red(pixel) / 255.0
                val g = android.graphics.Color.green(pixel) / 255.0
                val b = android.graphics.Color.blue(pixel) / 255.0
                totalLuminance += (0.2126 * r) + (0.7152 * g) + (0.0722 * b)
                count++
                x += stepX
            }
            y += stepY
        }

        if (count == 0) return@withContext false
        (totalLuminance / count) > 0.5
    } finally {
        if (!softwareRegion.isRecycled) {
            softwareRegion.recycle()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeedPostCard(
    profileImage: String,
    username: String,
    time: String,
    weatherIcon: Painter,
    weather: String,
    temperature: String,
    location: String,
    postImage: String,
    playlist: String,
    caption: String,
    likes: String,
    comments: String? = null,
    outfitTitle: String? = null,
    isLiked: Boolean = false,
    isSaved: Boolean = false,
    modifier: Modifier = Modifier,
    onLikeClick: () -> Unit = {},
    onCommentClick: () -> Unit = {},
    onSaveClick: () -> Unit = {}
) {
    val forecastColors = LocalForecastColors.current
    var showTimestamp by remember { mutableStateOf(false) }
    var topLeftBright by remember(postImage) { mutableStateOf(false) }
    var loadedBitmap by remember(postImage) { mutableStateOf<Bitmap?>(null) }

    val hasPlaylist = playlist.isNotBlank() && playlist != "No playlist"
    val hasOutfit = !outfitTitle.isNullOrBlank()

    LaunchedEffect(loadedBitmap) {
        val bmp = loadedBitmap ?: return@LaunchedEffect
        topLeftBright = isTopLeftBright(bmp)
    }

    val overlayTextColor = if (topLeftBright) Color(0xFF111111) else Color.White
    val overlayPillColor = if (topLeftBright) {
        Color.White.copy(alpha = 0.68f)
    } else {
        Color.Black.copy(alpha = 0.45f)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 3.dp,
                shape = MaterialTheme.shapes.medium,
                ambientColor = forecastColors.shadow.copy(alpha = 0.25f),
                spotColor = forecastColors.shadow.copy(alpha = 0.4f)
            ),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, forecastColors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = forecastColors.card)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    AsyncImage(
                        model = profileImage,
                        contentDescription = "$username avatar",
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .border(1.dp, forecastColors.border, CircleShape),
                        contentScale = ContentScale.Crop,
                        error = painterResource(R.drawable.ic_nav_profile_solid)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "@$username",
                            style = MaterialTheme.typography.titleSmall,
                            color = forecastColors.title,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                painter = weatherIcon,
                                contentDescription = weather,
                                modifier = Modifier.size(14.dp),
                                tint = forecastColors.primary
                            )
                            Text(
                                text = "$temperature • $location",
                                style = MaterialTheme.typography.bodySmall,
                                color = forecastColors.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (weather.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = forecastColors.surface
                    ) {
                        Text(
                            text = weather,
                            style = MaterialTheme.typography.labelSmall,
                            color = forecastColors.body,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 5f)
                    .clip(MaterialTheme.shapes.medium)
                    .background(forecastColors.surface)
            ) {
                AsyncImage(
                    model = postImage,
                    contentDescription = caption.ifBlank { "Post by @$username" },
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    error = painterResource(R.drawable.placeholder),
                    onSuccess = { state ->
                        loadedBitmap = runCatching { state.result.image.toBitmap() }.getOrNull()
                    }
                )

                if (hasPlaylist) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(overlayPillColor)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "♫ $playlist",
                            style = MaterialTheme.typography.labelMedium,
                            color = overlayTextColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onLikeClick
                            )
                            .padding(vertical = 2.dp)
                    ) {
                        Icon(
                            painter = if (isLiked) {
                                painterResource(R.drawable.ic_nav_feed_solid)
                            } else {
                                painterResource(R.drawable.ic_nav_feed_outline)
                            },
                            contentDescription = "Like",
                            tint = if (isLiked) forecastColors.error else forecastColors.title,
                            modifier = Modifier.size(26.dp)
                        )
                        Text(
                            text = likes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = forecastColors.title,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onCommentClick
                            )
                            .padding(vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Comments",
                            tint = forecastColors.title,
                            modifier = Modifier.size(24.dp)
                        )
                        if (!comments.isNullOrBlank()) {
                            Text(
                                text = comments,
                                style = MaterialTheme.typography.bodyMedium,
                                color = forecastColors.title,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Icon(
                    painter = if (isSaved) {
                        painterResource(R.drawable.bookmark_check)
                    } else {
                        painterResource(R.drawable.bookmark)
                    },
                    contentDescription = "Save",
                    tint = if (isSaved) forecastColors.accent else forecastColors.title,
                    modifier = Modifier
                        .size(26.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onSaveClick
                        )
                )
            }

            if (hasOutfit) {
                FlowRow(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = forecastColors.primary.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "Style: $outfitTitle",
                            style = MaterialTheme.typography.labelMedium,
                            color = forecastColors.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (caption.isNotBlank()) {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = forecastColors.body,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .clickable { showTimestamp = !showTimestamp }
                )
            }

            AnimatedVisibility(
                visible = showTimestamp,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text(
                    text = time,
                    style = MaterialTheme.typography.bodySmall,
                    color = forecastColors.muted,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}