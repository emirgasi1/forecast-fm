package com.emirgasic.forecastfm.core.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.core.shapes.seasonShape
import com.emirgasic.forecastfm.core.ui.components.common.BottomBarItemContent
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun BottomBar(navController: NavController) {
    val forecastColors = LocalForecastColors.current
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val items = remember {
        listOf(
            BottomBarItem(Routes.Home, "Home", R.drawable.ic_nav_home_outline, R.drawable.ic_nav_home_solid),
            BottomBarItem(Routes.Music, "Music", R.drawable.ic_nav_music_outline, R.drawable.ic_nav_music_solid),
            BottomBarItem(Routes.Map, "Map", R.drawable.ic_nav_map_outline, R.drawable.ic_nav_map_solid),
            BottomBarItem(Routes.Style, "Style", R.drawable.ic_nav_style_outline, R.drawable.ic_nav_style_solid),
            BottomBarItem(Routes.Feed, "Feed", R.drawable.ic_nav_feed_outline, R.drawable.ic_nav_feed_solid),
            BottomBarItem(Routes.Profile, "Profile", R.drawable.ic_nav_profile_outline, R.drawable.ic_nav_profile_solid)
        )
    }

    val selectedIndex = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    val barHeight = 60.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(forecastColors.surface)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = forecastColors.border,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(barHeight),
                    contentAlignment = Alignment.Center
                ) {
                    BottomBarItemContent(
                        item = item,
                        selected = selected,
                        onClick = {
                            if (item.route != currentRoute) {
                                TabTransitionState.direction = if (index > selectedIndex) 1 else -1

                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}