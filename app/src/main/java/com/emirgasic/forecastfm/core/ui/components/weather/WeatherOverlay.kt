package com.emirgasic.forecastfm.core.ui.components.weather

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.emirgasic.forecastfm.data.model.WeatherCondition
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun WeatherOverlay(
    condition: WeatherCondition,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (condition.bucket) {
            WeatherCondition.Bucket.SUNNY -> SunnyLayer()
            WeatherCondition.Bucket.CLOUDY -> CloudyLayer(isFoggy = condition == WeatherCondition.FOGGY)
            WeatherCondition.Bucket.RAIN -> RainLayer(
                isThunderstorm = condition == WeatherCondition.THUNDERSTORM,
                isDrizzle = condition == WeatherCondition.DRIZZLE
            )
            WeatherCondition.Bucket.SNOW -> SnowLayer()
            WeatherCondition.Bucket.ALL -> Unit
        }
    }
}

// ☀️ SUNNY — stronger warm pulse
@Composable
private fun SunnyLayer() {
    val infiniteTransition = rememberInfiniteTransition(label = "sunny")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sunnyPulse"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val gradient = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFC107).copy(alpha = alpha * 1.2f),   // warmer amber
                Color(0xFFFFA500).copy(alpha = alpha * 0.7f),
                Color(0xFFFFE082).copy(alpha = alpha * 0.2f),
                Color.Transparent
            )
        )
        drawRect(brush = gradient)
    }
}

// ☁️ CLOUDY / FOGGY — greyer cloud, whiter fog
@Composable
private fun CloudyLayer(isFoggy: Boolean) {
    val baseAlpha = if (isFoggy) 0.55f else 0.22f
    // Fog is a milky, whitish-grey. Cloudy is a cooler grey-blue.
    val color = if (isFoggy) Color(0xFFF5F5F5) else Color(0xFF8A9AA8)

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(color = color.copy(alpha = baseAlpha))
    }
}

// 🌧️ RAIN
private class Raindrop {
    var x: Float = Random.nextFloat()
    var fallProgress: Float = 0f
    var rippleProgress: Float = 0f
    var speed: Float = 0.008f + Random.nextFloat() * 0.006f
    var length: Float = 40f + Random.nextFloat() * 40f

    fun reset() {
        x = Random.nextFloat()
        fallProgress = 0f
        rippleProgress = 0f
        speed = 0.008f + Random.nextFloat() * 0.006f
        length = 40f + Random.nextFloat() * 40f
    }
}

@Composable
private fun RainLayer(isThunderstorm: Boolean, isDrizzle: Boolean) {
    val dropCount = if (isDrizzle) 10 else 22
    val dropSpeedMultiplier = if (isDrizzle) 0.7f else 1.0f

    val tintAlpha = if (isThunderstorm) 0.28f else 0.18f
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(color = Color(0xFF1A2A3A).copy(alpha = tintAlpha))
    }

    RainRipples(dropCount = dropCount, speedMultiplier = dropSpeedMultiplier)

    if (isThunderstorm) {
        LightningFlash()
    }
}

@Composable
private fun RainRipples(dropCount: Int, speedMultiplier: Float) {
    val drops = remember { List(dropCount) { Raindrop() } }
    var lastFrameTime by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { frameTime ->
                if (lastFrameTime == 0L) lastFrameTime = frameTime
                val delta = (frameTime - lastFrameTime) / 1_000_000_000f
                lastFrameTime = frameTime

                drops.forEach { drop ->
                    if (drop.fallProgress < 1f) {
                        drop.fallProgress =
                            (drop.fallProgress + drop.speed * speedMultiplier * delta * 60f)
                                .coerceAtMost(1f)
                    } else {
                        drop.rippleProgress =
                            (drop.rippleProgress + delta * 2.5f).coerceAtMost(1f)
                        if (drop.rippleProgress >= 1f) drop.reset()
                    }
                }
            }
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        // Bright white rain streaks and ripples so they're actually visible
        val rainColor = Color.White.copy(alpha = 0.85f)

        drops.forEach { drop ->
            val xPos = drop.x * size.width
            if (drop.fallProgress < 1f) {
                val currentY = -100f + (size.height + 100f) * drop.fallProgress
                drawLine(
                    color = rainColor,
                    start = Offset(xPos, currentY),
                    end = Offset(xPos, currentY - drop.length),
                    strokeWidth = 2.5f
                )
            } else {
                val rippleRadius = drop.rippleProgress * 55f
                val rippleAlpha = (1f - drop.rippleProgress).coerceIn(0f, 1f)
                drawCircle(
                    color = Color.White.copy(alpha = rippleAlpha * 0.85f),
                    radius = rippleRadius,
                    center = Offset(xPos, size.height - 20f),
                    style = Stroke(width = 2.5f)
                )
            }
        }
    }
}

@Composable
private fun LightningFlash() {
    var flashAlpha by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(5000L, 12000L))
            flashAlpha = 0.7f
            delay(120)
            flashAlpha = 0f
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        if (flashAlpha > 0f) {
            drawRect(color = Color.White.copy(alpha = flashAlpha))
        }
    }
}

// ❄️ SNOW — bigger, whiter, brighter flakes
private class Snowflake {
    var x: Float = Random.nextFloat()
    var yProgress: Float = Random.nextFloat()
    var speed: Float = 0.002f + Random.nextFloat() * 0.004f
    var size: Float = 4f + Random.nextFloat() * 5f   // bigger flakes
    var drift: Float = -0.3f + Random.nextFloat() * 0.6f
}

@Composable
private fun SnowLayer() {
    // Slightly brighter atmospheric tint for snow
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(color = Color(0xFFE8F4FF).copy(alpha = 0.18f))
    }

    val flakeCount = 55
    val flakes = remember { List(flakeCount) { Snowflake() } }
    var lastFrameTime by remember { mutableStateOf(0L) }
    var timeElapsed by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { frameTime ->
                if (lastFrameTime == 0L) lastFrameTime = frameTime
                val delta = (frameTime - lastFrameTime) / 1_000_000_000f
                lastFrameTime = frameTime
                timeElapsed += delta

                flakes.forEach { flake ->
                    flake.yProgress += flake.speed * delta * 60f
                    if (flake.yProgress > 1f) flake.yProgress = 0f
                }
            }
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        flakes.forEach { flake ->
            val xPos = flake.x * size.width
            val yPos = flake.yProgress * size.height
            val driftX = kotlin.math.sin((timeElapsed + flake.x * 10f) * 0.5f) * flake.drift * 30f

            // Pure white with high alpha, plus a soft glow halo for visibility
            drawCircle(
                color = Color.White.copy(alpha = 0.25f),
                radius = flake.size * 2f,
                center = Offset(xPos + driftX, yPos)
            )
            drawCircle(
                color = Color.White,
                radius = flake.size,
                center = Offset(xPos + driftX, yPos)
            )
        }
    }
}