package com.emirgasic.forecastfm.core.ui.components.editprofile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.emirgasic.forecastfm.core.ui.components.common.SectionTitle
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun ProfileTextField(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    height: Dp = Dp.Unspecified
) {
    val forecastColors = LocalForecastColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SectionTitle(title = title)

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (height != Dp.Unspecified) {
                        Modifier.height(height)
                    } else {
                        Modifier
                    }
                ),
            shape = RoundedCornerShape(12.dp),
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = forecastColors.muted
                )
            },
            singleLine = singleLine,
            textStyle = MaterialTheme.typography.bodyMedium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = forecastColors.card,
                unfocusedContainerColor = forecastColors.card,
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
}