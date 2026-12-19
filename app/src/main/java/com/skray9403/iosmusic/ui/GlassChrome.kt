package com.skray9403.iosmusic.ui

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.ThumbDownOffAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skray9403.iosmusic.data.AppleMusicCatalog
import com.skray9403.iosmusic.data.AppleMusicState
import com.skray9403.iosmusic.data.coverResForSeed
import com.skray9403.iosmusic.ui.theme.LayoutTokens
import com.skray9403.iosmusic.ui.theme.MotionTokens
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

val LocalHazeState = compositionLocalOf<HazeState?> { null }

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

@Composable
fun AlbumArtwork(
    seed: Int,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(10.dp),
    fallbackColor: Color = Color(0xFF28282E)
) {
    Image(
        painter = painterResource(id = coverResForSeed(seed)),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(shape)
            .background(fallbackColor)
    )
}

@Composable
fun DriftingColorMeshBackground(
    primary: Color,
    secondary: Color,
    isPlaying: Boolean,
    seed: Int,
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
                    scaleX = 1.7f + 0.14f * sin(phase)
                    scaleY = 1.7f + 0.14f * cos(phase)
                    translationX = 58f * cos(phase)
                    translationY = 48f * sin(phase * 0.8f)
                    rotationZ = 9f * sin(phase * 0.5f)
                }
                .blur(76.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to primary.copy(alpha = 0.24f),
                        0.48f to secondary.copy(alpha = 0.28f),
                        1.0f to Color.Black.copy(alpha = 0.72f)
                    )
                )
        )
    }
}

/**
 * iOS 26 Liquid Glass surface:
 * Pipes live Haze GPU backdrop blur through our AGSL SDF optical refraction + chromatic rim shader (API 33+).
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(999.dp),
    isLightGlass: Boolean = true,
    blurRadius: Dp = 20.dp,
    specularBoost: Boolean = false,
    refractStrength: Float = 15f,
    cornerRadiusHint: Dp = 999.dp,
    tintOverride: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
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
        } else null
    }

    val resolvedTint = tintOverride ?: if (isLightGlass) {
        Color(0xFFFFFFFF).copy(alpha = 0.48f)
    } else {
        Color(0xFF1A1A20).copy(alpha = 0.42f)
    }

    val borderBrush = if (isLightGlass) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.96f),
                Color.White.copy(alpha = 0.36f + 0.18f * specularAlpha),
                Color.Black.copy(alpha = 0.08f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.56f + 0.20f * specularAlpha),
                Color.White.copy(alpha = 0.14f + 0.08f * specularAlpha),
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
        Modifier.background(resolvedTint.copy(alpha = (resolvedTint.alpha + 0.30f).coerceAtMost(0.92f)))
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (isLightGlass) 12.dp else 16.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (isLightGlass) 0.14f else 0.36f),
                spotColor = Color.Black.copy(alpha = if (isLightGlass) 0.18f else 0.44f)
            )
            .clip(shape),
        propagateMinConstraints = true
    ) {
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
                            Color.White.copy(alpha = (if (isLightGlass) 0.34f else 0.16f) + 0.08f * specularAlpha),
                            Color.Transparent,
                            Color.White.copy(alpha = if (isLightGlass) 0.08f else 0.05f)
                        )
                    )
                )
        )
        Box(content = content)
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(width = 0.85.dp, brush = borderBrush, shape = shape)
        )
    }
}

@Composable
fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    isLightGlass: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = LayoutTokens.GlassActionButtonSize,
    tint: Color = if (isLightGlass) Color(0xFF111114) else Color.White
) {
    LiquidGlassSurface(
        modifier = modifier
            .size(size)
            .iosPressScale(0.90f)
            .clickable(onClick = onClick),
        shape = CircleShape,
        isLightGlass = isLightGlass,
        refractStrength = 12f,
        tintOverride = if (isLightGlass) Color(0xFFFFFFFF).copy(alpha = 0.72f) else null
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private data class AppleNavTab(val id: String, val label: String, val icon: ImageVector)

private val appleNavTabs = listOf(
    AppleNavTab("home", "Home", Icons.Rounded.Home),
    AppleNavTab("new", "New", Icons.Rounded.GridView),
    AppleNavTab("radio", "Radio", Icons.Rounded.Radio),
    AppleNavTab("library", "Library", Icons.Rounded.LibraryMusic)
)

/**
 * 1:1 iOS 26 Morphing Bottom Chrome:
 * - Expanded: 48dp Mini-Player pill + 8dp gap + 62dp 4-tab Liquid Glass capsule (draggable lens) + 62dp Search orb
 * - Scroll-Collapsed: Single compact row [Active Tab Orb] [Expanded Mini-Player Pill] [Search Orb]
 */
