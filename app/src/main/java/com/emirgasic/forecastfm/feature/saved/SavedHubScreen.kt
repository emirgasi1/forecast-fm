package com.emirgasic.forecastfm.feature.saved

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.core.navigation.Routes
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun SavedHubScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val forecastColors = LocalForecastColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
        ) {
            item(key = "saved_hub_header") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "← Back",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = forecastColors.title,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(forecastColors.card)
                                .clickable { navController.popBackStack() }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }

                    Text(
                        text = "Saved",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = forecastColors.title
                    )
                }
            }

            item(key = "saved_posts") {
                SavedOptionCard(
                    icon = R.drawable.bookmark,
                    title = "Saved Posts",
                    description = "View all posts you've saved",
                    onClick = { navController.navigate(Routes.SavedPosts) }
                )
            }

            item(key = "saved_playlists") {
                SavedOptionCard(
                    icon = R.drawable.ic_nav_music_solid,
                    title = "Saved Playlists",
                    description = "View all playlists you've saved",
                    onClick = { navController.navigate(Routes.SavedPlaylists) }
                )
            }

            item(key = "saved_styles") {
                SavedOptionCard(
                    icon = R.drawable.ic_nav_style_solid,
                    title = "Saved Styles",
                    description = "View all outfits you've saved",
                    onClick = { navController.navigate(Routes.SavedStyles) }
                )
            }

            item(key = "saved_places") {
                SavedOptionCard(
                    icon = R.drawable.ic_nav_map_solid,
                    title = "Saved Places",
                    description = "View all venues you've saved",
                    onClick = { navController.navigate(Routes.SavedPlaces) }
                )
            }
        }
    }
}

@Composable
fun SavedOptionCard(
    icon: Int,
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val forecastColors = LocalForecastColors.current
    val shape = RoundedCornerShape(16.dp)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        border = BorderStroke(1.dp, forecastColors.border),
        colors = CardDefaults.cardColors(
            containerColor = forecastColors.card
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(forecastColors.surface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = title,
                    modifier = Modifier.size(24.dp),
                    tint = forecastColors.primary
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = forecastColors.title
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = forecastColors.muted
                )
            }
        }
    }
}