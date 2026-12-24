package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianNavy
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun VirtualJoystick(
    modifier: Modifier = Modifier,
    onMove: (x: Float, y: Float, sprint: Boolean) -> Unit
) {
    val outerSize = 116.dp
    val thumbSize = 48.dp
    val maxRadiusPx = with(LocalDensity.current) { ((outerSize - thumbSize) / 2f).toPx() }
    var thumbOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(outerSize)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        ObsidianNavy.copy(alpha = 0.25f),
                        ObsidianNavy.copy(alpha = 0.62f)
                    )
                )
            )
            .border(1.5.dp, ChampagneGold.copy(alpha = 0.50f), CircleShape)
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { start ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val delta = start - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > maxRadiusPx && dist > 0f) delta * (maxRadiusPx / dist) else delta
                        thumbOffset = clamped
                        val nx = (clamped.x / maxRadiusPx).coerceIn(-1f, 1f)
                        val ny = (-clamped.y / maxRadiusPx).coerceIn(-1f, 1f)
                        onMove(nx, ny, dist >= maxRadiusPx * 0.88f)
                    },
                    onDragEnd = {
                        thumbOffset = Offset.Zero
                        onMove(0f, 0f, false)
                    },
                    onDragCancel = {
                        thumbOffset = Offset.Zero
                        onMove(0f, 0f, false)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val raw = thumbOffset + dragAmount
                        val dist = hypot(raw.x, raw.y)
                        val clamped = if (dist > maxRadiusPx && dist > 0f) raw * (maxRadiusPx / dist) else raw
                        thumbOffset = clamped
                        val nx = (clamped.x / maxRadiusPx).coerceIn(-1f, 1f)
                        val ny = (-clamped.y / maxRadiusPx).coerceIn(-1f, 1f)
                        onMove(nx, ny, dist >= maxRadiusPx * 0.88f)
                    }
                )
            }
    ) {
        // Subtle inner direction ring
        Box(
            modifier = Modifier
                .size(66.dp)
                .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
        )
        // Tactile gold-rimmed joystick thumb
        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffset.x.roundToInt(), thumbOffset.y.roundToInt()) }
                .size(thumbSize)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            ChampagneGold.copy(alpha = 0.92f),
                            ChampagneGold.copy(alpha = 0.48f)
                        )
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.72f), CircleShape)
        )
    }
}
