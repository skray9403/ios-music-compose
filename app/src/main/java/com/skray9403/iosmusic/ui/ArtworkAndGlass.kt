package com.skray9403.iosmusic.ui

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.skray9403.iosmusic.data.coverResForSeed
import com.skray9403.iosmusic.ui.theme.MotionTokens
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.cos
import kotlin.math.sin

val LocalHazeState = compositionLocalOf<HazeState?> { null }

/**
 * Press highlight scale using captured iOS button snap-back spring
 * (SpringSpy: k=845.74, c=58.163, m=1.0, zeta=1.0).
 */
fun Modifier.iosPressScale(targetScale: Float = 0.94f): Modifier = composed {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) targetScale else 1f,
        animationSpec = MotionTokens.buttonSnapSpring(),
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

/**
 * Liquid Glass container scale pulse derived from SwiftUI.GlassContainerPTDomain
 * (scaleUpSpringDuration=0.292s, bounce=0.5, maxScaleWidth/Height=1.2).
 */
fun Modifier.iosGlassScalePulse(
    active: Boolean,
    scaleXTarget: Float = 1.08f,
    scaleYTarget: Float = 1.05f
): Modifier = composed {
    val sx by animateFloatAsState(
        targetValue = if (active) scaleXTarget else 1f,
        animationSpec = MotionTokens.glassPulseSpring(),
        label = "glassPulseX"
    )
    val sy by animateFloatAsState(
        targetValue = if (active) scaleYTarget else 1f,
        animationSpec = MotionTokens.glassPulseSpring(),
        label = "glassPulseY"
    )
    this.graphicsLayer {
        scaleX = sx
        scaleY = sy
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
    tint: Color = Color(0xFF1C1C22).copy(alpha = 0.36f),
    adaptiveColor: Color? = null,
    isLightGlass: Boolean = false,
    blurRadius: Dp = 20.dp,
    specularBoost: Boolean = false,
    refractStrength: Float = 14f,
    cornerRadiusHint: Dp = 999.dp,
    content: @Composable BoxScope.() -> Unit
) {
    // Real GPU Haze backdrop blur piped through AGSL SDF optical refraction + chromatic rim shader (API 33+)
    val hazeState = LocalHazeState.current
    val density = LocalDensity.current
    val cornerRadiusPx = with(density) { cornerRadiusHint.toPx() }
    val specularAlpha by animateFloatAsState(
        targetValue = if (specularBoost) 1f else 0f,
        animationSpec = MotionTokens.glassPulseSpring(),
        label = "glassSpecularBoost"
    )

    val runtimeShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { RuntimeShader(LiquidGlassShader.AGSL_SOURCE) }.getOrNull()
        } else {
            null
        }
    }

    // iOS 26 Liquid Glass is much clearer and less muddy than iOS 18 frosted glass
    val resolvedTint = when {
        isLightGlass -> Color(0xFFFFFFFF).copy(alpha = 0.44f)
        adaptiveColor != null -> lerp(tint, adaptiveColor, 0.32f).copy(alpha = 0.34f)
        else -> tint.copy(alpha = 0.36f)
    }

    val borderBrush = if (isLightGlass) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.96f),
                Color.White.copy(alpha = 0.38f + 0.16f * specularAlpha),
                Color.Black.copy(alpha = 0.08f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.56f + 0.20f * specularAlpha),
                Color.White.copy(alpha = 0.12f + 0.08f * specularAlpha),
                Color.White.copy(alpha = 0.28f)
            )
        )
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
        Modifier.background(resolvedTint.copy(alpha = (resolvedTint.alpha + 0.26f).coerceAtMost(0.88f)))
    }

    Box(modifier = modifier.clip(shape)) {
        // Backdrop optical layer: Haze blur refracted by AGSL SDF Liquid Glass shader
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        runtimeShader != null &&
                        size.width > 2f &&
                        size.height > 2f
                    ) {
                        renderEffect = LiquidGlassShader.createEffect(
                            shader = runtimeShader,
                            widthPx = size.width,
                            heightPx = size.height,
                            cornerRadiusPx = cornerRadiusPx,
                            refractStrength = refractStrength,
                            boost = specularAlpha,
                            isLight = isLightGlass
                        )
                    }
                }
                .then(blurMod)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(
                                alpha = (if (isLightGlass) 0.26f else 0.14f) + 0.08f * specularAlpha
                            ),
                            Color.Transparent,
                            Color.White.copy(alpha = if (isLightGlass) 0.06f else 0.05f)
                        )
                    )
                )
        )

        // Specular rim border + crisp foreground content
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(width = 0.85.dp, brush = borderBrush, shape = shape),
            content = content
        )
    }
}
