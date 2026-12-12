package com.emirgasic.forecastfm.core.ui.components.feed.comment

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun CommentCard(
    profileImage: String,
    username: String,
    time: String,
    comment: String,
    likes: String,
    isLiked: Boolean = false,
    modifier: Modifier = Modifier,
    onLikeClick: () -> Unit = {}
) {
    val forecastColors = LocalForecastColors.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = MaterialTheme.shapes.medium,
                ambientColor = forecastColors.shadow.copy(alpha = 0.2f),
                spotColor = forecastColors.shadow.copy(alpha = 0.3f)
            ),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, forecastColors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = forecastColors.card
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = profileImage,
                    contentDescription = "$username avatar",
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .border(1.dp, forecastColors.border, CircleShape),
                    contentScale = ContentScale.Crop,
                    error = painterResource(R.drawable.ic_nav_profile_solid)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = username,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = forecastColors.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = time,
                    style = MaterialTheme.typography.bodySmall,
                    color = forecastColors.muted,
                    maxLines = 1
                )
            }

            Text(
                text = comment,
                style = MaterialTheme.typography.bodyMedium,
                color = forecastColors.body
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onLikeClick)
                    .padding(vertical = 2.dp, horizontal = 4.dp)
            ) {
                Icon(
                    painter = if (isLiked) {
                        painterResource(R.drawable.ic_nav_feed_solid)
                    } else {
                        painterResource(R.drawable.ic_nav_feed_outline)
                    },
                    contentDescription = if (isLiked) "Unlike" else "Like",
                    modifier = Modifier.size(18.dp),
                    tint = if (isLiked) forecastColors.error else forecastColors.muted
                )

                Text(
                    text = likes,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isLiked) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isLiked) forecastColors.error else forecastColors.muted
                )
            }
        }
    }
}