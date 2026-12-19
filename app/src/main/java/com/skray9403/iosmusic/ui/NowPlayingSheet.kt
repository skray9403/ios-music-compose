package com.skray9403.iosmusic.ui

import androidx.compose.ui.draw.shadow
import androidx.compose.runtime.mutableIntStateOf
import com.skray9403.iosmusic.ui.theme.MotionTokens
import com.skray9403.iosmusic.ui.theme.LayoutTokens
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skray9403.iosmusic.data.AppMode
import com.skray9403.iosmusic.data.DummyCatalog
import com.skray9403.iosmusic.data.MusicPlayerState
import com.skray9403.iosmusic.data.NowPlayingSubView
import com.skray9403.iosmusic.data.formatTime
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun NowPlayingOverlay(
    state: MusicPlayerState,
    isLandscapeOrTablet: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val dragOffsetY = remember { Animatable(0f) }

    val progressDismiss = (dragOffsetY.value / 700f).coerceIn(0f, 1f)
    val cornerRadius = (progressDismiss * 36f).dp
    val scale = 1f - progressDismiss * 0.06f

    Box(
        modifier = modifier
            .fillMaxSize()
            .offset { IntOffset(0, dragOffsetY.value.roundToInt().coerceAtLeast(0)) }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius))
            .background(Color(0xFF0A0A0E))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        val next = (dragOffsetY.value + dragAmount).coerceAtLeast(0f)
                        scope.launch { dragOffsetY.snapTo(next) }
                    },
                    onDragEnd = {
                        if (dragOffsetY.value > 180f) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onDismiss()
                            scope.launch { dragOffsetY.snapTo(0f) }
                        } else {
                            scope.launch {
                                dragOffsetY.animateTo(
                                    0f,
                                    MotionTokens.nowPlayingSpring()
                                )
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            dragOffsetY.animateTo(0f, MotionTokens.glassBackdropSpring())
                        }
                    }
                )
            }
    ) {
        val npHazeState = remember { HazeState() }
        CompositionLocalProvider(LocalHazeState provides npHazeState) {
            Box(modifier = Modifier.fillMaxSize().hazeSource(npHazeState)) {
                if (state.appMode == AppMode.APPLE_MUSIC) {
                    if (isLandscapeOrTablet) {
                        AppleMusicLandscapeBlendedNowPlaying(state = state, onDismiss = onDismiss)
                    } else {
                        AppleMusicPhoneNowPlaying(state = state, onDismiss = onDismiss)
                    }
                } else {
                    SpotifyNowPlayingPanel(
                        state = state,
                        isSidePane = false,
                        onDismiss = onDismiss
                    )
                }
            }
            if (state.appMode == AppMode.APPLE_MUSIC) {
                AppleAirPlayGlassPopover(state = state)
            }
        }
    }
}

