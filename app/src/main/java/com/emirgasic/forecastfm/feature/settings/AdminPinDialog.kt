package com.emirgasic.forecastfm.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun AdminPinDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Boolean
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    val forecastColors = LocalForecastColors.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = forecastColors.card,
        shape = RoundedCornerShape(18.dp),
        titleContentColor = forecastColors.title,
        textContentColor = forecastColors.body,
        title = {
            Text(
                text = "Admin Access",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = forecastColors.title
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Enter admin PIN to continue.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = forecastColors.body
                )

                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        pin = it.take(8)
                        error = false
                    },
                    singleLine = true,
                    isError = error,
                    shape = RoundedCornerShape(12.dp),
                    placeholder = {
                        Text(
                            text = "PIN",
                            color = forecastColors.muted
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = forecastColors.surface,
                        unfocusedContainerColor = forecastColors.surface,
                        errorContainerColor = forecastColors.surface,
                        focusedTextColor = forecastColors.title,
                        unfocusedTextColor = forecastColors.title,
                        errorTextColor = forecastColors.title,
                        focusedBorderColor = forecastColors.primary,
                        unfocusedBorderColor = forecastColors.border,
                        errorBorderColor = forecastColors.error,
                        cursorColor = forecastColors.primary,
                        errorCursorColor = forecastColors.error
                    )
                )

                if (error) {
                    Text(
                        text = "Incorrect PIN. Try again.",
                        style = MaterialTheme.typography.bodySmall,
                        color = forecastColors.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (onSubmit(pin)) {
                        onDismiss()
                    } else {
                        error = true
                        pin = ""
                    }
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(40.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = forecastColors.primary,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Unlock",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.labelLarge,
                    color = forecastColors.muted
                )
            }
        }
    )
}