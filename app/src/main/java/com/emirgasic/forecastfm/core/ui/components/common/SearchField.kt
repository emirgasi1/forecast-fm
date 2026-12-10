package com.emirgasic.forecastfm.core.ui.components.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val forecastColors = LocalForecastColors.current

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = forecastColors.title),
        placeholder = {
            Text(
                text = placeholder,
                color = forecastColors.body.copy(alpha = 0.72f),
                style = MaterialTheme.typography.bodyLarge
            )
        },
        leadingIcon = {
            Icon(
                painter = painterResource(R.drawable.search),
                contentDescription = "Search",
                modifier = Modifier.size(20.dp),
                tint = forecastColors.body.copy(alpha = 0.78f)
            )
        },
        trailingIcon = if (value.isNotEmpty()) {
            {
                Text(
                    text = "Clear",
                    color = forecastColors.accent,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.clickable { onValueChange("") }
                )
            }
        } else {
            null
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = forecastColors.card,
            unfocusedContainerColor = forecastColors.card,
            focusedBorderColor = forecastColors.accent,
            unfocusedBorderColor = forecastColors.border,
            cursorColor = forecastColors.accent
        )
    )
}