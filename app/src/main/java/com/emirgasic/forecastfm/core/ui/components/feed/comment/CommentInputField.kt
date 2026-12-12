package com.emirgasic.forecastfm.core.ui.components.feed.comment

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun CommentInputField(
    value: String,
    modifier: Modifier = Modifier,
    onValueChange: (String) -> Unit,
    onSendClick: () -> Unit
) {
    val forecastColors = LocalForecastColors.current
    val canSend = value.isNotBlank()

    Surface(
        color = forecastColors.background,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = forecastColors.border)

            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = {
                    Text(
                        text = "Add a comment...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = forecastColors.muted
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = onSendClick,
                        enabled = canSend
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = if (canSend) forecastColors.primary else forecastColors.muted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                shape = RoundedCornerShape(20.dp),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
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
}