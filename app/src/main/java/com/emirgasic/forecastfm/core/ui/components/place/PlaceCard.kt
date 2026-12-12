package com.emirgasic.forecastfm.core.ui.components.place

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.WbSunny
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
import androidx.compose.ui.unit.dp
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

private fun formatOpeningHours(rawHours: String): String {
    val segments = rawHours
        .split(";", "|")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    if (segments.isEmpty()) return rawHours.trim()

    val formattedSegments = segments.map { segment ->
        segment
            .replace(Regex("""\b(Mo|Mon)-+(Fr|Fri)\b""", RegexOption.IGNORE_CASE), "Monday-Friday")
            .replace(Regex("""\b(Sa|Sat)-+(Su|Sun)\b""", RegexOption.IGNORE_CASE), "Saturday-Sunday")
            .replace(Regex("""\bMo\b""", RegexOption.IGNORE_CASE), "Monday")
            .replace(Regex("""\bTu(e|es)?\b""", RegexOption.IGNORE_CASE), "Tuesday")
            .replace(Regex("""\bWe(d)?\b""", RegexOption.IGNORE_CASE), "Wednesday")
            .replace(Regex("""\bTh(u|ur|urs)?\b""", RegexOption.IGNORE_CASE), "Thursday")
            .replace(Regex("""\bFr(i)?\b""", RegexOption.IGNORE_CASE), "Friday")
            .replace(Regex("""\bSa(t)?\b""", RegexOption.IGNORE_CASE), "Saturday")
            .replace(Regex("""\bSu(n)?\b""", RegexOption.IGNORE_CASE), "Sunday")
    }

    return formattedSegments.joinToString(" • ")
}

@Composable
fun PlaceCard(
    name: String,
    category: String,
    openingHours: String? = null,
    outdoorSeating: Boolean = false,
    modifier: Modifier = Modifier,
    onViewPlaceClick: () -> Unit = {}
) {
    val forecastColors = LocalForecastColors.current
    val formattedHours = openingHours
        ?.takeIf { it.isNotBlank() }
        ?.let(::formatOpeningHours)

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
        colors = CardDefaults.cardColors(
            containerColor = forecastColors.card
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(forecastColors.card)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                color = forecastColors.title
            )

            Text(
                text = category,
                style = MaterialTheme.typography.bodyMedium,
                color = forecastColors.muted
            )

            if (formattedHours != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = "Opening hours",
                        modifier = Modifier.size(18.dp),
                        tint = forecastColors.secondary
                    )
                    Text(
                        text = formattedHours,
                        style = MaterialTheme.typography.bodyMedium,
                        color = forecastColors.body
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (outdoorSeating) Icons.Default.WbSunny else Icons.Default.Home,
                    contentDescription = if (outdoorSeating) "Outdoor seating" else "Indoor seating",
                    modifier = Modifier.size(18.dp),
                    tint = if (outdoorSeating) forecastColors.accent else forecastColors.primary
                )
                Text(
                    text = if (outdoorSeating) "Outdoor seating" else "Indoor seating",
                    style = MaterialTheme.typography.bodyMedium,
                    color = forecastColors.body
                )
            }

            Button(
                onClick = onViewPlaceClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(top = 2.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = forecastColors.primary,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "View Place",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}