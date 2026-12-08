package com.emirgasic.forecastfm.core.ui.modifiers

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

fun Modifier.staggeredFallIn(
    index: Int,
    baseDelayMs: Int = 120,
    durationMs: Int = 380,
    offsetYStart: Float = -60f
): Modifier = composed {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(index * baseDelayMs.toLong())
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
        )
    }

    this.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * offsetYStart
    }
}

fun Modifier.staggeredSlideInFromRight(
    index: Int,
    baseDelayMs: Int = 100,
    durationMs: Int = 280,
    offsetXStart: Float = 120f
): Modifier = composed {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(index * baseDelayMs.toLong())
        progress.animateTo(1f, tween(durationMs, easing = FastOutSlowInEasing))
    }
    this.graphicsLayer {
        alpha = progress.value
        translationX = (1f - progress.value) * offsetXStart
    }
}

fun Modifier.staggeredSlideInFromLeft(
    index: Int,
    baseDelayMs: Int = 100,
    durationMs: Int = 280,
    offsetXStart: Float = -120f
): Modifier = composed {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(index * baseDelayMs.toLong())
        progress.animateTo(1f, tween(durationMs, easing = FastOutSlowInEasing))
    }
    this.graphicsLayer {
        alpha = progress.value
        translationX = (1f - progress.value) * offsetXStart
    }
}