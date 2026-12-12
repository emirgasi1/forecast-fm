package com.emirgasic.forecastfm.core.ui.components.locationdetails

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun LocationOutfitCard(
    imageUrl: String,
    title: String,
    weatherCondition: String,
    season: String,
    modifier: Modifier = Modifier
) {
    val forecastColors = LocalForecastColors.current

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = 1.dp,
            color = forecastColors.border
        ),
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
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(forecastColors.surface),
                contentScale = ContentScale.Crop
            )

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = forecastColors.title
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = weatherCondition,
                    style = MaterialTheme.typography.labelMedium,
                    color = forecastColors.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(forecastColors.surface)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Text(
                    text = season,
                    style = MaterialTheme.typography.labelMedium,
                    color = forecastColors.muted,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(forecastColors.surface)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}