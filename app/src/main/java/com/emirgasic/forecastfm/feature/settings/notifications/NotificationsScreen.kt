package com.emirgasic.forecastfm.feature.settings.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.emirgasic.forecastfm.core.notifications.NotificationPreferences
import com.emirgasic.forecastfm.core.ui.components.common.SectionTitle
import com.emirgasic.forecastfm.core.ui.components.settings.NotificationToggleRow
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun NotificationsScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val forecastColors = LocalForecastColors.current
    val preferences = remember(context) { NotificationPreferences(context) }

    val viewModel: NotificationsViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return NotificationsViewModel(preferences) as T
            }
        }
    )

    val weather by viewModel.weather.collectAsState()
    val playlist by viewModel.playlist.collectAsState()
    val outfit by viewModel.outfit.collectAsState()
    val friend by viewModel.friend.collectAsState()

    // Extra local UI toggles until backed by NotificationPreferences / NotificationsViewModel
    var nearbySpots by rememberSaveable { mutableStateOf(true) }
    var savedReminders by rememberSaveable { mutableStateOf(true) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "notifications_header") {
            Text(
                text = "Notifications",
                color = forecastColors.title,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        item(key = "notifications_section_forecast") {
            SectionTitle(title = "Weather & Style")
        }

        item(key = "notif_weather") {
            NotificationToggleRow(
                title = "Weather shifts",
                subtitle = "Alerts for sudden rain, snow, or sharp temp drops",
                checked = weather,
                onCheckedChange = { viewModel.setWeather(it) }
            )
        }

        item(key = "notif_outfit") {
            NotificationToggleRow(
                title = "Outfit of the day",
                subtitle = "Layering and outfit ideas at 7:30 AM",
                checked = outfit,
                onCheckedChange = { viewModel.setOutfit(it) }
            )
        }

        item(key = "notifications_section_discovery") {
            SectionTitle(
                title = "Music & Places",
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item(key = "notif_playlist") {
            NotificationToggleRow(
                title = "Daily playlist",
                subtitle = "Morning playlist suggestion at 8:00 AM",
                checked = playlist,
                onCheckedChange = { viewModel.setPlaylist(it) }
            )
        }

        item(key = "notif_nearby") {
            NotificationToggleRow(
                title = "Nearby spots & vibe",
                subtitle = "Local Sarajevo places matching weather and mood",
                checked = nearbySpots,
                onCheckedChange = { nearbySpots = it }
            )
        }

        item(key = "notifications_section_social") {
            SectionTitle(
                title = "Activity & Saved",
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item(key = "notif_activity") {
            NotificationToggleRow(
                title = "Post activity",
                subtitle = "Likes and comments on your posts",
                checked = friend,
                onCheckedChange = { viewModel.setFriend(it) }
            )
        }

        item(key = "notif_saved") {
            NotificationToggleRow(
                title = "Saved items",
                subtitle = "Updates on saved posts and favorite places",
                checked = savedReminders,
                onCheckedChange = { savedReminders = it }
            )
        }
    }
}