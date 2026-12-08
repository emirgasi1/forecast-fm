package com.emirgasic.forecastfm.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.feature.feed.FeedScreen
import com.emirgasic.forecastfm.feature.home.HomeScreen
import com.emirgasic.forecastfm.feature.map.MapScreen
import com.emirgasic.forecastfm.feature.music.MusicScreen
import com.emirgasic.forecastfm.feature.profile.ProfileScreen
import com.emirgasic.forecastfm.feature.style.StyleScreen
import com.emirgasic.forecastfm.feature.style.add.AddOutfitScreen
import com.emirgasic.forecastfm.feature.style.detail.StyleDetailScreen
import com.emirgasic.forecastfm.feature.style.posts.NewPostScreen

@Composable
fun MainScreen(
    rootNavController: NavHostController,
    tokenManager: TokenManager,
    modifier: Modifier = Modifier
) {
    val mainNavController = rememberNavController()

    val backStackEntry by mainNavController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val hideOnRoutes = setOf(
        Routes.AddOutfit,
        Routes.StyleDetail,
        Routes.NewPost
    )
    val showBottomBar = currentRoute == null || currentRoute !in hideOnRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomBar(navController = mainNavController)
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = mainNavController,
            startDestination = Routes.Home,
            modifier = Modifier.padding(paddingValues),

            // Default for all tabs
            enterTransition = { tabEnter() },
            exitTransition = { tabExit() },
            popEnterTransition = { tabEnter() },
            popExitTransition = { tabExit() }
        ) {

            composable(Routes.Home) {
                HomeScreen(
                    mainNavController = mainNavController,
                    rootNavController = rootNavController,
                    tokenManager = tokenManager
                )
            }

            // 👇 Only Music slides horizontally
            composable(
                route = Routes.Music,
                enterTransition = { horizontalSlideIn() },
                exitTransition = { horizontalSlideExit() },
                popEnterTransition = { horizontalSlidePopIn() },
                popExitTransition = { horizontalSlidePopExit() }
            ) {
                MusicScreen(
                    mainNavController = mainNavController,
                    rootNavController = rootNavController,
                    tokenManager = tokenManager
                )
            }

            composable(Routes.Map) {
                MapScreen(
                    mainNavController = mainNavController,
                    rootNavController = rootNavController
                )
            }

            composable(Routes.Style) {
                StyleScreen(
                    navController = mainNavController,
                    tokenManager = tokenManager
                )
            }

            composable(
                route = Routes.AddOutfit,
                enterTransition = { modalEnter() },
                exitTransition = { modalExit() },
                popEnterTransition = { modalPopEnter() },
                popExitTransition = { modalPopExit() }
            ) {
                AddOutfitScreen(
                    navController = mainNavController,
                    tokenManager = tokenManager
                )
            }

            composable(
                route = Routes.StyleDetail,
                arguments = listOf(
                    navArgument("outfitId") { type = NavType.StringType }
                ),
                enterTransition = { drillDownEnter() },
                exitTransition = { drillDownExit() },
                popEnterTransition = { drillDownPopEnter() },
                popExitTransition = { drillDownPopExit() }
            ) { backStackEntry ->
                val outfitId = backStackEntry.arguments?.getString("outfitId")
                StyleDetailScreen(
                    navController = mainNavController,
                    outfitId = outfitId
                )
            }

            composable(Routes.Profile) {
                ProfileScreen(
                    mainNavController = mainNavController,
                    rootNavController = rootNavController,
                    tokenManager = tokenManager
                )
            }

            composable(
                route = Routes.Feed,
                enterTransition = { horizontalSlideIn() },
                exitTransition = { horizontalSlideExit() },
                popEnterTransition = { horizontalSlidePopIn() },
                popExitTransition = { horizontalSlidePopExit() }
            ) {
                FeedScreen(
                    mainNavController = mainNavController,
                    rootNavController = rootNavController,
                    tokenManager = tokenManager
                )
            }

            composable(
                route = Routes.NewPost,
                enterTransition = { modalEnter() },
                exitTransition = { modalExit() },
                popEnterTransition = { modalPopEnter() },
                popExitTransition = { modalPopExit() }
            ) {
                NewPostScreen(
                    navController = mainNavController,
                    tokenManager = tokenManager
                )
            }
        }
    }
}