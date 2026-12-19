package com.skray9403.iosmusic.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

/**
 * Apple SF Symbols "dot.radiowaves.left.and.right" ((•)) for Radio tab (1000142481.jpg).
 */
@Composable
fun IosRadioWavesIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round)

        // Center dot
        drawCircle(color = tint, radius = w * 0.095f, center = Offset(cx, cy))

        // Inner arcs
        val r1 = w * 0.25f
        drawArc(
            color = tint,
            startAngle = -42f,
            sweepAngle = 84f,
            useCenter = false,
            topLeft = Offset(cx - r1, cy - r1),
            size = Size(r1 * 2f, r1 * 2f),
            style = stroke
        )
        drawArc(
            color = tint,
            startAngle = 138f,
            sweepAngle = 84f,
            useCenter = false,
            topLeft = Offset(cx - r1, cy - r1),
            size = Size(r1 * 2f, r1 * 2f),
            style = stroke
        )

        // Outer arcs
        val r2 = w * 0.43f
        drawArc(
            color = tint,
            startAngle = -46f,
            sweepAngle = 92f,
            useCenter = false,
            topLeft = Offset(cx - r2, cy - r2),
            size = Size(r2 * 2f, r2 * 2f),
            style = stroke
        )
        drawArc(
            color = tint,
            startAngle = 134f,
            sweepAngle = 92f,
            useCenter = false,
            topLeft = Offset(cx - r2, cy - r2),
            size = Size(r2 * 2f, r2 * 2f),
            style = stroke
        )
    }
}

/**
 * Apple SF Symbols "square.stack" for Library -> Albums row (1000142481.jpg).
 */
@Composable
fun IosAlbumsStackIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.075f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Top-most short line
        drawLine(
            color = tint,
            start = Offset(w * 0.28f, h * 0.14f),
            end = Offset(w * 0.72f, h * 0.14f),
            strokeWidth = sw,
            cap = StrokeCap.Round
        )
        // Middle wider line
        drawLine(
            color = tint,
            start = Offset(w * 0.18f, h * 0.27f),
            end = Offset(w * 0.82f, h * 0.27f),
            strokeWidth = sw,
            cap = StrokeCap.Round
        )
        // Front rounded square outline
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.12f, h * 0.39f),
            size = Size(w * 0.76f, h * 0.50f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = stroke
        )
    }
}

/**
 * Apple SF Symbols "airplayaudio" (concentric arcs + solid bottom triangle) for Now Playing (1000142483.jpg).
 */
@Composable
fun IosAirPlayAudioIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h * 0.48f
        val stroke = Stroke(width = w * 0.08f, cap = StrokeCap.Round)

        // Concentric arcs (opening downwards)
        listOf(0.18f, 0.31f, 0.44f).forEach { frac ->
            val r = w * frac
            drawArc(
                color = tint,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = stroke
            )
        }

        // Bottom solid triangle
        val tri = Path().apply {
            moveTo(cx, h * 0.62f)
            lineTo(cx - w * 0.24f, h * 0.90f)
            lineTo(cx + w * 0.24f, h * 0.90f)
            close()
        }
        drawPath(path = tri, color = tint)
    }
}

/**
 * Apple Music Sing diagonal microphone + 3 sparkles icon (1000142483.jpg).
 */
@Composable
fun IosSingMicIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.085f

        // Mic head (upper-right circle)
        drawCircle(
            color = tint,
            radius = w * 0.17f,
            center = Offset(w * 0.65f, h * 0.36f),
            style = Stroke(width = sw)
        )
        // Mic handle (diagonal down-left)
        drawLine(
            color = tint,
            start = Offset(w * 0.52f, h * 0.49f),
            end = Offset(w * 0.24f, h * 0.77f),
            strokeWidth = sw * 1.15f,
            cap = StrokeCap.Round
        )
        // Subtle 4-point sparkle top-left
        val sx = w * 0.28f
        val sy = h * 0.26f
        val sr = w * 0.10f
        drawLine(tint, Offset(sx, sy - sr), Offset(sx, sy + sr), strokeWidth = sw * 0.7f, cap = StrokeCap.Round)
        drawLine(tint, Offset(sx - sr, sy), Offset(sx + sr, sy), strokeWidth = sw * 0.7f, cap = StrokeCap.Round)

        // Small sparkle dot bottom-right
        drawCircle(tint, radius = w * 0.045f, center = Offset(w * 0.76f, h * 0.72f))
        drawCircle(tint, radius = w * 0.035f, center = Offset(w * 0.36f, h * 0.14f))
    }
}

/**
 * Dolby Double-D mark (1000142486.png & 1000142483.jpg).
 */
@Composable
fun DolbyAtmosMark(
    tint: Color,
    sizeDp: Dp = 13.dp
) {
    Canvas(modifier = Modifier.size(width = sizeDp * 1.25f, height = sizeDp * 0.85f)) {
        val w = size.width
        val h = size.height
        val leftD = Path().apply {
            moveTo(0f, 0f)
            lineTo(w * 0.22f, 0f)
            cubicTo(w * 0.50f, 0f, w * 0.50f, h, w * 0.22f, h)
            lineTo(0f, h)
            close()
        }
        val rightD = Path().apply {
            moveTo(w, 0f)
            lineTo(w * 0.78f, 0f)
            cubicTo(w * 0.50f, 0f, w * 0.50f, h, w * 0.78f, h)
            lineTo(w, h)
            close()
        }
        drawPath(leftD, color = tint)
        drawPath(rightD, color = tint)
    }
}

/**
 * Apple Lossless sine-wave mark (1000142486.png).
 */
@Composable
fun LosslessWaveMark(
    tint: Color,
    sizeDp: Dp = 14.dp
) {
    Canvas(modifier = Modifier.size(width = sizeDp * 1.3f, height = sizeDp * 0.85f)) {
        val w = size.width
        val h = size.height
        val midY = h / 2f
        val stroke = Stroke(width = h * 0.14f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path()
        val steps = 24
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val x = t * w
            val env = sin(t * PI).toFloat()
            val y = midY - sin(t * PI * 5.0).toFloat() * (h * 0.42f) * env
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path = path, color = tint, style = stroke)
    }
}

@Composable
fun DolbyLosslessMetaRow(
    prefix: String? = null,
    showDolby: Boolean = true,
    qualityLabel: String = "Lossless",
    tint: Color,
    fontSize: TextUnit = 12.sp
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (!prefix.isNullOrBlank()) {
            Text(text = prefix, color = tint, fontSize = fontSize, fontWeight = FontWeight.Medium)
            Text(text = "·", color = tint, fontSize = fontSize, fontWeight = FontWeight.Medium)
        }
        if (showDolby) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                DolbyAtmosMark(tint = tint, sizeDp = 11.dp)
                Text(text = "Dolby Atmos", color = tint, fontSize = fontSize, fontWeight = FontWeight.Medium)
            }
            Text(text = "·", color = tint, fontSize = fontSize, fontWeight = FontWeight.Medium)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            LosslessWaveMark(tint = tint, sizeDp = 12.dp)
            Text(text = qualityLabel, color = tint, fontSize = fontSize, fontWeight = FontWeight.Medium)
        }
    }
}
