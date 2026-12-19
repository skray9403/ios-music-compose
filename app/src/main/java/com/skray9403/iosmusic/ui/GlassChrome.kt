package com.skray9403.iosmusic.ui

import android.graphics.RuntimeShader
import android.graphics.BlurMaskFilter
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.ui.unit.lerp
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
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.IntOffset
import com.skray9403.iosmusic.data.ContextMenuKind
import com.skray9403.iosmusic.data.ContextMenuRequest
import com.skray9403.iosmusic.data.NowPlayingSubView
import kotlin.math.roundToInt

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle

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
        // Orbiting Apple Music luminous mesh blobs for fluid organic color movement
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = 140f * sin(phase * 0.9f)
                    translationY = -120f * cos(phase * 0.7f)
                }
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.52f),
                            Color.Transparent
                        ),
                        radius = 820f
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = -150f * cos(phase * 0.65f)
                    translationY = 160f * sin(phase * 0.85f)
                }
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            secondary.copy(alpha = 0.48f),
                            Color.Transparent
                        ),
                        radius = 760f
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to primary.copy(alpha = 0.20f),
                        0.48f to secondary.copy(alpha = 0.22f),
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
/**
 * Draws a soft diffused drop shadow strictly OUTSIDE the glass shape (ClipOp.Difference),
 * preventing Android's default Modifier.shadow() from bleeding dark gray through translucent Liquid Glass.
 */
