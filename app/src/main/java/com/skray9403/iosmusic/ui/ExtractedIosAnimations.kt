package com.skray9403.iosmusic.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.skray9403.iosmusic.ui.theme.MotionTokens
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Derived from MusicFoundation_MusicCoreUI.bundle/PlayPauseStop.caar:
 * Morphs `play shape` and `pause shape` via transform.scale.xy (bouncyGlyphSpring: m=2, k=300, c=30)
 * and opacity (fastFadeSpring: k=1311.13, c=72.419).
 */
@Composable
fun IosPlayPauseGlyph(
    isPlaying: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val playScale by animateFloatAsState(
        targetValue = if (isPlaying) 0.42f else 1f,
        animationSpec = MotionTokens.bouncyGlyphSpring(),
        label = "caarPlayScale"
    )
    val playAlpha by animateFloatAsState(
        targetValue = if (isPlaying) 0f else 1f,
        animationSpec = MotionTokens.fastFadeSpring(),
        label = "caarPlayAlpha"
    )
    val pauseScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.42f,
        animationSpec = MotionTokens.bouncyGlyphSpring(),
        label = "caarPauseScale"
    )
    val pauseAlpha by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = MotionTokens.fastFadeSpring(),
        label = "caarPauseAlpha"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f

        if (playAlpha > 0.01f) {
            withTransform({
                scale(playScale, playScale, pivot = Offset(cx, cy))
            }) {
                drawRoundedPlayTriangle(
                    cx = cx + w * 0.04f,
                    cy = cy,
                    radius = minOf(w, h) * 0.34f,
                    color = tint.copy(alpha = (tint.alpha * playAlpha).coerceIn(0f, 1f))
                )
            }
        }

        if (pauseAlpha > 0.01f) {
            withTransform({
                scale(pauseScale, pauseScale, pivot = Offset(cx, cy))
            }) {
                val barW = w * 0.21f
                val barH = h * 0.62f
                val gap = w * 0.16f
                val radius = CornerRadius(barW * 0.38f, barW * 0.38f)
                val color = tint.copy(alpha = (tint.alpha * pauseAlpha).coerceIn(0f, 1f))
                val top = cy - barH * 0.5f
                drawRoundRect(
                    color = color,
                    topLeft = Offset(cx - gap * 0.5f - barW, top),
                    size = Size(barW, barH),
                    cornerRadius = radius
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(cx + gap * 0.5f, top),
                    size = Size(barW, barH),
                    cornerRadius = radius
                )
            }
        }
    }
}

/**
 * Derived from MusicFoundation_MusicCoreUI.bundle/ForwardBackward.caar:
 * Conveyor-belt chevron shift (`arrow0..arrow3` animating position.x, transform.scale.xy, opacity)
 * triggered on every tap using bouncyGlyphSpring + fastFadeSpring.
 */
@Composable
fun IosSkipGlyph(
    forward: Boolean,
    triggerKey: Int,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val shift = remember { Animatable(0f) }

    LaunchedEffect(triggerKey) {
        if (triggerKey > 0) {
            shift.snapTo(0f)
            shift.animateTo(
                targetValue = 1f,
                animationSpec = MotionTokens.bouncyGlyphSpring()
            )
            shift.snapTo(0f)
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val dir = if (forward) 1f else -1f
        val p = shift.value.coerceIn(0f, 1.25f)
        val chevronR = minOf(w, h) * 0.25f
        val spacing = w * 0.34f

        // Incoming arrow (scales up from 0 -> 1 as it enters the trailing slot)
        if (p > 0.01f) {
            val enterScale = p.coerceIn(0f, 1f)
            val enterX = cx - dir * spacing * (1.15f - 0.65f * p)
            withTransform({
                scale(enterScale, enterScale, pivot = Offset(enterX, cy))
                if (!forward) scale(-1f, 1f, pivot = Offset(enterX, cy))
            }) {
                drawRoundedPlayTriangle(
                    cx = enterX,
                    cy = cy,
                    radius = chevronR,
                    color = tint.copy(alpha = (tint.alpha * enterScale).coerceIn(0f, 1f))
                )
            }
        }

        // Trailing arrow -> slides into leading slot
        val trailX = cx - dir * spacing * 0.5f + dir * spacing * p
        withTransform({
            if (!forward) scale(-1f, 1f, pivot = Offset(trailX, cy))
        }) {
            drawRoundedPlayTriangle(
                cx = trailX,
                cy = cy,
                radius = chevronR,
                color = tint
            )
        }

        // Leading arrow -> slides out and scales down to 0
        val exitScale = (1f - p).coerceIn(0f, 1f)
        if (exitScale > 0.01f) {
            val leadX = cx + dir * spacing * 0.5f + dir * spacing * 0.65f * p
            withTransform({
                scale(exitScale, exitScale, pivot = Offset(leadX, cy))
                if (!forward) scale(-1f, 1f, pivot = Offset(leadX, cy))
            }) {
                drawRoundedPlayTriangle(
                    cx = leadX,
                    cy = cy,
                    radius = chevronR,
                    color = tint.copy(alpha = (tint.alpha * exitScale).coerceIn(0f, 1f))
                )
            }
        }
    }
}

/**
 * Derived from MusicFoundation_MusicCoreUI.bundle/BouncyBars.caar:
 * Apple Music's 4-bar live audio level indicator that smoothly collapses to resting dots when paused.
 */
@Composable
fun IosBouncyBarsGlyph(
    isPlaying: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val activeWeight by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = MotionTokens.layoutSpring(),
        label = "bouncyBarsWeight"
    )
    val infinite = rememberInfiniteTransition(label = "bouncyBarsLoop")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bouncyBarsPhase"
    )

    Canvas(modifier = modifier) {
        val barCount = 4
        val w = size.width
        val h = size.height
        val barW = w / (barCount * 1.75f)
        val gap = (w - barW * barCount) / (barCount - 1)
        val freqs = floatArrayOf(1.0f, 1.55f, 1.25f, 1.8f)
        val offsets = floatArrayOf(0.0f, 1.4f, 2.7f, 4.1f)
        val minH = barW * 1.15f
        val maxH = h * 0.92f

        for (i in 0 until barCount) {
            val wave = 0.5f + 0.5f * sin(phase * freqs[i] + offsets[i])
            val shaped = 0.22f + 0.78f * (wave * wave)
            val barH = minH + (maxH - minH) * shaped * activeWeight
            val x = i * (barW + gap)
            drawRoundRect(
                color = tint,
                topLeft = Offset(x, h - barH),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW * 0.5f, barW * 0.5f)
            )
        }
    }
}

