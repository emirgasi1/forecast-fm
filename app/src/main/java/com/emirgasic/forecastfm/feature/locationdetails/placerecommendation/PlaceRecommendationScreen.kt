package com.emirgasic.forecastfm.feature.locationdetails.placerecommendation

import android.util.Log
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.emirgasic.forecastfm.core.navigation.Routes
import com.emirgasic.forecastfm.core.onboarding.OnboardingPreferences
import com.emirgasic.forecastfm.core.ui.components.common.LoadingScreen
import com.emirgasic.forecastfm.core.ui.components.locationdetails.locationrecommendation.AgeGroupSelector
import com.emirgasic.forecastfm.core.ui.components.locationdetails.locationrecommendation.CompanionSelector
import com.emirgasic.forecastfm.core.ui.components.locationdetails.locationrecommendation.PlaceCategorySelector
import com.emirgasic.forecastfm.core.ui.components.locationdetails.locationrecommendation.PlaceRecommendationCard
import com.emirgasic.forecastfm.core.ui.components.locationdetails.locationrecommendation.WeatherSelector
import com.emirgasic.forecastfm.di.ServiceLocator
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

private const val SCREEN_TAG = "PlaceRecDebug"

private val DEFAULT_CATEGORIES = listOf(
    "All", "Cafe", "Restaurant", "Shop", "Activity", "Nightlife", "Culture"
)
private val DEFAULT_COMPANIONS = listOf(
    "Any", "Alone", "Partner", "Family", "Friends", "Colleagues"
)
private val DEFAULT_WEATHERS = listOf(
    "Any", "Sunny", "Rainy", "Cloudy", "Snowy", "Clear"
)
private val DEFAULT_AGE_GROUPS = listOf(
    "All Ages", "Teens", "Young Adults", "Adults", "Seniors"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceRecommendationScreen(
    navController: NavController,
    venueId: String?,
    modifier: Modifier = Modifier,
    viewModel: PlaceRecommendationViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val appContext = navController.context.applicationContext
                Log.d(SCREEN_TAG, "Creating PlaceRecommendationViewModel with OnboardingPreferences")
                @Suppress("UNCHECKED_CAST")
                return PlaceRecommendationViewModel(
                    placeRepository = ServiceLocator.providePlaceRepository(),
                    onboardingPreferences = OnboardingPreferences(appContext)
                ) as T
            }
        }
    )
) {
    val context = LocalContext.current
    val forecastColors = LocalForecastColors.current

    val recommendations by viewModel.recommendations.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedCompanion by viewModel.selectedCompanion.collectAsState()
    val selectedWeather by viewModel.selectedWeather.collectAsState()
    val selectedAgeGroup by viewModel.selectedAgeGroup.collectAsState()
    val hasAppliedSavedPreferences by viewModel.hasAppliedSavedPreferences.collectAsState()
    val activePreferenceSummary by viewModel.activePreferenceSummary.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var showFilterSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val activeSecondaryFilterCount = remember(
        selectedCompanion,
        selectedWeather,
        selectedAgeGroup
    ) {
        var count = 0
        if (selectedCompanion.isNotBlank() && !selectedCompanion.equals("Any", ignoreCase = true)) count++
        if (selectedWeather.isNotBlank() && !selectedWeather.equals("Any", ignoreCase = true)) count++
        if (selectedAgeGroup.isNotBlank() && !selectedAgeGroup.equals("All Ages", ignoreCase = true)) count++
        count
    }

    LaunchedEffect(venueId, context) {
        Log.d(SCREEN_TAG, "LaunchedEffect triggered with venueId=$venueId, filterByVenue=true")
        if (!venueId.isNullOrBlank()) {
            viewModel.loadForVenue(venueId, filterByVenue = true)
        } else {
            Log.d(SCREEN_TAG, "venueId is null or blank; loadForVenue NOT called")
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingScreen()
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Find a place",
                            style = MaterialTheme.typography.headlineMedium,
                            color = forecastColors.title
                        )
                        Text(
                            text = if (hasAppliedSavedPreferences && !activePreferenceSummary.isNullOrBlank()) {
                                "${recommendations.size} matches · $activePreferenceSummary"
                            } else {
                                "${recommendations.size} recommendations"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = forecastColors.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val hasFilters = activeSecondaryFilterCount > 0
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (hasFilters) forecastColors.primary else forecastColors.surface
                            )
                            .clickable { showFilterSheet = true }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Filters",
                            tint = if (hasFilters) Color.White else forecastColors.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (hasFilters) "Filters ($activeSecondaryFilterCount)" else "Filters",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (hasFilters) Color.White else forecastColors.title
                        )
                    }
                }

                PlaceCategorySelector(
                    categories = DEFAULT_CATEGORIES,
                    selectedCategory = selectedCategory,
                    onCategorySelected = { viewModel.selectCategory(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (recommendations.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No matching places yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = forecastColors.title
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Try changing your category or context filters.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = forecastColors.muted
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { viewModel.resetFilters() },
                                border = BorderStroke(1.dp, forecastColors.border)
                            ) {
                                Text(
                                    text = "Reset filters",
                                    color = forecastColors.primary
                                )
                            }
                            Button(
                                onClick = { viewModel.applySavedPreferences() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = forecastColors.primary,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(text = "Use my preferences")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 14.dp,
                            end = 14.dp,
                            top = 4.dp,
                            bottom = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = recommendations,
                            key = { it.id }
                        ) { place ->
                            val reason = viewModel.reasonFor(place.id)
                            PlaceRecommendationCard(
                                name = place.name,
                                category = place.category,
                                location = if (reason.isNotBlank()) "Sarajevo · $reason" else "Sarajevo",
                                description = place.description ?: "No description available",
                                imageUrl = place.imageUrl,
                                rating = 4.5,
                                onClick = {
                                    navController.navigate(Routes.placeInfoRoute(place.id))
                                }
                            )
                        }
                    }
                }
            }
        }

        if (showFilterSheet) {
            ModalBottomSheet(
                onDismissRequest = { showFilterSheet = false },
                sheetState = sheetState,
                containerColor = forecastColors.surface,
                contentColor = forecastColors.body
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Refine recommendations",
                            style = MaterialTheme.typography.titleLarge,
                            color = forecastColors.title
                        )
                        TextButton(onClick = { viewModel.applySavedPreferences() }) {
                            Text(
                                text = "My preferences",
                                color = forecastColors.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Who are you with?",
                            style = MaterialTheme.typography.titleMedium,
                            color = forecastColors.body
                        )
                        CompanionSelector(
                            companions = DEFAULT_COMPANIONS,
                            selectedCompanion = selectedCompanion,
                            onCompanionSelected = { viewModel.selectCompanion(it) }
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Weather",
                            style = MaterialTheme.typography.titleMedium,
                            color = forecastColors.body
                        )
                        WeatherSelector(
                            weathers = DEFAULT_WEATHERS,
                            selectedWeather = selectedWeather,
                            onWeatherSelected = { viewModel.selectWeather(it) }
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Age Group",
                            style = MaterialTheme.typography.titleMedium,
                            color = forecastColors.body
                        )
                        AgeGroupSelector(
                            ageGroups = DEFAULT_AGE_GROUPS,
                            selectedAgeGroup = selectedAgeGroup,
                            onAgeGroupSelected = { viewModel.selectAgeGroup(it) }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                viewModel.selectCompanion("Any")
                                viewModel.selectWeather("Any")
                                viewModel.selectAgeGroup("All Ages")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, forecastColors.border)
                        ) {
                            Text(
                                text = "Reset",
                                color = forecastColors.body
                            )
                        }

                        Button(
                            onClick = { showFilterSheet = false },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = forecastColors.primary,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = "Show (${recommendations.size})",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }
}