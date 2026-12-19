package com.skray9403.iosmusic.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.MoreHoriz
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    var lastOpenedPlaylist by remember { mutableStateOf<DummyPlaylist?>(null) }
    var activeArtistTrackId by remember { mutableStateOf<String?>(null) }
    var lastArtistTrackId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(activeArtistTrackId) { if (activeArtistTrackId != null) lastArtistTrackId = activeArtistTrackId }

    LaunchedEffect(state.activePlaylistId) {
        val pl = DummyCatalog.playlists.firstOrNull { it.id == state.activePlaylistId }
        if (pl != null) lastOpenedPlaylist = pl
    }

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
        val isLandscapeOrTablet = maxWidth > maxHeight || maxWidth >= 600.dp
        val isApple = state.appMode == AppMode.APPLE_MUSIC
        val accent = if (isApple) state.appleAccent else Color(0xFF1ED760)
        val useAppleSidebar = isApple && sizeClass != WindowSizeClass.COMPACT
        val useSpotifyDualPane = !isApple && sizeClass == WindowSizeClass.EXPANDED
        val inPlaylistDetail = state.activePlaylistId != null
        val inArtistDetail = activeArtistTrackId != null
        val adaptiveGlassColor = when {
            inArtistDetail -> DummyCatalog.trackById(activeArtistTrackId!!).secondaryColor
            inPlaylistDetail -> (lastOpenedPlaylist?.secondaryColor ?: state.currentTrack.secondaryColor)
            else -> state.currentTrack.secondaryColor
        }

        Row(modifier = Modifier.fillMaxSize()) {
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

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                // Base tabs (iOS 27: instant crisp tab switching with ZERO fade flash!)
                Column(modifier = Modifier.fillMaxSize()) {
                    SuiteModeHeader(
                        state = state,
                        sizeClass = sizeClass,
                        accentColor = accent
                    )
                    Box(modifier = Modifier.weight(1f)) {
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

                // iOS 27 Beta 5 Zoom-In / Zoom-Out Album Detail Overlay (Beta Profiles arinSN9WZWQ)
                androidx.compose.animation.AnimatedVisibility(
                    visible = inPlaylistDetail,
                    enter = scaleIn(
                        initialScale = 0.82f,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 520f)
                    ) + fadeIn(spring(stiffness = 700f)),
                    exit = scaleOut(
                        targetScale = 0.82f,
                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 620f)
                    ) + fadeOut(spring(stiffness = 700f))
                ) {
                    val pl = lastOpenedPlaylist
                    if (pl != null) {
                        if (isApple) {
                            AppleFullBleedAlbumScreen(
                                playlist = pl,
                                state = state,
                                accentColor = accent,
                                onBack = { state.activePlaylistId = null },
                                onOpenArtist = { activeArtistTrackId = pl.trackIds.firstOrNull() ?: "t1" },
                                onShowToast = ::showQueueSnackbar
                            )
                        } else {
                            SpotifyAlbumDetailScreen(
                                playlist = pl,
                                state = state,
                                onBack = { state.activePlaylistId = null },
                                onShowToast = ::showQueueSnackbar
                            )
                        }
                    }
                }

                // iOS 27 Full-Bleed Color-Matched Artist Page (Beta Profiles XJfNEiFU0tY)
                androidx.compose.animation.AnimatedVisibility(
                    visible = inArtistDetail,
                    enter = scaleIn(
                        initialScale = 0.84f,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 520f)
                    ) + fadeIn(spring(stiffness = 700f)),
                    exit = scaleOut(
                        targetScale = 0.84f,
                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 620f)
                    ) + fadeOut(spring(stiffness = 700f))
                ) {
                    val artistTrack = lastArtistTrackId?.let { DummyCatalog.trackById(it) } ?: state.currentTrack
                    AppleIos27ArtistScreen(
                        featuredTrack = artistTrack,
                        state = state,
                        accentColor = accent,
                        onBack = { activeArtistTrackId = null },
                        onShowToast = ::showQueueSnackbar
                    )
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

                    if (isApple && !useAppleSidebar && (inPlaylistDetail || inArtistDetail)) {
                        // 1:1 iOS 26.4 / iOS 27 single-row collapsed bottom chrome inside Album/Playlist
                        AppleCollapsedBottomChrome(
                            state = state,
                            accentColor = accent,
                            adaptiveColor = adaptiveGlassColor,
                            onExpandNowPlaying = { state.nowPlayingExpanded = true },
                            onTapTabOrb = {
                                activeArtistTrackId = null
                                state.activePlaylistId = null
                            },
                            onTapSearchOrb = {
                                activeArtistTrackId = null
                                state.activePlaylistId = null
                                state.activeTab = "search"
                            }
                        )
                    } else {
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
                                    adaptiveColor = adaptiveGlassColor,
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
            }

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
                isLandscapeOrTablet = isLandscapeOrTablet,
                onDismiss = { state.nowPlayingExpanded = false }
            )
        }

        // Track 3-dot menu: iOS 27 Liquid Glass morphing context menu for Apple Music, BottomSheet for Spotify
        val sheetTrack = state.sheetTrackId?.let { DummyCatalog.trackById(it) }
        if (isApple) {
            AppleLiquidGlassContextMenu(
                track = sheetTrack,
                isLiked = sheetTrack?.let { state.isLiked(it.id) } ?: false,
                accentColor = accent,
                adaptiveColor = adaptiveGlassColor,
                onDismiss = { state.sheetTrackId = null },
                onQueueNext = { tr ->
                    state.queueNext(tr.id)
                    showQueueSnackbar("Playing Next: ${tr.title}")
                },
                onQueueLater = { tr ->
                    state.queueLater(tr.id)
                    showQueueSnackbar("Added to Queue: ${tr.title}")
                },
                onToggleLike = { tr -> state.toggleLike(tr.id) },
                onOpenNowPlaying = { tr ->
                    state.selectTrack(tr.id)
                    state.nowPlayingExpanded = true
                }
            )
        } else if (sheetTrack != null) {
            TrackActionsBottomSheet(
                track = sheetTrack,
                appMode = state.appMode,
                isLiked = state.isLiked(sheetTrack.id),
                accentColor = accent,
                onDismiss = { state.sheetTrackId = null },
                onQueueNext = {
                    state.queueNext(sheetTrack.id)
                    showQueueSnackbar("Added to Queue")
                },
                onQueueLater = {
                    state.queueLater(sheetTrack.id)
                    showQueueSnackbar("Added to Queue")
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
                text = "${if (isApple) "iOS 27 Liquid Glass" else "Spotify Adaptive"} · ${sizeClass.name}",
                color = Color.White.copy(alpha = 0.52f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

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
                            .width(158.dp)
                            .iosPressScale(0.95f)
                            .clickable { onOpenPlaylist(pl.id) }
                    ) {
                        ProceduralAlbumArt(
                            seed = pl.seed,
                            primary = pl.primaryColor,
                            secondary = pl.secondaryColor,
                            accent = pl.accentColor,
                            cornerRadius = if (isApple) 16.dp else 8.dp,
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
private fun AppleFullBleedAlbumScreen(
    playlist: DummyPlaylist,
    state: MusicPlayerState,
    accentColor: Color,
    onBack: () -> Unit,
    onOpenArtist: () -> Unit,
    onShowToast: (String) -> Unit
) {
    // 1:1 iOS 26.4 / iOS 27 Apple Music Full-Bleed Album UI (Beta Profiles tj-G9RTqQiA, 3IGii9Fz360, oh7AUmTWyAI)
    val listState = rememberLazyListState()
    val collapseProgress by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 520f).coerceIn(0f, 1f)
        }
    }
    val tracks = playlist.trackIds.map { DummyCatalog.trackById(it) }

    // Full-page saturated album color background (NOT black!)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(playlist.secondaryColor, playlist.tintColor, playlist.primaryColor)
                )
            )
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 130.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Full-bleed edge-to-edge artwork header bleeding into album color
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(430.dp)
                ) {
                    ProceduralAlbumArt(
                        seed = playlist.seed,
                        primary = playlist.primaryColor,
                        secondary = playlist.secondaryColor,
                        accent = playlist.accentColor,
                        cornerRadius = 0.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Progressive fade into the full-page album color below
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Black.copy(alpha = 0.22f),
                                    0.42f to Color.Transparent,
                                    0.78f to playlist.tintColor.copy(alpha = 0.85f),
                                    1.0f to playlist.tintColor
                                )
                            )
                    )

                    // Centered Title + Artist + Metadata + Centered White Play Pill flanked by Shuffle & •••
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = playlist.title,
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "${DummyCatalog.trackById(playlist.trackIds.first()).artist} ›",
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenArtist() }
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "ELECTRONIC · 2026 · DOLBY ATMOS · LOSSLESS",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        )
                        Spacer(Modifier.height(16.dp))

                        // Centered white pill Play button flanked by circular glass Shuffle & More orbs
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            LiquidGlassSurface(
                                shape = CircleShape,
                                tint = Color.White.copy(alpha = 0.18f),
                                modifier = Modifier
                                    .size(44.dp)
                                    .iosPressScale(0.88f)
                                    .clickable {
                                        state.shuffle = true
                                        state.selectTrack(tracks.random().id)
                                    }
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .height(46.dp)
                                    .iosPressScale(0.93f)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .clickable {
                                        state.selectTrack(tracks.first().id)
                                        state.isPlaying = true
                                    }
                                    .padding(horizontal = 36.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.Black, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Play", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }

                            LiquidGlassSurface(
                                shape = CircleShape,
                                tint = Color.White.copy(alpha = 0.18f),
                                modifier = Modifier
                                    .size(44.dp)
                                    .iosPressScale(0.88f)
                                    .clickable { state.sheetTrackId = tracks.first().id }
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.MoreHoriz, contentDescription = "More", tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Editorial description line with MORE
            item {
                Text(
                    text = "${playlist.description}. Curated in Spatial Audio with dynamic lossless mastering for late-night sessions.  MORE",
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(playlist.tintColor)
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }

            // Numbered tracklist directly on the saturated album backdrop (NO boxes, NO duplicate thumbnails)
            itemsIndexed(tracks) { idx, track ->
                SwipeableTrackRow(
                    track = track,
                    appMode = AppMode.APPLE_MUSIC,
                    isCurrent = state.currentTrack.id == track.id,
                    isLiked = state.isLiked(track.id),
                    accentColor = accentColor,
                    trackNumber = idx + 1,
                    transparentBackdrop = true,
                    showArtwork = false,
                    onPlay = { state.selectTrack(track.id) },
                    onQueueNext = {
                        state.queueNext(track.id)
                        onShowToast("Playing Next: ${track.title}")
                    },
                    onQueueLater = {
                        state.queueLater(track.id)
                        onShowToast("Playing Later: ${track.title}")
                    },
                    onToggleLike = { state.toggleLike(track.id) },
                    onMoreClick = { state.sheetTrackId = track.id },
                    modifier = Modifier.background(playlist.tintColor)
                )
            }
        }

        // Floating circular Liquid Glass top bar (< Back on left, + and ••• on right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(playlist.tintColor.copy(alpha = collapseProgress * 0.86f))
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LiquidGlassSurface(
                shape = CircleShape,
                tint = Color.Black.copy(alpha = 0.28f),
                modifier = Modifier
                    .size(38.dp)
                    .iosPressScale(0.88f)
                    .clickable { onBack() }
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(26.dp))
                }
            }

            Text(
                text = playlist.title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
                    .alpha(collapseProgress),
                textAlign = TextAlign.Center
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassSurface(
                    shape = CircleShape,
                    tint = Color.Black.copy(alpha = 0.28f),
                    modifier = Modifier
                        .size(38.dp)
                        .iosPressScale(0.88f)
                        .clickable { onShowToast("Added ${playlist.title} to Library") }
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
                LiquidGlassSurface(
                    shape = CircleShape,
                    tint = Color.Black.copy(alpha = 0.28f),
                    modifier = Modifier
                        .size(38.dp)
                        .iosPressScale(0.88f)
                        .clickable { state.sheetTrackId = tracks.first().id }
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MoreHoriz, contentDescription = "More", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SpotifyAlbumDetailScreen(
    playlist: DummyPlaylist,
    state: MusicPlayerState,
    onBack: () -> Unit,
    onShowToast: (String) -> Unit
) {
    // 1:1 Spotify Album UI (Beta Profiles tj-G9RTqQiA right side)
    val green = Color(0xFF1ED760)
    val listState = rememberLazyListState()
    val collapseProgress by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 420f).coerceIn(0f, 1f)
        }
    }
    val tracks = playlist.trackIds.map { DummyCatalog.trackById(it) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
    ) {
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
                                listOf(playlist.secondaryColor, playlist.primaryColor.copy(alpha = 0.7f), Color(0xFF121212))
                            )
                        )
                        .statusBarsPadding()
                        .padding(top = 48.dp, start = 18.dp, end = 18.dp, bottom = 12.dp)
                ) {
                    val artScale = 1f - collapseProgress * 0.34f
                    val artAlpha = 1f - collapseProgress * 0.9f
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        ProceduralAlbumArt(
                            seed = playlist.seed,
                            primary = playlist.primaryColor,
                            secondary = playlist.secondaryColor,
                            accent = playlist.accentColor,
                            cornerRadius = 6.dp,
                            modifier = Modifier
                                .size(220.dp)
                                .graphicsLayer {
                                    scaleX = artScale
                                    scaleY = artScale
                                    alpha = artAlpha
                                }
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = playlist.title,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Album · 2026 · New release",
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(12.dp))

                    // Spotify action row: left (+, Download, •••), right (Shuffle + large green Play circle)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(Icons.Rounded.AddCircleOutline, contentDescription = "Save", tint = Color.White.copy(alpha = 0.78f), modifier = Modifier.size(24.dp))
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = "Download", tint = Color.White.copy(alpha = 0.78f), modifier = Modifier.size(22.dp))
                            Icon(
                                Icons.Rounded.MoreHoriz,
                                contentDescription = "More",
                                tint = Color.White.copy(alpha = 0.78f),
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable { state.sheetTrackId = tracks.first().id }
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    state.shuffle = !state.shuffle
                                    state.selectTrack(tracks.random().id)
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (state.shuffle) green else Color.White.copy(alpha = 0.78f), modifier = Modifier.size(24.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .iosPressScale(0.88f)
                                    .clip(CircleShape)
                                    .background(green)
                                    .clickable {
                                        state.selectTrack(tracks.first().id)
                                        state.isPlaying = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play",
                                    tint = Color.Black,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Clean text-only Spotify album track rows (NO thumbnails inside an album)
            items(tracks) { track ->
                SwipeableTrackRow(
                    track = track,
                    appMode = AppMode.SPOTIFY,
                    isCurrent = state.currentTrack.id == track.id,
                    isLiked = state.isLiked(track.id),
                    accentColor = green,
                    transparentBackdrop = true,
                    showArtwork = false,
                    onPlay = { state.selectTrack(track.id) },
                    onQueueNext = {
                        state.queueNext(track.id)
                        onShowToast("Added to Queue")
                    },
                    onQueueLater = {
                        state.queueLater(track.id)
                        onShowToast("Added to Queue")
                    },
                    onToggleLike = { state.toggleLike(track.id) },
                    onMoreClick = { state.sheetTrackId = track.id }
                )
            }
        }

        // Spotify sticky top bar with docked green Play circle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF121212).copy(alpha = collapseProgress * 0.96f))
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
                        .background(green)
                        .clickable { state.isPlaying = !state.isPlaying },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color.Black,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}


@Composable
private fun AppleIos27ArtistScreen(
    featuredTrack: com.skray9403.iosmusic.data.DummyTrack,
    state: MusicPlayerState,
    accentColor: Color,
    onBack: () -> Unit,
    onShowToast: (String) -> Unit
) {
    // 1:1 iOS 27 Artist Page (Beta Profiles XJfNEiFU0tY): full-bleed color-matched hero, centered display name, circular Play flanked by ★ and •••, Latest Release card, Top Songs >
    val liked = state.isLiked(featuredTrack.id)
    val listState = rememberLazyListState()
    val collapseProgress by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 480f).coerceIn(0f, 1f)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(featuredTrack.secondaryColor, featuredTrack.primaryColor, Color(0xFF0A0A0E))
                )
            )
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 130.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(410.dp)
                ) {
                    ProceduralAlbumArt(
                        seed = featuredTrack.seed,
                        primary = featuredTrack.primaryColor,
                        secondary = featuredTrack.secondaryColor,
                        accent = featuredTrack.accentColor,
                        cornerRadius = 0.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Black.copy(alpha = 0.24f),
                                    0.45f to Color.Transparent,
                                    0.78f to featuredTrack.primaryColor.copy(alpha = 0.86f),
                                    1.0f to featuredTrack.primaryColor
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Upcoming Concerts ›",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = featuredTrack.artist,
                            color = Color.White,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))

                        // Centered circular Play button flanked by ★ and ••• (1:1 iOS 27 Artist Page)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            LiquidGlassSurface(
                                shape = CircleShape,
                                tint = Color.White.copy(alpha = 0.16f),
                                adaptiveColor = featuredTrack.secondaryColor,
                                modifier = Modifier
                                    .size(44.dp)
                                    .iosPressScale(0.88f)
                                    .clickable { state.toggleLike(featuredTrack.id) }
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (liked) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = "Favorite Artist",
                                        tint = if (liked) accentColor else Color.White,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .iosPressScale(0.88f)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .clickable {
                                        state.selectTrack(featuredTrack.id)
                                        state.isPlaying = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Play Artist",
                                    tint = Color.Black,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            LiquidGlassSurface(
                                shape = CircleShape,
                                tint = Color.White.copy(alpha = 0.16f),
                                adaptiveColor = featuredTrack.secondaryColor,
                                modifier = Modifier
                                    .size(44.dp)
                                    .iosPressScale(0.88f)
                                    .clickable { state.sheetTrackId = featuredTrack.id }
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.MoreHoriz, contentDescription = "More", tint = Color.White, modifier = Modifier.size(21.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Translucent Latest Release Card
            item {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(18.dp),
                    tint = Color.White.copy(alpha = 0.12f),
                    adaptiveColor = featuredTrack.secondaryColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                        .iosPressScale(0.97f)
                        .clickable {
                            state.selectTrack(featuredTrack.id)
                            state.nowPlayingExpanded = true
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProceduralAlbumArt(
                            seed = featuredTrack.seed,
                            primary = featuredTrack.primaryColor,
                            secondary = featuredTrack.secondaryColor,
                            accent = featuredTrack.accentColor,
                            cornerRadius = 10.dp,
                            modifier = Modifier.size(66.dp)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("LATEST RELEASE · 2026", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text(featuredTrack.album, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("${featuredTrack.quality} · Single", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
                        }
                    }
                }
            }

            // Top Songs >
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Top Songs", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(22.dp))
                }
            }

            items(DummyCatalog.tracks) { tr ->
                SwipeableTrackRow(
                    track = tr,
                    appMode = AppMode.APPLE_MUSIC,
                    isCurrent = state.currentTrack.id == tr.id,
                    isLiked = state.isLiked(tr.id),
                    accentColor = accentColor,
                    transparentBackdrop = true,
                    showArtwork = true,
                    onPlay = { state.selectTrack(tr.id) },
                    onQueueNext = {
                        state.queueNext(tr.id)
                        onShowToast("Playing Next: ${tr.title}")
                    },
                    onQueueLater = {
                        state.queueLater(tr.id)
                        onShowToast("Playing Later: ${tr.title}")
                    },
                    onToggleLike = { state.toggleLike(tr.id) },
                    onMoreClick = { state.sheetTrackId = tr.id }
                )
            }
        }

        // Top floating glass bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(featuredTrack.primaryColor.copy(alpha = collapseProgress * 0.88f))
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassSurface(
                shape = CircleShape,
                tint = Color.Black.copy(alpha = 0.28f),
                adaptiveColor = featuredTrack.secondaryColor,
                modifier = Modifier
                    .size(38.dp)
                    .iosPressScale(0.88f)
                    .clickable { onBack() }
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(26.dp))
                }
            }
            Text(
                text = featuredTrack.artist,
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
                    .alpha(collapseProgress),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.size(38.dp))
        }
    }
}