private fun Modifier.outerGlassShadow(
    shape: Shape,
    elevation: Dp,
    shadowColor: Color,
    offsetY: Dp = 4.dp
): Modifier = this.drawBehind {
    val blurPx = elevation.toPx().coerceAtLeast(1f)
    val dyPx = offsetY.toPx()
    val outline = shape.createOutline(size, layoutDirection, this)
    val shapePath = Path().apply { addOutline(outline) }
    val frameworkPaint = Paint().asFrameworkPaint().apply {
        isAntiAlias = true
        color = shadowColor.toArgb()
        maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
    }
    clipPath(shapePath, clipOp = ClipOp.Difference) {
        drawIntoCanvas { canvas ->
            canvas.save()
            canvas.translate(0f, dyPx)
            canvas.nativeCanvas.drawPath(shapePath.asAndroidPath(), frameworkPaint)
            canvas.restore()
        }
    }
}

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(999.dp),
    isLightGlass: Boolean = true,
    blurRadius: Dp = 8.dp,
    specularBoost: Boolean = false,
    refractStrength: Float = 24f,
    magnify: Float = 1f,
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
        Color(0xFFFFFFFF).copy(alpha = 0.34f)
    } else {
        Color(0xFF16161C).copy(alpha = 0.28f)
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
            .outerGlassShadow(
                shape = shape,
                elevation = if (isLightGlass) 14.dp else 18.dp,
                shadowColor = Color.Black.copy(alpha = if (isLightGlass) 0.14f else 0.34f),
                offsetY = if (isLightGlass) 5.dp else 7.dp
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
                            isLight = isLightGlass,
                            magnify = magnify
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
        blurRadius = 7.dp,
        refractStrength = 22f,
        tintOverride = if (isLightGlass) Color(0xFFFFFFFF).copy(alpha = 0.56f) else null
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
 * 1:1 iOS 26 Continuous Physical Morphing Bottom Chrome:
 * Single layout tree driven by continuous spring collapseT (0f = expanded, 1f = collapsed) —
 * NO crossfade swap!
 * - MiniPlayer physically glides DOWN & narrows into the center gap between the Tab Orb and Search Orb.
 * - 4-tab Liquid Glass capsule physically shrinks horizontally into the 54dp circular Active Tab Orb.
 * - Detached Search Orb stays anchored on the right edge, smoothly scaling 62dp -> 54dp.
 * - Participates in SharedTransitionLayout so MiniPlayer morphs directly into Full Now Playing.
 */
/**
 * 1:1 iOS 26 Scroll-Collapsed Floating Top Liquid Glass Header Pill (01:08–01:12):
 * Smoothly springs in at top-center once the user scrolls past the 34sp Large Title.
 */
@Composable
fun FloatingScrolledTitlePill(
    title: String,
    visible: Boolean,
    isLightGlass: Boolean,
    modifier: Modifier = Modifier
) {
    val ink = if (isLightGlass) Color(0xFF111114) else Color.White
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + scaleIn(
            initialScale = 0.86f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f)
        ),
        exit = fadeOut(tween(150)) + scaleOut(
            targetScale = 0.90f,
            animationSpec = tween(150)
        ),
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 8.dp)
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(999.dp),
            isLightGlass = isLightGlass,
            blurRadius = 8.dp,
            refractStrength = 20f
        ) {
            Text(
                text = title,
                color = ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp)
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MorphingAppleBottomChrome(
    state: AppleMusicState,
    isLightGlass: Boolean,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    var lastNonSearchTab by remember { mutableStateOf("library") }
    if (state.activeTab != "search") {
        lastNonSearchTab = state.activeTab
    }
    val activeTabObj = appleNavTabs.firstOrNull { it.id == lastNonSearchTab } ?: appleNavTabs.last()
    val searchActive = state.activeTab == "search"

    val collapseT by animateFloatAsState(
        targetValue = if (state.bottomChromeCollapsed && !searchActive) 1f else 0f,
        animationSpec = MotionTokens.tabBarSettleSpring(),
        label = "bottomChromeCollapseT"
    )
    val searchModeT by animateFloatAsState(
        targetValue = if (searchActive) 1f else 0f,
        animationSpec = MotionTokens.tabBarSettleSpring(),
        label = "bottomChromeSearchT"
    )
    val tabCollapseT = maxOf(collapseT, searchModeT)

    val expandedMiniH = LayoutTokens.MusicMiniPlayerHeight // 48dp
    val miniGap = LayoutTokens.MusicMiniPlayerGapAboveTab  // 8dp
    val expandedTabH = LayoutTokens.TabBarHeight           // 62dp
    val collapsedH = 54.dp
    val orbGap = LayoutTokens.GlassActionGap               // 10dp
    val totalHeight = expandedMiniH + miniGap + expandedTabH // 118dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                start = LayoutTokens.TabBarHorizontalInset,
                end = LayoutTokens.TabBarHorizontalInset,
                bottom = 10.dp
            )
            .height(totalHeight)
    ) {
        val fullW = maxWidth
        val baseSearchSize = lerp(LayoutTokens.PhotosDetachedSearchSize, collapsedH, collapseT)
        val expandedSearchBarW = (fullW - collapsedH - orbGap).coerceAtLeast(baseSearchSize)
        val searchW = lerp(baseSearchSize, expandedSearchBarW, searchModeT)
        val searchH = lerp(baseSearchSize, collapsedH, searchModeT)
        val searchX = fullW - searchW
        val searchY = totalHeight - searchH

        // 1. Tab Bar Capsule -> Circular Active Tab Orb (shrinks on scroll OR when Search expands!)
        val tabExpandedW = (fullW - LayoutTokens.PhotosDetachedSearchSize - orbGap).coerceAtLeast(collapsedH)
        val tabW = lerp(tabExpandedW, collapsedH, tabCollapseT)
        val tabH = lerp(expandedTabH, collapsedH, tabCollapseT)
        val tabY = totalHeight - tabH

        MorphingTabCapsule(
            activeTab = if (searchActive) lastNonSearchTab else state.activeTab,
            activeTabObj = activeTabObj,
            isLightGlass = isLightGlass,
            collapseT = tabCollapseT,
            onExpandFromCollapsed = {
                if (searchActive) {
                    state.activeTab = lastNonSearchTab
                }
                state.bottomChromeCollapsed = false
            },
            onSelectTab = { tabId ->
                state.activeAlbumId = null
                state.activeArtistId = null
                state.activeTab = tabId
            },
            modifier = Modifier
                .offset(x = 0.dp, y = tabY)
                .width(tabW)
                .height(tabH)
        )

        // 2. MiniPlayer Pill -> glides DOWN on scroll collapse; stays floating above Search bar in Search mode (06:42)
        val miniX = lerp(0.dp, collapsedH + orbGap, collapseT)
        val miniCollapsedW = (fullW - collapsedH * 2f - orbGap * 2f).coerceAtLeast(120.dp)
        val miniW = lerp(fullW, miniCollapsedW, collapseT)
        val miniH = lerp(expandedMiniH, collapsedH, collapseT)
        val miniY = lerp(0.dp, totalHeight - collapsedH, collapseT)

        AppleMiniPlayerPill(
            state = state,
            isLightGlass = isLightGlass,
            collapseT = collapseT,
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope,
            modifier = Modifier
                .offset(x = miniX, y = miniY)
                .width(miniW)
                .height(miniH)
        )

        // 3. Detached Search Orb -> physically morphs into Bottom Liquid Glass Search Input Bar (06:42–06:54)
        val inactiveInk = if (isLightGlass) Color(0xFF111114) else Color.White.copy(alpha = 0.88f)
        val searchFieldAlpha = ((searchModeT - 0.35f) / 0.65f).coerceIn(0f, 1f)
        LiquidGlassSurface(
            modifier = Modifier
                .offset(x = searchX, y = searchY)
                .width(searchW)
                .height(searchH)
                .then(
                    if (!searchActive) {
                        Modifier
                            .iosPressScale(0.90f)
                            .clickable {
                                state.activeAlbumId = null
                                state.activeArtistId = null
                                state.activeTab = "search"
                                state.bottomChromeCollapsed = false
                            }
                    } else Modifier
                ),
            shape = RoundedCornerShape(999.dp),
            isLightGlass = isLightGlass,
            specularBoost = searchActive,
            refractStrength = 22f
        ) {
            if (searchFieldAlpha < 0.05f) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = inactiveInk,
                        modifier = Modifier.size(lerp(24.dp, 22.dp, collapseT))
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = searchFieldAlpha }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = inactiveInk.copy(alpha = 0.72f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (state.searchQuery.isEmpty()) {
                            Text(
                                text = "Artists, Songs, Lyrics, and More",
                                color = inactiveInk.copy(alpha = 0.54f),
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = state.searchQuery,
                            onValueChange = { state.searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(color = inactiveInk, fontSize = 15.sp),
                            cursorBrush = SolidColor(AppleMusicCatalog.appleRed),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (state.searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear",
                            tint = inactiveInk.copy(alpha = 0.65f),
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { state.searchQuery = "" }
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Voice Search",
                            tint = inactiveInk.copy(alpha = 0.65f),
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { state.toastMessage = "Listening..." }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun AppleMiniPlayerPill(
    state: AppleMusicState,
    isLightGlass: Boolean,
    collapseT: Float,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier
) {
    val track = state.currentTrack
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val dragX = remember { Animatable(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var nextTapCount by remember { mutableIntStateOf(0) }
    val ink = if (isLightGlass) Color(0xFF111114) else Color.White

    val sharedContainerMod = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "np_container"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = { _, _ -> MotionTokens.nowPlayingSpring() },
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(32.dp))
            )
        }
    } else Modifier

    val sharedArtMod = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key = "np_artwork_${track.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = { _, _ -> MotionTokens.nowPlayingSpring() }
            )
        }
    } else Modifier

    LiquidGlassSurface(
        modifier = modifier
            .then(sharedContainerMod)
            .graphicsLayer {
                translationX = dragX.value * 0.42f
                translationY = dragY.coerceIn(-120f, 0f) * 0.38f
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
                            dragY < -42f -> {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                state.nowPlayingExpanded = true
                            }
                            dragX.value < -60f -> {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                nextTapCount++
                                state.nextTrack(1)
                            }
                            dragX.value > 60f -> {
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
                modifier = Modifier
                    .size(LayoutTokens.MusicMiniPlayerArtSize)
                    .then(sharedArtMod)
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
            val nextAlpha = (1f - collapseT * 2.2f).coerceIn(0f, 1f)
            if (nextAlpha > 0.02f) {
                IconButton(
                    onClick = {
                        nextTapCount++
                        state.nextTrack(1)
                    },
                    modifier = Modifier
                        .size(lerp(LayoutTokens.MusicMiniPlayerTransportSize, 0.dp, collapseT))
                        .graphicsLayer { alpha = nextAlpha; scaleX = nextAlpha; scaleY = nextAlpha }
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
private fun MorphingTabCapsule(
    activeTab: String,
    activeTabObj: AppleNavTab,
    isLightGlass: Boolean,
    collapseT: Float,
    onExpandFromCollapsed: () -> Unit,
    onSelectTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedIndex = appleNavTabs.indexOfFirst { it.id == activeTab }
    val inactiveInk = if (isLightGlass) Color(0xFF111114) else Color.White.copy(alpha = 0.84f)
    var pillDragging by remember { mutableStateOf(false) }
    var dragVelocity by remember { mutableFloatStateOf(0f) }

    LiquidGlassSurface(
        modifier = modifier.then(
            if (collapseT > 0.6f) Modifier.iosPressScale(0.90f).clickable(onClick = onExpandFromCollapsed)
            else Modifier
        ),
        shape = RoundedCornerShape(999.dp),
        isLightGlass = isLightGlass,
        specularBoost = pillDragging,
        refractStrength = 16f
    ) {
        val expandedAlpha = (1f - collapseT * 2.4f).coerceIn(0f, 1f)
        val collapsedAlpha = ((collapseT - 0.35f) / 0.65f).coerceIn(0f, 1f)

        // Collapsed single-tab icon centered inside the circular orb
        if (collapsedAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = collapsedAlpha
                        val s = 0.78f + 0.22f * collapsedAlpha
                        scaleX = s
                        scaleY = s
                    },
                contentAlignment = Alignment.Center
            ) {
                when (activeTabObj.id) {
                    "radio" -> IosRadioWavesIcon(tint = AppleMusicCatalog.appleRed, modifier = Modifier.size(22.dp))
                    "library" -> IosAlbumsStackIcon(tint = AppleMusicCatalog.appleRed, modifier = Modifier.size(21.dp))
                    else -> Icon(
                        imageVector = activeTabObj.icon,
                        contentDescription = activeTabObj.label,
                        tint = AppleMusicCatalog.appleRed,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Expanded 4-tab bar with velocity-stretched draggable Liquid Glass lens
        if (expandedAlpha > 0.01f) {
            val haptic = LocalHapticFeedback.current
            var pillWidthPx by remember { mutableFloatStateOf(1f) }
            var dragX by remember { mutableFloatStateOf(0f) }
            var lastHoveredIdx by remember { mutableIntStateOf(selectedIndex.coerceAtLeast(0)) }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = expandedAlpha }
                    .padding(4.dp)
                    .onSizeChanged { pillWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                    .pointerInput(appleNavTabs.size) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                pillDragging = true
                                dragVelocity = 0f
                                dragX = offset.x.coerceIn(0f, pillWidthPx)
                                val idx = ((dragX / pillWidthPx) * appleNavTabs.size).toInt().coerceIn(0, appleNavTabs.lastIndex)
                                lastHoveredIdx = idx
                                onSelectTab(appleNavTabs[idx].id)
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                dragVelocity = dragAmount
                                dragX = change.position.x.coerceIn(0f, pillWidthPx)
                                val idx = ((dragX / pillWidthPx) * appleNavTabs.size).toInt().coerceIn(0, appleNavTabs.lastIndex)
                                if (idx != lastHoveredIdx) {
                                    lastHoveredIdx = idx
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTab(appleNavTabs[idx].id)
                                }
                            },
                            onDragEnd = {
                                pillDragging = false
                                dragVelocity = 0f
                            },
                            onDragCancel = {
                                pillDragging = false
                                dragVelocity = 0f
                            }
                        )
                    }
            ) {
                val tabWidth = maxWidth / appleNavTabs.size
                val velStretch = (abs(dragVelocity) * 0.008f).coerceAtMost(0.18f)
                val lensScaleX by animateFloatAsState(
                    targetValue = if (pillDragging) 1.24f + velStretch else 1f,
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
                    label = "lensScaleX"
                )
                val lensScaleY by animateFloatAsState(
                    targetValue = if (pillDragging) (1.20f - velStretch * 0.35f).coerceAtLeast(1.06f) else 1f,
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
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
                    // _UILiquidLensView luminous refractive Liquid Glass capsule with convex magnification on drag
                    val lensShader = remember {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            runCatching { RuntimeShader(LiquidGlassShader.AGSL_SOURCE) }.getOrNull()
                        } else null
                    }
                    Box(
                        modifier = Modifier
                            .offset(x = capsuleOffset)
                            .width(tabWidth)
                            .height(LayoutTokens.TabLensHeight)
                            .align(Alignment.CenterStart)
                            .graphicsLayer {
                                scaleX = lensScaleX
                                scaleY = lensScaleY
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    lensShader != null &&
                                    size.width > 2f &&
                                    size.height > 2f
                                ) {
                                    renderEffect = LiquidGlassShader.createEffect(
                                        shader = lensShader,
                                        widthPx = size.width,
                                        heightPx = size.height,
                                        cornerRadiusPx = size.height * 0.5f,
                                        refractStrength = if (pillDragging) 30f else 18f,
                                        boost = if (pillDragging) 1f else 0.35f,
                                        isLight = isLightGlass,
                                        magnify = if (pillDragging) 1.18f else 1.03f
                                    )
                                }
                            }
                            .outerGlassShadow(
                                shape = LayoutTokens.TabLensShape,
                                elevation = if (pillDragging) 10.dp else 5.dp,
                                shadowColor = Color.Black.copy(alpha = if (isLightGlass) 0.10f else 0.26f),
                                offsetY = 2.dp
                            )
                            .clip(LayoutTokens.TabLensShape)
                            .background(
                                Brush.verticalGradient(
                                    if (isLightGlass) listOf(
                                        Color.White.copy(alpha = if (pillDragging) 0.84f else 0.74f),
                                        Color(0xFFF6F6FA).copy(alpha = if (pillDragging) 0.62f else 0.52f),
                                        Color.White.copy(alpha = if (pillDragging) 0.78f else 0.66f)
                                    ) else listOf(
                                        Color.White.copy(alpha = if (pillDragging) 0.34f else 0.24f),
                                        Color.White.copy(alpha = if (pillDragging) 0.16f else 0.11f),
                                        Color.White.copy(alpha = if (pillDragging) 0.28f else 0.18f)
                                    )
                                )
                            )
                            .border(
                                width = 0.9.dp,
                                brush = Brush.verticalGradient(
                                    if (isLightGlass) listOf(
                                        Color.White.copy(alpha = 0.98f),
                                        Color.White.copy(alpha = 0.55f),
                                        Color.Black.copy(alpha = 0.06f)
                                    ) else listOf(
                                        Color.White.copy(alpha = if (pillDragging) 0.85f else 0.58f),
                                        Color.White.copy(alpha = 0.18f)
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
                            targetValue = if (pillDragging && lastHoveredIdx == idx) 1.15f else if (active) 1.04f else 1f,
                            animationSpec = MotionTokens.glassPulseSpring(),
                            label = "tabIconScale"
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onSelectTab(tab.id) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            when (tab.id) {
                                "radio" -> IosRadioWavesIcon(
                                    tint = tint,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .graphicsLayer { scaleX = iconScale; scaleY = iconScale }
                                )
                                "library" -> IosAlbumsStackIcon(
                                    tint = tint,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .graphicsLayer { scaleX = iconScale; scaleY = iconScale }
                                )
                                else -> Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    tint = tint,
                                    modifier = Modifier
                                        .size(21.dp)
                                        .graphicsLayer { scaleX = iconScale; scaleY = iconScale }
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
    }
}

/**
 * 1:1 iOS 26 Anchored Morphing Liquid Glass Context Menu:
 * - Dynamically anchored to the exact tapped button's screen bounds (flips above/below & left/right automatically)
 * - Bouncy spring button-to-menu shape & scale morph from the exact anchor origin
 * - Distinct contextual menus per surface (LIBRARY, ALBUM, TRACK, ARTIST, NOW_PLAYING)
 * - Touch-only magnified 88dp Liquid Glass lens orb on quick actions (never permanently popped at rest!)
 */
private data class ContextQuickAction(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit
)

private data class ContextRowAction(
    val icon: ImageVector,
    val title: String,
    val subtitle: String? = null,
    val onClick: () -> Unit
)

@Composable
fun LiquidGlassContextMenuOverlay(
    state: AppleMusicState,
    isLightGlass: Boolean
) {
    val liveRequest = state.contextMenuRequest ?: when {
        state.contextMenuAlbum != null -> ContextMenuRequest(
            kind = ContextMenuKind.ALBUM,
            album = state.contextMenuAlbum
        )
        state.contextMenuTrack != null -> ContextMenuRequest(
            kind = ContextMenuKind.TRACK,
            track = state.contextMenuTrack
        )
        else -> null
    }
    val visible = liveRequest != null
    var cachedRequest by remember { mutableStateOf<ContextMenuRequest?>(null) }
    if (liveRequest != null) {
        cachedRequest = liveRequest
    }
    val req = liveRequest ?: cachedRequest

    val morphProgress = remember { Animatable(0f) }
    LaunchedEffect(visible) {
        if (visible) {
            morphProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.64f, stiffness = 360f)
            )
        } else {
            morphProgress.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.88f, stiffness = 480f)
            )
            cachedRequest = null
        }
    }

    if (req == null || (morphProgress.value <= 0.005f && !visible)) return

    val p = morphProgress.value.coerceAtLeast(0f)
    val ink = if (isLightGlass) Color(0xFF111114) else Color.White
    val density = LocalDensity.current
    val menuHaptic = LocalHapticFeedback.current

    val track = req.track
    val album = req.album
    val artist = req.artist
    val isFav = track?.let { state.favoriteTrackIds.contains(it.id) }
        ?: album?.trackIds?.firstOrNull()?.let { state.favoriteTrackIds.contains(it) }
        ?: false

    val quickActions: List<ContextQuickAction> = when (req.kind) {
        ContextMenuKind.LIBRARY -> emptyList()
        ContextMenuKind.ARTIST -> listOf(
            ContextQuickAction(
                icon = if (isFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                label = "Favorite"
            ) {
                state.toggleFavorite(state.currentTrackId)
                state.dismissContextMenu()
            },
            ContextQuickAction(Icons.Rounded.IosShare, "Share") {
                state.toastMessage = "Shared ${artist?.name ?: "Artist"}"
                state.dismissContextMenu()
            },
            ContextQuickAction(Icons.Rounded.Radio, "Station") {
                state.toastMessage = "Starting ${artist?.name ?: "Artist"} Station"
                state.dismissContextMenu()
            }
        )
        ContextMenuKind.NOW_PLAYING -> listOf(
            ContextQuickAction(
                icon = if (isFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                label = "Favorite"
            ) {
                state.toggleFavorite((track ?: state.currentTrack).id)
                state.dismissContextMenu()
            },
            ContextQuickAction(Icons.Rounded.IosShare, "Share") {
                state.toastMessage = "Share link copied"
                state.dismissContextMenu()
            },
            ContextQuickAction(Icons.Rounded.Lyrics, "Lyrics") {
                state.npSubView = NowPlayingSubView.LYRICS
                state.dismissContextMenu()
            }
        )
        ContextMenuKind.ALBUM, ContextMenuKind.TRACK -> listOf(
            ContextQuickAction(Icons.Rounded.AddCircle, "Add") {
                state.toastMessage = "Added to Library"
                state.dismissContextMenu()
            },
            ContextQuickAction(
                icon = if (isFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                label = "Favorite"
            ) {
                val tid = track?.id ?: album?.trackIds?.firstOrNull() ?: state.currentTrackId
                state.toggleFavorite(tid)
                state.dismissContextMenu()
            },
            ContextQuickAction(Icons.Rounded.IosShare, "Share") {
                state.toastMessage = "Share link copied"
                state.dismissContextMenu()
            }
        )
    }

    val rowActions: List<ContextRowAction> = when (req.kind) {
        ContextMenuKind.LIBRARY -> listOf(
            ContextRowAction(Icons.Rounded.Edit, "Edit Sections") {
                state.toastMessage = "Editing Library Sections"
                state.dismissContextMenu()
            },
            ContextRowAction(Icons.Rounded.Sort, "Sort by Recently Added") {
                state.toastMessage = "Sorted by Recently Added"
                state.dismissContextMenu()
            },
            ContextRowAction(Icons.Rounded.GridView, "View as Grid") {
                state.toastMessage = "Grid View Active"
                state.dismissContextMenu()
            },
            ContextRowAction(Icons.Rounded.Download, "Download Library") {
                state.toastMessage = "Downloading Library..."
                state.dismissContextMenu()
            },
            ContextRowAction(
                icon = if (state.darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                title = if (state.darkTheme) "Switch to Light Mode" else "Switch to Dark Mode"
            ) {
                state.darkTheme = !state.darkTheme
                state.dismissContextMenu()
            }
        )
        ContextMenuKind.ALBUM -> listOf(
            ContextRowAction(Icons.Rounded.PlaylistAdd, "Add to Playlist") {
                state.toastMessage = "Added ${album?.title ?: "Album"} to Playlist"
                state.dismissContextMenu()
            },
            ContextRowAction(Icons.Rounded.Download, "Download") {
                state.toastMessage = "Downloading ${album?.title ?: "Album"}"
                state.dismissContextMenu()
            },
            ContextRowAction(Icons.Rounded.PlaylistPlay, "Play Next") {
                val t = album?.trackIds?.firstOrNull()?.let { AppleMusicCatalog.trackById(it) } ?: state.currentTrack
                state.playNext(t)
                state.dismissContextMenu()
            },
            ContextRowAction(Icons.Rounded.QueueMusic, "Play Last", album?.title) {
                val t = album?.trackIds?.firstOrNull()?.let { AppleMusicCatalog.trackById(it) } ?: state.currentTrack
                state.playAfter(t)
                state.dismissContextMenu()
            },
            ContextRowAction(Icons.Rounded.Person, "Go to Artist", album?.artist) {
                state.activeArtistId = AppleMusicCatalog.artists.first().id
                state.dismissContextMenu()
            },
            ContextRowAction(Icons.Rounded.ThumbDownOffAlt, "Suggest Less") {
                state.toastMessage = "We'll suggest less like this"
                state.dismissContextMenu()
            }
        )
        ContextMenuKind.ARTIST -> listOf(
            ContextRowAction(Icons.Rounded.PlayArrow, "Play Top Songs") {
                state.playTrack(AppleMusicCatalog.tracks.first())
                state.dismissContextMenu()
            },
            ContextRowAction(Icons.Rounded.Shuffle, "Shuffle Artist") {
                state.shuffleEnabled = true
                state.playTrack(AppleMusicCatalog.tracks.random())
                state.dismissContextMenu()
            },
            ContextRowAction(Icons.Rounded.ConfirmationNumber, "View Concerts") {
                state.toastMessage = "No upcoming concerts nearby"
                state.dismissContextMenu()
            },
            ContextRowAction(Icons.Rounded.ThumbDownOffAlt, "Suggest Less") {
                state.toastMessage = "We'll suggest less like this"
                state.dismissContextMenu()
            }
        )
        ContextMenuKind.NOW_PLAYING -> {
            val t = track ?: state.currentTrack
            listOf(
                ContextRowAction(Icons.Rounded.PlaylistAdd, "Add to Playlist") {
                    state.toastMessage = "Added ${t.title} to Playlist"
                    state.dismissContextMenu()
                },
                ContextRowAction(Icons.Rounded.Album, "Go to Album", t.album) {
                    state.nowPlayingExpanded = false
                    state.activeAlbumId = AppleMusicCatalog.albums.firstOrNull { it.title == t.album }?.id ?: "a1"
                    state.dismissContextMenu()
                },
                ContextRowAction(Icons.Rounded.Person, "Go to Artist", t.artist) {
                    state.nowPlayingExpanded = false
                    state.activeArtistId = AppleMusicCatalog.artists.first().id
                    state.dismissContextMenu()
                },
                ContextRowAction(Icons.Rounded.Radio, "Create Station") {
                    state.toastMessage = "Created station from ${t.title}"
                    state.dismissContextMenu()
                },
                ContextRowAction(Icons.Rounded.GraphicEq, "Audio Quality", "Lossless · 24-bit/48 kHz ALAC") {
                    state.toastMessage = "Lossless Audio Enabled"
                    state.dismissContextMenu()
                }
            )
        }
        ContextMenuKind.TRACK -> {
            val t = track ?: state.currentTrack
            listOf(
                ContextRowAction(Icons.Rounded.PlaylistAdd, "Add to Playlist") {
                    state.toastMessage = "Added to Playlist"
                    state.dismissContextMenu()
                },
                ContextRowAction(Icons.Rounded.PlaylistPlay, "Play Next") {
                    state.playNext(t)
                    state.dismissContextMenu()
                },
                ContextRowAction(Icons.Rounded.QueueMusic, "Play After", t.album) {
                    state.playAfter(t)
                    state.dismissContextMenu()
                },
                ContextRowAction(Icons.Rounded.Radio, "Create Station") {
                    state.toastMessage = "Starting Station..."
                    state.dismissContextMenu()
                },
                ContextRowAction(Icons.Rounded.Album, "Go to Album", t.album) {
                    state.activeAlbumId = AppleMusicCatalog.albums.firstOrNull { it.title == t.album }?.id ?: "a1"
                    state.dismissContextMenu()
                },
                ContextRowAction(Icons.Rounded.ThumbDownOffAlt, "Suggest Less") {
                    state.toastMessage = "We'll suggest less like this"
                    state.dismissContextMenu()
                }
            )
        }
    }

    // Touch-only magnifying orb state — null at rest so NO giant circle is permanently stuck open!
    var activeQuickIdx by remember(req) { mutableStateOf<Int?>(null) }
    var lastOrbIdx by remember(req) { mutableIntStateOf(1) }
    if (activeQuickIdx != null) lastOrbIdx = activeQuickIdx!!
    val orbScale by animateFloatAsState(
        targetValue = if (activeQuickIdx != null) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "quickOrbScale"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = (if (isLightGlass) 0.06f else 0.34f) * p.coerceIn(0f, 1f)))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { state.dismissContextMenu() }
    ) {
        val screenW = with(density) { maxWidth.toPx() }
        val screenH = with(density) { maxHeight.toPx() }
        val menuWidthDp = 258.dp
        val menuWidthPx = with(density) { menuWidthDp.toPx() }
        val marginPx = with(density) { 14.dp.toPx() }
        val topSafePx = with(density) { 52.dp.toPx() }
        val bottomSafePx = with(density) { 42.dp.toPx() }

        val estHeightDp = (if (quickActions.isNotEmpty()) 84 else 8) + rowActions.size * 50 + 16
        val estHeightPx = with(density) { estHeightDp.dp.toPx() }

        val anchorX = req.anchorX ?: (screenW - marginPx - with(density) { 24.dp.toPx() })
        val anchorY = req.anchorY ?: (topSafePx + with(density) { 24.dp.toPx() })

        // Align menu right-to-anchor if tapped on right half, left-to-anchor if tapped on left half
        val rawX = if (anchorX > screenW * 0.45f) {
            anchorX - menuWidthPx + with(density) { 18.dp.toPx() }
        } else {
            anchorX - with(density) { 18.dp.toPx() }
        }
        val menuX = rawX.coerceIn(marginPx, (screenW - menuWidthPx - marginPx).coerceAtLeast(marginPx))

        // Open below anchor if in upper half, flip smoothly above anchor if in lower half
        val openAbove = anchorY > screenH * 0.54f
        val rawY = if (openAbove) {
            anchorY - estHeightPx - with(density) { 10.dp.toPx() }
        } else {
            anchorY + with(density) { 10.dp.toPx() }
        }
        val menuY = rawY.coerceIn(topSafePx, (screenH - estHeightPx - bottomSafePx).coerceAtLeast(topSafePx))

        // Exact TransformOrigin pointing at the tapped button for true button-to-menu spring morph
        val pivotX = ((anchorX - menuX) / menuWidthPx).coerceIn(0.08f, 0.92f)
        val pivotY = ((anchorY - menuY) / estHeightPx).coerceIn(0.04f, 0.96f)

        val morphScale = 0.18f + 0.82f * p
        val morphCorner = lerp(120.dp, 28.dp, p.coerceIn(0f, 1f))
        val contentAlpha = ((p - 0.12f) / 0.65f).coerceIn(0f, 1f)

        Box(
            modifier = Modifier
                .offset { IntOffset(menuX.roundToInt(), menuY.roundToInt()) }
                .width(menuWidthDp)
                .graphicsLayer {
                    scaleX = morphScale
                    scaleY = morphScale
                    alpha = p.coerceIn(0f, 1f)
                    transformOrigin = TransformOrigin(pivotX, pivotY)
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
        ) {
            // Main morphing Liquid Glass card
            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (quickActions.isNotEmpty()) 10.dp else 0.dp),
                shape = RoundedCornerShape(morphCorner),
                cornerRadiusHint = morphCorner,
                isLightGlass = isLightGlass,
                blurRadius = 11.dp,
                refractStrength = 26f,
                tintOverride = if (isLightGlass) Color(0xFFF6F6FA).copy(alpha = 0.62f)
                else Color(0xFF1A1A22).copy(alpha = 0.58f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = contentAlpha }
                ) {
                    if (quickActions.isNotEmpty()) {
                        var quickRowWidthPx by remember { mutableFloatStateOf(1f) }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(74.dp)
                                .padding(horizontal = 8.dp)
                                .onSizeChanged { quickRowWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                                .pointerInput(quickActions) {
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        var currentIdx = ((down.position.x / quickRowWidthPx) * quickActions.size)
                                            .toInt()
                                            .coerceIn(0, quickActions.lastIndex)
                                        activeQuickIdx = currentIdx
                                        menuHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)

                                        while (true) {
                                            val event = awaitPointerEvent()
                                            val change = event.changes.firstOrNull() ?: break
                                            if (!change.pressed) {
                                                // Finger released: trigger hovered quick action if still inside vertical band
                                                if (change.position.y in -40f..(size.height + 40f)) {
                                                    quickActions[currentIdx].onClick()
                                                }
                                                activeQuickIdx = null
                                                break
                                            }
                                            val nextIdx = ((change.position.x / quickRowWidthPx) * quickActions.size)
                                                .toInt()
                                                .coerceIn(0, quickActions.lastIndex)
                                            if (nextIdx != currentIdx) {
                                                currentIdx = nextIdx
                                                activeQuickIdx = nextIdx
                                                menuHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        }
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            quickActions.forEachIndexed { idx, qa ->
                                val isHiddenUnderOrb = activeQuickIdx == idx && orbScale > 0.35f
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .graphicsLayer { alpha = if (isHiddenUnderOrb) 0f else 1f },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(qa.icon, contentDescription = qa.label, tint = ink, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.height(4.dp))
                                    Text(qa.label, color = ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                        HorizontalDivider(color = ink.copy(alpha = 0.10f), thickness = 0.6.dp)
                    }

                    rowActions.forEachIndexed { idx, row ->
                        ContextMenuRow(
                            icon = row.icon,
                            title = row.title,
                            subtitle = row.subtitle,
                            ink = ink,
                            onClick = row.onClick
                        )
                        if (idx < rowActions.lastIndex) {
                            HorizontalDivider(color = ink.copy(alpha = 0.09f), thickness = 0.6.dp)
                        }
                    }
                }
            }

            // Touch-only inflated 88dp circular Liquid Glass magnifying orb (ONLY visible while pressing/dragging quick row)
            if (quickActions.isNotEmpty() && orbScale > 0.02f) {
                val safeIdx = lastOrbIdx.coerceIn(0, quickActions.lastIndex)
                val orbX by animateDpAsState(
                    targetValue = when (safeIdx) {
                        0 -> 8.dp
                        1 -> (menuWidthDp - 88.dp) / 2f
                        else -> menuWidthDp - 96.dp
                    },
                    animationSpec = MotionTokens.tabBarTrackingSpring(),
                    label = "quickOrbX"
                )
                val qa = quickActions[safeIdx]
                LiquidGlassSurface(
                    modifier = Modifier
                        .offset(x = orbX, y = 0.dp)
                        .size(88.dp)
                        .graphicsLayer {
                            scaleX = 0.55f + 0.45f * orbScale
                            scaleY = 0.55f + 0.45f * orbScale
                            alpha = orbScale.coerceIn(0f, 1f)
                        },
                    shape = CircleShape,
                    isLightGlass = isLightGlass,
                    blurRadius = 6.dp,
                    specularBoost = true,
                    refractStrength = 30f,
                    magnify = 1.14f,
                    tintOverride = if (isLightGlass) Color(0xFFFFFFFF).copy(alpha = 0.72f)
                    else Color(0xFF282834).copy(alpha = 0.68f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(qa.icon, contentDescription = qa.label, tint = ink, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(4.dp))
                        Text(qa.label, color = ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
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
            .iosPressScale(0.97f)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = ink,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                text = title,
                color = ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = (-0.2).sp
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