@Composable
private fun AppleMusicPhoneNowPlaying(
    state: MusicPlayerState,
    onDismiss: () -> Unit
) {
    val track = state.currentTrack
    val showFullArt = state.npSubView == NowPlayingSubView.ARTWORK && state.appleFullArt

    val infiniteTransition = rememberInfiniteTransition(label = "appleArtBreath")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (state.isPlaying) 1.055f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathScale"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        DriftingColorMeshBackground(
            primary = track.primaryColor,
            secondary = track.secondaryColor,
            accent = track.accentColor,
            isPlaying = state.isPlaying,
            seed = track.seed
        )

        if (showFullArt) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.74f)
            ) {
                ProceduralAlbumArt(
                    seed = track.seed,
                    primary = track.primaryColor,
                    secondary = track.secondaryColor,
                    accent = track.accentColor,
                    cornerRadius = 0.dp,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = breathScale
                            scaleY = breathScale
                        }
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.22f),
                                0.46f to Color.Transparent,
                                0.74f to track.primaryColor.copy(alpha = 0.76f),
                                1.0f to track.primaryColor.copy(alpha = 0.99f)
                            )
                        )
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.55f to Color.Transparent,
                            0.74f to Color.Black.copy(alpha = 0.52f),
                            1.0f to Color.Black.copy(alpha = 0.84f)
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 10.dp)
                    .width(36.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.40f))
                    .clickable { onDismiss() }
            )

            when (state.npSubView) {
                NowPlayingSubView.ARTWORK -> {
                    if (showFullArt) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        Spacer(Modifier.height(14.dp))
                        val artScale by animateFloatAsState(
                            targetValue = if (state.isPlaying) 1f else LayoutTokens.MusicNowPlayingPausedScale,
                            animationSpec = MotionTokens.nowPlayingSpring(),
                            label = "squareArtScale"
                        )
                        val artElevation by animateDpAsState(
                            targetValue = if (state.isPlaying) 28.dp else 8.dp,
                            animationSpec = MotionTokens.nowPlayingSpring(),
                            label = "squareArtElevation"
                        )
                        // 07_NowPlaying.json: 24dp artwork inset (342dp playing -> 250dp paused)
                        SwipeableArtContainer(
                            onSwipeNext = { state.nextTrack(1) },
                            onSwipePrev = { state.nextTrack(-1) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = LayoutTokens.MusicNowPlayingArtInset)
                                .aspectRatio(1f)
                                .graphicsLayer {
                                    scaleX = artScale
                                    scaleY = artScale
                                }
                                .shadow(
                                    elevation = artElevation,
                                    shape = RoundedCornerShape(12.dp),
                                    ambientColor = Color.Black,
                                    spotColor = Color.Black
                                )
                        ) {
                            ProceduralAlbumArt(
                                seed = track.seed,
                                primary = track.primaryColor,
                                secondary = track.secondaryColor,
                                accent = track.accentColor,
                                cornerRadius = 12.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }

                    // 07_NowPlaying.json: 32dp controls inset below the 24dp artwork
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = LayoutTokens.MusicNowPlayingTitleInset),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AppleTitleCarouselRow(state = state)
                        Spacer(Modifier.height(16.dp))
                        AppleExpandingPillScrubber(state = state)
                        Spacer(Modifier.height(22.dp))
                        AppleThreeButtonTransport(state = state)
                        Spacer(Modifier.height(24.dp))
                        AppleExpandingVolumeSlider(state = state)
                        Spacer(Modifier.height(18.dp))
                        AppleBottomUtilityRow(state = state)
                        Spacer(Modifier.height(8.dp))
                    }
                }

                NowPlayingSubView.LYRICS -> {
                    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
                    AppleCompactMiniHeader(state = state)
                    Spacer(Modifier.height(12.dp))
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        AppleSyncedLyricsPane(state = state, largeTabletType = false)
                    }
                    Spacer(Modifier.height(10.dp))
                    AppleBottomUtilityRow(state = state)
                    Spacer(Modifier.height(8.dp))
                    }
                }

                NowPlayingSubView.QUEUE -> {
                    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
                    AppleCompactMiniHeader(state = state)
                    Spacer(Modifier.height(14.dp))
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        ApplePlayingNextPane(state = state)
                    }
                    Spacer(Modifier.height(10.dp))
                    AppleBottomUtilityRow(state = state)
                    Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleMusicLandscapeBlendedNowPlaying(
    state: MusicPlayerState,
    onDismiss: () -> Unit
) {
    // 1:1 iOS 27.3 Beta Landscape / iPadOS Blended Animated Artwork Player (Beta Profiles BWPZOzNJMVQ)
    val track = state.currentTrack
    val infiniteTransition = rememberInfiniteTransition(label = "landscapeArtBreath")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (state.isPlaying) 1.06f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "landscapeBreathScale"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Full drifting color-cloud mesh across the whole landscape canvas
        DriftingColorMeshBackground(
            primary = track.primaryColor,
            secondary = track.secondaryColor,
            accent = track.accentColor,
            isPlaying = state.isPlaying,
            seed = track.seed
        )

        // Left ~56% full-bleed edge-to-edge animated artwork seamlessly dissolving horizontally into the right half
        Box(
            modifier = Modifier
                .fillMaxWidth(0.58f)
                .fillMaxHeight()
                .align(Alignment.CenterStart)
        ) {
            ProceduralAlbumArt(
                seed = track.seed,
                primary = track.primaryColor,
                secondary = track.secondaryColor,
                accent = track.accentColor,
                cornerRadius = 0.dp,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = breathScale
                        scaleY = breathScale
                    }
            )
            // Seamless horizontal dissolve edge blending artwork into the right-side backdrop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color.Transparent,
                            0.58f to Color.Transparent,
                            0.84f to track.primaryColor.copy(alpha = 0.82f),
                            1.0f to track.primaryColor
                        )
                    )
            )
            // Bottom scrim on the left half so title, scrubber, transport & volume pop cleanly
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.22f),
                            0.46f to Color.Transparent,
                            0.74f to Color.Black.copy(alpha = 0.62f),
                            1.0f to Color.Black.copy(alpha = 0.88f)
                        )
                    )
            )
        }

        // Foreground split layout
        Row(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(36.dp)
        ) {
            // Left half: Floating controls anchored over the bottom of the blended full-bleed artwork
            Column(
                modifier = Modifier
                    .weight(0.47f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.45f))
                        .clickable { onDismiss() }
                )

                Column(modifier = Modifier.fillMaxWidth()) {
                    AppleTitleCarouselRow(state = state)
                    Spacer(Modifier.height(12.dp))
                    AppleExpandingPillScrubber(state = state)
                    Spacer(Modifier.height(14.dp))
                    AppleThreeButtonTransport(state = state)
                    Spacer(Modifier.height(14.dp))
                    AppleExpandingVolumeSlider(state = state)
                }
            }

            // Right half: Huge synced Lyrics (default in iOS 27.3 landscape) or Playing Next + top utility row
            Column(
                modifier = Modifier
                    .weight(0.53f)
                    .fillMaxHeight()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val queueOn = state.npSubView == NowPlayingSubView.QUEUE
                    CircularGlassButton(
                        icon = Icons.Rounded.ChatBubbleOutline,
                        tint = if (!queueOn) Color.White else Color.White.copy(alpha = 0.55f),
                        onClick = { state.npSubView = NowPlayingSubView.LYRICS }
                    )
                    Spacer(Modifier.width(10.dp))
                    CircularGlassButton(
                        icon = Icons.Rounded.Cast,
                        tint = Color.White.copy(alpha = 0.85f),
                        onClick = { state.showAirPlayPopover = !state.showAirPlayPopover }
                    )
                    Spacer(Modifier.width(10.dp))
                    CircularGlassButton(
                        icon = Icons.Rounded.QueueMusic,
                        tint = if (queueOn) state.appleAccent else Color.White.copy(alpha = 0.85f),
                        onClick = {
                            state.npSubView = if (queueOn) NowPlayingSubView.LYRICS else NowPlayingSubView.QUEUE
                        }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (state.npSubView == NowPlayingSubView.QUEUE) {
                        ApplePlayingNextPane(state = state)
                    } else {
                        AppleSyncedLyricsPane(state = state, largeTabletType = true)
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeableArtContainer(
    onSwipeNext: () -> Unit,
    onSwipePrev: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val dragX = remember { Animatable(0f) }

    Box(
        modifier = modifier
            .offset { IntOffset((dragX.value * 0.55f).roundToInt(), 0) }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, amount ->
                        scope.launch { dragX.snapTo((dragX.value + amount).coerceIn(-220f, 220f)) }
                    },
                    onDragEnd = {
                        if (dragX.value < -85f) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSwipeNext()
                        } else if (dragX.value > 85f) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSwipePrev()
                        }
                        scope.launch { dragX.animateTo(0f, MotionTokens.glassBackdropSpring()) }
                    },
                    onDragCancel = {
                        scope.launch { dragX.animateTo(0f, MotionTokens.layoutSpring()) }
                    }
                )
            }
    ) {
        content()
    }
}

