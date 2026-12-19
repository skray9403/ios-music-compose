package com.skray9403.iosmusic.ui

import com.skray9403.iosmusic.ui.theme.LayoutTokens
import com.skray9403.iosmusic.ui.theme.MotionTokens
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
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
import androidx.compose.runtime.CompositionLocalProvider
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skray9403.iosmusic.data.AppMode
import com.skray9403.iosmusic.data.DummyCatalog
import com.skray9403.iosmusic.data.DummyPlaylist
import com.skray9403.iosmusic.data.DummyTrack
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

    LaunchedEffect(state.activePlaylistId) {
        val pl = DummyCatalog.playlists.firstOrNull { it.id == state.activePlaylistId }
        if (pl != null) lastOpenedPlaylist = pl
    }
    LaunchedEffect(activeArtistTrackId) {
        if (activeArtistTrackId != null) lastArtistTrackId = activeArtistTrackId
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

    fun openTrackMenu(trackId: String, anchorY: Float) {
        state.menuAnchorYPx = anchorY
        state.sheetTrackId = trackId
    }

    val isApple = state.appMode == AppMode.APPLE_MUSIC
    val useLightMode = isApple && !state.isDarkMode
    val pageBg = if (useLightMode) Color.White else Color(0xFF0A0A0E)
    val pageInk = if (useLightMode) Color(0xFF111114) else Color.White
    val rowSurface = if (useLightMode) Color(0xFFF4F4F8) else Color(0xFF0E0E12)

    val mainHazeState = remember { HazeState() }
    CompositionLocalProvider(LocalHazeState provides mainHazeState) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBg)
    ) {
        val sizeClass = when {
            maxWidth >= 840.dp -> WindowSizeClass.EXPANDED
            maxWidth >= 600.dp -> WindowSizeClass.MEDIUM
            else -> WindowSizeClass.COMPACT
        }
        val isLandscapeOrTablet = maxWidth > maxHeight || maxWidth >= 600.dp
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
        val detailUsesLightGlass = useLightMode && !inPlaylistDetail && !inArtistDetail

        // Hide background interactive hierarchy when NowPlaying full-screen sheet is open so touches/a11y never leak!
        if (!state.nowPlayingExpanded) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (useAppleSidebar) {
                    AppleAdaptiveSidebar(
                        activeTab = state.activeTab,
                        accentColor = accent,
                        isDarkMode = state.isDarkMode,
                        onSelectTab = {
                            state.activeTab = it
                            state.activePlaylistId = null
                            activeArtistTrackId = null
                        },
                        onOpenPlaylist = {
                            activeArtistTrackId = null
                            state.activePlaylistId = it
                        },
                        modifier = Modifier.statusBarsPadding()
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Box(modifier = Modifier.fillMaxSize().hazeSource(mainHazeState)) {
                    if (!inPlaylistDetail && !inArtistDetail) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            SuiteModeHeader(
                                state = state,
                                sizeClass = sizeClass,
                                accentColor = accent,
                                inkColor = pageInk,
                                isLightMode = useLightMode
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                when (state.activeTab) {
                                    "search" -> SearchScreen(
                                        state = state,
                                        accentColor = accent,
                                        inkColor = pageInk,
                                        rowSurface = rowSurface,
                                        onMoreClick = ::openTrackMenu,
                                        onShowToast = ::showQueueSnackbar
                                    )
                                    "library" -> LibraryScreen(
                                        state = state,
                                        accentColor = accent,
                                        inkColor = pageInk,
                                        rowSurface = rowSurface,
                                        onOpenPlaylist = { state.activePlaylistId = it },
                                        onMoreClick = ::openTrackMenu,
                                        onShowToast = ::showQueueSnackbar
                                    )
                                    else -> HomeScreen(
                                        state = state,
                                        accentColor = accent,
                                        inkColor = pageInk,
                                        rowSurface = rowSurface,
                                        onOpenPlaylist = { state.activePlaylistId = it },
                                        onMoreClick = ::openTrackMenu,
                                        onShowToast = ::showQueueSnackbar
                                    )
                                }
                            }
                        }
                    }

                    // iOS 27 Beta 5 Zoom-In / Zoom-Out Album Detail Overlay
                    androidx.compose.animation.AnimatedVisibility(
                        visible = inPlaylistDetail && !inArtistDetail,
                        enter = scaleIn(
                            initialScale = 0.82f,
                            animationSpec = MotionTokens.glassBackdropSpring()
                        ) + fadeIn(MotionTokens.fastFadeSpring()),
                        exit = scaleOut(
                            targetScale = 0.82f,
                            animationSpec = MotionTokens.nowPlayingSpring()
                        ) + fadeOut(MotionTokens.fastFadeSpring())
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
                                    onMoreClick = ::openTrackMenu,
                                    onShowToast = ::showQueueSnackbar
                                )
                            } else {
                                SpotifyAlbumDetailScreen(
                                    playlist = pl,
                                    state = state,
                                    onBack = { state.activePlaylistId = null },
                                    onOpenPlaylist = { state.activePlaylistId = it },
                                    onMoreClick = ::openTrackMenu,
                                    onShowToast = ::showQueueSnackbar
                                )
                            }
                        }
                    }

                    // iOS 27 Full-Bleed Color-Matched Artist Page
                    androidx.compose.animation.AnimatedVisibility(
                        visible = inArtistDetail,
                        enter = scaleIn(
                            initialScale = 0.84f,
                            animationSpec = MotionTokens.glassBackdropSpring()
                        ) + fadeIn(MotionTokens.fastFadeSpring()),
                        exit = scaleOut(
                            targetScale = 0.84f,
                            animationSpec = MotionTokens.nowPlayingSpring()
                        ) + fadeOut(MotionTokens.fastFadeSpring())
                    ) {
                        val artistTrack = lastArtistTrackId?.let { DummyCatalog.trackById(it) } ?: state.currentTrack
                        AppleIos27ArtistScreen(
                            featuredTrack = artistTrack,
                            state = state,
                            accentColor = accent,
                            onBack = { activeArtistTrackId = null },
                            onMoreClick = ::openTrackMenu,
                            onShowToast = ::showQueueSnackbar
                        )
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

                        if (isApple && !useAppleSidebar && (inPlaylistDetail || inArtistDetail)) {
                            val brightAlbum = inPlaylistDetail && !inArtistDetail &&
                                (lastOpenedPlaylist?.tintColor?.luminance() ?: 0f) > 0.42f
                            AppleCollapsedBottomChrome(
                                state = state,
                                accentColor = accent,
                                adaptiveColor = adaptiveGlassColor,
                                isLightGlass = brightAlbum,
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
                                            horizontal = when {
                                                useAppleSidebar -> 24.dp
                                                isApple -> LayoutTokens.TabBarHorizontalInset
                                                else -> 12.dp
                                            },
                                            vertical = when {
                                                useAppleSidebar -> 14.dp
                                                isApple -> 0.dp
                                                else -> 4.dp
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    SwipeableMiniPlayer(
                                        state = state,
                                        onExpand = { state.nowPlayingExpanded = true },
                                        isLightGlass = detailUsesLightGlass,
                                        adaptiveColor = adaptiveGlassColor,
                                        modifier = if (useAppleSidebar) Modifier.fillMaxWidth(0.76f) else Modifier.fillMaxWidth()
                                    )
                                }
                                if (isApple && !useAppleSidebar) {
                                    Spacer(Modifier.height(LayoutTokens.MusicMiniPlayerGapAboveTab))
                                }
                            }

                            if (!useAppleSidebar) {
                                if (isApple) {
                                    AppleLiquidGlassBottomBar(
                                        activeTab = state.activeTab,
                                        accentColor = accent,
                                        adaptiveColor = if (detailUsesLightGlass) null else adaptiveGlassColor,
                                        isLightGlass = detailUsesLightGlass,
                                        onSelectTab = {
                                            state.activeTab = it
                                            state.activePlaylistId = null
                                            activeArtistTrackId = null
                                        }
                                    )
                                } else {
                                    SpotifyBottomBar(
                                        activeTab = state.activeTab,
                                        onSelectTab = {
                                            state.activeTab = it
                                            state.activePlaylistId = null
                                            activeArtistTrackId = null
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
        }

        // Full-screen Now Playing modal sheet with 1:1 spring motion & full touch/a11y isolation
        AnimatedVisibility(
            visible = state.nowPlayingExpanded,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = MotionTokens.glassBackdropSpring()
            ) + fadeIn(),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = MotionTokens.nowPlayingSpring()
            ) + fadeOut()
        ) {
            NowPlayingOverlay(
                state = state,
                isLandscapeOrTablet = isLandscapeOrTablet,
                onDismiss = {
                    state.showAirPlayPopover = false
                    state.spotifyCanvasMode = false
                    state.nowPlayingExpanded = false
                },
                modifier = Modifier.semantics { isTraversalGroup = true }
            )
        }

        // Dynamically anchored iOS 27 Liquid Glass Context Menu (Apple Music) or BottomSheet (Spotify)
        val sheetTrack = state.sheetTrackId?.let { DummyCatalog.trackById(it) }
        if (isApple) {
            AppleLiquidGlassContextMenu(
                track = sheetTrack,
                isLiked = sheetTrack?.let { state.isLiked(it.id) } ?: false,
                accentColor = accent,
                anchorYPx = state.menuAnchorYPx,
                adaptiveColor = adaptiveGlassColor,
                onDismiss = { state.sheetTrackId = null },
                onQueueNext = { tr ->
                    state.queueNext(tr.id)
                    showQueueSnackbar("Playing Next: ${tr.title}")
                },
                onQueueLater = { tr ->
                    state.queueLater(tr.id)
                    showQueueSnackbar("Playing After: ${tr.title}")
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

        // Native iOS 27 Profile & Mode Switcher Liquid Glass Popover (replaces debug header clutter!)
        ProfileSettingsGlassPopover(
            state = state,
            isLightMode = useLightMode,
            adaptiveColor = adaptiveGlassColor
        )
    }
    }
}

@Composable
private fun ProfileSettingsGlassPopover(
    state: MusicPlayerState,
    isLightMode: Boolean,
    adaptiveColor: Color
) {
    val isApple = state.appMode == AppMode.APPLE_MUSIC
    val ink = if (isLightMode) Color(0xFF111114) else Color.White
    AnimatedVisibility(
        visible = state.showProfileMenu,
        enter = fadeIn() + scaleIn(
            initialScale = 0.55f,
            animationSpec = MotionTokens.glassBackdropSpring()
        ),
        exit = fadeOut() + scaleOut(
            targetScale = 0.65f,
            animationSpec = MotionTokens.nowPlayingSpring()
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.16f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { state.showProfileMenu = false }
                .statusBarsPadding()
                .padding(top = 64.dp, end = 16.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            LiquidGlassSurface(
                shape = RoundedCornerShape(24.dp),
                tint = Color(0xFF1E1E26).copy(alpha = 0.68f),
                adaptiveColor = if (isLightMode) null else adaptiveColor,
                isLightGlass = isLightMode,
                modifier = Modifier
                    .width(236.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Experience", color = ink.copy(alpha = 0.6f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ModeChip("Apple Music", isApple, state.appleAccent, Color.White, ink.copy(alpha = 0.78f)) {
                            state.appMode = AppMode.APPLE_MUSIC
                            state.showProfileMenu = false
                        }
                        ModeChip("Spotify", !isApple, Color(0xFF1ED760), Color.Black, ink.copy(alpha = 0.78f)) {
                            state.appMode = AppMode.SPOTIFY
                            state.showProfileMenu = false
                        }
                    }
                    if (isApple) {
                        Text("Appearance", color = ink.copy(alpha = 0.6f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ModeChip("Dark", state.isDarkMode, ink, if (isLightMode) Color.White else Color.Black, ink.copy(alpha = 0.78f)) {
                                state.isDarkMode = true
                                state.showProfileMenu = false
                            }
                            ModeChip("Light", !state.isDarkMode, ink, if (isLightMode) Color.White else Color.Black, ink.copy(alpha = 0.78f)) {
                                state.isDarkMode = false
                                state.showProfileMenu = false
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuiteModeHeader(
    state: MusicPlayerState,
    sizeClass: WindowSizeClass,
    accentColor: Color,
    inkColor: Color,
    isLightMode: Boolean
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
        Text(
            text = when (state.activeTab) {
                "search" -> "Search"
                "library" -> if (isApple) "Library" else "Your Library"
                "new" -> "New"
                "radio" -> "Radio"
                else -> if (isApple) "Home" else "Good Evening"
            },
            color = inkColor,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.6).sp
        )

        // Native iOS 27 circular Profile Avatar orb (tapping opens Apple/Spotify & Light/Dark Liquid Glass popover)
        LiquidGlassSurface(
            shape = CircleShape,
            tint = if (isApple) accentColor.copy(alpha = 0.25f) else Color(0xFF1ED760).copy(alpha = 0.25f),
            isLightGlass = isLightMode,
            modifier = Modifier
                .size(38.dp)
                .iosPressScale(0.88f)
                .clickable { state.showProfileMenu = !state.showProfileMenu }
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = "Account & Switcher",
                    tint = if (isApple) accentColor else Color(0xFF1ED760),
                    modifier = Modifier.size(21.dp)
                )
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
    inactiveFg: Color,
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
            color = if (selected) activeFg else inactiveFg,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun HomeScreen(
    state: MusicPlayerState,
    accentColor: Color,
    inkColor: Color,
    rowSurface: Color,
    onOpenPlaylist: (String) -> Unit,
    onMoreClick: (String, Float) -> Unit,
    onShowToast: (String) -> Unit
) {
    val isApple = state.appMode == AppMode.APPLE_MUSIC

    LazyColumn(
        contentPadding = PaddingValues(bottom = 175.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Filter chips ONLY on Spotify Home (authentic iOS 27 Apple Music Home has NO filter chips!)
        if (!isApple) {
            item {
                val chips = listOf("All", "Music", "Podcasts", "Wrapped")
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
                                color = if (selected) Color.Black else Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Apple Music Top Picks for You (tall vertical editorial cards matching 3IGii9Fz360 00:02) vs Spotify Jump Back In
        item {
            Text(
                text = if (isApple) "Top Picks for You" else "Jump Back In",
                color = inkColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 10.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(DummyCatalog.playlists) { pl ->
                    if (isApple) {
                        val brightCard = pl.tintColor.luminance() > 0.42f
                        val cardInk = if (brightCard) Color(0xFF111114) else Color.White
                        Box(
                            modifier = Modifier
                                .width(228.dp)
                                .height(292.dp)
                                .iosPressScale(0.96f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenPlaylist(pl.id) }
                        ) {
                            ProceduralAlbumArt(
                                seed = pl.seed,
                                primary = pl.primaryColor,
                                secondary = pl.secondaryColor,
                                accent = pl.accentColor,
                                cornerRadius = 18.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0.0f to Color.Transparent,
                                            0.55f to Color.Transparent,
                                            1.0f to (if (brightCard) pl.tintColor.copy(alpha = 0.92f) else Color.Black.copy(alpha = 0.78f))
                                        )
                                    )
                            )
                            Text(
                                text = "Music",
                                color = cardInk.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(14.dp)
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "Made for You",
                                    color = cardInk.copy(alpha = 0.75f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = pl.title,
                                    color = cardInk,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = pl.description,
                                    color = cardInk.copy(alpha = 0.8f),
                                    fontSize = 12.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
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
                                cornerRadius = 8.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(pl.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(pl.description, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Apple Music horizontal Recently Played square shelf (matching 3IGii9Fz360 00:02)
        if (isApple) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recently Played", color = inkColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = inkColor.copy(alpha = 0.55f), modifier = Modifier.size(22.dp))
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(DummyCatalog.tracks) { tr ->
                        Column(
                            modifier = Modifier
                                .width(146.dp)
                                .iosPressScale(0.95f)
                                .clickable { state.selectTrack(tr.id) }
                        ) {
                            ProceduralAlbumArt(
                                seed = tr.seed,
                                primary = tr.primaryColor,
                                secondary = tr.secondaryColor,
                                accent = tr.accentColor,
                                cornerRadius = 12.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(tr.title, color = inkColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(tr.artist, color = inkColor.copy(alpha = 0.6f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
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
                    text = if (isApple) "Quick Picks" else "Made For You",
                    color = inkColor,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Swipe rows →",
                    color = inkColor.copy(alpha = 0.45f),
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
                inkColor = inkColor,
                surfaceColor = rowSurface,
                onPlay = { state.selectTrack(track.id) },
                onQueueNext = {
                    state.queueNext(track.id)
                    onShowToast(if (isApple) "Playing Next: ${track.title}" else "Added to Queue")
                },
                onQueueLater = {
                    state.queueLater(track.id)
                    onShowToast("Playing After: ${track.title}")
                },
                onToggleLike = { state.toggleLike(track.id) },
                onMoreClick = { y -> onMoreClick(track.id, y) }
            )
        }
    }
}

@Composable
private fun SearchScreen(
    state: MusicPlayerState,
    accentColor: Color,
    inkColor: Color,
    rowSurface: Color,
    onMoreClick: (String, Float) -> Unit,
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
        contentPadding = PaddingValues(bottom = 175.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { state.searchQuery = it },
                placeholder = {
                    Text(
                        if (isApple) "Artists, Songs, Lyrics, and More" else "What do you want to listen to?",
                        color = inkColor.copy(alpha = 0.55f)
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = inkColor.copy(alpha = 0.7f))
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = rowSurface,
                    unfocusedContainerColor = rowSurface,
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = inkColor,
                    unfocusedTextColor = inkColor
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
                inkColor = inkColor,
                surfaceColor = rowSurface,
                onPlay = { state.selectTrack(track.id) },
                onQueueNext = {
                    state.queueNext(track.id)
                    onShowToast(if (isApple) "Playing Next: ${track.title}" else "Added to Queue")
                },
                onQueueLater = {
                    state.queueLater(track.id)
                    onShowToast("Playing After: ${track.title}")
                },
                onToggleLike = { state.toggleLike(track.id) },
                onMoreClick = { y -> onMoreClick(track.id, y) }
            )
        }
    }
}

@Composable
private fun LibraryScreen(
    state: MusicPlayerState,
    accentColor: Color,
    inkColor: Color,
    rowSurface: Color,
    onOpenPlaylist: (String) -> Unit,
    onMoreClick: (String, Float) -> Unit,
    onShowToast: (String) -> Unit
) {
    val isApple = state.appMode == AppMode.APPLE_MUSIC
    val likedTracks = DummyCatalog.tracks.filter { state.isLiked(it.id) }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 175.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Playlists",
                color = inkColor,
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
                    Text(pl.title, color = inkColor, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(pl.description, color = inkColor.copy(alpha = 0.6f), fontSize = 12.sp)
                }
            }
        }
        item {
            Text(
                text = if (isApple) "Favorite Songs (${likedTracks.size})" else "Liked Songs (${likedTracks.size})",
                color = inkColor,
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
                inkColor = inkColor,
                surfaceColor = rowSurface,
                onPlay = { state.selectTrack(track.id) },
                onQueueNext = {
                    state.queueNext(track.id)
                    onShowToast(if (isApple) "Playing Next: ${track.title}" else "Added to Queue")
                },
                onQueueLater = {
                    state.queueLater(track.id)
                    onShowToast("Playing After: ${track.title}")
                },
                onToggleLike = { state.toggleLike(track.id) },
                onMoreClick = { y -> onMoreClick(track.id, y) }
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
    onMoreClick: (String, Float) -> Unit,
    onShowToast: (String) -> Unit
) {
    // 1:1 iOS 26.4 / iOS 27 Full-Bleed Color-Matched Album UI with automatic luminance contrast (iJQc26nHJcg BRAT inversion!)
    val listState = rememberLazyListState()
    val collapseProgress by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 520f).coerceIn(0f, 1f)
        }
    }
    val tracks = playlist.trackIds.map { DummyCatalog.trackById(it) }
    val isBrightAlbum = playlist.tintColor.luminance() > 0.42f
    val albumInk = if (isBrightAlbum) Color(0xFF101208) else Color.White
    val playPillBg = if (isBrightAlbum) Color(0xFF101208) else Color.White
    val playPillFg = if (isBrightAlbum) playlist.tintColor else Color.Black

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(playlist.secondaryColor, playlist.tintColor, playlist.primaryColor)
                )
            )
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 135.dp),
            modifier = Modifier.fillMaxSize()
        ) {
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
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to (if (isBrightAlbum) Color.Transparent else Color.Black.copy(alpha = 0.22f)),
                                    0.42f to Color.Transparent,
                                    0.78f to playlist.tintColor.copy(alpha = 0.85f),
                                    1.0f to playlist.tintColor
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = playlist.title,
                            color = albumInk,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "${DummyCatalog.trackById(playlist.trackIds.first()).artist} ›",
                            color = albumInk.copy(alpha = 0.90f),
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
                            color = albumInk.copy(alpha = 0.65f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        )
                        Spacer(Modifier.height(16.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            LiquidGlassSurface(
                                shape = CircleShape,
                                tint = albumInk.copy(alpha = 0.14f),
                                isLightGlass = isBrightAlbum,
                                modifier = Modifier
                                    .size(44.dp)
                                    .iosPressScale(0.88f)
                                    .clickable {
                                        state.shuffle = true
                                        state.selectTrack(tracks.random().id)
                                    }
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = albumInk, modifier = Modifier.size(20.dp))
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .height(46.dp)
                                    .iosPressScale(0.93f)
                                    .clip(CircleShape)
                                    .background(playPillBg)
                                    .clickable {
                                        state.selectTrack(tracks.first().id)
                                        state.isPlaying = true
                                    }
                                    .padding(horizontal = 36.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = playPillFg, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Play", color = playPillFg, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }

                            LiquidGlassSurface(
                                shape = CircleShape,
                                tint = albumInk.copy(alpha = 0.14f),
                                isLightGlass = isBrightAlbum,
                                modifier = Modifier
                                    .size(44.dp)
                                    .iosPressScale(0.88f)
                                    .clickable { onMoreClick(tracks.first().id, 620f) }
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.MoreHoriz, contentDescription = "More", tint = albumInk, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "${playlist.description}. Curated in Spatial Audio with dynamic lossless mastering for late-night sessions.  MORE",
                    color = albumInk.copy(alpha = 0.82f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(playlist.tintColor)
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }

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
                    inkColor = albumInk,
                    onPlay = { state.selectTrack(track.id) },
                    onQueueNext = {
                        state.queueNext(track.id)
                        onShowToast("Playing Next: ${track.title}")
                    },
                    onQueueLater = {
                        state.queueLater(track.id)
                        onShowToast("Playing After: ${track.title}")
                    },
                    onToggleLike = { state.toggleLike(track.id) },
                    onMoreClick = { y -> onMoreClick(track.id, y) },
                    modifier = Modifier.background(playlist.tintColor)
                )
            }
        }

        // Top floating glass bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(playlist.tintColor.copy(alpha = collapseProgress * 0.88f))
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LiquidGlassSurface(
                shape = CircleShape,
                tint = Color.Black.copy(alpha = 0.28f),
                isLightGlass = isBrightAlbum,
                modifier = Modifier
                    .size(38.dp)
                    .iosPressScale(0.88f)
                    .clickable { onBack() }
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Back", tint = albumInk, modifier = Modifier.size(26.dp))
                }
            }

            Text(
                text = playlist.title,
                color = albumInk,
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
                    isLightGlass = isBrightAlbum,
                    modifier = Modifier
                        .size(38.dp)
                        .iosPressScale(0.88f)
                        .clickable { onShowToast("Added ${playlist.title} to Library") }
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add", tint = albumInk, modifier = Modifier.size(20.dp))
                    }
                }
                LiquidGlassSurface(
                    shape = CircleShape,
                    tint = Color.Black.copy(alpha = 0.28f),
                    isLightGlass = isBrightAlbum,
                    modifier = Modifier
                        .size(38.dp)
                        .iosPressScale(0.88f)
                        .clickable { onMoreClick(tracks.first().id, 180f) }
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MoreHoriz, contentDescription = "More", tint = albumInk, modifier = Modifier.size(20.dp))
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
    onOpenPlaylist: (String) -> Unit,
    onMoreClick: (String, Float) -> Unit,
    onShowToast: (String) -> Unit
) {
    // 1:1 Spotify Album UI (tj-G9RTqQiA right side): mini preview pill, lower discovery shelves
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
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 175.dp),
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
                    Text(playlist.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Album · 2026 · New release", color = Color.White.copy(alpha = 0.68f), fontSize = 12.sp)
                    Spacer(Modifier.height(12.dp))

                    // Spotify action row: mini preview pill + (+, Download, •••) left; Shuffle + green Play circle right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            ProceduralAlbumArt(
                                seed = playlist.seed,
                                primary = playlist.primaryColor,
                                secondary = playlist.secondaryColor,
                                accent = playlist.accentColor,
                                cornerRadius = 6.dp,
                                modifier = Modifier
                                    .width(28.dp)
                                    .height(38.dp)
                                    .border(1.2.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                    .clickable {
                                        state.spotifyCanvasMode = true
                                        state.nowPlayingExpanded = true
                                    }
                            )
                            Icon(Icons.Rounded.AddCircleOutline, contentDescription = "Save", tint = Color.White.copy(alpha = 0.78f), modifier = Modifier.size(24.dp))
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = "Download", tint = Color.White.copy(alpha = 0.78f), modifier = Modifier.size(22.dp))
                            Icon(
                                Icons.Rounded.MoreHoriz,
                                contentDescription = "More",
                                tint = Color.White.copy(alpha = 0.78f),
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable { onMoreClick(tracks.first().id, 620f) }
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
                    onMoreClick = { y -> onMoreClick(track.id, y) }
                )
            }

            // Lower discovery shelf: You might also like (tj-G9RTqQiA 00:08–00:11)
            item {
                Text(
                    text = "You might also like",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 18.dp, top = 22.dp, bottom = 10.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(DummyCatalog.playlists.filter { it.id != playlist.id }) { other ->
                        Column(
                            modifier = Modifier
                                .width(136.dp)
                                .iosPressScale(0.95f)
                                .clickable { onOpenPlaylist(other.id) }
                        ) {
                            ProceduralAlbumArt(
                                seed = other.seed,
                                primary = other.primaryColor,
                                secondary = other.secondaryColor,
                                accent = other.accentColor,
                                cornerRadius = 6.dp,
                                modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(other.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("2026 · Album", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                        }
                    }
                }
            }
        }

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
    featuredTrack: DummyTrack,
    state: MusicPlayerState,
    accentColor: Color,
    onBack: () -> Unit,
    onMoreClick: (String, Float) -> Unit,
    onShowToast: (String) -> Unit
) {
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
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 135.dp),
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
                        Text("Upcoming Concerts ›", color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play Artist", tint = Color.Black, modifier = Modifier.size(32.dp))
                            }

                            LiquidGlassSurface(
                                shape = CircleShape,
                                tint = Color.White.copy(alpha = 0.16f),
                                adaptiveColor = featuredTrack.secondaryColor,
                                modifier = Modifier
                                    .size(44.dp)
                                    .iosPressScale(0.88f)
                                    .clickable { onMoreClick(featuredTrack.id, 620f) }
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.MoreHoriz, contentDescription = "More", tint = Color.White, modifier = Modifier.size(21.dp))
                                }
                            }
                        }
                    }
                }
            }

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
                        onShowToast("Playing After: ${tr.title}")
                    },
                    onToggleLike = { state.toggleLike(tr.id) },
                    onMoreClick = { y -> onMoreClick(tr.id, y) }
                )
            }
        }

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
