package com.skray9403.iosmusic.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skray9403.iosmusic.data.AppMode
import com.skray9403.iosmusic.data.DummyCatalog
import com.skray9403.iosmusic.data.DummyPlaylist
import com.skray9403.iosmusic.data.MusicPlayerState
import com.skray9403.iosmusic.data.NowPlayingSubView
import com.skray9403.iosmusic.data.WindowSizeClass
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun IosMusicSuiteApp() {
    val state = remember { MusicPlayerState() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Live playback ticker
    LaunchedEffect(state.isPlaying, state.trackIndex) {
        while (state.isPlaying) {
            delay(500L)
            val nextSec = state.progressSec + 0.5f
            if (nextSec >= state.currentTrack.durationSec) {
                if (state.repeat) {
                    state.progressSec = 0f
                } else {
                    state.nextTrack(1)
                }
            } else {
                state.progressSec = nextSec
            }
        }
    }

    fun showQueueSnackbar(label: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val res = snackbarHostState.showSnackbar(
                message = label,
                actionLabel = "OPEN",
                duration = SnackbarDuration.Short
            )
            if (res == SnackbarResult.ActionPerformed) {
                state.npSubView = NowPlayingSubView.QUEUE
                state.nowPlayingExpanded = true
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0E))
    ) {
        val sizeClass = when {
            maxWidth >= 840.dp -> WindowSizeClass.EXPANDED
            maxWidth >= 600.dp -> WindowSizeClass.MEDIUM
            else -> WindowSizeClass.COMPACT
        }
        val isApple = state.appMode == AppMode.APPLE_MUSIC
        val accent = if (isApple) state.appleAccent else Color(0xFF1ED760)
        val useAppleSidebar = isApple && sizeClass != WindowSizeClass.COMPACT
        val useSpotifyDualPane = !isApple && sizeClass == WindowSizeClass.EXPANDED

        Row(modifier = Modifier.fillMaxSize()) {
            // iPadOS / Android Adaptive Apple Music left Liquid Glass sidebar
            if (useAppleSidebar) {
                AppleAdaptiveSidebar(
                    activeTab = state.activeTab,
                    accentColor = accent,
                    onSelectTab = {
                        state.activeTab = it
                        state.activePlaylistId = null
                    },
                    onOpenPlaylist = { state.activePlaylistId = it },
                    modifier = Modifier.statusBarsPadding()
                )
            }

            // Main content + bottom chrome
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Top bar with mode switcher (hidden when inside a collapsing playlist header)
                    if (state.activePlaylistId == null) {
                        SuiteModeHeader(
                            state = state,
                            sizeClass = sizeClass,
                            accentColor = accent
                        )
                    }

                    // Active screen content
                    Box(modifier = Modifier.weight(1f)) {
                        val openPlaylist = DummyCatalog.playlists.firstOrNull { it.id == state.activePlaylistId }
                        if (openPlaylist != null) {
                            PlaylistDetailScreen(
                                playlist = openPlaylist,
                                state = state,
                                accentColor = accent,
                                onBack = { state.activePlaylistId = null },
                                onShowToast = ::showQueueSnackbar
                            )
                        } else {
                            when (state.activeTab) {
                                "search" -> SearchScreen(state = state, accentColor = accent, onShowToast = ::showQueueSnackbar)
                                "library" -> LibraryScreen(
                                    state = state,
                                    accentColor = accent,
                                    onOpenPlaylist = { state.activePlaylistId = it },
                                    onShowToast = ::showQueueSnackbar
                                )
                                else -> HomeScreen(
                                    state = state,
                                    accentColor = accent,
                                    onOpenPlaylist = { state.activePlaylistId = it },
                                    onShowToast = ::showQueueSnackbar
                                )
                            }
                        }
                    }
                }

                // Floating Mini-Player + Bottom Bar chrome
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )

                    if (!useSpotifyDualPane) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = if (useAppleSidebar) 24.dp else 12.dp,
                                    vertical = if (useAppleSidebar) 14.dp else 4.dp
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            SwipeableMiniPlayer(
                                state = state,
                                onExpand = { state.nowPlayingExpanded = true },
                                modifier = if (useAppleSidebar) Modifier.fillMaxWidth(0.76f) else Modifier.fillMaxWidth()
                            )
                        }
                    }

                    if (!useAppleSidebar) {
                        if (isApple) {
                            AppleLiquidGlassBottomBar(
                                activeTab = state.activeTab,
                                accentColor = accent,
                                onSelectTab = {
                                    state.activeTab = it
                                    state.activePlaylistId = null
                                }
                            )
                        } else {
                            SpotifyBottomBar(
                                activeTab = state.activeTab,
                                onSelectTab = {
                                    state.activeTab = it
                                    state.activePlaylistId = null
                                }
                            )
                        }
                    }
                }
            }

            // April 2026 Spotify Tablet/iPadOS Dual-Pane persistent right-hand Now Playing panel
            if (useSpotifyDualPane) {
                Box(
                    modifier = Modifier
                        .width(348.dp)
                        .fillMaxHeight()
                        .border(width = 1.dp, color = Color.White.copy(alpha = 0.08f))
                ) {
                    SpotifyNowPlayingPanel(
                        state = state,
                        isSidePane = true,
                        onDismiss = { },
                        modifier = Modifier.statusBarsPadding()
                    )
                }
            }
        }

        // Full-screen Now Playing modal sheet with 1:1 spring motion
        AnimatedVisibility(
            visible = state.nowPlayingExpanded,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f)
            ) + fadeIn(),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 540f)
            ) + fadeOut()
        ) {
            NowPlayingOverlay(
                state = state,
                isExpandedWidth = sizeClass == WindowSizeClass.EXPANDED,
                onDismiss = { state.nowPlayingExpanded = false }
            )
        }

        // Track 3-dot ModalBottomSheet
        val sheetTrack = state.sheetTrackId?.let { DummyCatalog.trackById(it) }
        if (sheetTrack != null) {
            TrackActionsBottomSheet(
                track = sheetTrack,
                appMode = state.appMode,
                isLiked = state.isLiked(sheetTrack.id),
                accentColor = accent,
                onDismiss = { state.sheetTrackId = null },
                onQueueNext = {
                    state.queueNext(sheetTrack.id)
                    showQueueSnackbar(if (isApple) "Playing Next: ${sheetTrack.title}" else "Added to Queue")
                },
                onQueueLater = {
                    state.queueLater(sheetTrack.id)
                    showQueueSnackbar("Playing Later: ${sheetTrack.title}")
                },
                onToggleLike = { state.toggleLike(sheetTrack.id) },
                onOpenNowPlaying = {
                    state.selectTrack(sheetTrack.id)
                    state.nowPlayingExpanded = true
                }
            )
        }
    }
}