@Composable
fun MorphingAppleBottomChrome(
    state: AppleMusicState,
    isLightGlass: Boolean,
    modifier: Modifier = Modifier
) {
    val activeTabObj = appleNavTabs.firstOrNull { it.id == state.activeTab } ?: appleNavTabs.last()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                start = LayoutTokens.TabBarHorizontalInset,
                end = LayoutTokens.TabBarHorizontalInset,
                bottom = 10.dp
            )
    ) {
        AnimatedContent(
            targetState = state.bottomChromeCollapsed,
            transitionSpec = {
                (fadeIn(MotionTokens.fastFadeSpring()) + scaleIn(initialScale = 0.94f, animationSpec = MotionTokens.tabBarSettleSpring()))
                    .togetherWith(
                        fadeOut(MotionTokens.fastFadeSpring()) + scaleOut(targetScale = 0.94f, animationSpec = MotionTokens.tabBarSettleSpring())
                    )
            },
            label = "bottomChromeMorph"
        ) { collapsed ->
            if (collapsed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Left circular tab orb — tap to morph back to full 4-tab bar
                    LiquidGlassSurface(
                        modifier = Modifier
                            .size(54.dp)
                            .iosPressScale(0.90f)
                            .clickable { state.bottomChromeCollapsed = false },
                        shape = CircleShape,
                        isLightGlass = isLightGlass,
                        refractStrength = 14f
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            if (activeTabObj.id == "radio") {
                                IosRadioWavesIcon(tint = AppleMusicCatalog.appleRed, modifier = Modifier.size(22.dp))
                            } else {
                                Icon(
                                    imageVector = activeTabObj.icon,
                                    contentDescription = activeTabObj.label,
                                    tint = AppleMusicCatalog.appleRed,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    // Center compact Mini-Player pill
                    AppleMiniPlayerPill(
                        state = state,
                        isLightGlass = isLightGlass,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )

                    // Right detached Search orb
                    LiquidGlassSurface(
                        modifier = Modifier
                            .size(54.dp)
                            .iosPressScale(0.90f)
                            .clickable {
                                state.activeAlbumId = null
                                state.activeArtistId = null
                                state.activeTab = "search"
                                state.bottomChromeCollapsed = false
                            },
                        shape = CircleShape,
                        isLightGlass = isLightGlass,
                        refractStrength = 14f
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search",
                                tint = if (state.activeTab == "search") AppleMusicCatalog.appleRed
                                else if (isLightGlass) Color(0xFF111114) else Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    AppleMiniPlayerPill(
                        state = state,
                        isLightGlass = isLightGlass,
                        compact = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(LayoutTokens.MusicMiniPlayerGapAboveTab))
                    AppleFloatingTabBarRow(
                        activeTab = state.activeTab,
                        isLightGlass = isLightGlass,
                        onSelectTab = { tabId ->
                            state.activeAlbumId = null
                            state.activeArtistId = null
                            state.activeTab = tabId
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppleMiniPlayerPill(
    state: AppleMusicState,
    isLightGlass: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val track = state.currentTrack
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val dragX = remember { Animatable(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var nextTapCount by remember { mutableIntStateOf(0) }
    val ink = if (isLightGlass) Color(0xFF111114) else Color.White

    LiquidGlassSurface(
        modifier = modifier
            .height(if (compact) 54.dp else LayoutTokens.MusicMiniPlayerHeight)
            .graphicsLayer {
                translationX = dragX.value * 0.42f
                translationY = dragY.coerceIn(-120f, 0f) * 0.35f
            }
            .iosPressScale(0.97f)
            .pointerInput(track.id) {
                detectDragGestures(
                    onDrag = { _, dragAmount ->
                        if (abs(dragAmount.x) > abs(dragAmount.y) && abs(dragY) < 18f) {
                            scope.launch {
                                dragX.snapTo((dragX.value + dragAmount.x).coerceIn(-180f, 180f))
                            }
                        } else if (dragAmount.y < 0f || dragY < 0f) {
                            dragY = (dragY + dragAmount.y).coerceIn(-120f, 0f)
                        }
                    },
                    onDragEnd = {
                        when {
                            dragY < -48f -> {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                state.nowPlayingExpanded = true
                            }
                            dragX.value < -65f -> {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                nextTapCount++
                                state.nextTrack(1)
                            }
                            dragX.value > 65f -> {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                state.nextTrack(-1)
                            }
                        }
                        dragY = 0f
                        scope.launch { dragX.animateTo(0f, MotionTokens.layoutSpring()) }
                    },
                    onDragCancel = {
                        dragY = 0f
                        scope.launch { dragX.animateTo(0f, MotionTokens.buttonSnapSpring()) }
                    }
                )
            }
            .clickable { state.nowPlayingExpanded = true },
        shape = RoundedCornerShape(999.dp),
        isLightGlass = isLightGlass,
        refractStrength = 14f
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArtwork(
                seed = track.seed,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.size(LayoutTokens.MusicMiniPlayerArtSize)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    color = ink,
                    fontSize = LayoutTokens.MiniPlayerTitleSize,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 15.sp
                )
                Text(
                    text = track.artist,
                    color = ink.copy(alpha = 0.62f),
                    fontSize = LayoutTokens.TimeLabelSize,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.sp
                )
            }
            IconButton(
                onClick = { state.isPlaying = !state.isPlaying },
                modifier = Modifier
                    .size(LayoutTokens.MusicMiniPlayerTransportSize)
                    .iosPressScale(0.86f)
            ) {
                IosPlayPauseGlyph(
                    isPlaying = state.isPlaying,
                    tint = ink,
                    modifier = Modifier.size(19.dp)
                )
            }
            if (!compact) {
                IconButton(
                    onClick = {
                        nextTapCount++
                        state.nextTrack(1)
                    },
                    modifier = Modifier
                        .size(LayoutTokens.MusicMiniPlayerTransportSize)
                        .iosPressScale(0.86f)
                ) {
                    IosSkipGlyph(
                        forward = true,
                        triggerKey = nextTapCount,
                        tint = ink,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AppleFloatingTabBarRow(
    activeTab: String,
    isLightGlass: Boolean,
    onSelectTab: (String) -> Unit
) {
    val selectedIndex = appleNavTabs.indexOfFirst { it.id == activeTab }
    val searchActive = activeTab == "search"
    val inactiveInk = if (isLightGlass) Color(0xFF111114) else Color.White.copy(alpha = 0.84f)
    var pillDragging by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LayoutTokens.GlassActionGap)
    ) {
        LiquidGlassSurface(
            modifier = Modifier
                .weight(1f)
                .height(LayoutTokens.TabBarHeight),
            shape = RoundedCornerShape(999.dp),
            isLightGlass = isLightGlass,
            specularBoost = pillDragging,
            refractStrength = 16f
        ) {
            val haptic = LocalHapticFeedback.current
            var pillWidthPx by remember { mutableFloatStateOf(1f) }
            var dragX by remember { mutableFloatStateOf(0f) }
            var lastHoveredIdx by remember { mutableIntStateOf(selectedIndex.coerceAtLeast(0)) }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .onSizeChanged { pillWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                    .pointerInput(appleNavTabs.size) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                pillDragging = true
                                dragX = offset.x.coerceIn(0f, pillWidthPx)
                                val idx = ((dragX / pillWidthPx) * appleNavTabs.size).toInt().coerceIn(0, appleNavTabs.lastIndex)
                                lastHoveredIdx = idx
                                onSelectTab(appleNavTabs[idx].id)
                            },
                            onHorizontalDrag = { change, _ ->
                                dragX = change.position.x.coerceIn(0f, pillWidthPx)
                                val idx = ((dragX / pillWidthPx) * appleNavTabs.size).toInt().coerceIn(0, appleNavTabs.lastIndex)
                                if (idx != lastHoveredIdx) {
                                    lastHoveredIdx = idx
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTab(appleNavTabs[idx].id)
                                }
                            },
                            onDragEnd = { pillDragging = false },
                            onDragCancel = { pillDragging = false }
                        )
                    }
            ) {
                val tabWidth = maxWidth / appleNavTabs.size
                val lensScaleX by animateFloatAsState(
                    targetValue = if (pillDragging) 1.13f else 1f,
                    animationSpec = MotionTokens.glassPulseSpring(),
                    label = "lensScaleX"
                )
                val lensScaleY by animateFloatAsState(
                    targetValue = if (pillDragging) 1.08f else 1f,
                    animationSpec = MotionTokens.glassPulseSpring(),
                    label = "lensScaleY"
                )

                if (selectedIndex >= 0 || pillDragging) {
                    val targetOffset = if (pillDragging) {
                        ((dragX / pillWidthPx) * (maxWidth.value - tabWidth.value)).coerceIn(0f, (maxWidth - tabWidth).value).dp
                    } else {
                        tabWidth * selectedIndex.coerceAtLeast(0)
                    }
                    val capsuleOffset by animateDpAsState(
                        targetValue = targetOffset,
                        animationSpec = if (pillDragging) MotionTokens.tabBarTrackingSpring() else MotionTokens.tabBarSettleSpring(),
                        label = "lensOffset"
                    )
                    // _UILiquidLensView refractive oval bubble
                    Box(
                        modifier = Modifier
                            .offset(x = capsuleOffset)
                            .width(tabWidth)
                            .height(LayoutTokens.TabLensHeight)
                            .align(Alignment.CenterStart)
                            .graphicsLayer {
                                scaleX = lensScaleX
                                scaleY = lensScaleY
                            }
                            .clip(LayoutTokens.TabLensShape)
                            .background(
                                Brush.verticalGradient(
                                    if (isLightGlass) listOf(
                                        Color.Black.copy(alpha = if (pillDragging) 0.10f else 0.06f),
                                        Color.Black.copy(alpha = if (pillDragging) 0.14f else 0.09f)
                                    ) else listOf(
                                        Color.White.copy(alpha = if (pillDragging) 0.34f else 0.22f),
                                        Color.White.copy(alpha = if (pillDragging) 0.14f else 0.10f),
                                        Color.White.copy(alpha = if (pillDragging) 0.24f else 0.16f)
                                    )
                                )
                            )
                            .border(
                                width = 0.9.dp,
                                brush = Brush.verticalGradient(
                                    if (isLightGlass) listOf(
                                        Color.White.copy(alpha = 0.94f),
                                        Color.Black.copy(alpha = 0.08f)
                                    ) else listOf(
                                        Color.White.copy(alpha = if (pillDragging) 0.78f else 0.50f),
                                        Color.White.copy(alpha = 0.16f)
                                    )
                                ),
                                shape = LayoutTokens.TabLensShape
                            )
                    )
                }

                Row(modifier = Modifier.fillMaxSize()) {
                    appleNavTabs.forEachIndexed { idx, tab ->
                        val active = tab.id == activeTab
                        val tint by animateColorAsState(
                            targetValue = if (active) AppleMusicCatalog.appleRed else inactiveInk,
                            label = "tabTint"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (pillDragging && idx == lastHoveredIdx) 1.16f else if (active) 1.04f else 1f,
                            animationSpec = MotionTokens.bouncyGlyphSpring(),
                            label = "tabIconScale"
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(LayoutTokens.TabLensShape)
                                .iosPressScale(0.92f)
                                .clickable { onSelectTab(tab.id) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (tab.id == "radio") {
                                IosRadioWavesIcon(
                                    tint = tint,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        }
                                )
                            } else {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    tint = tint,
                                    modifier = Modifier
                                        .size(21.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        }
                                )
                            }
                            Spacer(Modifier.height(1.dp))
                            Text(
                                text = tab.label,
                                color = tint,
                                fontSize = LayoutTokens.TabLabelSize,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Detached 62dp Search Orb (matches 1000142481.jpg 1:1)
        LiquidGlassSurface(
            modifier = Modifier
                .size(LayoutTokens.PhotosDetachedSearchSize)
                .iosPressScale(0.90f)
                .clickable { onSelectTab("search") },
            shape = CircleShape,
            isLightGlass = isLightGlass,
            specularBoost = searchActive,
            refractStrength = 15f
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = if (searchActive) AppleMusicCatalog.appleRed else inactiveInk,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/**
 * 1:1 iOS 26 Liquid Glass Context Menu (from 1000142486.png Charli xcx screenshot):
 * Features the interactive inflating circular Liquid Glass magnifying orb on the top quick-action row
 * (Add / Favorite / Share) + hairline-divided action rows below.
 */
@Composable
fun LiquidGlassContextMenuOverlay(
    state: AppleMusicState,
    isLightGlass: Boolean
) {
    val track = state.contextMenuTrack
    val album = state.contextMenuAlbum
    val visible = track != null || album != null
    var highlightedQuickIdx by remember(track?.id, album?.id) { mutableIntStateOf(1) } // 1 = Favorite orb popped!
    val ink = if (isLightGlass) Color(0xFF111114) else Color.White
    val subtitleText = album?.title ?: track?.album ?: ""
    val isFav = track?.let { state.favoriteTrackIds.contains(it.id) } ?: false

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(MotionTokens.fastFadeSpring()),
        exit = fadeOut(MotionTokens.fastFadeSpring())
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (isLightGlass) 0.04f else 0.30f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    state.contextMenuTrack = null
                    state.contextMenuAlbum = null
                }
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(
                    initialScale = 0.72f,
                    transformOrigin = TransformOrigin(0.85f, 0.08f),
                    animationSpec = MotionTokens.glassBackdropSpring()
                ) + fadeIn(MotionTokens.fastFadeSpring()),
                exit = scaleOut(
                    targetScale = 0.78f,
                    transformOrigin = TransformOrigin(0.85f, 0.08f),
                    animationSpec = MotionTokens.nowPlayingSpring()
                ) + fadeOut(MotionTokens.fastFadeSpring()),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 18.dp, end = 18.dp)
            ) {
                val menuWidth = 258.dp
                Box(
                    modifier = Modifier
                        .width(menuWidth)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                ) {
                    // Main rounded-28dp Liquid Glass card
                    LiquidGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        shape = RoundedCornerShape(28.dp),
                        cornerRadiusHint = 28.dp,
                        isLightGlass = isLightGlass,
                        blurRadius = 26.dp,
                        refractStrength = 18f,
                        tintOverride = if (isLightGlass) Color(0xFFF4F4F7).copy(alpha = 0.74f)
                        else Color(0xFF1C1C22).copy(alpha = 0.68f)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Top 3-item quick action bar (Add | Favorite | Share)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                val quickItems = listOf(
                                    Triple(Icons.Rounded.AddCircle, "Add") {
                                        state.toastMessage = "Added to Library"
                                        state.contextMenuTrack = null
                                        state.contextMenuAlbum = null
                                    },
                                    Triple(
                                        if (isFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                        "Favorite"
                                    ) {
                                        val tid = track?.id ?: album?.trackIds?.firstOrNull() ?: state.currentTrackId
                                        state.toggleFavorite(tid)
                                        state.contextMenuTrack = null
                                        state.contextMenuAlbum = null
                                    },
                                    Triple(Icons.Rounded.IosShare, "Share") {
                                        state.toastMessage = "Share link copied"
                                        state.contextMenuTrack = null
                                        state.contextMenuAlbum = null
                                    }
                                )
                                quickItems.forEachIndexed { idx, (icon, label, action) ->
                                    val isPopped = idx == highlightedQuickIdx
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clickable {
                                                highlightedQuickIdx = idx
                                                action()
                                            },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        if (!isPopped) {
                                            Icon(icon, contentDescription = label, tint = ink, modifier = Modifier.size(22.dp))
                                            Spacer(Modifier.height(4.dp))
                                            Text(label, color = ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = ink.copy(alpha = 0.10f), thickness = 0.6.dp)

                            ContextMenuRow(
                                icon = Icons.Rounded.PlaylistAdd,
                                title = "Add to Playlist",
                                ink = ink
                            ) {
                                state.toastMessage = "Added to Playlist"
                                state.contextMenuTrack = null
                                state.contextMenuAlbum = null
                            }
                            HorizontalDivider(color = ink.copy(alpha = 0.10f), thickness = 0.6.dp)

                            ContextMenuRow(
                                icon = Icons.Rounded.PlaylistPlay,
                                title = "Play Next",
                                ink = ink
                            ) {
                                val t = track ?: album?.trackIds?.firstOrNull()?.let { AppleMusicCatalog.trackById(it) } ?: state.currentTrack
                                state.playNext(t)
                                state.contextMenuTrack = null
                                state.contextMenuAlbum = null
                            }
                            HorizontalDivider(color = ink.copy(alpha = 0.10f), thickness = 0.6.dp)

                            ContextMenuRow(
                                icon = Icons.Rounded.QueueMusic,
                                title = "Play After",
                                subtitle = subtitleText,
                                ink = ink
                            ) {
                                val t = track ?: album?.trackIds?.firstOrNull()?.let { AppleMusicCatalog.trackById(it) } ?: state.currentTrack
                                state.playAfter(t)
                                state.contextMenuTrack = null
                                state.contextMenuAlbum = null
                            }
                            HorizontalDivider(color = ink.copy(alpha = 0.10f), thickness = 0.6.dp)

                            ContextMenuRow(
                                icon = Icons.Rounded.ThumbDownOffAlt,
                                title = "Suggest Less",
                                ink = ink
                            ) {
                                state.toastMessage = "We'll suggest less like this"
                                state.contextMenuTrack = null
                                state.contextMenuAlbum = null
                            }
                        }
                    }

                    // Inflated circular Liquid Glass magnifying orb floating above the selected quick action (1000142486.png)
                    val orbX by animateDpAsState(
                        targetValue = when (highlightedQuickIdx) {
                            0 -> 8.dp
                            1 -> (menuWidth - 88.dp) / 2f
                            else -> menuWidth - 96.dp
                        },
                        animationSpec = MotionTokens.glassPulseSpring(),
                        label = "quickOrbX"
                    )
                    val orbIcon = when (highlightedQuickIdx) {
                        0 -> Icons.Rounded.AddCircle
                        1 -> Icons.Rounded.Star
                        else -> Icons.Rounded.IosShare
                    }
                    val orbLabel = when (highlightedQuickIdx) {
                        0 -> "Add"
                        1 -> "Favorite"
                        else -> "Share"
                    }
                    LiquidGlassSurface(
                        modifier = Modifier
                            .offset(x = orbX, y = 0.dp)
                            .size(88.dp)
                            .iosPressScale(0.92f)
                            .clickable {
                                when (highlightedQuickIdx) {
                                    0 -> state.toastMessage = "Added to Library"
                                    1 -> {
                                        val tid = track?.id ?: album?.trackIds?.firstOrNull() ?: state.currentTrackId
                                        state.toggleFavorite(tid)
                                    }
                                    else -> state.toastMessage = "Share link copied"
                                }
                                state.contextMenuTrack = null
                                state.contextMenuAlbum = null
                            },
                        shape = CircleShape,
                        isLightGlass = isLightGlass,
                        specularBoost = true,
                        refractStrength = 20f,
                        tintOverride = if (isLightGlass) Color(0xFFFFFFFF).copy(alpha = 0.86f)
                        else Color(0xFF282832).copy(alpha = 0.78f)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(orbIcon, contentDescription = orbLabel, tint = ink, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.height(4.dp))
                            Text(orbLabel, color = ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContextMenuRow(
    icon: ImageVector,
    title: String,
    ink: Color,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = ink,
            modifier = Modifier.size(21.dp)
        )
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                text = title,
                color = ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = ink.copy(alpha = 0.56f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
