package com.emirgasic.forecastfm.core.ui.components.style

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun SwipeableOutfitCard(
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onDragProgressChanged: (Float) -> Unit = {},
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val forecastColors = LocalForecastColors.current
    val offsetX = remember { Animatable(0f) }
    var cardWidthPx by remember { mutableFloatStateOf(1f) }

    val swipeThreshold = cardWidthPx * 0.30f
    val signedProgress = (offsetX.value / swipeThreshold).coerceIn(-1f, 1f)
    val absProgress = abs(signedProgress)

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { size ->
                if (size.width > 0) {
                    cardWidthPx = size.width.toFloat()
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = offsetX.value
                    rotationZ = (offsetX.value / cardWidthPx) * 14f
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            coroutineScope.launch {
                                when {
                                    offsetX.value > swipeThreshold -> {
                                        offsetX.animateTo(
                                            targetValue = cardWidthPx * 1.5f,
                                            animationSpec = tween(durationMillis = 240)
                                        )
                                        onDragProgressChanged(0f)
                                        onSwipeRight()
                                    }
                                    offsetX.value < -swipeThreshold -> {
                                        offsetX.animateTo(
                                            targetValue = -cardWidthPx * 1.5f,
                                            animationSpec = tween(durationMillis = 240)
                                        )
                                        onDragProgressChanged(0f)
                                        onSwipeLeft()
                                    }
                                    else -> {
                                        onDragProgressChanged(0f)
                                        offsetX.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            )
                                        )
                                    }
                                }
                            }
                        },
                        onDragCancel = {
                            coroutineScope.launch {
                                onDragProgressChanged(0f)
                                offsetX.animateTo(0f)
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            coroutineScope.launch {
                                val newOffset = offsetX.value + dragAmount
                                offsetX.snapTo(newOffset)
                                onDragProgressChanged((abs(newOffset) / swipeThreshold).coerceIn(0f, 1f))
                            }
                        }
                    )
                }
        ) {
            content()
        }

        if (absProgress > 0.04f) {
            val isRight = signedProgress > 0f
            val accentColor = if (isRight) Color(0xFF2E7D32) else Color(0xFFC62828)
            val badgeScale = 0.65f + (0.45f * absProgress)

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp)
                    .graphicsLayer {
                        alpha = absProgress
                        scaleX = badgeScale
                        scaleY = badgeScale
                    }
                    .size(64.dp)
                    .shadow(6.dp, CircleShape)
                    .background(forecastColors.card.copy(alpha = 0.96f), CircleShape)
                    .border(2.5.dp, accentColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isRight) Icons.Default.Check else Icons.Default.Close,
                    contentDescription = if (isRight) "Save outfit" else "Skip outfit",
                    tint = accentColor,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
    }
}