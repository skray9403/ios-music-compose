package com.skray9403.iosmusic.ui

import com.skray9403.iosmusic.ui.theme.MotionTokens
import com.skray9403.iosmusic.ui.theme.LayoutTokens
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.ThumbDownOffAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skray9403.iosmusic.data.AppMode
import com.skray9403.iosmusic.data.DummyCatalog
import com.skray9403.iosmusic.data.DummyTrack
import com.skray9403.iosmusic.data.MusicPlayerState
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun SwipeableTrackRow(
    track: DummyTrack,
    appMode: AppMode,
    isCurrent: Boolean,
    isLiked: Boolean,
    accentColor: Color,
    onPlay: () -> Unit,
    onQueueNext: () -> Unit,
    onQueueLater: () -> Unit,
    onToggleLike: () -> Unit,
    onMoreClick: (Float) -> Unit,
    trackNumber: Int? = null,
    transparentBackdrop: Boolean = false,
    showArtwork: Boolean = true,
    inkColor: Color = Color.White,
    surfaceColor: Color = Color(0xFF0E0E12),
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val offsetX = remember { Animatable(0f) }
    var moreAnchorY by remember { mutableFloatStateOf(380f) }

    val maxRight = 240f
    val maxLeft = if (appMode == AppMode.APPLE_MUSIC) -200f else 0f

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (transparentBackdrop) 0.dp else 12.dp, vertical = if (transparentBackdrop) 0.dp else 2.dp)
                .clip(if (transparentBackdrop) RoundedCornerShape(0.dp) else RoundedCornerShape(12.dp))
        ) {
            if (offsetX.value > 8f) {
                val isDeep = offsetX.value > 150f && appMode == AppMode.APPLE_MUSIC
                val bg = when {
                    appMode == AppMode.SPOTIFY -> Color(0xFF1ED760)
                    isDeep -> Color(0xFFFF9F0A)
                    else -> Color(0xFF5E5CE6)
                }
                val label = when {
                    appMode == AppMode.SPOTIFY -> "Add to Queue"
                    isDeep -> "Play Next"
                    else -> "Play After"
                }
                Row(
                    modifier = Modifier
                        .matchParentSize()
                        .background(bg)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QueueMusic,
                        contentDescription = label,
                        tint = if (appMode == AppMode.SPOTIFY) Color.Black else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = label,
                        color = if (appMode == AppMode.SPOTIFY) Color.Black else Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            } else if (offsetX.value < -8f && appMode == AppMode.APPLE_MUSIC) {
                Row(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color(0xFFFA243C))
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = if (isLiked) "Unfavorite" else "Favorite",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.StarBorder else Icons.Rounded.Star,
                        contentDescription = "Favorite",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            val rowBg = when {
                transparentBackdrop -> if (isCurrent) inkColor.copy(alpha = 0.12f) else Color.Transparent
                isCurrent -> inkColor.copy(alpha = 0.08f)
                else -> surfaceColor
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                    .background(rowBg)
                    .iosPressScale(0.988f)
                    .pointerInput(track.id, appMode) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { _, dragAmount ->
                                scope.launch {
                                    val next = (offsetX.value + dragAmount).coerceIn(maxLeft, maxRight)
                                    offsetX.snapTo(next)
                                }
                            },
                            onDragEnd = {
                                val finalX = offsetX.value
                                if (finalX > 110f) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (appMode == AppMode.SPOTIFY || finalX > 150f) {
                                        onQueueNext()
                                    } else {
                                        onQueueLater()
                                    }
                                } else if (finalX < -100f && appMode == AppMode.APPLE_MUSIC) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onToggleLike()
                                }
                                scope.launch {
                                    offsetX.animateTo(0f, MotionTokens.layoutSpring())
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    offsetX.animateTo(0f, MotionTokens.layoutSpring())
                                }
                            }
                        )
                    }
                    .clickable { onPlay() }
                    .padding(horizontal = if (transparentBackdrop) 18.dp else 10.dp, vertical = if (transparentBackdrop) 11.dp else 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (trackNumber != null) {
                    Text(
                        text = "$trackNumber",
                        color = if (isCurrent) inkColor else inkColor.copy(alpha = 0.65f),
                        fontSize = 15.sp,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.width(26.dp)
                    )
                }
                if (showArtwork) {
                    val artRadius = if (appMode == AppMode.APPLE_MUSIC) 8.dp else 4.dp
                    Box(modifier = Modifier.size(48.dp)) {
                        ProceduralAlbumArt(
                            seed = track.seed,
                            primary = track.primaryColor,
                            secondary = track.secondaryColor,
                            accent = track.accentColor,
                            cornerRadius = artRadius,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isCurrent && appMode == AppMode.APPLE_MUSIC) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(artRadius))
                                    .background(Color.Black.copy(alpha = 0.42f)),
                                contentAlignment = Alignment.Center
                            ) {
                                IosBouncyBarsGlyph(
                                    isPlaying = true,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = track.title,
                            color = if (isCurrent && !transparentBackdrop) accentColor
                            else if (isCurrent && appMode == AppMode.SPOTIFY) Color(0xFF1ED760)
                            else inkColor,
                            fontSize = 15.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (track.explicit) {
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(inkColor.copy(alpha = 0.18f))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("E", color = inkColor.copy(alpha = 0.88f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    if (!transparentBackdrop || appMode == AppMode.SPOTIFY) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (transparentBackdrop) track.artist else "${track.artist} · ${track.album}",
                            color = inkColor.copy(alpha = 0.64f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (isLiked && !transparentBackdrop) {
                    Icon(
                        imageVector = if (appMode == AppMode.APPLE_MUSIC) Icons.Rounded.Star else Icons.Rounded.Favorite,
                        contentDescription = "Liked",
                        tint = accentColor,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(16.dp)
                    )
                }
                IconButton(
                    onClick = { onMoreClick(moreAnchorY) },
                    modifier = Modifier
                        .size(34.dp)
                        .onGloballyPositioned { coords ->
                            moreAnchorY = coords.positionInRoot().y
                        }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = "More",
                        tint = inkColor.copy(alpha = 0.78f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        if (transparentBackdrop && appMode == AppMode.APPLE_MUSIC) {
            HorizontalDivider(
                color = inkColor.copy(alpha = 0.14f),
                thickness = 0.6.dp,
                modifier = Modifier.padding(start = 44.dp, end = 18.dp)
            )
        }
    }
}

@Composable
fun SwipeableMiniPlayer(
    state: MusicPlayerState,
    onExpand: () -> Unit,
    compactPill: Boolean = false,
    isLightGlass: Boolean = false,
    adaptiveColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val track = state.currentTrack
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val dragX = remember { Animatable(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }

    val progress = (state.progressSec / track.durationSec.coerceAtLeast(1)).coerceIn(0f, 1f)
    val isApple = state.appMode == AppMode.APPLE_MUSIC

    val shape = when {
        compactPill -> RoundedCornerShape(999.dp)
        isApple -> RoundedCornerShape(999.dp)
        else -> RoundedCornerShape(10.dp)
    }
    val ink = if (isApple && isLightGlass) Color(0xFF111114) else Color.White

    val interactiveMod = modifier
        .graphicsLayer {
            translationX = dragX.value * 0.45f
            translationY = (dragY.coerceIn(-120f, 0f)) * 0.35f
        }
        .iosPressScale(0.98f)
        .pointerInput(track.id) {
            detectDragGestures(
                onDrag = { _, dragAmount ->
                    if (abs(dragAmount.x) > abs(dragAmount.y) && abs(dragY) < 20f) {
                        scope.launch {
                            dragX.snapTo((dragX.value + dragAmount.x).coerceIn(-180f, 180f))
                        }
                    } else if (dragAmount.y < 0f || dragY < 0f) {
                        dragY = (dragY + dragAmount.y).coerceIn(-180f, 0f)
                    }
                },
                onDragEnd = {
                    if (dragY < -55f) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onExpand()
                    } else if (dragX.value < -70f) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        state.nextTrack(1)
                    } else if (dragX.value > 70f) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        state.nextTrack(-1)
                    }
                    dragY = 0f
                    scope.launch {
                        dragX.animateTo(0f, MotionTokens.layoutSpring())
                    }
                },
                onDragCancel = {
                    dragY = 0f
                    scope.launch {
                        dragX.animateTo(0f, MotionTokens.buttonSnapSpring())
                    }
                }
            )
        }
        .clickable { onExpand() }

    val container: @Composable (@Composable () -> Unit) -> Unit = { inner ->
        if (isApple) {
            LiquidGlassSurface(
                modifier = interactiveMod.height(LayoutTokens.MusicMiniPlayerHeight),
                shape = shape,
                tint = Color(0xFF1C1C22).copy(alpha = 0.34f),
                adaptiveColor = adaptiveColor ?: track.secondaryColor,
                isLightGlass = isLightGlass,
                refractStrength = 14f
            ) { inner() }
        } else {
            Box(
                modifier = interactiveMod
                    .clip(shape)
                    .background(track.miniTint)
                    .border(1.dp, Color.White.copy(alpha = 0.10f), shape)
            ) { inner() }
        }
    }

    container {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .let { if (isApple) it.height(LayoutTokens.MusicMiniPlayerHeight) else it }
                    .padding(
                        horizontal = if (isApple) 12.dp else 10.dp,
                        vertical = if (isApple) 0.dp else 8.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val miniArtSize = if (isApple) LayoutTokens.MusicMiniPlayerArtSize else 42.dp
                ProceduralAlbumArt(
                    seed = track.seed,
                    primary = track.primaryColor,
                    secondary = track.secondaryColor,
                    accent = track.accentColor,
                    cornerRadius = if (isApple) 6.dp else 6.dp,
                    modifier = Modifier.size(miniArtSize)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        color = ink,
                        fontSize = if (isApple) LayoutTokens.MiniPlayerTitleSize else 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        color = ink.copy(alpha = 0.66f),
                        fontSize = if (compactPill) 11.sp else LayoutTokens.TimeLabelSize,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isApple) {
                    var miniNextTap by remember { mutableIntStateOf(0) }
                    IconButton(
                        onClick = { state.isPlaying = !state.isPlaying },
                        modifier = Modifier.size(LayoutTokens.MusicMiniPlayerTransportSize).iosPressScale(0.86f)
                    ) {
                        IosPlayPauseGlyph(
                            isPlaying = state.isPlaying,
                            tint = ink,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    if (!compactPill) {
                        IconButton(
                            onClick = {
                                miniNextTap++
                                state.nextTrack(1)
                            },
                            modifier = Modifier.size(LayoutTokens.MusicMiniPlayerTransportSize).iosPressScale(0.86f)
                        ) {
                            IosSkipGlyph(
                                forward = true,
                                triggerKey = miniNextTap,
                                tint = ink,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                } else {
                    IconButton(onClick = { }, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Devices,
                            contentDescription = "Connect",
                            tint = Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { state.isPlaying = !state.isPlaying },
                        modifier = Modifier.size(36.dp).iosPressScale(0.86f)
                    ) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
            if (!isApple) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .background(Color.White)
                    )
                }
            }
        }
    }
}

private data class NavTabItem(val id: String, val label: String, val icon: ImageVector)

@Composable
fun AppleCollapsedBottomChrome(
    state: MusicPlayerState,
    accentColor: Color,
    adaptiveColor: Color = state.currentTrack.secondaryColor,
    isLightGlass: Boolean = false,
    onExpandNowPlaying: () -> Unit,
    onTapTabOrb: () -> Unit,
    onTapSearchOrb: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeIcon = when (state.activeTab) {
        "new" -> Icons.Rounded.GridView
        "radio" -> Icons.Rounded.Radio
        "library" -> Icons.Rounded.LibraryMusic
        else -> Icons.Rounded.Home
    }
    val ink = if (isLightGlass) Color(0xFF111114) else Color.White
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LiquidGlassSurface(
            modifier = Modifier
                .size(52.dp)
                .iosPressScale(0.88f)
                .clickable { onTapTabOrb() },
            shape = CircleShape,
            tint = Color(0xFF1A1A22).copy(alpha = 0.78f),
            adaptiveColor = adaptiveColor,
            isLightGlass = isLightGlass
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(activeIcon, contentDescription = "Tabs", tint = ink, modifier = Modifier.size(22.dp))
            }
        }

        SwipeableMiniPlayer(
            state = state,
            onExpand = onExpandNowPlaying,
            compactPill = true,
            isLightGlass = isLightGlass,
            adaptiveColor = adaptiveColor,
            modifier = Modifier.weight(1f)
        )

        LiquidGlassSurface(
            modifier = Modifier
                .size(52.dp)
                .iosPressScale(0.88f)
                .clickable { onTapSearchOrb() },
            shape = CircleShape,
            tint = if (state.activeTab == "search") accentColor.copy(alpha = 0.3f) else Color(0xFF1A1A22).copy(alpha = 0.78f),
            adaptiveColor = adaptiveColor,
            isLightGlass = isLightGlass
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Search, contentDescription = "Search", tint = ink, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
fun AppleLiquidGlassBottomBar(
    activeTab: String,
    accentColor: Color,
    adaptiveColor: Color? = null,
    isLightGlass: Boolean = false,
    onSelectTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        NavTabItem("home", "Home", Icons.Rounded.Home),
        NavTabItem("new", "New", Icons.Rounded.GridView),
        NavTabItem("radio", "Radio", Icons.Rounded.Radio),
        NavTabItem("library", "Library", Icons.Rounded.LibraryMusic)
    )
    val selectedIndex = tabs.indexOfFirst { it.id == activeTab }
    val searchActive = activeTab == "search"
    val inactiveInk = if (isLightGlass) Color(0xFF111114).copy(alpha = 0.72f) else Color.White.copy(alpha = 0.72f)

    var pillDragging by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = LayoutTokens.TabBarHorizontalInset, end = LayoutTokens.TabBarHorizontalInset, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LayoutTokens.GlassActionGap)
    ) {
        LiquidGlassSurface(
            modifier = Modifier
                .weight(1f)
                .height(LayoutTokens.TabBarHeight),
            shape = RoundedCornerShape(999.dp),
            tint = Color(0xFF1A1A22).copy(alpha = 0.36f),
            adaptiveColor = adaptiveColor,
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
                    .pointerInput(tabs.size) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                pillDragging = true
                                dragX = offset.x.coerceIn(0f, pillWidthPx)
                                val idx = ((dragX / pillWidthPx) * tabs.size).toInt().coerceIn(0, tabs.lastIndex)
                                lastHoveredIdx = idx
                                onSelectTab(tabs[idx].id)
                            },
                            onHorizontalDrag = { change, _ ->
                                dragX = change.position.x.coerceIn(0f, pillWidthPx)
                                val idx = ((dragX / pillWidthPx) * tabs.size).toInt().coerceIn(0, tabs.lastIndex)
                                if (idx != lastHoveredIdx) {
                                    lastHoveredIdx = idx
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTab(tabs[idx].id)
                                }
                            },
                            onDragEnd = { pillDragging = false },
                            onDragCancel = { pillDragging = false }
                        )
                    }
            ) {
                val tabWidth = maxWidth / tabs.size
                // SwiftUI.GlassContainerPTDomain asymmetric scale-pulse during drag
                val lensScaleX by animateFloatAsState(
                    targetValue = if (pillDragging) 1.12f else 1f,
                    animationSpec = MotionTokens.glassPulseSpring(),
                    label = "lensScaleX"
                )
                val lensScaleY by animateFloatAsState(
                    targetValue = if (pillDragging) 1.07f else 1f,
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
                        label = "appleGlassCapsule"
                    )
                    // _UILiquidLensView (ClearGlassView): refractive caustic lens pill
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
                                        Color.White.copy(alpha = if (pillDragging) 0.72f else 0.52f),
                                        Color.Black.copy(alpha = if (pillDragging) 0.08f else 0.05f),
                                        Color.White.copy(alpha = 0.30f)
                                    ) else listOf(
                                        Color.White.copy(alpha = if (pillDragging) 0.34f else 0.22f),
                                        Color.White.copy(alpha = if (pillDragging) 0.14f else 0.10f),
                                        Color.White.copy(alpha = if (pillDragging) 0.24f else 0.15f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    if (isLightGlass) listOf(
                                        Color.White.copy(alpha = 0.96f),
                                        Color.Black.copy(alpha = 0.10f)
                                    ) else listOf(
                                        Color.White.copy(alpha = if (pillDragging) 0.76f else 0.52f),
                                        Color.White.copy(alpha = 0.14f),
                                        Color.White.copy(alpha = 0.34f)
                                    )
                                ),
                                shape = LayoutTokens.TabLensShape
                            )
                    )
                }

                Row(modifier = Modifier.fillMaxSize()) {
                    tabs.forEachIndexed { idx, tab ->
                        val active = tab.id == activeTab
                        val tint by animateColorAsState(
                            targetValue = if (active) accentColor else inactiveInk,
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
                            Icon(
                                tab.icon,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier
                                    .size(21.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                            Spacer(Modifier.height(1.dp))
                            Text(tab.label, color = tint, fontSize = LayoutTokens.TabLabelSize, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        LiquidGlassSurface(
            modifier = Modifier
                .size(LayoutTokens.PhotosDetachedSearchSize)
                .iosPressScale(0.9f)
                .clickable { onSelectTab("search") },
            shape = CircleShape,
            tint = if (searchActive) accentColor.copy(alpha = 0.3f) else Color(0xFF1A1A22).copy(alpha = 0.80f),
            adaptiveColor = adaptiveColor,
            isLightGlass = isLightGlass
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = if (searchActive) accentColor else if (isLightGlass) Color(0xFF111114) else Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun SpotifyBottomBar(
    activeTab: String,
    onSelectTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        NavTabItem("home", "Home", Icons.Rounded.Home),
        NavTabItem("search", "Search", Icons.Rounded.Search),
        NavTabItem("library", "Your Library", Icons.Rounded.LibraryMusic),
        NavTabItem("create", "Create", Icons.Rounded.Add)
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0A0D).copy(alpha = 0.9f), Color(0xFF0A0A0D))
                )
            )
            .navigationBarsPadding()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        tabs.forEach { tab ->
            val active = tab.id == activeTab
            val tint = if (active) Color.White else Color.White.copy(alpha = 0.56f)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .iosPressScale(0.92f)
                    .clickable { onSelectTab(tab.id) }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(tab.icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(23.dp))
                Spacer(Modifier.height(2.dp))
                Text(tab.label, color = tint, fontSize = 10.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
    }
}

@Composable
fun AppleAdaptiveSidebar(
    activeTab: String,
    accentColor: Color,
    isDarkMode: Boolean,
    onSelectTab: (String) -> Unit,
    onOpenPlaylist: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        NavTabItem("search", "Search", Icons.Rounded.Search),
        NavTabItem("home", "Home", Icons.Rounded.Home),
        NavTabItem("new", "New", Icons.Rounded.GridView),
        NavTabItem("radio", "Radio", Icons.Rounded.Radio),
        NavTabItem("library", "Library", Icons.Rounded.LibraryMusic)
    )
    val bg = if (isDarkMode) Color(0xFF14141A).copy(alpha = 0.94f) else Color(0xFFF4F4F8)
    val ink = if (isDarkMode) Color.White else Color(0xFF111114)

    Column(
        modifier = modifier
            .width(228.dp)
            .fillMaxHeight()
            .background(bg)
            .border(width = 1.dp, color = ink.copy(alpha = 0.08f))
            .padding(horizontal = 12.dp, vertical = 18.dp)
    ) {
        Text(
            text = "Apple Music",
            color = ink,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
        Spacer(Modifier.height(8.dp))
        items.forEach { item ->
            val active = item.id == activeTab
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (active) ink.copy(alpha = 0.12f) else Color.Transparent)
                    .iosPressScale(0.97f)
                    .clickable { onSelectTab(item.id) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = if (active) accentColor else ink.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = item.label,
                    color = if (active) ink else ink.copy(alpha = 0.78f),
                    fontSize = 14.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                )
            }
            Spacer(Modifier.height(2.dp))
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = "PLAYLISTS",
            color = ink.copy(alpha = 0.45f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
        DummyCatalog.playlists.forEach { pl ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenPlaylist(pl.id) }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProceduralAlbumArt(
                    seed = pl.seed,
                    primary = pl.primaryColor,
                    secondary = pl.secondaryColor,
                    accent = pl.accentColor,
                    cornerRadius = 6.dp,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = pl.title,
                    color = ink.copy(alpha = 0.84f),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AppleLiquidGlassContextMenu(
    track: DummyTrack?,
    isLiked: Boolean,
    accentColor: Color,
    anchorYPx: Float,
    adaptiveColor: Color? = null,
    onDismiss: () -> Unit,
    onQueueNext: (DummyTrack) -> Unit,
    onQueueLater: (DummyTrack) -> Unit,
    onToggleLike: (DummyTrack) -> Unit,
    onOpenNowPlaying: (DummyTrack) -> Unit
) {
    // 1:1 iOS 27 dynamically anchored Liquid Glass morphing context menu (oh7AUmTWyAI & wl9O5FjcPV4)
    val density = LocalDensity.current
    AnimatedVisibility(
        visible = track != null,
        enter = fadeIn() + scaleIn(
            initialScale = 0.45f,
            transformOrigin = TransformOrigin(0.92f, 0.2f),
            animationSpec = MotionTokens.glassBackdropSpring()
        ),
        exit = fadeOut() + scaleOut(
            targetScale = 0.55f,
            transformOrigin = TransformOrigin(0.92f, 0.2f),
            animationSpec = MotionTokens.nowPlayingSpring()
        )
    ) {
        if (track != null) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.14f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onDismiss() }
            ) {
                val anchorDp = with(density) { anchorYPx.toDp() }
                val maxTop = (maxHeight - 440.dp).coerceAtLeast(88.dp)
                val clampedTop = (anchorDp - 48.dp).coerceIn(88.dp, maxTop)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = clampedTop, end = 16.dp),
                    contentAlignment = Alignment.TopEnd
                ) {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(26.dp),
                        tint = Color(0xFF232028).copy(alpha = 0.66f),
                        adaptiveColor = adaptiveColor ?: track.secondaryColor,
                        modifier = Modifier
                            .width(248.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { }
                    ) {
                        Column(modifier = Modifier.padding(vertical = 10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                GlassQuickOrb(Icons.Rounded.Add, "Add", Color.White) {
                                    onQueueLater(track)
                                    onDismiss()
                                }
                                GlassQuickOrb(
                                    icon = if (isLiked) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    label = "Favorite",
                                    tint = if (isLiked) accentColor else Color.White
                                ) {
                                    onToggleLike(track)
                                    onDismiss()
                                }
                                GlassQuickOrb(Icons.Rounded.Share, "Share", Color.White) {
                                    onDismiss()
                                }
                            }

                            HorizontalDivider(
                                color = Color.White.copy(alpha = 0.16f),
                                thickness = 0.6.dp,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )

                            GlassMenuRow(Icons.Rounded.PlaylistAdd, "Add to Playlist") { onDismiss() }
                            GlassMenuRow(Icons.Rounded.QueueMusic, "Play Next") {
                                onQueueNext(track)
                                onDismiss()
                            }
                            GlassMenuRow(Icons.Rounded.PlaylistAdd, "Play After") {
                                onQueueLater(track)
                                onDismiss()
                            }
                            GlassMenuRow(Icons.Rounded.Radio, "Create Station") { onDismiss() }

                            HorizontalDivider(
                                color = Color.White.copy(alpha = 0.16f),
                                thickness = 0.6.dp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )

                            GlassMenuRow(Icons.Rounded.Album, "Go to Album", subtitle = track.album) {
                                onOpenNowPlaying(track)
                                onDismiss()
                            }
                            GlassMenuRow(Icons.Rounded.Info, "View Credits") { onDismiss() }
                            GlassMenuRow(Icons.Rounded.ThumbDownOffAlt, "Suggest Less") { onDismiss() }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassQuickOrb(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.10f))
            .iosPressScale(0.88f)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
        Spacer(Modifier.height(3.dp))
        Text(label, color = Color.White.copy(alpha = 0.92f), fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun GlassMenuRow(
    icon: ImageVector,
    label: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .iosPressScale(0.97f)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = Color.White.copy(alpha = 0.92f), modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Text(subtitle, color = Color.White.copy(alpha = 0.56f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackActionsBottomSheet(
    track: DummyTrack,
    appMode: AppMode,
    isLiked: Boolean,
    accentColor: Color,
    onDismiss: () -> Unit,
    onQueueNext: () -> Unit,
    onQueueLater: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenNowPlaying: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF1A1A20),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProceduralAlbumArt(
                    seed = track.seed,
                    primary = track.primaryColor,
                    secondary = track.secondaryColor,
                    accent = track.accentColor,
                    cornerRadius = 10.dp,
                    modifier = Modifier.size(54.dp)
                )
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(track.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("${track.artist} · ${track.album}", color = Color.White.copy(alpha = 0.65f), fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            SheetActionRow(Icons.Rounded.QueueMusic, "Add to Queue", Color.White) {
                onQueueNext()
                onDismiss()
            }
            SheetActionRow(
                if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.StarBorder,
                if (isLiked) "Remove from Liked Songs" else "Save to Liked Songs",
                if (isLiked) accentColor else Color.White
            ) {
                onToggleLike()
                onDismiss()
            }
            SheetActionRow(Icons.Rounded.PlayArrow, "Open Now Playing", accentColor) {
                onOpenNowPlaying()
                onDismiss()
            }
        }
    }
}

@Composable
private fun SheetActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}
