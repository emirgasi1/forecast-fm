package com.emirgasic.forecastfm.core.ui.components.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationDropdown(
    selectedLocation: String,
    locations: List<String>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onLocationSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Location"
) {
    val forecastColors = LocalForecastColors.current

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { onExpandedChange(!expanded) },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedLocation,
            onValueChange = {},
            readOnly = true,
            placeholder = {
                Text(
                    text = placeholder,
                    color = forecastColors.muted
                )
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = forecastColors.title,
                unfocusedTextColor = forecastColors.title,
                focusedContainerColor = forecastColors.card,
                unfocusedContainerColor = forecastColors.card,
                focusedBorderColor = forecastColors.primary,
                unfocusedBorderColor = forecastColors.border,
                focusedTrailingIconColor = forecastColors.primary,
                unfocusedTrailingIconColor = forecastColors.muted,
                focusedPlaceholderColor = forecastColors.muted,
                unfocusedPlaceholderColor = forecastColors.muted
            )
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
            modifier = Modifier.background(forecastColors.card)
        ) {
            locations.take(50).forEach { location ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = location,
                            color = forecastColors.title
                        )
                    },
                    onClick = { onLocationSelected(location) }
                )
            }
        }
    }
}