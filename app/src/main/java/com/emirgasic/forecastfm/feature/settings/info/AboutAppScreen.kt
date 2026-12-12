package com.emirgasic.forecastfm.feature.settings.info

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun AboutAppScreen(
    modifier: Modifier = Modifier
) {
    val forecastColors = LocalForecastColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "About App",
            color = forecastColors.title,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Forecast FM",
            color = forecastColors.primary,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Version 1.0",
            color = forecastColors.muted,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(22.dp))

        InfoParagraph(
            text = "Forecast FM is a real-time social discovery platform for Sarajevo. It combines live weather, curated music, local places, and outfit suggestions into one experience."
        )

        InfoParagraph(
            text = "Discover what's happening around you, share your moments, and find the right soundtrack for every moment of the day."
        )

        InfoParagraph(
            text = "Built with Kotlin, Jetpack Compose, and Ktor."
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Made in Sarajevo",
            color = forecastColors.muted,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun InfoParagraph(text: String) {
    val forecastColors = LocalForecastColors.current

    Text(
        text = text,
        color = forecastColors.body,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(bottom = 16.dp)
    )
}