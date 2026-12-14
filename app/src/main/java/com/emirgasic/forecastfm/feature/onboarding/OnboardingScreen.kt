package com.emirgasic.forecastfm.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.onboarding.OnboardingPreferences
import com.emirgasic.forecastfm.core.ui.components.onboarding.OnboardingProgressBar
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun OnboardingScreen(
    navController: NavController,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val appContext = navController.context.applicationContext
                @Suppress("UNCHECKED_CAST")
                return OnboardingViewModel(
                    prefs = OnboardingPreferences(appContext),
                    tokenManager = TokenManager(appContext)
                ) as T
            }
        }
    )
) {
    val state by viewModel.state.collectAsState()
    val forecastColors = LocalForecastColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (state.currentStep > 1) {
                IconButton(
                    onClick = { viewModel.back() },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = forecastColors.title
                    )
                }
            } else {
                Spacer(Modifier.size(36.dp))
            }

            Spacer(Modifier.weight(1f))

            TextButton(
                onClick = { viewModel.skip(onDone = onFinish) }
            ) {
                Text(
                    text = "Skip",
                    color = forecastColors.muted,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        OnboardingProgressBar(
            currentStep = state.currentStep,
            totalSteps = viewModel.totalSteps
        )

        Spacer(Modifier.height(28.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            when (state.currentStep) {
                1 -> OnboardingAgeStep(
                    selected = state.ageGroup,
                    onSelect = { viewModel.setAgeGroup(it) }
                )
                2 -> OnboardingCompanionsStep(
                    selected = state.companions,
                    onToggle = { viewModel.toggleCompanion(it) }
                )
                3 -> OnboardingWeatherStep(
                    selected = state.weatherPrefs,
                    onToggle = { viewModel.toggleWeather(it) }
                )
                4 -> OnboardingMusicStep(
                    selected = state.musicGenres,
                    onToggle = { viewModel.toggleMusicGenre(it) }
                )
                5 -> OnboardingPlacesStep(
                    selected = state.placeCategories,
                    onToggle = { viewModel.togglePlaceCategory(it) }
                )
                6 -> OnboardingMoodStep(
                    selected = state.moods,
                    onToggle = { viewModel.toggleMood(it) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (state.currentStep == viewModel.totalSteps) {
                    viewModel.finish(onDone = onFinish)
                } else {
                    viewModel.next()
                }
            },
            enabled = viewModel.isCurrentStepValid(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = forecastColors.primary,
                contentColor = Color.White,
                disabledContainerColor = forecastColors.muted.copy(alpha = 0.35f),
                disabledContentColor = Color.White.copy(alpha = 0.7f)
            )
        ) {
            Text(
                text = if (state.currentStep == viewModel.totalSteps) "Finish" else "Continue",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}