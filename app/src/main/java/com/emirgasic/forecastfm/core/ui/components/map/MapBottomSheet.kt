package com.emirgasic.forecastfm.core.ui.components.map

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun MapBottomSheet(
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val forecastColors = LocalForecastColors.current

    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val handleHeight = 40.dp
    val collapsedHeight = handleHeight + navBarBottomPadding
    val expandedHeight = (configuration.screenHeightDp.dp * 0.55f) + navBarBottomPadding
    val sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

    var isExpanded by remember { mutableStateOf(false) }
    var dragDeltaDp by remember { mutableStateOf(0.dp) }

    val targetHeight = remember(isExpanded, dragDeltaDp, expandedHeight, collapsedHeight) {
        val base = if (isExpanded) expandedHeight else collapsedHeight
        (base - dragDeltaDp).coerceIn(collapsedHeight, expandedHeight)
    }

    val animatedHeight by animateDpAsState(
        targetValue = targetHeight,
        animationSpec = tween(durationMillis = 220),
        label = "sheetHeight"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(animatedHeight)
            .clip(sheetShape)
            .background(forecastColors.card)
            .border(width = 1.dp, color = forecastColors.border, shape = sheetShape)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(handleHeight)
                    .clickable { isExpanded = !isExpanded }
                    .pointerInput(expandedHeight, collapsedHeight) {
                        val maxRangePx = with(density) { (expandedHeight - collapsedHeight).toPx() }
                        var totalDragPx = 0f

                        detectVerticalDragGestures(
                            onDragStart = { totalDragPx = 0f },
                            onDragEnd = {
                                val threshold = maxRangePx * 0.2f
                                isExpanded = if (isExpanded) {
                                    totalDragPx < threshold
                                } else {
                                    totalDragPx < -threshold
                                }
                                totalDragPx = 0f
                                dragDeltaDp = 0.dp
                            },
                            onDragCancel = {
                                totalDragPx = 0f
                                dragDeltaDp = 0.dp
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                totalDragPx += dragAmount
                                dragDeltaDp = with(density) { totalDragPx.toDp() }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                )
            }

            AnimatedVisibility(
                visible = animatedHeight > collapsedHeight + 16.dp,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(100)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    content()
                }
            }
        }
    }
}