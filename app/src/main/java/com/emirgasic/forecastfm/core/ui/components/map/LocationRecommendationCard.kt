package com.emirgasic.forecastfm.core.ui.components.map

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun LocationRecommendationCard(
    location: String,
    weatherIcon: Painter,
    temperature: String,
    weather: String,
    music: String,
    outfit: String,
    modifier: Modifier = Modifier,
    onViewDetailsClick: () -> Unit = {}
) {
    val forecastColors = LocalForecastColors.current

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
        border = BorderStroke(
            width = 1.dp,
            color = forecastColors.border
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = forecastColors.card
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(forecastColors.card)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_nav_map_solid),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = forecastColors.primary
                )
                Text(
                    text = location,
                    style = MaterialTheme.typography.titleMedium,
                    color = forecastColors.title
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = weatherIcon,
                    contentDescription = weather,
                    modifier = Modifier.size(22.dp),
                    tint = forecastColors.accent
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = temperature,
                    color = forecastColors.accent,
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "•",
                    color = forecastColors.muted.copy(alpha = 0.5f),
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = weather,
                    color = forecastColors.body,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_nav_music_solid),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = forecastColors.secondary
                )
                Text(
                    text = music,
                    style = MaterialTheme.typography.bodyLarge,
                    color = forecastColors.body
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_nav_style_solid),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = forecastColors.primary
                )
                Text(
                    text = outfit,
                    style = MaterialTheme.typography.bodyLarge,
                    color = forecastColors.body
                )
            }

            Button(
                onClick = onViewDetailsClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = forecastColors.primary,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "View Details",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}