@Composable
private fun AppleCompactMiniHeader(state: MusicPlayerState) {
    val track = state.currentTrack
    val liked = state.isLiked(track.id)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProceduralAlbumArt(
            seed = track.seed,
            primary = track.primaryColor,
            secondary = track.secondaryColor,
            accent = track.accentColor,
            cornerRadius = 8.dp,
            modifier = Modifier
                .size(44.dp)
                .clickable { state.npSubView = NowPlayingSubView.ARTWORK }
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.artist,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        CircularGlassButton(
            icon = if (liked) Icons.Rounded.Star else Icons.Rounded.StarBorder,
            tint = if (liked) state.appleAccent else Color.White,
            onClick = { state.toggleLike(track.id) }
        )
        Spacer(Modifier.width(8.dp))
        CircularGlassButton(
            icon = Icons.Rounded.MoreHoriz,
            tint = Color.White,
            onClick = { state.sheetTrackId = track.id }
        )
    }
}

@Composable
private fun AppleTitleCarouselRow(state: MusicPlayerState) {
    val track = state.currentTrack
    val liked = state.isLiked(track.id)
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val swipeX = remember { Animatable(0f) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .offset { IntOffset((swipeX.value * 0.45f).roundToInt(), 0) }
                .pointerInput(track.id) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, amount ->
                            scope.launch { swipeX.snapTo((swipeX.value + amount).coerceIn(-180f, 180f)) }
                        },
                        onDragEnd = {
                            if (swipeX.value < -70f) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                state.nextTrack(1)
                            } else if (swipeX.value > 70f) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                state.nextTrack(-1)
                            }
                            scope.launch { swipeX.animateTo(0f, MotionTokens.glassBackdropSpring()) }
                        },
                        onDragCancel = {
                            scope.launch { swipeX.animateTo(0f, MotionTokens.layoutSpring()) }
                        }
                    )
                }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = track.title,
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (track.explicit) {
                    Spacer(Modifier.width(7.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.24f))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text("E", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = track.artist,
                color = Color.White.copy(alpha = 0.74f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(12.dp))
        CircularGlassButton(
            icon = if (liked) Icons.Rounded.Star else Icons.Rounded.StarBorder,
            tint = if (liked) state.appleAccent else Color.White,
            onClick = { state.toggleLike(track.id) }
        )
        Spacer(Modifier.width(8.dp))
        CircularGlassButton(
            icon = Icons.Rounded.MoreHoriz,
            tint = Color.White,
            onClick = { state.sheetTrackId = track.id }
        )
    }
}

