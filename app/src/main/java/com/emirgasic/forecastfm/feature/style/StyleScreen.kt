package com.emirgasic.forecastfm.feature.style

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.navigation.Routes
import com.emirgasic.forecastfm.core.ui.components.common.LoadingScreen
import com.emirgasic.forecastfm.core.ui.components.common.ScreenTitle
import com.emirgasic.forecastfm.core.ui.components.style.HeroOutfitCard
import com.emirgasic.forecastfm.core.ui.components.style.SwipeableOutfitCard
import com.emirgasic.forecastfm.data.model.WeatherCondition
import com.emirgasic.forecastfm.di.ServiceLocator
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors
import kotlinx.coroutines.launch

@Composable
fun StyleScreen(
    navController: NavController,
    tokenManager: TokenManager,
    modifier: Modifier = Modifier,
    viewModel: StyleViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return StyleViewModel(
                    tokenManager = tokenManager,
                    outfitRepository = ServiceLocator.provideOutfitRepository(),
                    savedOutfitRepository = ServiceLocator.provideSavedOutfitRepository(),
                    weatherCacheManager = ServiceLocator.provideWeatherCacheManager()
                ) as T
            }
        }
    )
) {
    val style by viewModel.style.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val savedOutfitIds by viewModel.savedOutfitIds.collectAsState()
    val currentCondition by viewModel.currentCondition.collectAsState()

    val forecastColors = LocalForecastColors.current

    val shouldRefresh by navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getStateFlow("refresh_style", false)
        ?.collectAsState() ?: remember { mutableStateOf(false) }

    LaunchedEffect(shouldRefresh) {
        if (shouldRefresh) {
            navController.currentBackStackEntry?.savedStateHandle?.set("refresh_style", false)
        }
        viewModel.loadStyle()
    }

    val topBarAlpha = remember { Animatable(0f) }
    val deckOffset = remember { Animatable(-1500f) }

    LaunchedEffect(style) {
        if (style != null) {
            launch {
                topBarAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 400)
                )
            }
            deckOffset.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, start = 16.dp, end = 16.dp)
                .zIndex(2f)
                .graphicsLayer { alpha = topBarAlpha.value },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScreenTitle(title = "Style")

            IconButton(
                onClick = { navController.navigate(Routes.AddOutfit) }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add outfit",
                    tint = forecastColors.primary
                )
            }
        }

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LoadingScreen()
                }
            }
            error != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Couldn't load outfits",
                        color = forecastColors.title,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error ?: "",
                        color = forecastColors.muted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.loadStyle() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = forecastColors.primary,
                            contentColor = MaterialTheme.colorScheme.background
                        )
                    ) {
                        Text("Retry")
                    }
                }
            }
            style != null -> {
                val allOutfits = style!!.outfits
                val sortedOutfits = remember(allOutfits, currentCondition) {
                    val currentBucketOutfits = allOutfits.filter {
                        WeatherCondition.from(it.weatherCondition).bucket == currentCondition.bucket
                    }
                    val otherOutfits = allOutfits.filter {
                        WeatherCondition.from(it.weatherCondition).bucket != currentCondition.bucket
                    }
                    currentBucketOutfits + otherOutfits
                }

                var currentIndex by remember(sortedOutfits) { mutableIntStateOf(0) }
                var topDragProgress by remember { mutableFloatStateOf(0f) }

                when {
                    sortedOutfits.isEmpty() -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No outfits available", color = forecastColors.muted)
                        }
                    }
                    currentIndex >= sortedOutfits.size -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "You've seen all outfits",
                                color = forecastColors.title,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Swipe deck again or add a new style.",
                                color = forecastColors.muted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    topDragProgress = 0f
                                    currentIndex = 0
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = forecastColors.primary,
                                    contentColor = MaterialTheme.colorScheme.background
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Review Again")
                            }
                        }
                    }
                    else -> {
                        val visibleCards = sortedOutfits.subList(
                            currentIndex,
                            minOf(currentIndex + 2, sortedOutfits.size)
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 80.dp, bottom = 92.dp, start = 16.dp, end = 16.dp)
                                .graphicsLayer { translationY = deckOffset.value },
                            contentAlignment = Alignment.Center
                        ) {
                            // Draw back card first so top card sits on top
                            visibleCards.asReversed().forEachIndexed { reversedIdx, outfit ->
                                val stackDepth = visibleCards.lastIndex - reversedIdx
                                val isTopCard = stackDepth == 0

                                key(outfit.id) {
                                    if (isTopCard) {
                                        SwipeableOutfitCard(
                                            onSwipeLeft = {
                                                topDragProgress = 0f
                                                currentIndex++
                                            },
                                            onSwipeRight = {
                                                if (outfit.id !in savedOutfitIds) {
                                                    viewModel.toggleSaveOutfit(outfit.id)
                                                }
                                                topDragProgress = 0f
                                                currentIndex++
                                            },
                                            onDragProgressChanged = { progress ->
                                                topDragProgress = progress
                                            },
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            HeroOutfitCard(
                                                imageUrl = outfit.imageUrl,
                                                title = outfit.title,
                                                weatherCondition = outfit.weatherCondition,
                                                season = outfit.season,
                                                likes = outfit.likes,
                                                storeName = outfit.storeName,
                                                storeAddress = outfit.storeAddress,
                                                price = outfit.price,
                                                onClick = {
                                                    navController.navigate(Routes.styleDetailRoute(outfit.id))
                                                },
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    } else {
                                        val backScale = 0.94f + (0.06f * topDragProgress)
                                        val backOffsetY = 14f * (1f - topDragProgress)

                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .graphicsLayer {
                                                    scaleX = backScale
                                                    scaleY = backScale
                                                    translationY = backOffsetY
                                                }
                                        ) {
                                            HeroOutfitCard(
                                                imageUrl = outfit.imageUrl,
                                                title = outfit.title,
                                                weatherCondition = outfit.weatherCondition,
                                                season = outfit.season,
                                                likes = outfit.likes,
                                                storeName = outfit.storeName,
                                                storeAddress = outfit.storeAddress,
                                                price = outfit.price,
                                                onClick = {},
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}