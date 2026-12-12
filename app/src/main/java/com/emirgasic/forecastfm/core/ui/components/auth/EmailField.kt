package com.emirgasic.forecastfm.core.ui.components.auth

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun EmailField(
    email: String,
    onEmailChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val forecastColors = LocalForecastColors.current

    OutlinedTextField(
        value = email,
        onValueChange = onEmailChange,
        modifier = modifier,
        enabled = enabled,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        placeholder = {
            Text(
                text = "example@gmail.com",
                style = MaterialTheme.typography.bodyMedium,
                color = forecastColors.muted
            )
        },
        textStyle = MaterialTheme.typography.bodyMedium,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = forecastColors.card,
            unfocusedContainerColor = forecastColors.card,
            disabledContainerColor = forecastColors.card.copy(alpha = 0.7f),
            focusedBorderColor = forecastColors.primary,
            unfocusedBorderColor = forecastColors.border,
            focusedTextColor = forecastColors.title,
            unfocusedTextColor = forecastColors.title,
            cursorColor = forecastColors.primary,
            focusedPlaceholderColor = forecastColors.muted,
            unfocusedPlaceholderColor = forecastColors.muted
        )
    )
}