@Composable
private fun CircularGlassButton(
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .iosPressScale(0.86f)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.16f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun AppleExpandingPillScrubber(state: MusicPlayerState) {
    val track = state.currentTrack
    var dragging by remember { mutableStateOf(false) }
    var barWidthPx by remember { mutableFloatStateOf(1f) }
    var overscrollRaw by remember { mutableFloatStateOf(0f) }

    // _UIFluidSliderSettingsDomain elastic stretch/squish at 0%/100% bounds
    val overscrollAnim by animateFloatAsState(
        targetValue = if (dragging) overscrollRaw else 0f,
        animationSpec = MotionTokens.fluidSliderSpring(),
        label = "scrubberOverscroll"
    )
    val squishFactor = (abs(overscrollAnim) / MotionTokens.FluidSliderPT.DefaultStretchAmount).coerceIn(0f, 1f)
    val targetHeight = when {
        dragging -> (14.dp - (14.dp - MotionTokens.FluidSliderPT.MinSquishHeight) * (squishFactor * 0.45f))
        else -> LayoutTokens.MusicSliderTrackHeight
    }
    val heightDp by animateDpAsState(
        targetValue = targetHeight,
        animationSpec = MotionTokens.fluidSliderSpring(),
        label = "scrubberHeight"
    )
    val stretchScaleX = 1f + (abs(overscrollAnim) / barWidthPx.coerceAtLeast(1f)) * 0.55f
    val fraction = (state.progressSec / track.durationSec.coerceAtLeast(1)).coerceIn(0f, 1f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .onSizeChanged { barWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(track.id) {
                    detectTapGestures { offset ->
                        val ratio = (offset.x / barWidthPx).coerceIn(0f, 1f)
                        state.progressSec = ratio * track.durationSec
                    }
                }
                .pointerInput(track.id) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            dragging = true
                            overscrollRaw = 0f
                        },
                        onDragEnd = {
                            dragging = false
                            overscrollRaw = 0f
                        },
                        onDragCancel = {
                            dragging = false
                            overscrollRaw = 0f
                        },
                        onHorizontalDrag = { change, _ ->
                            val x = change.position.x
                            val ratio = (x / barWidthPx).coerceIn(0f, 1f)
                            state.progressSec = ratio * track.durationSec
                            val rawOver = when {
                                x < 0f -> x * MotionTokens.FluidSliderPT.SliderDriftFactor
                                x > barWidthPx -> (x - barWidthPx) * MotionTokens.FluidSliderPT.SliderDriftFactor
                                else -> 0f
                            }
                            overscrollRaw = rawOver.coerceIn(
                                -MotionTokens.FluidSliderPT.DefaultStretchAmount,
                                MotionTokens.FluidSliderPT.DefaultStretchAmount
                            )
                        }
                    )
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heightDp)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(if (overscrollAnim < 0f) 1f else 0f, 0.5f)
                        scaleX = stretchScaleX
                        translationX = overscrollAnim * 0.18f
                    }
                    .clip(RoundedCornerShape(LayoutTokens.MusicSliderTrackRadius * 2))
                    .background(Color.White.copy(alpha = 0.24f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction)
                        .clip(CircleShape)
                        .background(if (dragging) Color.White else Color.White.copy(alpha = 0.88f))
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatTime(state.progressSec.toInt()),
                color = Color.White.copy(alpha = 0.65f),
                fontSize = LayoutTokens.TimeLabelSize,
                fontWeight = FontWeight.Medium
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable { state.appleFullArt = !state.appleFullArt }
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${track.quality} · ${if (state.autoMix) "AutoMix" else "Gapless"}",
                    color = Color.White.copy(alpha = 0.86f),
                    fontSize = LayoutTokens.TabLabelSize,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = "-${formatTime((track.durationSec - state.progressSec.toInt()).coerceAtLeast(0))}",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = LayoutTokens.TimeLabelSize,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun AppleThreeButtonTransport(state: MusicPlayerState) {
    var prevTapCount by remember { mutableIntStateOf(0) }
    var nextTapCount by remember { mutableIntStateOf(0) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = {
                prevTapCount++
                state.nextTrack(-1)
            },
            modifier = Modifier.size(56.dp).iosPressScale(0.84f)
        ) {
            IosSkipGlyph(
                forward = false,
                triggerKey = prevTapCount,
                tint = Color.White,
                modifier = Modifier.size(LayoutTokens.MusicTransportButtonSize)
            )
        }
        IconButton(
            onClick = { state.isPlaying = !state.isPlaying },
            modifier = Modifier.size(68.dp).iosPressScale(0.84f)
        ) {
            IosPlayPauseGlyph(
                isPlaying = state.isPlaying,
                tint = Color.White,
                modifier = Modifier.size(48.dp)
            )
        }
        IconButton(
            onClick = {
                nextTapCount++
                state.nextTrack(1)
            },
            modifier = Modifier.size(56.dp).iosPressScale(0.84f)
        ) {
            IosSkipGlyph(
                forward = true,
                triggerKey = nextTapCount,
                tint = Color.White,
                modifier = Modifier.size(LayoutTokens.MusicTransportButtonSize)
            )
        }
    }
}

