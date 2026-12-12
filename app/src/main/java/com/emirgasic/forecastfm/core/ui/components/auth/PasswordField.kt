package com.emirgasic.forecastfm.core.ui.components.auth

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun PasswordField(
    password: String,
    onPasswordChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholderText: String = "password123"
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val forecastColors = LocalForecastColors.current

    OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        modifier = modifier,
        enabled = enabled,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        placeholder = {
            Text(
                text = placeholderText,
                style = MaterialTheme.typography.bodyMedium,
                color = forecastColors.muted
            )
        },
        textStyle = MaterialTheme.typography.bodyMedium,
        visualTransformation = if (passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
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
        ),
        trailingIcon = {
            IconButton(
                onClick = { passwordVisible = !passwordVisible },
                enabled = enabled
            ) {
                Icon(
                    painter = painterResource(
                        id = if (passwordVisible) R.drawable.eye else R.drawable.eye_off
                    ),
                    contentDescription = "Toggle password visibility",
                    modifier = Modifier.size(22.dp),
                    tint = if (passwordVisible) forecastColors.primary else forecastColors.muted
                )
            }
        }
    )
}