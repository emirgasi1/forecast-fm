package com.emirgasic.forecastfm.core.ui.components.style

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun HeroOutfitCard(
    imageUrl: String,
    title: String,
    weatherCondition: String,
    season: String,
    likes: Int,
    storeName: String?,
    storeAddress: String?,
    price: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val forecastColors = LocalForecastColors.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = forecastColors.shadow.copy(alpha = 0.3f),
                spotColor = forecastColors.shadow.copy(alpha = 0.5f)
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, forecastColors.border),
        colors = CardDefaults.cardColors(containerColor = forecastColors.card)
    ) {
        Column {
            // Image Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(forecastColors.surface)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    error = painterResource(R.drawable.placeholder)
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp),
                    shape = RoundedCornerShape(50),
                    color = forecastColors.background.copy(alpha = 0.85f)
                ) {
                    Text(
                        text = "$weatherCondition • $season",
                        style = MaterialTheme.typography.labelMedium,
                        color = forecastColors.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = forecastColors.title,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (!storeName.isNullOrBlank()) {
                    // Likes sit directly on the divider border, aligned right above price
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        HorizontalDivider(
                            color = forecastColors.border.copy(alpha = 0.5f),
                            modifier = Modifier.align(Alignment.Center)
                        )

                        Surface(
                            modifier = Modifier.align(Alignment.CenterEnd),
                            shape = RoundedCornerShape(50),
                            color = forecastColors.card,
                            border = BorderStroke(1.dp, forecastColors.border.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "$likes likes",
                                style = MaterialTheme.typography.labelSmall,
                                color = forecastColors.muted,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = storeName,
                                style = MaterialTheme.typography.titleSmall,
                                color = forecastColors.title
                            )
                            if (!storeAddress.isNullOrBlank()) {
                                Text(
                                    text = storeAddress,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = forecastColors.muted
                                )
                            }
                        }
                        if (!price.isNullOrBlank()) {
                            Text(
                                text = price,
                                style = MaterialTheme.typography.titleMedium,
                                color = forecastColors.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    // Fallback when there is no store row so likes still show cleanly
                    Text(
                        text = "$likes likes",
                        style = MaterialTheme.typography.labelMedium,
                        color = forecastColors.muted
                    )
                }
            }
        }
    }
}