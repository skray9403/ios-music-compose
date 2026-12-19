package com.skray9403.iosmusic.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.skray9403.iosmusic.data.coverResForSeed
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.cos
import kotlin.math.sin

val LocalHazeState = compositionLocalOf<HazeState?> { null }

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
    // Real high-resolution photographic album cover bundled in res/drawable/
    Image(
        painter = painterResource(id = coverResForSeed(seed)),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(primary)
    )
}

@Composable
fun DriftingColorMeshBackground(
    primary: Color,
    secondary: Color,
    accent: Color,
    isPlaying: Boolean,
    seed: Int = 0,
    modifier: Modifier = Modifier
) {
    // Real blurred photographic artwork slowly drifting & breathing (Apple Music iOS color-cloud mesh)
    val transition = rememberInfiniteTransition(label = "meshDrift")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isPlaying) 22000 else 48000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "meshPhase"
    )

    Box(modifier = modifier.fillMaxSize().background(primary)) {
        Image(
            painter = painterResource(id = coverResForSeed(seed)),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.65f + 0.12f * sin(phase)
                    scaleY = 1.65f + 0.12f * cos(phase)
                    translationX = 55f * cos(phase)
                    translationY = 45f * sin(phase * 0.8f)
                    rotationZ = 8f * sin(phase * 0.5f)
                }
                .blur(72.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to primary.copy(alpha = 0.25f),
                        0.5f to secondary.copy(alpha = 0.28f),
                        1.0f to Color.Black.copy(alpha = 0.72f)
                    )
                )
        )
    }
}

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(999.dp),
    tint: Color = Color(0xFF222228).copy(alpha = 0.60f),
    adaptiveColor: Color? = null,
    isLightGlass: Boolean = false,
    blurRadius: Dp = 26.dp,
    content: @Composable BoxScope.() -> Unit
) {
    // Real GPU RenderEffect backdrop blur via Haze + iOS 27 color-adaptive translucent glass specular sheen
    val hazeState = LocalHazeState.current
    val resolvedTint = when {
        isLightGlass -> Color(0xFFF8F8FC).copy(alpha = 0.62f)
        adaptiveColor != null -> lerp(tint, adaptiveColor, 0.45f).copy(alpha = 0.52f)
        else -> tint.copy(alpha = 0.56f)
    }
    val borderBrush = if (isLightGlass) {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.92f), Color.Black.copy(alpha = 0.10f)))
    } else {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.12f)))
    }

    val blurMod = if (hazeState != null) {
        Modifier.hazeEffect(
            state = hazeState,
            style = HazeStyle(
                backgroundColor = resolvedTint,
                blurRadius = blurRadius,
                tint = HazeTint(resolvedTint)
            )
        )
    } else {
        Modifier.background(resolvedTint.copy(alpha = (resolvedTint.alpha + 0.24f).coerceAtMost(0.92f)))
    }

    Box(
        modifier = modifier
            .clip(shape)
            .then(blurMod)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (isLightGlass) 0.28f else 0.14f),
                        Color.Transparent
                    )
                )
            )
            .border(width = 1.dp, brush = borderBrush, shape = shape),
        content = content
    )
}
