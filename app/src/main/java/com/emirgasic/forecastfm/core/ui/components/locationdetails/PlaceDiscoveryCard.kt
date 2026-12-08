package com.emirgasic.forecastfm.core.ui.components.locationdetails

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun PlaceDiscoveryCard(
    location: String,
    weatherIcon: Painter,
    weather: String,
    temperature: String,
    playlist: String,
    outfit: String,
    placesCount: Int,
    onChooseClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val forecastColors = LocalForecastColors.current

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = location,
                style = MaterialTheme.typography.headlineSmall,
                color = forecastColors.title
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    painter = weatherIcon,
                    contentDescription = "Weather",
                    modifier = Modifier.size(24.dp),
                    tint = Color.Unspecified
                )
                Text(
                    text = weather,
                    style = MaterialTheme.typography.bodyLarge,
                    color = forecastColors.body
                )
                Text(
                    text = temperature,
                    style = MaterialTheme.typography.bodyLarge,
                    color = forecastColors.body
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_nav_music_solid),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = forecastColors.body
                    )
                    Text(
                        text = playlist,
                        style = MaterialTheme.typography.bodyLarge,
                        color = forecastColors.body
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_nav_style_solid),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = forecastColors.body
                    )
                    Text(
                        text = outfit,
                        style = MaterialTheme.typography.bodyLarge,
                        color = forecastColors.body
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_nav_map_solid),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = forecastColors.body
                    )
                    Text(
                        text = "$placesCount places nearby",
                        style = MaterialTheme.typography.bodyLarge,
                        color = forecastColors.body
                    )
                }
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onChooseClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.background
                )
            ) {
                Text("Choose on your own")
            }
        }
    }
}