@Composable
private fun SuiteModeHeader(
    state: MusicPlayerState,
    sizeClass: WindowSizeClass,
    accentColor: Color
) {
    val isApple = state.appMode == AppMode.APPLE_MUSIC
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = when (state.activeTab) {
                    "search" -> "Search"
                    "library" -> if (isApple) "Library" else "Your Library"
                    "new" -> "New"
                    "radio" -> "Radio"
                    else -> if (isApple) "Home" else "Good Evening"
                },
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${if (isApple) "iOS 26 Liquid Glass" else "Spotify Adaptive"} · ${sizeClass.name}",
                color = Color.White.copy(alpha = 0.52f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // In-app 1:1 Apple Music / Spotify switcher pill
        LiquidGlassSurface(
            shape = CircleShape,
            tint = Color(0xFF1A1A22).copy(alpha = 0.9f)
        ) {
            Row(modifier = Modifier.padding(3.dp)) {
                ModeChip(
                    label = "Apple",
                    selected = isApple,
                    activeBg = state.appleAccent,
                    activeFg = Color.White
                ) { state.appMode = AppMode.APPLE_MUSIC }
                Spacer(Modifier.width(4.dp))
                ModeChip(
                    label = "Spotify",
                    selected = !isApple,
                    activeBg = Color(0xFF1ED760),
                    activeFg = Color.Black
                ) { state.appMode = AppMode.SPOTIFY }
            }
        }
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    activeBg: Color,
    activeFg: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) activeBg else Color.Transparent)
            .iosPressScale(0.92f)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (selected) activeFg else Color.White.copy(alpha = 0.7f),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun HomeScreen(
    state: MusicPlayerState,
    accentColor: Color,
    onOpenPlaylist: (String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val isApple = state.appMode == AppMode.APPLE_MUSIC
    val chips = if (isApple) listOf("All", "Spatial Audio", "Lossless", "Chill", "Focus")
    else listOf("All", "Music", "Podcasts", "Wrapped")

    LazyColumn(
        contentPadding = PaddingValues(bottom = 170.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Filter chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(chips) { chip ->
                    val selected = state.selectedChip == chip
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) accentColor else Color.White.copy(alpha = 0.1f))
                            .iosPressScale(0.94f)
                            .clickable { state.selectedChip = chip }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = chip,
                            color = if (selected && !isApple) Color.Black else Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Featured Playlists horizontal shelf
        item {
            Text(
                text = if (isApple) "Top Picks for You" else "Jump Back In",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 10.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(DummyCatalog.playlists) { pl ->
                    Column(
                        modifier = Modifier
                            .width(154.dp)
                            .iosPressScale(0.95f)
                            .clickable { onOpenPlaylist(pl.id) }
                    ) {
                        ProceduralAlbumArt(
                            seed = pl.seed,
                            primary = pl.primaryColor,
                            secondary = pl.secondaryColor,
                            accent = pl.accentColor,
                            cornerRadius = if (isApple) 14.dp else 8.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = pl.title,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = pl.description,
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Swipeable Track List
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isApple) "Recently Played" else "Made For You",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Swipe rows →",
                    color = Color.White.copy(alpha = 0.45f),
                    fontSize = 11.sp
                )
            }
        }

        items(DummyCatalog.tracks) { track ->
            SwipeableTrackRow(
                track = track,
                appMode = state.appMode,
                isCurrent = state.currentTrack.id == track.id,
                isLiked = state.isLiked(track.id),
                accentColor = accentColor,
                onPlay = { state.selectTrack(track.id) },
                onQueueNext = {
                    state.queueNext(track.id)
                    onShowToast(if (isApple) "Playing Next: ${track.title}" else "Added to Queue")
                },
                onQueueLater = {
                    state.queueLater(track.id)
                    onShowToast("Playing Later: ${track.title}")
                },
                onToggleLike = { state.toggleLike(track.id) },
                onMoreClick = { state.sheetTrackId = track.id }
            )
        }
    }
}

@Composable
private fun SearchScreen(
    state: MusicPlayerState,
    accentColor: Color,
    onShowToast: (String) -> Unit
) {
    val isApple = state.appMode == AppMode.APPLE_MUSIC
    val query = state.searchQuery
    val filtered = DummyCatalog.tracks.filter {
        query.isBlank() ||
            it.title.contains(query, ignoreCase = true) ||
            it.artist.contains(query, ignoreCase = true) ||
            it.album.contains(query, ignoreCase = true)
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 170.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { state.searchQuery = it },
                placeholder = {
                    Text(
                        if (isApple) "Artists, Songs, Lyrics, and More" else "What do you want to listen to?",
                        color = Color.White.copy(alpha = 0.55f)
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.7f))
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.1f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        items(filtered) { track ->
            SwipeableTrackRow(
                track = track,
                appMode = state.appMode,
                isCurrent = state.currentTrack.id == track.id,
                isLiked = state.isLiked(track.id),
                accentColor = accentColor,
                onPlay = { state.selectTrack(track.id) },
                onQueueNext = {
                    state.queueNext(track.id)
                    onShowToast(if (isApple) "Playing Next: ${track.title}" else "Added to Queue")
                },
                onQueueLater = {
                    state.queueLater(track.id)
                    onShowToast("Playing Later: ${track.title}")
                },
                onToggleLike = { state.toggleLike(track.id) },
                onMoreClick = { state.sheetTrackId = track.id }
            )
        }
    }
}

@Composable
private fun LibraryScreen(
    state: MusicPlayerState,
    accentColor: Color,
    onOpenPlaylist: (String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val isApple = state.appMode == AppMode.APPLE_MUSIC
    val likedTracks = DummyCatalog.tracks.filter { state.isLiked(it.id) }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 170.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Playlists",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
        items(DummyCatalog.playlists) { pl ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPlaylist(pl.id) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProceduralAlbumArt(
                    seed = pl.seed,
                    primary = pl.primaryColor,
                    secondary = pl.secondaryColor,
                    accent = pl.accentColor,
                    cornerRadius = if (isApple) 10.dp else 6.dp,
                    modifier = Modifier.size(54.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(pl.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(pl.description, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                }
            }
        }
        item {
            Text(
                text = if (isApple) "Favorite Songs (${likedTracks.size})" else "Liked Songs (${likedTracks.size})",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, top = 18.dp, bottom = 8.dp)
            )
        }
        items(likedTracks) { track ->
            SwipeableTrackRow(
                track = track,
                appMode = state.appMode,
                isCurrent = state.currentTrack.id == track.id,
                isLiked = true,
                accentColor = accentColor,
                onPlay = { state.selectTrack(track.id) },
                onQueueNext = {
                    state.queueNext(track.id)
                    onShowToast(if (isApple) "Playing Next: ${track.title}" else "Added to Queue")
                },
                onQueueLater = {
                    state.queueLater(track.id)
                    onShowToast("Playing Later: ${track.title}")
                },
                onToggleLike = { state.toggleLike(track.id) },
                onMoreClick = { state.sheetTrackId = track.id }
            )
        }
    }
}

@Composable
private fun PlaylistDetailScreen(
    playlist: DummyPlaylist,
    state: MusicPlayerState,
    accentColor: Color,
    onBack: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val isApple = state.appMode == AppMode.APPLE_MUSIC
    val listState = rememberLazyListState()
    // 1:1 scroll-linked collapsing header progress (0f expanded -> 1f collapsed)
    val collapseProgress by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 420f).coerceIn(0f, 1f)
        }
    }
    val tracks = playlist.trackIds.map { DummyCatalog.trackById(it) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 170.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(playlist.tintColor, Color(0xFF0A0A0E))
                            )
                        )
                        .statusBarsPadding()
                        .padding(top = 56.dp, start = 20.dp, end = 20.dp, bottom = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val artScale = 1f - collapseProgress * 0.34f
                    val artAlpha = 1f - collapseProgress * 0.9f
                    ProceduralAlbumArt(
                        seed = playlist.seed,
                        primary = playlist.primaryColor,
                        secondary = playlist.secondaryColor,
                        accent = playlist.accentColor,
                        cornerRadius = if (isApple) 16.dp else 8.dp,
                        modifier = Modifier
                            .size(216.dp)
                            .graphicsLayer {
                                scaleX = artScale
                                scaleY = artScale
                                alpha = artAlpha
                            }
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = playlist.title,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = playlist.description,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .iosPressScale(0.95f)
                                .clip(RoundedCornerShape(if (isApple) 12.dp else 999.dp))
                                .background(accentColor)
                                .clickable {
                                    state.selectTrack(tracks.first().id)
                                    state.isPlaying = true
                                },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play",
                                tint = if (isApple) Color.White else Color.Black,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Play",
                                color = if (isApple) Color.White else Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .iosPressScale(0.95f)
                                .clip(RoundedCornerShape(if (isApple) 12.dp else 999.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable {
                                    state.shuffle = true
                                    state.selectTrack(tracks.random().id)
                                },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = "Shuffle",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Shuffle", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                    }
                }
            }

            items(tracks) { track ->
                SwipeableTrackRow(
                    track = track,
                    appMode = state.appMode,
                    isCurrent = state.currentTrack.id == track.id,
                    isLiked = state.isLiked(track.id),
                    accentColor = accentColor,
                    onPlay = { state.selectTrack(track.id) },
                    onQueueNext = {
                        state.queueNext(track.id)
                        onShowToast(if (isApple) "Playing Next: ${track.title}" else "Added to Queue")
                    },
                    onQueueLater = {
                        state.queueLater(track.id)
                        onShowToast("Playing Later: ${track.title}")
                    },
                    onToggleLike = { state.toggleLike(track.id) },
                    onMoreClick = { state.sheetTrackId = track.id }
                )
            }
        }

        // Color-matched sticky TopAppBar + docked Play FAB as playlist collapses
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(playlist.tintColor.copy(alpha = collapseProgress * 0.96f))
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = playlist.title,
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .alpha(collapseProgress)
            )
            if (collapseProgress > 0.65f) {
                Box(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(38.dp)
                        .iosPressScale(0.88f)
                        .clip(CircleShape)
                        .background(accentColor)
                        .clickable { state.isPlaying = !state.isPlaying },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = if (isApple) Color.White else Color.Black,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