@Composable
private fun AppleExpandingVolumeSlider(state: MusicPlayerState) {
    var dragging by remember { mutableStateOf(false) }
    var barWidthPx by remember { mutableFloatStateOf(1f) }
    var overscrollRaw by remember { mutableFloatStateOf(0f) }

    val overscrollAnim by animateFloatAsState(
        targetValue = if (dragging) overscrollRaw else 0f,
        animationSpec = MotionTokens.fluidSliderSpring(),
        label = "volumeOverscroll"
    )
    val squishFactor = (abs(overscrollAnim) / MotionTokens.FluidSliderPT.DefaultStretchAmount).coerceIn(0f, 1f)
    val heightDp by animateDpAsState(
        targetValue = if (dragging) (13.dp - (13.dp - MotionTokens.FluidSliderPT.MinSquishHeight) * (squishFactor * 0.4f)) else LayoutTokens.MusicSliderTrackHeight,
        animationSpec = MotionTokens.fluidSliderSpring(),
        label = "volumeHeight"
    )
    val lowIconScale by animateFloatAsState(
        targetValue = if (overscrollAnim < -4f) MotionTokens.FluidSliderPT.HorizontalVolumeDownScale else 1f,
        animationSpec = MotionTokens.volumeWaveSpring(),
        label = "volLowScale"
    )
    val highIconScale by animateFloatAsState(
        targetValue = if (overscrollAnim > 4f) MotionTokens.FluidSliderPT.HorizontalVolumeUpScale * 1.12f else 1f,
        animationSpec = MotionTokens.volumeWaveSpring(),
        label = "volHighScale"
    )
    val stretchScaleX = 1f + (abs(overscrollAnim) / barWidthPx.coerceAtLeast(1f)) * 0.55f

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IosVolumeSpeakerGlyph(
            volume = 0f,
            showWaves = false,
            tint = Color.White.copy(alpha = 0.65f),
            modifier = Modifier
                .size(18.dp)
                .graphicsLayer {
                    scaleX = lowIconScale
                    scaleY = lowIconScale
                }
        )
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(24.dp)
                .onSizeChanged { barWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        state.volume = (offset.x / barWidthPx).coerceIn(0f, 1f)
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            dragging = true
                            overscrollRaw = 0f
                        },
                        onDragEnd = {
                            dragging = false
                            overscrollRaw = 0f
                        },
                        onDragCancel = {
                            dragging = false
                            overscrollRaw = 0f
                        },
                        onHorizontalDrag = { change, _ ->
                            val x = change.position.x
                            state.volume = (x / barWidthPx).coerceIn(0f, 1f)
                            val rawOver = when {
                                x < 0f -> x * MotionTokens.FluidSliderPT.SliderDriftFactor
                                x > barWidthPx -> (x - barWidthPx) * MotionTokens.FluidSliderPT.SliderDriftFactor
                                else -> 0f
                            }
                            overscrollRaw = rawOver.coerceIn(
                                -MotionTokens.FluidSliderPT.DefaultStretchAmount,
                                MotionTokens.FluidSliderPT.DefaultStretchAmount
                            )
                        }
                    )
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heightDp)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(if (overscrollAnim < 0f) 1f else 0f, 0.5f)
                        scaleX = stretchScaleX
                        translationX = overscrollAnim * 0.18f
                    }
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(state.volume.coerceIn(0f, 1f))
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.9f))
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        IosVolumeSpeakerGlyph(
            volume = state.volume,
            showWaves = true,
            tint = Color.White.copy(alpha = 0.72f),
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer {
                    scaleX = highIconScale
                    scaleY = highIconScale
                }
        )
    }
}

