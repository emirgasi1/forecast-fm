package com.emirgasic.forecastfm.core.ui.components.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun ForecastItem(
    icon: Int,
    day: String,
    temperature: String,
    modifier: Modifier = Modifier
) {
    val forecastColors = LocalForecastColors.current

    Column(
        modifier = modifier.widthIn(min = 52.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = "$day forecast",
            modifier = Modifier.size(30.dp),
            colorFilter = ColorFilter.tint(forecastColors.title)
        )

        Text(
            text = day,
            color = forecastColors.body,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = temperature,
            color = forecastColors.title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            softWrap = false
        )
    }
}