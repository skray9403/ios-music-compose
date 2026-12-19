package com.skray9403.iosmusic.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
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
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val offsetX = remember { Animatable(0f) }

    val maxRight = 240f
    val maxLeft = if (appMode == AppMode.APPLE_MUSIC) -200f else 0f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(12.dp))
    ) {
        // Underlay swipe action indicator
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
                else -> "Play Later"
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

        // Foreground track row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .clip(RoundedCornerShape(12.dp))
                .background(if (isCurrent) Color.White.copy(alpha = 0.08f) else Color(0xFF0E0E12))
                .iosPressScale(0.985f)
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
                                offsetX.animateTo(
                                    0f,
                                    spring(dampingRatio = 0.74f, stiffness = 900f)
                                )
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                offsetX.animateTo(0f, spring(dampingRatio = 0.78f, stiffness = 900f))
                            }
                        }
                    )
                }
                .clickable { onPlay() }
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProceduralAlbumArt(
                seed = track.seed,
                primary = track.primaryColor,
                secondary = track.secondaryColor,
                accent = track.accentColor,
                cornerRadius = if (appMode == AppMode.APPLE_MUSIC) 8.dp else 4.dp,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = track.title,
                        color = if (isCurrent) accentColor else Color.White,
                        fontSize = 15.sp,
                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (track.explicit) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color.White.copy(alpha = 0.18f))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text("E", color = Color.White.copy(alpha = 0.85f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${track.artist} · ${track.album}",
                    color = Color.White.copy(alpha = 0.62f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isLiked) {
                Icon(
                    imageVector = if (appMode == AppMode.APPLE_MUSIC) Icons.Rounded.Star else Icons.Rounded.Favorite,
                    contentDescription = "Liked",
                    tint = accentColor,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(16.dp)
                )
            }
            IconButton(onClick = onMoreClick, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = "More",
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun SwipeableMiniPlayer(
    state: MusicPlayerState,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = state.currentTrack
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val dragX = remember { Animatable(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }

    val progress = (state.progressSec / track.durationSec.coerceAtLeast(1)).coerceIn(0f, 1f)
    val isApple = state.appMode == AppMode.APPLE_MUSIC

    val shape = if (isApple) RoundedCornerShape(18.dp) else RoundedCornerShape(10.dp)
    val bgTint = if (isApple) Color(0xFF1F1F26).copy(alpha = 0.88f) else track.miniTint

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationX = dragX.value * 0.45f
                translationY = (dragY.coerceIn(-120f, 0f)) * 0.35f
            }
            .iosPressScale(0.98f)
            .clip(shape)
            .background(bgTint)
            .border(
                width = 1.dp,
                color = if (isApple) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.08f),
                shape = shape
            )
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
                            dragX.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 900f))
                        }
                    },
                    onDragCancel = {
                        dragY = 0f
                        scope.launch {
                            dragX.animateTo(0f, spring(dampingRatio = 0.78f, stiffness = 900f))
                        }
                    }
                )
            }
            .clickable { onExpand() }
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProceduralAlbumArt(
                    seed = track.seed,
                    primary = track.primaryColor,
                    secondary = track.secondaryColor,
                    accent = track.accentColor,
                    cornerRadius = if (isApple) 10.dp else 6.dp,
                    modifier = Modifier.size(42.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isApple) {
                    IconButton(
                        onClick = { state.isPlaying = !state.isPlaying },
                        modifier = Modifier.size(38.dp).iosPressScale(0.86f)
                    ) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    IconButton(
                        onClick = { state.nextTrack(1) },
                        modifier = Modifier.size(38.dp).iosPressScale(0.86f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FastForward,
                            contentDescription = "Next",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else {
                    IconButton(
                        onClick = { },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Devices,
                            contentDescription = "Connect",
                            tint = Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { state.isPlaying = !state.isPlaying },
                        modifier = Modifier.size(38.dp).iosPressScale(0.86f)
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
fun AppleLiquidGlassBottomBar(
    activeTab: String,
    accentColor: Color,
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

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 4-tab floating Liquid Glass pill with spring-gliding active glass capsule
        LiquidGlassSurface(
            modifier = Modifier
                .weight(1f)
                .height(60.dp),
            shape = RoundedCornerShape(999.dp),
            tint = Color(0xFF1A1A22).copy(alpha = 0.84f)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
            ) {
                val tabWidth = maxWidth / tabs.size
                if (selectedIndex >= 0) {
                    val capsuleOffset by animateDpAsState(
                        targetValue = tabWidth * selectedIndex,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 620f),
                        label = "appleGlassCapsule"
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = capsuleOffset)
                            .width(tabWidth)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.11f))
                                )
                            )
                            .border(
                                0.8.dp,
                                Color.White.copy(alpha = 0.22f),
                                RoundedCornerShape(999.dp)
                            )
                    )
                }

                Row(modifier = Modifier.fillMaxSize()) {
                    tabs.forEach { tab ->
                        val active = tab.id == activeTab
                        val tint by animateColorAsState(
                            targetValue = if (active) accentColor else Color.White.copy(alpha = 0.72f),
                            label = "tabTint"
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .iosPressScale(0.92f)
                                .clickable { onSelectTab(tab.id) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(tab.icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(21.dp))
                            Spacer(Modifier.height(1.dp))
                            Text(tab.label, color = tint, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        // Detached circular Search Liquid Glass orb
        LiquidGlassSurface(
            modifier = Modifier
                .size(58.dp)
                .iosPressScale(0.9f)
                .clickable { onSelectTab("search") },
            shape = CircleShape,
            tint = if (searchActive) accentColor.copy(alpha = 0.3f) else Color(0xFF1A1A22).copy(alpha = 0.84f)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = if (searchActive) accentColor else Color.White,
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
                    listOf(Color(0xFF0A0A0D).copy(alpha = 0.88f), Color(0xFF0A0A0D))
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

    Column(
        modifier = modifier
            .width(228.dp)
            .fillMaxHeight()
            .background(Color(0xFF14141A).copy(alpha = 0.94f))
            .border(width = 1.dp, color = Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 12.dp, vertical = 18.dp)
    ) {
        Text(
            text = "Apple Music",
            color = Color.White,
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
                    .background(if (active) Color.White.copy(alpha = 0.14f) else Color.Transparent)
                    .iosPressScale(0.97f)
                    .clickable { onSelectTab(item.id) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = if (active) accentColor else Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = item.label,
                    color = if (active) Color.White else Color.White.copy(alpha = 0.78f),
                    fontSize = 14.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                )
            }
            Spacer(Modifier.height(2.dp))
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = "PLAYLISTS",
            color = Color.White.copy(alpha = 0.45f),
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
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
            SheetActionRow(
                icon = Icons.Rounded.QueueMusic,
                label = if (appMode == AppMode.APPLE_MUSIC) "Play Next" else "Add to Queue",
                tint = Color.White
            ) {
                onQueueNext()
                onDismiss()
            }
            if (appMode == AppMode.APPLE_MUSIC) {
                SheetActionRow(
                    icon = Icons.Rounded.PlaylistAdd,
                    label = "Play Later",
                    tint = Color.White
                ) {
                    onQueueLater()
                    onDismiss()
                }
            }
            SheetActionRow(
                icon = if (isLiked) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                label = if (isLiked) "Remove from Favorites" else "Add to Favorites",
                tint = if (isLiked) accentColor else Color.White
            ) {
                onToggleLike()
                onDismiss()
            }
            SheetActionRow(
                icon = Icons.Rounded.PlayArrow,
                label = "Open Now Playing",
                tint = accentColor
            ) {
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
