package com.skray9403.iosmusic.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

fun Modifier.iosPressScale(targetScale: Float = 0.94f): Modifier = composed {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) targetScale else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 1400f),
        label = "iosPressScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    waitForUpOrCancellation()
                    pressed = false
                }
            }
        }
}

@Composable
fun ProceduralAlbumArt(
    seed: Int,
    primary: Color,
    secondary: Color,
    accent: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 10.dp
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(primary)
    ) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(primary, secondary, primary.copy(alpha = 0.95f)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        when (seed % 4) {
            0 -> {
                // Neon Rain cityscape reflection aesthetic
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.75f), Color.Transparent),
                        center = Offset(w * 0.56f, h * 0.42f),
                        radius = w * 0.62f
                    ),
                    radius = w * 0.62f,
                    center = Offset(w * 0.56f, h * 0.42f)
                )
                for (i in 0..5) {
                    val y = h * (0.58f + i * 0.065f)
                    drawRect(
                        color = Color.White.copy(alpha = 0.16f - i * 0.02f),
                        topLeft = Offset(w * (0.12f + i * 0.03f), y),
                        size = Size(w * 0.76f, h * 0.024f)
                    )
                }
                drawRect(
                    color = accent.copy(alpha = 0.85f),
                    topLeft = Offset(w * 0.58f, h * 0.08f),
                    size = Size(w * 0.022f, h * 0.48f)
                )
            }
            1 -> {
                // Warm Amber Terracotta sun & waves
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.9f), secondary.copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(w * 0.68f, h * 0.28f),
                        radius = w * 0.55f
                    ),
                    radius = w * 0.55f,
                    center = Offset(w * 0.68f, h * 0.28f)
                )
                drawCircle(
                    color = Color(0xFFFFD8A8).copy(alpha = 0.22f),
                    radius = w * 0.34f,
                    center = Offset(w * 0.32f, h * 0.72f)
                )
            }
            2 -> {
                // Cyan Glass Bloom concentric ripples
                for (r in 1..4) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.48f / r), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.48f),
                            radius = w * (0.18f * r)
                        ),
                        radius = w * (0.18f * r),
                        center = Offset(w * 0.5f, h * 0.48f)
                    )
                }
            }
            else -> {
                // Violet Orbital rings
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.72f), Color.Transparent),
                        center = Offset(w * 0.35f, h * 0.35f),
                        radius = w * 0.6f
                    ),
                    radius = w * 0.6f,
                    center = Offset(w * 0.35f, h * 0.35f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFE056FD).copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(w * 0.75f, h * 0.72f),
                        radius = w * 0.48f
                    ),
                    radius = w * 0.48f,
                    center = Offset(w * 0.75f, h * 0.72f)
                )
            }
        }
    }
}

@Composable
fun DriftingColorMeshBackground(
    primary: Color,
    secondary: Color,
    accent: Color,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "meshDrift")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isPlaying) 18000 else 42000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "meshPhase"
    )

    Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0A0E))) {
        val w = size.width
        val h = size.height
        val c1 = Offset(w * (0.3f + 0.14f * cos(phase)), h * (0.28f + 0.12f * sin(phase)))
        val c2 = Offset(w * (0.72f + 0.14f * sin(phase * 0.8f)), h * (0.64f + 0.12f * cos(phase * 0.8f)))
        val c3 = Offset(w * (0.45f - 0.12f * sin(phase * 1.1f)), h * (0.82f - 0.1f * cos(phase)))

        drawCircle(
            brush = Brush.radialGradient(listOf(secondary.copy(alpha = 0.72f), Color.Transparent), c1, w * 0.95f),
            radius = w * 0.95f,
            center = c1
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.42f), Color.Transparent), c2, w * 0.85f),
            radius = w * 0.85f,
            center = c2
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(primary.copy(alpha = 0.82f), Color.Transparent), c3, w * 0.9f),
            radius = w * 0.9f,
            center = c3
        )
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.Black.copy(alpha = 0.18f), Color.Black.copy(alpha = 0.56f), Color.Black.copy(alpha = 0.86f))
            )
        )
    }
}

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(999.dp),
    tint: Color = Color(0xFF222228).copy(alpha = 0.82f),
    adaptiveColor: Color? = null,
    isLightGlass: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    // iOS 27 Liquid Glass: frosted light white glass in Light Mode, or color-adaptive translucent glass in Dark/Album Mode
    val resolvedTint = when {
        isLightGlass -> Color(0xFFF6F6FA).copy(alpha = 0.86f)
        adaptiveColor != null -> androidx.compose.ui.graphics.lerp(tint, adaptiveColor, 0.48f).copy(alpha = 0.74f)
        else -> tint
    }
    val borderBrush = if (isLightGlass) {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.95f), Color.Black.copy(alpha = 0.10f)))
    } else {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.12f)))
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        resolvedTint.copy(alpha = (resolvedTint.alpha + 0.06f).coerceAtMost(0.94f)),
                        resolvedTint
                    )
                )
            )
            .border(width = 1.dp, brush = borderBrush, shape = shape),
        content = content
    )
}
