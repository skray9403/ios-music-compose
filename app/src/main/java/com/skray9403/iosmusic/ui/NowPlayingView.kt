package com.skray9403.iosmusic.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Airplay
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import com.skray9403.iosmusic.data.ContextMenuKind

import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skray9403.iosmusic.data.AppleMusicCatalog
import com.skray9403.iosmusic.data.AppleMusicState
import com.skray9403.iosmusic.data.NowPlayingSubView
import com.skray9403.iosmusic.data.formatTime
import com.skray9403.iosmusic.ui.theme.LayoutTokens
import com.skray9403.iosmusic.ui.theme.MotionTokens
import kotlinx.coroutines.launch
import kotlin.math.abs

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun NowPlayingSheetOverlay(
    state: AppleMusicState,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    onDragProgressChanged: (Float) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val dragOffsetY = remember { Animatable(0f) }

    LaunchedEffect(state.nowPlayingExpanded) {
        if (state.nowPlayingExpanded) {
            dragOffsetY.snapTo(0f)
            onDragProgressChanged(0f)
        }
    }

    val cornerRadius = ((dragOffsetY.value / 140f).coerceIn(0f, 1f) * 38f).dp
    val sharedContainerMod = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "np_container"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = { _, _ -> MotionTokens.nowPlayingSpring() },
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            )
        }
    } else Modifier

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(sharedContainerMod)
            .graphicsLayer {
                translationY = dragOffsetY.value.coerceAtLeast(0f)
            }
            .clip(RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius))
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        val next = (dragOffsetY.value + dragAmount).coerceAtLeast(0f)
                        scope.launch { dragOffsetY.snapTo(next) }
                        onDragProgressChanged((next / 480f).coerceIn(0f, 1f))
                    },
                    onDragEnd = {
                        if (dragOffsetY.value > 200f) {
                            onDragProgressChanged(1f)
                            state.nowPlayingExpanded = false
                        } else {
                            scope.launch {
                                dragOffsetY.animateTo(0f, MotionTokens.glassBackdropSpring())
                                onDragProgressChanged(0f)
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            dragOffsetY.animateTo(0f, MotionTokens.glassBackdropSpring())
                            onDragProgressChanged(0f)
                        }
                    }
                )
            }
    ) {
        NowPlayingContent(
            state = state,
            outerSharedScope = sharedTransitionScope,
            outerAnimatedScope = animatedVisibilityScope
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun NowPlayingContent(
    state: AppleMusicState,
    outerSharedScope: SharedTransitionScope? = null,
    outerAnimatedScope: AnimatedVisibilityScope? = null
) {
    val track = state.currentTrack

    Box(modifier = Modifier.fillMaxSize()) {
        DriftingColorMeshBackground(
            primary = track.primaryColor,
            secondary = track.secondaryColor,
            isPlaying = state.isPlaying,
            seed = track.seed
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Grabber handle
            Box(
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 8.dp)
                    .width(38.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.42f))
                    .clickable { state.nowPlayingExpanded = false }
            )

            SharedTransitionLayout(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = state.npSubView,
                    transitionSpec = {
                        fadeIn(MotionTokens.fastFadeSpring()) togetherWith fadeOut(MotionTokens.fastFadeSpring())
                    },
                    modifier = Modifier.fillMaxSize(),
                    label = "npSubViewMorph"
                ) { subView ->
                    when (subView) {
                        NowPlayingSubView.ARTWORK -> NowPlayingArtworkPane(
                            state = state,
                            subSharedScope = this@SharedTransitionLayout,
                            subAnimScope = this@AnimatedContent,
                            outerSharedScope = outerSharedScope,
                            outerAnimatedScope = outerAnimatedScope
                        )
                        NowPlayingSubView.LYRICS -> NowPlayingWordLyricsPane(
                            state = state,
                            subSharedScope = this@SharedTransitionLayout,
                            subAnimScope = this@AnimatedContent
                        )
                        NowPlayingSubView.QUEUE -> NowPlayingQueuePane(
                            state = state,
                            subSharedScope = this@SharedTransitionLayout,
                            subAnimScope = this@AnimatedContent
                        )
                    }
                }
            }

            // Bottom 3-icon utility row (Lyrics | AirPlay | Queue)
            NowPlayingBottomUtilityBar(
                state = state,
                modifier = Modifier.padding(horizontal = LayoutTokens.MusicNowPlayingTitleInset, vertical = 10.dp)
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun NowPlayingArtworkPane(
    state: AppleMusicState,
    subSharedScope: SharedTransitionScope,
    subAnimScope: AnimatedVisibilityScope,
    outerSharedScope: SharedTransitionScope? = null,
    outerAnimatedScope: AnimatedVisibilityScope? = null
) {
    val track = state.currentTrack
    val scope = rememberCoroutineScope()
    val swipeX = remember { Animatable(0f) }

    val artScale by animateFloatAsState(
        targetValue = if (state.isPlaying) 1f else LayoutTokens.MusicNowPlayingPausedScale,
        animationSpec = MotionTokens.nowPlayingSpring(),
        label = "npArtScale"
    )
    val artElevation by animateDpAsState(
        targetValue = if (state.isPlaying) 28.dp else 8.dp,
        animationSpec = MotionTokens.nowPlayingSpring(),
        label = "npArtElevation"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(14.dp))

        // 07_NowPlaying.json: 24dp inset (342dp playing -> 250dp paused)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LayoutTokens.MusicNowPlayingArtInset)
                .aspectRatio(1f)
                .graphicsLayer {
                    scaleX = artScale
                    scaleY = artScale
                    translationX = swipeX.value * 0.4f
                }
                .shadow(
                    elevation = artElevation,
                    shape = RoundedCornerShape(12.dp),
                    ambientColor = Color.Black,
                    spotColor = Color.Black
                )
                .pointerInput(track.id) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            scope.launch { swipeX.snapTo((swipeX.value + dragAmount).coerceIn(-220f, 220f)) }
                        },
                        onDragEnd = {
                            if (swipeX.value < -85f) state.nextTrack(1)
                            else if (swipeX.value > 85f) state.nextTrack(-1)
                            scope.launch { swipeX.animateTo(0f, MotionTokens.glassBackdropSpring()) }
                        },
                        onDragCancel = {
                            scope.launch { swipeX.animateTo(0f, MotionTokens.layoutSpring()) }
                        }
                    )
                }
        ) {
            val outerArtMod = if (outerSharedScope != null && outerAnimatedScope != null) {
                with(outerSharedScope) {
                    Modifier.sharedElement(
                        sharedContentState = rememberSharedContentState(key = "np_artwork_${track.id}"),
                        animatedVisibilityScope = outerAnimatedScope,
                        boundsTransform = { _, _ -> MotionTokens.nowPlayingSpring() }
                    )
                }
            } else Modifier
            val innerArtMod = with(subSharedScope) {
                Modifier.sharedElement(
                    sharedContentState = rememberSharedContentState(key = "np_sub_art"),
                    animatedVisibilityScope = subAnimScope,
                    boundsTransform = { _, _ -> MotionTokens.nowPlayingSpring() }
                )
            }
            AlbumArtwork(
                seed = track.seed,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .then(outerArtMod)
                    .then(innerArtMod)
            )
        }

        Spacer(Modifier.weight(1f))

        // 07_NowPlaying.json: 32dp controls inset below the 24dp artwork
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LayoutTokens.MusicNowPlayingTitleInset)
        ) {
            // Title + Artist + Favorite + More
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = track.title,
                            color = Color.White,
                            fontSize = LayoutTokens.NowPlayingTitleSize,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (track.explicit) {
                            Spacer(Modifier.width(6.dp))
                            ExplicitBadge(Color.White)
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = track.artist,
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val isFav = state.favoriteTrackIds.contains(track.id)
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .iosPressScale(0.86f)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable { state.toggleFavorite(track.id) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = "Favorite",
                        tint = if (isFav) Color.White else Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                var npMoreAnchor1 by remember { mutableStateOf(Offset.Zero) }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .iosPressScale(0.86f)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .onGloballyPositioned { npMoreAnchor1 = it.boundsInRoot().center }
                        .clickable {
                            state.openContextMenu(
                                kind = ContextMenuKind.NOW_PLAYING,
                                anchorX = npMoreAnchor1.x,
                                anchorY = npMoreAnchor1.y,
                                track = track
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = "More",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            FluidPillScrubber(state)
            Spacer(Modifier.height(24.dp))
            CoreAnimationTransportRow(state)
            Spacer(Modifier.height(26.dp))
            FluidVolumeSlider(state)
            Spacer(Modifier.height(12.dp))
        }
    }
}

/**
 * 1:1 from YouTube Short (@aravarora_) + 1000142483.jpg:
 * - Compact marquee top bar with artwork, scrolling title, E badge, Favorite & More pills
 * - Word-by-word glowing karaoke fill with active-word vertical lift + depth-of-field blur on distant lines
 * - Apple Music Sing vertical glass slider overlay
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class, ExperimentalSharedTransitionApi::class)
@Composable
private fun NowPlayingWordLyricsPane(
    state: AppleMusicState,
    subSharedScope: SharedTransitionScope,
    subAnimScope: AnimatedVisibilityScope
) {
    val track = state.currentTrack
    val lyrics = track.lyrics
    val listState = rememberLazyListState()

    val loopDuration = lyrics.lastOrNull()?.endSec?.coerceAtLeast(1f) ?: 32f
    val cycleTime = state.progressSec % loopDuration
    val activeIdx = lyrics.indexOfLast { cycleTime >= it.startSec }.coerceAtLeast(0)

    LaunchedEffect(activeIdx, track.id) {
        listState.animateScrollToItem((activeIdx - 1).coerceAtLeast(0))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Compact header matching YouTube Short 00:00-00:04
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val subArtMod = with(subSharedScope) {
                Modifier.sharedElement(
                    sharedContentState = rememberSharedContentState(key = "np_sub_art"),
                    animatedVisibilityScope = subAnimScope,
                    boundsTransform = { _, _ -> MotionTokens.nowPlayingSpring() }
                )
            }
            AlbumArtwork(
                seed = track.seed,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .size(46.dp)
                    .then(subArtMod)
                    .clickable { state.npSubView = NowPlayingSubView.ARTWORK }
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = track.title,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (track.explicit) {
                        Spacer(Modifier.width(5.dp))
                        ExplicitBadge(Color.White)
                    }
                }
                Text(
                    text = track.artist,
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            val isFav = state.favoriteTrackIds.contains(track.id)
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .clickable { state.toggleFavorite(track.id) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = "Favorite",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            var npMoreAnchor2 by remember { mutableStateOf(Offset.Zero) }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .iosPressScale(0.86f)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .onGloballyPositioned { npMoreAnchor2 = it.boundsInRoot().center }
                    .clickable {
                        state.openContextMenu(
                            kind = ContextMenuKind.NOW_PLAYING,
                            anchorX = npMoreAnchor2.x,
                            anchorY = npMoreAnchor2.y,
                            track = track
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = "More",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Word-by-word glowing + depth-of-field blurred lyrics list
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(start = 26.dp, end = 26.dp, top = 28.dp, bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(26.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(lyrics) { idx, line ->
                    val dist = abs(idx - activeIdx)
                    val isActive = idx == activeIdx
                    val targetBlur = when (dist) {
                        0 -> 0.dp
                        1 -> 1.8.dp
                        2 -> 3.0.dp
                        else -> 4.2.dp
                    }
                    val lineBlur by animateDpAsState(
                        targetValue = targetBlur,
                        animationSpec = MotionTokens.nowPlayingSpring(),
                        label = "lyricBlur_$idx"
                    )
                    val lineScale by animateFloatAsState(
                        targetValue = if (isActive) 1.0f else 0.94f,
                        animationSpec = MotionTokens.nowPlayingSpring(),
                        label = "lyricScale_$idx"
                    )

                    val lineDur = (line.endSec - line.startSec).coerceAtLeast(0.5f)
                    val lineProg = ((cycleTime - line.startSec) / lineDur).coerceIn(0f, 1f)

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(0f, 0.5f)
                                scaleX = lineScale
                                scaleY = lineScale
                            }
                            .blur(lineBlur)
                            .clickable {
                                state.progressSec = line.startSec
                                state.isPlaying = true
                            }
                    ) {
                        line.words.forEachIndexed { wIdx, word ->
                            val wordStart = wIdx.toFloat() / line.words.size.coerceAtLeast(1)
                            val wordEnd = (wIdx + 1).toFloat() / line.words.size.coerceAtLeast(1)
                            val wordT = if (isActive) {
                                ((lineProg - wordStart) / (wordEnd - wordStart).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
                            } else if (idx < activeIdx) {
                                0f
                            } else {
                                0f
                            }
                            val wordAlpha = when {
                                isActive -> 0.34f + 0.66f * wordT
                                dist == 1 -> 0.36f
                                else -> 0.22f
                            }
                            val wordLift by animateFloatAsState(
                                targetValue = if (isActive && wordT > 0.05f && wordT < 0.98f) -3.5f else 0f,
                                animationSpec = MotionTokens.bouncyGlyphSpring(),
                                label = "wordLift_${idx}_$wIdx"
                            )
                            Text(
                                text = word,
                                color = Color.White.copy(alpha = wordAlpha),
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 36.sp,
                                modifier = Modifier.graphicsLayer {
                                    translationY = wordLift
                                }
                            )
                        }
                    }
                }
            }

            // Apple Music Sing morphing vertical vocal attenuation glass slider (1000142483.jpg)
            val singWidth by animateDpAsState(
                targetValue = if (state.showSingSlider) 38.dp else 40.dp,
                animationSpec = MotionTokens.glassPulseSpring(),
                label = "singW"
            )
            val singHeight by animateDpAsState(
                targetValue = if (state.showSingSlider) 118.dp else 40.dp,
                animationSpec = MotionTokens.glassBackdropSpring(),
                label = "singH"
            )
            val singFillAlpha by animateFloatAsState(
                targetValue = if (state.showSingSlider) 1f else 0f,
                animationSpec = MotionTokens.fastFadeSpring(),
                label = "singFillAlpha"
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 14.dp)
            ) {
                var sliderHeightPx by remember { mutableFloatStateOf(1f) }
                Box(
                    modifier = Modifier
                        .width(singWidth)
                        .height(singHeight)
                        .iosPressScale(0.92f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = if (state.showSingSlider) 0.28f else 0.22f))
                        .border(0.75.dp, Color.White.copy(alpha = 0.42f), RoundedCornerShape(20.dp))
                        .onSizeChanged { sliderHeightPx = it.height.toFloat().coerceAtLeast(1f) }
                        .pointerInput(state.showSingSlider) {
                            if (state.showSingSlider) {
                                detectVerticalDragGestures { change, _ ->
                                    state.vocalLevel = (1f - change.position.y / sliderHeightPx).coerceIn(0.1f, 1f)
                                }
                            }
                        }
                        .clickable { state.showSingSlider = !state.showSingSlider },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (singFillAlpha > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(state.vocalLevel)
                                .graphicsLayer { alpha = singFillAlpha }
                                .background(Color.White.copy(alpha = 0.96f))
                        )
                    }
                    IosSingMicIcon(
                        tint = if (state.showSingSlider) Color(0xFF1A1A1F) else Color.White,
                        modifier = Modifier
                            .padding(bottom = 10.dp)
                            .size(20.dp)
                    )
                }
            }
        }

        // Compact scrubber + transport below lyrics
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LayoutTokens.MusicNowPlayingTitleInset)
        ) {
            FluidPillScrubber(state)
            Spacer(Modifier.height(14.dp))
            CoreAnimationTransportRow(state)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun NowPlayingQueuePane(
    state: AppleMusicState,
    subSharedScope: SharedTransitionScope,
    subAnimScope: AnimatedVisibilityScope
) {
    val track = state.currentTrack
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val subArtMod = with(subSharedScope) {
                Modifier.sharedElement(
                    sharedContentState = rememberSharedContentState(key = "np_sub_art"),
                    animatedVisibilityScope = subAnimScope,
                    boundsTransform = { _, _ -> MotionTokens.nowPlayingSpring() }
                )
            }
            AlbumArtwork(
                seed = track.seed,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .size(46.dp)
                    .then(subArtMod)
                    .clickable { state.npSubView = NowPlayingSubView.ARTWORK }
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(track.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(track.artist, color = Color.White.copy(alpha = 0.65f), fontSize = 13.sp, maxLines = 1)
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Playing Next", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (state.shuffleEnabled) Color.White else Color.White.copy(alpha = 0.16f))
                        .clickable { state.shuffleEnabled = !state.shuffleEnabled },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (state.shuffleEnabled) Color.Black else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (state.repeatMode > 0) Color.White else Color.White.copy(alpha = 0.16f))
                        .clickable { state.repeatMode = (state.repeatMode + 1) % 3 },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Repeat,
                        contentDescription = "Repeat",
                        tint = if (state.repeatMode > 0) Color.Black else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(state.queueTrackIds) { _, tid ->
                val item = AppleMusicCatalog.trackById(tid)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { state.playTrack(item) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AlbumArtwork(seed = item.seed, shape = RoundedCornerShape(7.dp), modifier = Modifier.size(44.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                        Text(item.artist, color = Color.White.copy(alpha = 0.62f), fontSize = 13.sp, maxLines = 1)
                    }
                    var queueItemAnchor by remember { mutableStateOf(Offset.Zero) }
                    IconButton(
                        onClick = {
                            state.openContextMenu(
                                kind = ContextMenuKind.TRACK,
                                anchorX = queueItemAnchor.x,
                                anchorY = queueItemAnchor.y,
                                track = item
                            )
                        },
                        modifier = Modifier.onGloballyPositioned { queueItemAnchor = it.boundsInRoot().center }
                    ) {
                        Icon(Icons.Rounded.MoreHoriz, contentDescription = "More", tint = Color.White.copy(alpha = 0.7f))
                    }
                }
            }
        }
    }
}

@Composable
private fun FluidPillScrubber(state: AppleMusicState) {
    val track = state.currentTrack
    var dragging by remember { mutableStateOf(false) }
    var barWidthPx by remember { mutableFloatStateOf(1f) }
    var overscrollRaw by remember { mutableFloatStateOf(0f) }

    val overscrollAnim by animateFloatAsState(
        targetValue = if (dragging) overscrollRaw else 0f,
        animationSpec = MotionTokens.fluidSliderSpring(),
        label = "scrubberOverscroll"
    )
    val squishFactor = (abs(overscrollAnim) / MotionTokens.FluidSliderPT.DefaultStretchAmount).coerceIn(0f, 1f)
    val heightDp by animateDpAsState(
        targetValue = if (dragging) (14.dp - (14.dp - MotionTokens.FluidSliderPT.MinSquishHeight) * (squishFactor * 0.45f))
        else LayoutTokens.MusicSliderTrackHeight,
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
                        state.progressSec = (offset.x / barWidthPx).coerceIn(0f, 1f) * track.durationSec
                    }
                }
                .pointerInput(track.id) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragging = true; overscrollRaw = 0f },
                        onDragEnd = { dragging = false; overscrollRaw = 0f },
                        onDragCancel = { dragging = false; overscrollRaw = 0f },
                        onHorizontalDrag = { change, _ ->
                            val x = change.position.x
                            state.progressSec = (x / barWidthPx).coerceIn(0f, 1f) * track.durationSec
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
                        .fillMaxWidth(fraction)
                        .clip(CircleShape)
                        .background(if (dragging) Color.White else Color.White.copy(alpha = 0.88f))
                )
            }
        }

        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(formatTime(state.progressSec.toInt()), color = Color.White.copy(alpha = 0.62f), fontSize = LayoutTokens.TimeLabelSize, fontWeight = FontWeight.Medium)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                DolbyLosslessMetaRow(
                    showDolby = track.dolbyAtmos,
                    qualityLabel = track.quality,
                    tint = Color.White.copy(alpha = 0.88f),
                    fontSize = LayoutTokens.TabLabelSize
                )
            }
            Text("-${formatTime((track.durationSec - state.progressSec.toInt()).coerceAtLeast(0))}", color = Color.White.copy(alpha = 0.62f), fontSize = LayoutTokens.TimeLabelSize, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun CoreAnimationTransportRow(state: AppleMusicState) {
    var prevTap by remember { mutableIntStateOf(0) }
    var nextTap by remember { mutableIntStateOf(0) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { prevTap++; state.nextTrack(-1) },
            modifier = Modifier.size(56.dp).iosPressScale(0.84f)
        ) {
            IosSkipGlyph(forward = false, triggerKey = prevTap, tint = Color.White, modifier = Modifier.size(LayoutTokens.MusicTransportButtonSize))
        }
        IconButton(
            onClick = { state.isPlaying = !state.isPlaying },
            modifier = Modifier.size(68.dp).iosPressScale(0.84f)
        ) {
            IosPlayPauseGlyph(isPlaying = state.isPlaying, tint = Color.White, modifier = Modifier.size(48.dp))
        }
        IconButton(
            onClick = { nextTap++; state.nextTrack(1) },
            modifier = Modifier.size(56.dp).iosPressScale(0.84f)
        ) {
            IosSkipGlyph(forward = true, triggerKey = nextTap, tint = Color.White, modifier = Modifier.size(LayoutTokens.MusicTransportButtonSize))
        }
    }
}

@Composable
private fun FluidVolumeSlider(state: AppleMusicState) {
    var dragging by remember { mutableStateOf(false) }
    var barWidthPx by remember { mutableFloatStateOf(1f) }
    var overscrollRaw by remember { mutableFloatStateOf(0f) }

    val overscrollAnim by animateFloatAsState(
        targetValue = if (dragging) overscrollRaw else 0f,
        animationSpec = MotionTokens.fluidSliderSpring(),
        label = "volOverscroll"
    )
    val squishFactor = (abs(overscrollAnim) / MotionTokens.FluidSliderPT.DefaultStretchAmount).coerceIn(0f, 1f)
    val heightDp by animateDpAsState(
        targetValue = if (dragging) (13.dp - (13.dp - MotionTokens.FluidSliderPT.MinSquishHeight) * (squishFactor * 0.4f))
        else LayoutTokens.MusicSliderTrackHeight,
        animationSpec = MotionTokens.fluidSliderSpring(),
        label = "volHeight"
    )
    val lowScale by animateFloatAsState(
        targetValue = if (overscrollAnim < -4f) MotionTokens.FluidSliderPT.HorizontalVolumeDownScale else 1f,
        animationSpec = MotionTokens.volumeWaveSpring(),
        label = "volLowScale"
    )
    val highScale by animateFloatAsState(
        targetValue = if (overscrollAnim > 4f) MotionTokens.FluidSliderPT.HorizontalVolumeUpScale * 1.12f else 1f,
        animationSpec = MotionTokens.volumeWaveSpring(),
        label = "volHighScale"
    )
    val stretchScaleX = 1f + (abs(overscrollAnim) / barWidthPx.coerceAtLeast(1f)) * 0.55f

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IosVolumeSpeakerGlyph(
            volume = 0f,
            showWaves = false,
            tint = Color.White.copy(alpha = 0.62f),
            modifier = Modifier.size(16.dp).graphicsLayer { scaleX = lowScale; scaleY = lowScale }
        )
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(24.dp)
                .onSizeChanged { barWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(Unit) {
                    detectTapGestures { offset -> state.volume = (offset.x / barWidthPx).coerceIn(0f, 1f) }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragging = true; overscrollRaw = 0f },
                        onDragEnd = { dragging = false; overscrollRaw = 0f },
                        onDragCancel = { dragging = false; overscrollRaw = 0f },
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
                        .background(Color.White.copy(alpha = 0.90f))
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        IosVolumeSpeakerGlyph(
            volume = state.volume,
            showWaves = true,
            tint = Color.White.copy(alpha = 0.72f),
            modifier = Modifier.size(18.dp).graphicsLayer { scaleX = highScale; scaleY = highScale }
        )
    }
}

@Composable
private fun NowPlayingBottomUtilityBar(
    state: AppleMusicState,
    modifier: Modifier = Modifier
) {
    val lyricsOn = state.npSubView == NowPlayingSubView.LYRICS
    val queueOn = state.npSubView == NowPlayingSubView.QUEUE

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .iosPressScale(0.86f)
                .clip(RoundedCornerShape(9.dp))
                .background(if (lyricsOn) Color.White.copy(alpha = 0.88f) else Color.Transparent)
                .clickable {
                    state.npSubView = if (lyricsOn) NowPlayingSubView.ARTWORK else NowPlayingSubView.LYRICS
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ChatBubbleOutline,
                contentDescription = "Lyrics",
                tint = if (lyricsOn) Color(0xFF111114) else Color.White.copy(alpha = 0.78f),
                modifier = Modifier.size(21.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(LayoutTokens.MusicBottomBarHitSize)
                .iosPressScale(0.86f)
                .clip(RoundedCornerShape(10.dp))
                .clickable { state.toastMessage = "AirPlay · iPhone Speaker" },
            contentAlignment = Alignment.Center
        ) {
            IosAirPlayAudioIcon(
                tint = Color.White.copy(alpha = 0.82f),
                modifier = Modifier.size(21.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(LayoutTokens.MusicBottomBarHitSize)
                .iosPressScale(0.86f)
                .clip(RoundedCornerShape(10.dp))
                .background(if (queueOn) Color.White else Color.Transparent)
                .clickable {
                    state.npSubView = if (queueOn) NowPlayingSubView.ARTWORK else NowPlayingSubView.QUEUE
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.QueueMusic,
                contentDescription = "Playing Next",
                tint = if (queueOn) Color(0xFF111114) else Color.White.copy(alpha = 0.78f),
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
fun ExplicitBadge(tint: Color) {
    Box(
        modifier = Modifier
            .size(14.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(tint.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "E",
            color = tint.copy(alpha = 0.92f),
            fontSize = 9.sp,
            lineHeight = 9.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
        )
    }
}