@Composable
private fun AppleBottomUtilityRow(state: MusicPlayerState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val lyricsOn = state.npSubView == NowPlayingSubView.LYRICS
        val queueOn = state.npSubView == NowPlayingSubView.QUEUE

        Box(
            modifier = Modifier
                .size(44.dp)
                .iosPressScale(0.86f)
                .clip(RoundedCornerShape(12.dp))
                .background(if (lyricsOn) Color.White else Color.Transparent)
                .clickable {
                    state.npSubView = if (lyricsOn) NowPlayingSubView.ARTWORK else NowPlayingSubView.LYRICS
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ChatBubbleOutline,
                contentDescription = "Lyrics",
                tint = if (lyricsOn) Color.Black else Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(22.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .iosPressScale(0.86f)
                .clip(RoundedCornerShape(12.dp))
                .clickable { state.showAirPlayPopover = !state.showAirPlayPopover },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Cast,
                contentDescription = "AirPlay",
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(22.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .iosPressScale(0.86f)
                .clip(RoundedCornerShape(12.dp))
                .background(if (queueOn) Color.White else Color.Transparent)
                .clickable {
                    state.npSubView = if (queueOn) NowPlayingSubView.ARTWORK else NowPlayingSubView.QUEUE
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.QueueMusic,
                contentDescription = "Playing Next",
                tint = if (queueOn) Color.Black else Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(23.dp)
            )
        }
    }
}

@Composable
private fun AppleSyncedLyricsPane(
    state: MusicPlayerState,
    largeTabletType: Boolean
) {
    val track = state.currentTrack
    val lyrics = track.lyrics
    val activeIdx = lyrics.indexOfLast { state.progressSec >= it.timeSec }.coerceAtLeast(0)
    val listState = rememberLazyListState()

    LaunchedEffect(activeIdx, track.id) {
        listState.animateScrollToItem((activeIdx - 1).coerceAtLeast(0))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(top = 36.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(lyrics) { idx, line ->
                val isCurrent = idx == activeIdx
                val dist = abs(idx - activeIdx)
                val targetAlpha = when {
                    isCurrent -> 1f
                    dist == 1 -> 0.45f
                    else -> 0.24f
                }
                val alpha by animateFloatAsState(
                    targetValue = targetAlpha,
                    animationSpec = tween(320),
                    label = "lyricAlpha"
                )
                val blurRadius = if (isCurrent) 0.dp else (dist.coerceAtMost(2) * 1.4f).dp

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            state.progressSec = line.timeSec.toFloat()
                            state.isPlaying = true
                        }
                        .alpha(alpha)
                        .blur(blurRadius)
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        text = line.text,
                        color = Color.White,
                        fontSize = if (largeTabletType) 29.sp else 25.sp,
                        lineHeight = if (largeTabletType) 37.sp else 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (state.showTranslation) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = line.translation,
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = if (largeTabletType) 17.sp else 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent))
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)))
                )
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 12.dp, end = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LiquidGlassSurface(
                modifier = Modifier
                    .size(44.dp)
                    .iosPressScale(0.88f)
                    .clickable { state.showTranslation = !state.showTranslation },
                shape = CircleShape,
                tint = if (state.showTranslation) Color.White else Color(0xFF1F1F26).copy(alpha = 0.8f)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = "Live Translation",
                        tint = if (state.showTranslation) Color.Black else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            LiquidGlassSurface(
                modifier = Modifier
                    .size(44.dp)
                    .iosPressScale(0.88f)
                    .clickable { state.singActive = !state.singActive },
                shape = CircleShape,
                tint = if (state.singActive) state.appleAccent else Color(0xFF1F1F26).copy(alpha = 0.8f)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Apple Music Sing",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ApplePlayingNextPane(state: MusicPlayerState) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Playing Next",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QueueTogglePill(Icons.Rounded.Shuffle, state.shuffle) { state.shuffle = !state.shuffle }
                QueueTogglePill(Icons.Rounded.Repeat, state.repeat) { state.repeat = !state.repeat }
                QueueTogglePill(Icons.Rounded.AllInclusive, state.autoPlay) { state.autoPlay = !state.autoPlay }
                QueueTogglePill(Icons.Rounded.AutoAwesome, state.autoMix) { state.autoMix = !state.autoMix }
            }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(state.queueIds) { _, id ->
                val tr = DummyCatalog.trackById(id)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable { state.selectTrack(tr.id) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProceduralAlbumArt(
                        seed = tr.seed,
                        primary = tr.primaryColor,
                        secondary = tr.secondaryColor,
                        accent = tr.accentColor,
                        cornerRadius = 8.dp,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tr.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(tr.artist, color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(formatTime(tr.durationSec), color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun QueueTogglePill(
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (active) Color.White else Color.White.copy(alpha = 0.14f),
        label = "queueToggleBg"
    )
    Box(
        modifier = Modifier
            .size(34.dp)
            .iosPressScale(0.88f)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) Color.Black else Color.White,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun SpotifyNowPlayingPanel(
    state: MusicPlayerState,
    isSidePane: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = state.currentTrack
    val liked = state.isLiked(track.id)
    val green = Color(0xFF1ED760)
    var scrubbing by remember { mutableStateOf(false) }
    var barWidthPx by remember { mutableFloatStateOf(1f) }
    val thumbSize by animateDpAsState(
        targetValue = if (scrubbing) 16.dp else 10.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 900f),
        label = "spotifyThumb"
    )
    val fraction = (state.progressSec / track.durationSec.coerceAtLeast(1)).coerceIn(0f, 1f)

    if (state.spotifyCanvasMode && !isSidePane) {
        SpotifyFullScreenCanvasView(state = state, onExit = { state.spotifyCanvasMode = false })
        return
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(track.secondaryColor.copy(alpha = 0.9f), track.primaryColor, Color(0xFF121212))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .let { if (!isSidePane) it.statusBarsPadding().navigationBarsPadding() else it }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isSidePane) 18.dp else 22.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (!isSidePane) {
                    IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                } else {
                    Text("Now Playing", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "PLAYING FROM PLAYLIST",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "On Repeat",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = { state.sheetTrackId = track.id }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.MoreHoriz, contentDescription = "Options", tint = Color.White)
                }
            }

            Spacer(Modifier.height(if (isSidePane) 16.dp else 24.dp))

            SwipeableArtContainer(
                onSwipeNext = { state.nextTrack(1) },
                onSwipePrev = { state.nextTrack(-1) },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ProceduralAlbumArt(
                        seed = track.seed,
                        primary = track.primaryColor,
                        secondary = track.secondaryColor,
                        accent = track.accentColor,
                        cornerRadius = 12.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.62f))
                            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                            .iosPressScale(0.92f)
                            .clickable { state.spotifyCanvasMode = true }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Switch to video", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        color = Color.White,
                        fontSize = if (isSidePane) 19.sp else 22.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { state.toggleLike(track.id) },
                    modifier = Modifier.iosPressScale(0.84f)
                ) {
                    Icon(
                        imageVector = if (liked) Icons.Rounded.CheckCircle else Icons.Rounded.AddCircleOutline,
                        contentDescription = "Save",
                        tint = if (liked) green else Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .onSizeChanged { barWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                    .pointerInput(track.id) {
                        detectTapGestures { offset ->
                            state.progressSec = (offset.x / barWidthPx).coerceIn(0f, 1f) * track.durationSec
                        }
                    }
                    .pointerInput(track.id) {
                        detectHorizontalDragGestures(
                            onDragStart = { scrubbing = true },
                            onDragEnd = { scrubbing = false },
                            onDragCancel = { scrubbing = false },
                            onHorizontalDrag = { change, _ ->
                                state.progressSec = (change.position.x / barWidthPx).coerceIn(0f, 1f) * track.durationSec
                            }
                        )
                    },
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .background(if (scrubbing) green else Color.White)
                    )
                }
                Box(
                    modifier = Modifier
                        .offset { IntOffset(((fraction * barWidthPx) - (thumbSize.toPx() / 2f)).roundToInt().coerceAtLeast(0), 0) }
                        .size(thumbSize)
                        .clip(CircleShape)
                        .background(if (scrubbing) green else Color.White)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatTime(state.progressSec.toInt()), color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
                Text("-${formatTime((track.durationSec - state.progressSec.toInt()).coerceAtLeast(0))}", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { state.shuffle = !state.shuffle }, modifier = Modifier.iosPressScale(0.86f)) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (state.shuffle) green else Color.White.copy(alpha = 0.8f), modifier = Modifier.size(22.dp))
                }
                IconButton(onClick = { state.nextTrack(-1) }, modifier = Modifier.iosPressScale(0.86f)) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(34.dp))
                }
                Box(
                    modifier = Modifier
                        .size(if (isSidePane) 56.dp else 64.dp)
                        .iosPressScale(0.88f)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { state.isPlaying = !state.isPlaying },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color.Black,
                        modifier = Modifier.size(34.dp)
                    )
                }
                IconButton(onClick = { state.nextTrack(1) }, modifier = Modifier.iosPressScale(0.86f)) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(34.dp))
                }
                IconButton(onClick = { state.repeat = !state.repeat }, modifier = Modifier.iosPressScale(0.86f)) {
                    Icon(Icons.Rounded.Repeat, contentDescription = "Repeat", tint = if (state.repeat) green else Color.White.copy(alpha = 0.8f), modifier = Modifier.size(22.dp))
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Devices, contentDescription = "Connect", tint = green, modifier = Modifier.size(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(20.dp))
                    Icon(Icons.Rounded.QueueMusic, contentDescription = "Queue", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(21.dp))
                }
            }

            Spacer(Modifier.height(22.dp))

            val activeIdx = track.lyrics.indexOfLast { state.progressSec >= it.timeSec }.coerceAtLeast(0)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(track.secondaryColor.copy(alpha = 0.72f))
                    .padding(16.dp)
            ) {
                Text("Lyrics", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                track.lyrics.forEachIndexed { idx, line ->
                    val current = idx == activeIdx
                    Text(
                        text = line.text,
                        color = if (current) Color.White else Color.Black.copy(alpha = 0.52f),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 24.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { state.progressSec = line.timeSec.toFloat() }
                            .padding(vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}


@Composable
private fun AppleAirPlayGlassPopover(state: MusicPlayerState) {
    // 1:1 iOS 27 Color-Adaptive Liquid Glass AirPlay Popover (Beta Profiles wl9O5FjcPV4 00:06)
    val track = state.currentTrack
    val outputs = listOf(
        "iPhone Speaker" to Icons.Rounded.PhoneIphone,
        "Bedroom" to Icons.Rounded.Speaker,
        "Mac Studio" to Icons.Rounded.LaptopMac,
        "AirPods Pro" to Icons.Rounded.Headphones
    )
    AnimatedVisibility(
        visible = state.showAirPlayPopover,
        enter = fadeIn() + scaleIn(
            initialScale = 0.5f,
            transformOrigin = TransformOrigin(0.5f, 0.95f),
            animationSpec = MotionTokens.glassBackdropSpring()
        ),
        exit = fadeOut() + scaleOut(
            targetScale = 0.6f,
            transformOrigin = TransformOrigin(0.5f, 0.95f),
            animationSpec = MotionTokens.nowPlayingSpring()
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.20f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { state.showAirPlayPopover = false }
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 84.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            LiquidGlassSurface(
                shape = RoundedCornerShape(28.dp),
                tint = Color(0xFF1F2229).copy(alpha = 0.74f),
                adaptiveColor = track.secondaryColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProceduralAlbumArt(
                            seed = track.seed,
                            primary = track.primaryColor,
                            secondary = track.secondaryColor,
                            accent = track.accentColor,
                            cornerRadius = 8.dp,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    outputs.forEach { (name, icon) ->
                        val active = state.selectedOutput == name
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (active) Color.White.copy(alpha = 0.22f) else Color.Transparent)
                                .iosPressScale(0.97f)
                                .clickable {
                                    state.selectedOutput = name
                                    state.showAirPlayPopover = false
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, contentDescription = name, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(name, color = Color.White, fontSize = 15.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium, modifier = Modifier.weight(1f))
                            if (active) {
                                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable { state.showAirPlayPopover = false }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("All Speakers & TVs", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SpotifyFullScreenCanvasView(
    state: MusicPlayerState,
    onExit: () -> Unit
) {
    // 1:1 Spotify Full-Screen Canvas with frosted glass bottom player card (Beta Profiles Xsh5r1qYjx4)
    val track = state.currentTrack
    val infiniteTransition = rememberInfiniteTransition(label = "spotifyCanvasMotion")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(6500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "canvasPulse"
    )
    val fraction = (state.progressSec / track.durationSec.coerceAtLeast(1)).coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize()) {
        ProceduralAlbumArt(
            seed = track.seed,
            primary = track.primaryColor,
            secondary = track.secondaryColor,
            accent = track.accentColor,
            cornerRadius = 0.dp,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = pulse
                    scaleY = pulse
                }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.32f),
                        0.5f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.82f)
                    )
                )
        )

        // Top Exit Canvas pill
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(16.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.55f))
                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                .iosPressScale(0.92f)
                .clickable { onExit() }
                .padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "Exit Canvas", tint = Color.White, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text("Exit Canvas", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        // Frosted translucent glass player card at the bottom
        LiquidGlassSurface(
            shape = RoundedCornerShape(28.dp),
            tint = Color(0xFF1A1A20).copy(alpha = 0.62f),
            adaptiveColor = track.secondaryColor,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(track.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(track.artist, color = Color.White.copy(alpha = 0.72f), fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { state.nextTrack(-1) }) {
                        Icon(Icons.Rounded.FastRewind, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    IconButton(onClick = { state.isPlaying = !state.isPlaying }) {
                        Icon(
                            if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = Color.White,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    IconButton(onClick = { state.nextTrack(1) }) {
                        Icon(Icons.Rounded.FastForward, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.26f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
        }
    }
}
