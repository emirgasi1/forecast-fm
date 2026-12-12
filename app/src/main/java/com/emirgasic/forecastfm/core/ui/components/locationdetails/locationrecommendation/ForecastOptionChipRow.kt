package com.emirgasic.forecastfm.core.ui.components.locationdetails.locationrecommendation

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
private fun ForecastOptionChipRow(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val forecastColors = LocalForecastColors.current

    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            val isSelected = selectedOption == option
            FilterChip(
                selected = isSelected,
                onClick = { onOptionSelected(option) },
                label = {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = forecastColors.border,
                    selectedBorderColor = forecastColors.primary
                ),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = forecastColors.surface,
                    labelColor = forecastColors.body,
                    selectedContainerColor = forecastColors.primary,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

@Composable
fun PlaceCategorySelector(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    ForecastOptionChipRow(
        options = categories,
        selectedOption = selectedCategory,
        onOptionSelected = onCategorySelected,
        modifier = modifier
    )
}

@Composable
fun CompanionSelector(
    companions: List<String>,
    selectedCompanion: String,
    onCompanionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    ForecastOptionChipRow(
        options = companions,
        selectedOption = selectedCompanion,
        onOptionSelected = onCompanionSelected,
        modifier = modifier
    )
}

@Composable
fun WeatherSelector(
    weathers: List<String>,
    selectedWeather: String,
    onWeatherSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    ForecastOptionChipRow(
        options = weathers,
        selectedOption = selectedWeather,
        onOptionSelected = onWeatherSelected,
        modifier = modifier
    )
}

@Composable
fun AgeGroupSelector(
    ageGroups: List<String>,
    selectedAgeGroup: String,
    onAgeGroupSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    ForecastOptionChipRow(
        options = ageGroups,
        selectedOption = selectedAgeGroup,
        onOptionSelected = onAgeGroupSelected,
        modifier = modifier
    )
}