/**
 * Derived from Music/Volume.ca/main.caml:
 * 6-state dynamic speaker (`mute`, `off`, `min`, `half`, `full`, `max`) with `low-wave`, `mid-wave`,
 * and `high-wave` arcs driven by Volume.ca's extracted spring (m=2, k=300, c=36 -> zeta=0.735).
 */
@Composable
fun IosVolumeSpeakerGlyph(
    volume: Float,
    tint: Color,
    modifier: Modifier = Modifier,
    showWaves: Boolean = true
) {
    val v = volume.coerceIn(0f, 1f)
    val lowTarget = if (showWaves && v > 0.02f) 1f else 0f
    val midTarget = if (showWaves && v > 0.33f) 1f else 0f
    val highTarget = if (showWaves && v > 0.66f) 1f else 0f
    val muteTarget = if (v <= 0.02f && showWaves) 1f else 0f

    val lowWave by animateFloatAsState(lowTarget, MotionTokens.volumeWaveSpring(), label = "volLow")
    val midWave by animateFloatAsState(midTarget, MotionTokens.volumeWaveSpring(), label = "volMid")
    val highWave by animateFloatAsState(highTarget, MotionTokens.volumeWaveSpring(), label = "volHigh")
    val muteSlash by animateFloatAsState(muteTarget, MotionTokens.volumeWaveSpring(), label = "volMute")

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h * 0.5f

        // Speaker body (normal speaker v2)
        val speakerPath = Path().apply {
            val x0 = w * 0.10f
            val x1 = w * 0.28f
            val x2 = w * 0.48f
            moveTo(x0, cy - h * 0.14f)
            lineTo(x1, cy - h * 0.14f)
            lineTo(x2, cy - h * 0.34f)
            lineTo(x2, cy + h * 0.34f)
            lineTo(x1, cy + h * 0.14f)
            lineTo(x0, cy + h * 0.14f)
            close()
        }
        drawPath(path = speakerPath, color = tint)

        val strokeW = (minOf(w, h) * 0.095f).coerceAtLeast(1.5f)
        val arcCenterX = w * 0.47f

        fun drawWave(progress: Float, radiusFactor: Float) {
            if (progress <= 0.01f) return
            val r = minOf(w, h) * radiusFactor * (0.78f + 0.22f * progress)
            drawArc(
                color = tint.copy(alpha = (tint.alpha * progress).coerceIn(0f, 1f)),
                startAngle = -44f,
                sweepAngle = 88f,
                useCenter = false,
                topLeft = Offset(arcCenterX - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }

        if (showWaves) {
            drawWave(lowWave, 0.22f)
            drawWave(midWave, 0.35f)
            drawWave(highWave, 0.48f)

            if (muteSlash > 0.01f) {
                val start = Offset(w * 0.14f, h * 0.14f)
                val end = Offset(
                    start.x + (w * 0.72f) * muteSlash,
                    start.y + (h * 0.72f) * muteSlash
                )
                drawLine(
                    color = tint.copy(alpha = (tint.alpha * muteSlash).coerceIn(0f, 1f)),
                    start = start,
                    end = end,
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun DrawScope.drawRoundedPlayTriangle(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color
) {
    val leftX = cx - radius * 0.72f
    val rightX = cx + radius * 0.92f
    val topY = cy - radius * 0.88f
    val bottomY = cy + radius * 0.88f

    val path = Path().apply {
        moveTo(leftX, topY)
        lineTo(rightX, cy)
        lineTo(leftX, bottomY)
        close()
    }
    drawPath(path = path, color = color)
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = (radius * 0.28f).coerceAtLeast(2f),
            join = StrokeJoin.Round,
            cap = StrokeCap.Round
        )
    )
}
