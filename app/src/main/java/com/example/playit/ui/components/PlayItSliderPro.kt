package com.example.playit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayItSliderPro(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    bufferedFraction: Float? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    trackHeight: Dp = 6.dp,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    thumbColor: Color = MaterialTheme.colorScheme.primary,
    showCenterTick: Boolean = false
) {
    val clampedTrackHeight = trackHeight.coerceAtLeast(4.dp)
    val thumbSize = 8.dp
    val totalRange = valueRange.endInclusive - valueRange.start
    val progressFraction = if (totalRange > 0f) {
        ((value - valueRange.start) / totalRange).coerceIn(0f, 1f)
    } else {
        0f
    }

    Box(
        modifier = modifier
            .heightIn(min = clampedTrackHeight.coerceAtLeast(thumbSize))
            .padding(vertical = thumbSize / 2)
    ) {
        // Base track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(clampedTrackHeight)
                .align(Alignment.CenterStart)
                .background(inactiveColor, RoundedCornerShape(clampedTrackHeight / 2))
        )
        // Buffered track
        bufferedFraction?.let { buffer ->
            Box(
                modifier = Modifier
                    .fillMaxWidth(buffer.coerceIn(0f, 1f))
                    .height(clampedTrackHeight)
                    .align(Alignment.CenterStart)
                    .background(
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                        RoundedCornerShape(clampedTrackHeight / 2)
                    )
            )
        }
        // Active track
        Box(
            modifier = Modifier
                .fillMaxWidth(progressFraction)
                .height(clampedTrackHeight)
                .align(Alignment.CenterStart)
                .background(activeColor, RoundedCornerShape(clampedTrackHeight / 2))
        )
        if (showCenterTick) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(clampedTrackHeight + 10.dp)
                    .align(Alignment.CenterStart)
                    .padding(horizontal = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .width(2.dp)
                        .height(clampedTrackHeight + 6.dp)
                        .background(
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f),
                            RoundedCornerShape(1.dp)
                        )
                )
            }
        }
        // Active progress via Slider with transparent track, colored thumb centered on track
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = valueRange,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = thumbColor,
                activeTrackColor = Color.Transparent,
                inactiveTrackColor = Color.Transparent,
                disabledInactiveTrackColor = Color.Transparent,
                disabledActiveTrackColor = Color.Transparent,
                disabledThumbColor = thumbColor.copy(alpha = 0.4f)
            ),
            thumb = {
                Box(
                    modifier = Modifier
                        .size(thumbSize)
                        .background(thumbColor, CircleShape)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
        )
    }
}


