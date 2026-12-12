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
fun PrivacyPolicyScreen(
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
            text = "Privacy Policy",
            color = forecastColors.title,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Last updated: 16 September 2026",
            color = forecastColors.muted,
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(22.dp))

        PolicyParagraph(
            text = "Forecast FM is a social discovery app for Sarajevo. We collect only the information required to make the app work: your email, username, and any content you choose to share, such as posts, comments, and profile images."
        )

        PolicyParagraph(
            text = "Your location is used to display nearby places, weather, and recommendations. Location data is processed on your device and is not stored on our servers."
        )

        PolicyParagraph(
            text = "Images you upload are stored securely on our servers and displayed only within the app. You can delete any content you create at any time."
        )

        PolicyParagraph(
            text = "We do not sell your data to third parties. We do not use third-party advertising trackers."
        )

        PolicyParagraph(
            text = "The app uses the following third-party services: OpenWeatherMap for weather data and YouTube for music playlists. Their own privacy policies apply to the data they process."
        )

        PolicyParagraph(
            text = "If you would like your account and data deleted, contact us at support@forecastfm.demo."
        )
    }
}

@Composable
private fun PolicyParagraph(text: String) {
    val forecastColors = LocalForecastColors.current

    Text(
        text = text,
        color = forecastColors.body,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(bottom = 16.dp)
    )
}