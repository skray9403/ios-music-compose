package com.skray9403.iosmusic.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import com.skray9403.iosmusic.data.ContextMenuKind

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.launch
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.derivedStateOf

import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skray9403.iosmusic.data.AlbumItem
import com.skray9403.iosmusic.data.AppleMusicCatalog
import com.skray9403.iosmusic.data.AppleMusicState
import com.skray9403.iosmusic.data.NowPlayingSubView
import com.skray9403.iosmusic.data.ArtistItem
import com.skray9403.iosmusic.data.Track
import com.skray9403.iosmusic.ui.theme.LayoutTokens
import com.skray9403.iosmusic.ui.theme.MotionTokens
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppleMusicRootApp(initialScreen: String? = null) {
    val state = remember(initialScreen) {
        AppleMusicState().apply {
            when (initialScreen) {
                "home" -> activeTab = "home"
                "new" -> activeTab = "new"
                "radio" -> activeTab = "radio"
                "search" -> activeTab = "search"
                "library" -> activeTab = "library"
                "album" -> {
                    activeTab = "library"
                    activeAlbumId = "a1"
                }
                "album_menu" -> {
                    activeTab = "library"
                    activeAlbumId = "a1"
                    contextMenuAlbum = AppleMusicCatalog.albums.firstOrNull { it.id == "a1" }
                }
                "artist" -> {
                    activeTab = "library"
                    activeArtistId = "ar1"
                }
                "artist_collapsed" -> {
                    activeTab = "library"
                    activeArtistId = "ar3"
                    bottomChromeCollapsed = true
                }
                "now_playing" -> {
                    nowPlayingExpanded = true
                    npSubView = NowPlayingSubView.ARTWORK
                    isPlaying = true
                }
                "lyrics" -> {
                    nowPlayingExpanded = true
                    npSubView = NowPlayingSubView.LYRICS
                    showSingSlider = true
                    isPlaying = true
                    progressSec = 6.5f
                }
            }
        }
    }
    val hazeState = remember { HazeState() }

    // Silky 20fps playback ticker for word-by-word karaoke lyrics & fluid scrubber
    LaunchedEffect(state.isPlaying, state.currentTrackId) {
        while (state.isPlaying) {
            delay(50L)
            val dur = state.currentTrack.durationSec.toFloat().coerceAtLeast(1f)
            state.progressSec = (state.progressSec + 0.05f).let { if (it >= dur) 0f else it }
        }
    }

    // Auto-clear toast
    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(1800L)
            state.toastMessage = null
        }
    }

    // Scroll-to-collapse bottom chrome morphing (1000142487.jpg Lana Del Rey 3rd phone)
    val chromeScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -14f && !state.bottomChromeCollapsed) {
                    state.bottomChromeCollapsed = true
                } else if (available.y > 18f && state.bottomChromeCollapsed) {
                    state.bottomChromeCollapsed = false
                }
                return Offset.Zero
            }
        }
    }

    val activeAlbum = state.activeAlbumId?.let { id -> AppleMusicCatalog.albums.firstOrNull { it.id == id } }
    val activeArtist = state.activeArtistId?.let { id -> AppleMusicCatalog.artists.firstOrNull { it.id == id } }

    // Determine whether the current backdrop expects Light Glass or Dark Glass
    val isLightGlass = when {
        activeArtist != null -> false
        activeAlbum != null -> !state.darkTheme && activeAlbum.tintColor.luminance() > 0.45f
        else -> !state.darkTheme
    }

    val canvasBg = if (state.darkTheme) Color(0xFF000000) else Color(0xFFFFFFFF)
    val primaryInk = if (state.darkTheme) Color.White else Color(0xFF111114)

    val scope = rememberCoroutineScope()
    var npDragProgress by remember { mutableFloatStateOf(0f) }
    val detailEdgeDragX = remember { Animatable(0f) }
    val hasDetailOverlay = activeAlbum != null || activeArtist != null

    LaunchedEffect(activeAlbum?.id, activeArtist?.id) {
        detailEdgeDragX.snapTo(0f)
    }

    // iOS 26 sheet depth scaling behind Now Playing (scales 1f -> 0.92f with 28dp top corners, live-linked to swipe down)
    val sheetDepthTarget = if (state.nowPlayingExpanded) (1f - npDragProgress).coerceIn(0f, 1f) else 0f
    val bgScale by animateFloatAsState(
        targetValue = 1f - 0.08f * sheetDepthTarget,
        animationSpec = MotionTokens.nowPlayingSpring(),
        label = "iosSheetBgScale"
    )
    val bgCorner by animateDpAsState(
        targetValue = (28f * sheetDepthTarget).dp,
        animationSpec = MotionTokens.nowPlayingSpring(),
        label = "iosSheetBgCorner"
    )
    val detailParallax by animateFloatAsState(
        targetValue = if (hasDetailOverlay) 1f else 0f,
        animationSpec = MotionTokens.nowPlayingSpring(),
        label = "detailParallax"
    )

    CompositionLocalProvider(LocalHazeState provides hazeState) {
        SharedTransitionLayout(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            // Main app layer (scales back smoothly when Now Playing morphs open)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = bgScale
                        scaleY = bgScale
                    }
                    .clip(RoundedCornerShape(topStart = bgCorner, topEnd = bgCorner))
                    .background(canvasBg)
                    .nestedScroll(chromeScrollConnection)
            ) {
                // Live scrollable content captured by Haze for GPU Liquid Glass refraction
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(state = hazeState)
                ) {
                    // Underlying tab content with smooth crossfade + iOS -22% parallax shift when pushing detail screen
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val effectiveParallax = (detailParallax - (detailEdgeDragX.value / size.width.coerceAtLeast(1f))).coerceIn(0f, 1f)
                                translationX = -effectiveParallax * size.width * 0.22f
                            }
                    ) {
                        val tabIndexMap = mapOf("home" to 0, "new" to 1, "radio" to 2, "library" to 3, "search" to 4)
                        AnimatedContent(
                            targetState = state.activeTab,
                            transitionSpec = {
                                val fromIdx = tabIndexMap[initialState] ?: 0
                                val toIdx = tabIndexMap[targetState] ?: 0
                                val dir = if (toIdx >= fromIdx) 1 else -1
                                (fadeIn(tween(240)) +
                                    slideInHorizontally(
                                        initialOffsetX = { fullWidth -> (fullWidth * 0.06f * dir).toInt() },
                                        animationSpec = spring(dampingRatio = 0.88f, stiffness = 340f)
                                    ) +
                                    scaleIn(
                                        initialScale = 0.978f,
                                        animationSpec = spring(dampingRatio = 0.88f, stiffness = 340f)
                                    )) togetherWith (fadeOut(tween(190)) +
                                    slideOutHorizontally(
                                        targetOffsetX = { fullWidth -> (-fullWidth * 0.04f * dir).toInt() },
                                        animationSpec = spring(dampingRatio = 0.90f, stiffness = 360f)
                                    ) +
                                    scaleOut(
                                        targetScale = 0.985f,
                                        animationSpec = tween(190)
                                    ))
                            },
                            label = "tabTransition"
                        ) { tab ->
                            when (tab) {
                                "home" -> HomeScreen(state, primaryInk, canvasBg)
                                "new" -> NewScreen(state, primaryInk, canvasBg)
                                "radio" -> RadioScreen(state, primaryInk, canvasBg)
                                "search" -> SearchScreen(state, primaryInk, canvasBg)
                                else -> LibraryScreen(state, primaryInk, canvasBg)
                            }
                        }

                        if (detailParallax > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.18f * detailParallax))
                            )
                        }
                    }

                    // Full-bleed Album Detail Overlay — iOS horizontal push + live left-edge swipe-back
                    AnimatedVisibility(
                        visible = activeAlbum != null && activeArtist == null,
                        enter = slideInHorizontally(
                            initialOffsetX = { it },
                            animationSpec = MotionTokens.nowPlayingSpring()
                        ),
                        exit = slideOutHorizontally(
                            targetOffsetX = { it },
                            animationSpec = MotionTokens.nowPlayingSpring()
                        )
                    ) {
                        if (activeAlbum != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { translationX = detailEdgeDragX.value.coerceAtLeast(0f) }
                                    .pointerInput(activeAlbum.id) {
                                        var startedAtEdge = false
                                        detectHorizontalDragGestures(
                                            onDragStart = { offset -> startedAtEdge = offset.x < 96f },
                                            onHorizontalDrag = { _, dragAmount ->
                                                if (startedAtEdge) {
                                                    val next = (detailEdgeDragX.value + dragAmount).coerceAtLeast(0f)
                                                    scope.launch { detailEdgeDragX.snapTo(next) }
                                                }
                                            },
                                            onDragEnd = {
                                                if (startedAtEdge && detailEdgeDragX.value > 180f) {
                                                    state.activeAlbumId = null
                                                } else {
                                                    scope.launch { detailEdgeDragX.animateTo(0f, MotionTokens.glassBackdropSpring()) }
                                                }
                                                startedAtEdge = false
                                            },
                                            onDragCancel = {
                                                scope.launch { detailEdgeDragX.animateTo(0f, MotionTokens.glassBackdropSpring()) }
                                                startedAtEdge = false
                                            }
                                        )
                                    }
                            ) {
                                FullBleedAlbumScreen(
                                    album = activeAlbum,
                                    state = state,
                                    onBack = { state.activeAlbumId = null }
                                )
                            }
                        }
                    }

                    // Full-bleed Artist Overlay — iOS horizontal push + live left-edge swipe-back
                    AnimatedVisibility(
                        visible = activeArtist != null,
                        enter = slideInHorizontally(
                            initialOffsetX = { it },
                            animationSpec = MotionTokens.nowPlayingSpring()
                        ),
                        exit = slideOutHorizontally(
                            targetOffsetX = { it },
                            animationSpec = MotionTokens.nowPlayingSpring()
                        )
                    ) {
                        if (activeArtist != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { translationX = detailEdgeDragX.value.coerceAtLeast(0f) }
                                    .pointerInput(activeArtist.id) {
                                        var startedAtEdge = false
                                        detectHorizontalDragGestures(
                                            onDragStart = { offset -> startedAtEdge = offset.x < 96f },
                                            onHorizontalDrag = { _, dragAmount ->
                                                if (startedAtEdge) {
                                                    val next = (detailEdgeDragX.value + dragAmount).coerceAtLeast(0f)
                                                    scope.launch { detailEdgeDragX.snapTo(next) }
                                                }
                                            },
                                            onDragEnd = {
                                                if (startedAtEdge && detailEdgeDragX.value > 180f) {
                                                    state.activeArtistId = null
                                                } else {
                                                    scope.launch { detailEdgeDragX.animateTo(0f, MotionTokens.glassBackdropSpring()) }
                                                }
                                                startedAtEdge = false
                                            },
                                            onDragCancel = {
                                                scope.launch { detailEdgeDragX.animateTo(0f, MotionTokens.glassBackdropSpring()) }
                                                startedAtEdge = false
                                            }
                                        )
                                    }
                            ) {
                                FullBleedArtistScreen(
                                    artist = activeArtist,
                                    state = state,
                                    onBack = { state.activeArtistId = null }
                                )
                            }
                        }
                    }
                }

                // Floating Continuous Morphing Liquid Glass Bottom Chrome (participates in SharedTransitionLayout!)
                AnimatedVisibility(
                    visible = !state.nowPlayingExpanded,
                    enter = fadeIn(MotionTokens.fastFadeSpring()),
                    exit = fadeOut(MotionTokens.fastFadeSpring()),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    MorphingAppleBottomChrome(
                        state = state,
                        isLightGlass = isLightGlass,
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this@AnimatedVisibility
                    )
                }

                // Toast pill
                AnimatedVisibility(
                    visible = state.toastMessage != null,
                    enter = fadeIn(MotionTokens.fastFadeSpring()) + scaleIn(initialScale = 0.9f, animationSpec = MotionTokens.glassPulseSpring()),
                    exit = fadeOut(MotionTokens.fastFadeSpring()),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 12.dp)
                ) {
                    LiquidGlassSurface(
                        isLightGlass = isLightGlass,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = state.toastMessage.orEmpty(),
                            color = if (isLightGlass) Color(0xFF111114) else Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }

                // Subtle dim scrim on main app layer as Now Playing morphs open
                if (sheetDepthTarget > 0.01f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.28f * sheetDepthTarget))
                    )
                }
            }

            // Full-Screen Now Playing Sheet — Continuous Shared-Bounds Morph from MiniPlayer Pill!
            AnimatedVisibility(
                visible = state.nowPlayingExpanded,
                enter = fadeIn(MotionTokens.fastFadeSpring()),
                exit = fadeOut(MotionTokens.fastFadeSpring())
            ) {
                NowPlayingSheetOverlay(
                    state = state,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@AnimatedVisibility,
                    onDragProgressChanged = { npDragProgress = it }
                )
            }

            // 1:1 Morphing Liquid Glass Context Menu (1000142486.png)
            LiquidGlassContextMenuOverlay(
                state = state,
                isLightGlass = isLightGlass && !state.nowPlayingExpanded
            )
        }
    }
}

/**
 * 1:1 from 1000142481.jpg & 1000142482.jpg:
 * - "Library" 34sp Bold + (...) + Profile avatar (tap to toggle Light/Dark mode)
 * - 3x2 Pinned Grid (with circular crop for Artist pins like MIKE)
 * - Apple Red Category rows (Playlists, Artists, Albums, Songs)
 * - "Recently Added" 2-column album grid scrolling behind Liquid Glass chrome
 */
@Composable
private fun LibraryScreen(state: AppleMusicState, ink: Color, bg: Color) {
    val pinned = AppleMusicCatalog.pinnedLibraryItems
    val listState = rememberLazyListState()
    val scrolledPastTitle by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 96 }
    }

    Box(modifier = Modifier.fillMaxSize().background(bg)) {
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = LayoutTokens.ScreenHorizontalMarginMusic,
            end = LayoutTokens.ScreenHorizontalMarginMusic,
            top = 10.dp,
            bottom = 168.dp
        )
    ) {
        item {
            ScreenHeaderBar(
                title = "Library",
                ink = ink,
                darkTheme = state.darkTheme,
                showMore = true,
                onMoreClick = { anchor -> state.openContextMenu(ContextMenuKind.LIBRARY, anchor.x, anchor.y) },
                onToggleTheme = { state.darkTheme = !state.darkTheme }
            )
            Spacer(Modifier.height(14.dp))
        }

        // 3x2 Pinned Grid (exact match to 1000142481.jpg)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                pinned.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .iosPressScale(0.95f)
                                    .clickable {
                                        if (item.isArtistPin) {
                                            state.activeArtistId = AppleMusicCatalog.artists.first().id
                                        } else {
                                            state.activeAlbumId = item.id
                                        }
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AlbumArtwork(
                                    seed = item.seed,
                                    shape = if (item.isArtistPin) CircleShape else RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                )
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = item.title,
                                    color = ink,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        }

        // Category Rows (Playlists, Artists, Albums, Songs)
        item {
            val categories = listOf(
                Triple(Icons.Rounded.QueueMusic, "Playlists") { state.activeAlbumId = "a1" },
                Triple(Icons.Rounded.Mic, "Artists") { state.activeArtistId = "ar1" },
                Triple(Icons.Rounded.Album, "Albums") { state.activeAlbumId = "a2" },
                Triple(Icons.Rounded.MusicNote, "Songs") { state.nowPlayingExpanded = true }
            )
            categories.forEach { (icon, label, action) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(LayoutTokens.MusicListRowPitch)
                        .clickable(onClick = action),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (label == "Albums") {
                        IosAlbumsStackIcon(tint = AppleMusicCatalog.appleRed, modifier = Modifier.size(23.dp))
                    } else {
                        Icon(icon, contentDescription = label, tint = AppleMusicCatalog.appleRed, modifier = Modifier.size(23.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(label, color = ink, fontSize = 19.sp, fontWeight = FontWeight.Normal, modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = ink.copy(alpha = 0.28f), modifier = Modifier.size(20.dp))
                }
                HorizontalDivider(
                    color = ink.copy(alpha = 0.09f),
                    thickness = 0.6.dp,
                    modifier = Modifier.padding(start = 37.dp)
                )
            }
            Spacer(Modifier.height(22.dp))
        }

        // Recently Added 2-column grid
        item {
            Text("Recently Added", color = ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
        }

        items(AppleMusicCatalog.albums.chunked(2)) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                pair.forEach { album ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .iosPressScale(0.96f)
                            .clickable { state.activeAlbumId = album.id }
                    ) {
                        AlbumArtwork(
                            seed = album.seed,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(album.title, color = ink, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(album.artist, color = ink.copy(alpha = 0.56f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
        FloatingScrolledTitlePill(
            title = "Library",
            visible = scrolledPastTitle,
            isLightGlass = !state.darkTheme,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

/**
 * 1:1 from 1000142483.jpg (Home / Listen Now):
 * - "Home" 34sp Bold + Profile avatar
 * - "Top Picks for You" tall editorial cards with full-bleed art + frosted footer
 * - "Recently Played >" square album shelf
 * - "Featured Artists >" circular artist portraits opening 1000142487.jpg Artist Pages
 */
@Composable
private fun HomeScreen(state: AppleMusicState, ink: Color, bg: Color) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 10.dp, bottom = 168.dp)
    ) {
        item {
            Box(modifier = Modifier.padding(horizontal = LayoutTokens.ScreenHorizontalMarginMusic)) {
                ScreenHeaderBar(
                    title = "Home",
                    ink = ink,
                    darkTheme = state.darkTheme,
                    showMore = false,
                    onMoreClick = { _ -> },
                    onToggleTheme = { state.darkTheme = !state.darkTheme }
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Top Picks for You",
                color = ink,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = LayoutTokens.ScreenHorizontalMarginMusic)
            )
            Spacer(Modifier.height(12.dp))
        }

        // Tall Editorial Cards (1000142483.jpg)
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = LayoutTokens.ScreenHorizontalMarginMusic),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(AppleMusicCatalog.albums.take(4)) { album ->
                    Column(
                        modifier = Modifier
                            .width(244.dp)
                            .iosPressScale(0.96f)
                            .clickable { state.activeAlbumId = album.id }
                    ) {
                        Text(
                            text = if (album.id == "a1") "Made for You" else "Updated Playlist",
                            color = ink.copy(alpha = 0.56f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(302.dp)
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            AlbumArtwork(
                                seed = album.seed,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Transparent,
                                                album.darkWash.copy(alpha = 0.88f),
                                                album.darkWash.copy(alpha = 0.96f)
                                            )
                                        )
                                    )
                                    .padding(horizontal = 14.dp, vertical = 14.dp)
                            ) {
                                Column {
                                    Text(album.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = album.editorialNote,
                                        color = Color.White.copy(alpha = 0.78f),
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(26.dp))
        }

        // Featured Artists (opens 1000142487.jpg full-bleed Artist Page!)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = LayoutTokens.ScreenHorizontalMarginMusic),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Featured Artists", color = ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = ink.copy(alpha = 0.4f), modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = LayoutTokens.ScreenHorizontalMarginMusic),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(AppleMusicCatalog.artists) { artist ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(108.dp)
                            .iosPressScale(0.95f)
                            .clickable { state.activeArtistId = artist.id }
                    ) {
                        AlbumArtwork(
                            seed = artist.seed,
                            shape = CircleShape,
                            modifier = Modifier.size(104.dp)
                        )
                        Spacer(Modifier.height(7.dp))
                        Text(artist.name, color = ink, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Spacer(Modifier.height(26.dp))
        }

        // Recently Played
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = LayoutTokens.ScreenHorizontalMarginMusic),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recently Played", color = ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = ink.copy(alpha = 0.4f), modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = LayoutTokens.ScreenHorizontalMarginMusic),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(AppleMusicCatalog.albums) { album ->
                    Column(
                        modifier = Modifier
                            .width(152.dp)
                            .iosPressScale(0.96f)
                            .clickable { state.activeAlbumId = album.id }
                    ) {
                        AlbumArtwork(seed = album.seed, shape = RoundedCornerShape(10.dp), modifier = Modifier.size(152.dp))
                        Spacer(Modifier.height(6.dp))
                        Text(album.title, color = ink, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(album.artist, color = ink.copy(alpha = 0.56f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun NewScreen(state: AppleMusicState, ink: Color, bg: Color) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = LayoutTokens.ScreenHorizontalMarginMusic,
            end = LayoutTokens.ScreenHorizontalMarginMusic,
            top = 10.dp,
            bottom = 168.dp
        )
    ) {
        item {
            ScreenHeaderBar("New", ink, state.darkTheme, false, {}, { state.darkTheme = !state.darkTheme })
            Spacer(Modifier.height(14.dp))
            Text("Top Songs", color = ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
        }
        items(AppleMusicCatalog.tracks) { track ->
            AppleTrackRow(track = track, state = state, ink = ink)
        }
    }
}

@Composable
private fun RadioScreen(state: AppleMusicState, ink: Color, bg: Color) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = LayoutTokens.ScreenHorizontalMarginMusic,
            end = LayoutTokens.ScreenHorizontalMarginMusic,
            top = 10.dp,
            bottom = 168.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            ScreenHeaderBar("Radio", ink, state.darkTheme, false, {}, { state.darkTheme = !state.darkTheme })
        }
        items(AppleMusicCatalog.radioShows) { show ->
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(" ${show.station}", color = ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("The new music that matters.", color = ink.copy(alpha = 0.56f), fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .iosPressScale(0.97f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(show.cardColor)
                        .clickable {
                            state.playTrack(AppleMusicCatalog.tracks.first())
                            state.nowPlayingExpanded = true
                        }
                ) {
                    AlbumArtwork(seed = show.seed, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxSize())
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.56f))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(show.schedule, color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(show.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(show.subtitle, color = Color.White.copy(alpha = 0.80f), fontSize = 12.sp, maxLines = 2)
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.90f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.Black, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }
    }
}

private data class BrowseCategory(
    val title: String,
    val startColor: Color,
    val endColor: Color,
    val seed: Int,
    val queryHint: String
)

private val appleBrowseCategories = listOf(
    BrowseCategory("Spatial Audio", Color(0xFF0091EA), Color(0xFF311B92), 2, "The Mirror"),
    BrowseCategory("Charts", Color(0xFFFF1744), Color(0xFFD500F9), 3, "Espresso"),
    BrowseCategory("Pop", Color(0xFFFF4081), Color(0xFFFF6D00), 1, "Rock Music"),
    BrowseCategory("Hip-Hop", Color(0xFFFF6D00), Color(0xFF212121), 5, "Nights"),
    BrowseCategory("K-Pop", Color(0xFFE040FB), Color(0xFF2962FF), 4, "Wicked Games"),
    BrowseCategory("Alternative", Color(0xFF00BFA5), Color(0xFF004D40), 8, "Happiness"),
    BrowseCategory("Electronic", Color(0xFF00B0FF), Color(0xFF1A237E), 2, "The Mirror"),
    BrowseCategory("R&B", Color(0xFFAA00FF), Color(0xFF4A148C), 6, "Wicked Games"),
    BrowseCategory("Hard Rock", Color(0xFFD50000), Color(0xFF1C1C1E), 7, "Rock Music"),
    BrowseCategory("Gaming", Color(0xFF00E676), Color(0xFF006064), 3, "Nights"),
    BrowseCategory("After Hours", Color(0xFF3D5AFE), Color(0xFF0D0D1A), 4, "Summertime"),
    BrowseCategory("Live Music", Color(0xFFFF3D00), Color(0xFF880E4F), 1, "Video Games"),
    BrowseCategory("Fitness", Color(0xFF76FF03), Color(0xFF1B5E20), 5, "Espresso"),
    BrowseCategory("Indie", Color(0xFFFFAB00), Color(0xFFBF360C), 8, "Happiness")
)

@Composable
private fun SearchScreen(state: AppleMusicState, ink: Color, bg: Color) {
    val query = state.searchQuery.trim().lowercase()
    val filtered = if (query.isBlank()) emptyList()
    else AppleMusicCatalog.tracks.filter {
        it.title.lowercase().contains(query) || it.artist.lowercase().contains(query) || it.album.lowercase().contains(query)
    }
    val listState = rememberLazyListState()
    val scrolledPastTitle by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 96 }
    }

    Box(modifier = Modifier.fillMaxSize().background(bg)) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = LayoutTokens.ScreenHorizontalMarginMusic,
                end = LayoutTokens.ScreenHorizontalMarginMusic,
                top = 10.dp,
                bottom = 176.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScreenHeaderBar("Search", ink, state.darkTheme, false, { _ -> }, { state.darkTheme = !state.darkTheme })
            }

            if (query.isBlank()) {
                item {
                    Text(
                        text = "Browse Categories",
                        color = ink,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp
                    )
                }
                items(appleBrowseCategories.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { cat ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.48f)
                                    .iosPressScale(0.95f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(listOf(cat.startColor, cat.endColor)))
                                    .clickable { state.searchQuery = cat.queryHint }
                            ) {
                                AlbumArtwork(
                                    seed = cat.seed,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer { alpha = 0.42f }
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                0.0f to cat.startColor.copy(alpha = 0.35f),
                                                0.55f to cat.endColor.copy(alpha = 0.42f),
                                                1.0f to Color.Black.copy(alpha = 0.56f)
                                            )
                                        )
                                )
                                Text(
                                    text = cat.title,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.2).sp,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(12.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                if (filtered.isEmpty()) {
                    item {
                        Text(
                            text = "No results for "${state.searchQuery}"",
                            color = ink.copy(alpha = 0.56f),
                            fontSize = 15.sp,
                            modifier = Modifier.padding(top = 24.dp)
                        )
                    }
                } else {
                    items(filtered) { track ->
                        AppleTrackRow(track = track, state = state, ink = ink)
                    }
                }
            }
        }

        FloatingScrolledTitlePill(
            title = "Search",
            visible = scrolledPastTitle,
            isLightGlass = !state.darkTheme,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

/**
 * 1:1 from 1000142486.png (Charli xcx — "Music, Fashion, Film"):
 * - Full-bleed photographic hero dissolving into color wash
 * - Top floating circular Liquid Glass Back (<) & More (...) buttons
 * - Centered Title, Artist, "Pop · 2026 · Dolby Atmos · Lossless"
 * - [Shuffle orb] [Solid Play Pill] [+ orb] hero action row
 * - Editorial blurb with bold "MORE" + tracklist
 */
@Composable
private fun FullBleedAlbumScreen(
    album: AlbumItem,
    state: AppleMusicState,
    onBack: () -> Unit
) {
    val lightWash = !state.darkTheme && album.tintColor.luminance() > 0.45f
    val washColor = if (lightWash) album.tintColor else album.darkWash
    val ink = if (lightWash) Color(0xFF111114) else Color.White
    val albumTracks = album.trackIds.map { AppleMusicCatalog.trackById(it) }

    Box(modifier = Modifier.fillMaxSize().background(washColor)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 168.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(470.dp)
                ) {
                    AlbumArtwork(
                        seed = album.seed,
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier.fillMaxSize()
                    )
                    // Smooth seamless dissolve into washColor
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Black.copy(alpha = 0.12f),
                                    0.45f to Color.Transparent,
                                    0.72f to washColor.copy(alpha = 0.78f),
                                    1.0f to washColor
                                )
                            )
                    )

                    // Centered Album Metadata + [Shuffle] [Play] [+] row
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = album.title,
                            color = ink,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = album.artist,
                            color = ink.copy(alpha = 0.85f),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Normal,
                            modifier = Modifier.clickable {
                                state.activeArtistId = AppleMusicCatalog.artists.first().id
                            }
                        )
                        Spacer(Modifier.height(6.dp))
                        DolbyLosslessMetaRow(
                            prefix = "${album.genre} · ${album.year}",
                            showDolby = album.subtitle.contains("Dolby"),
                            qualityLabel = "Lossless",
                            tint = ink.copy(alpha = 0.70f),
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(16.dp))

                        // [Shuffle] [▶ Play] [+] exact match to 1000142486.png
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .iosPressScale(0.90f)
                                    .clip(CircleShape)
                                    .background(ink.copy(alpha = 0.12f))
                                    .clickable {
                                        state.shuffleEnabled = true
                                        albumTracks.randomOrNull()?.let { state.playTrack(it) }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = ink, modifier = Modifier.size(21.dp))
                            }

                            Box(
                                modifier = Modifier
                                    .width(156.dp)
                                    .height(48.dp)
                                    .iosPressScale(0.94f)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(ink)
                                    .clickable {
                                        albumTracks.firstOrNull()?.let { state.playTrack(it) }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = washColor, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Play", color = washColor, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .iosPressScale(0.90f)
                                    .clip(CircleShape)
                                    .background(ink.copy(alpha = 0.12f))
                                    .clickable { state.toastMessage = "Added to Library" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add", tint = ink, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
            }

            // Editorial blurb with bold "MORE" (1000142486.png)
            item {
                Text(
                    text = buildAnnotatedString {
                        append(album.editorialNote)
                        append(" ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("MORE")
                        }
                    },
                    color = ink.copy(alpha = 0.82f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                )
                HorizontalDivider(color = ink.copy(alpha = 0.12f), modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp))
            }

            itemsIndexed(albumTracks) { idx, track ->
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    AppleTrackRow(
                        track = track,
                        state = state,
                        ink = ink,
                        trackNumber = idx + 1,
                        showArt = false
                    )
                }
            }
        }

        // Top Floating Liquid Glass Back (<) & More (...) orbs (1000142486.png)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            GlassCircleButton(
                icon = Icons.Rounded.ArrowBackIosNew,
                contentDescription = "Back",
                isLightGlass = lightWash,
                onClick = onBack
            )
            var albumMoreAnchor by remember { mutableStateOf(Offset.Zero) }
            var albumAdded by remember(album.id) { mutableStateOf(false) }
            LiquidGlassSurface(
                shape = RoundedCornerShape(999.dp),
                isLightGlass = lightWash,
                blurRadius = 7.dp,
                refractStrength = 22f,
                modifier = Modifier.height(42.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            albumAdded = !albumAdded
                            state.toastMessage = if (albumAdded) "Added to Library" else "Removed from Library"
                        },
                        modifier = Modifier
                            .size(34.dp)
                            .iosPressScale(0.86f)
                    ) {
                        Icon(
                            imageVector = if (albumAdded) Icons.Rounded.Check else Icons.Rounded.ArrowDownward,
                            contentDescription = "Download",
                            tint = if (lightWash) Color(0xFF111114) else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            state.openContextMenu(
                                kind = ContextMenuKind.ALBUM,
                                anchorX = albumMoreAnchor.x,
                                anchorY = albumMoreAnchor.y,
                                album = album
                            )
                        },
                        modifier = Modifier
                            .size(34.dp)
                            .iosPressScale(0.86f)
                            .onGloballyPositioned { albumMoreAnchor = it.boundsInRoot().center }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = "More",
                            tint = if (lightWash) Color(0xFF111114) else Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * 1:1 from 1000142487.jpg (The Weeknd / Sabrina Carpenter / Lana Del Rey):
 * - Full-bleed portrait dissolving into color-matched dark gradient
 * - Centered Artist Name + [i] [56dp White Play Circle] [☆]
 * - Latest Release frosted glass horizontal card
 * - "Top Songs >" list
 */
@Composable
private fun FullBleedArtistScreen(
    artist: ArtistItem,
    state: AppleMusicState,
    onBack: () -> Unit
) {
    val topTracks = artist.topTrackIds.map { AppleMusicCatalog.trackById(it) }

    Box(modifier = Modifier.fillMaxSize().background(artist.darkWash)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 168.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp)
                ) {
                    AlbumArtwork(
                        seed = artist.seed,
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Black.copy(alpha = 0.18f),
                                    0.42f to Color.Transparent,
                                    0.74f to artist.heroTint.copy(alpha = 0.85f),
                                    1.0f to artist.darkWash
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (artist.hasUpcomingConcerts) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = Color.White.copy(alpha = 0.82f), modifier = Modifier.size(13.dp))
                                Text("upcoming concerts", color = Color.White.copy(alpha = 0.82f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                            Spacer(Modifier.height(4.dp))
                        }
                        Text(
                            text = artist.name,
                            color = Color.White,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(14.dp))
                        // [i] [56dp White Play Circle] [☆]
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(26.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { state.toastMessage = "About ${artist.name}" }) {
                                Icon(Icons.Rounded.Info, contentDescription = "Info", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(22.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .iosPressScale(0.90f)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .clickable { topTracks.firstOrNull()?.let { state.playTrack(it) } },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.Black, modifier = Modifier.size(30.dp))
                            }
                            IconButton(onClick = { state.toastMessage = "Favorited ${artist.name}" }) {
                                Icon(Icons.Rounded.StarOutline, contentDescription = "Favorite", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                }
            }

            // Latest Release Glass Card (1000142487.jpg)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.10f))
                        .clickable { state.activeAlbumId = "a1" }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AlbumArtwork(seed = artist.seed, shape = RoundedCornerShape(10.dp), modifier = Modifier.size(72.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(artist.latestReleaseDate, color = Color.White.copy(alpha = 0.56f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(artist.latestReleaseTitle, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
                        Text(artist.latestReleaseSongs, color = Color.White.copy(alpha = 0.62f), fontSize = 12.sp)
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .clickable { state.toastMessage = "Added to Library" },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            // Top Songs >
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Top Songs", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.height(8.dp))
            }

            items(topTracks) { track ->
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    AppleTrackRow(track = track, state = state, ink = Color.White)
                }
            }
        }

        // Top Floating Liquid Glass Back (<) & [☆ | •••] Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCircleButton(
                icon = Icons.Rounded.ArrowBackIosNew,
                contentDescription = "Back",
                isLightGlass = false,
                onClick = onBack
            )
            LiquidGlassSurface(
                shape = RoundedCornerShape(999.dp),
                isLightGlass = false,
                modifier = Modifier.height(42.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { state.toastMessage = "Share ${artist.name}" }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.IosShare, contentDescription = "Share", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    var artistMoreAnchor by remember { mutableStateOf(Offset.Zero) }
                    IconButton(
                        onClick = {
                            state.openContextMenu(
                                kind = ContextMenuKind.ARTIST,
                                anchorX = artistMoreAnchor.x,
                                anchorY = artistMoreAnchor.y,
                                artist = artist,
                                track = topTracks.firstOrNull()
                            )
                        },
                        modifier = Modifier
                            .size(34.dp)
                            .onGloballyPositioned { artistMoreAnchor = it.boundsInRoot().center }
                    ) {
                        Icon(Icons.Rounded.MoreHoriz, contentDescription = "More", tint = Color.White, modifier = Modifier.size(19.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ScreenHeaderBar(
    title: String,
    ink: Color,
    darkTheme: Boolean,
    showMore: Boolean,
    onMoreClick: (Offset) -> Unit,
    onToggleTheme: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(LayoutTokens.NavBarHeight),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = ink,
            fontSize = LayoutTokens.LargeTitleSize,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.6).sp,
            modifier = Modifier.weight(1f)
        )
        if (showMore) {
            var moreAnchor by remember { mutableStateOf(Offset.Zero) }
            GlassCircleButton(
                icon = Icons.Rounded.MoreHoriz,
                contentDescription = "More",
                isLightGlass = !darkTheme,
                size = 34.dp,
                tint = ink,
                modifier = Modifier
                    .padding(end = 10.dp)
                    .onGloballyPositioned { moreAnchor = it.boundsInRoot().center },
                onClick = { onMoreClick(moreAnchor) }
            )
        }
        // Profile Avatar orb — tap to switch between iOS 26 Light & Dark Liquid Glass
        Box(
            modifier = Modifier
                .size(34.dp)
                .iosPressScale(0.90f)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFFB39DDB), Color(0xFFFA243C))))
                .clickable(onClick = onToggleTheme),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = "Toggle Light/Dark Mode",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun AppleTrackRow(
    track: Track,
    state: AppleMusicState,
    ink: Color,
    trackNumber: Int? = null,
    showArt: Boolean = true
) {
    val isCurrent = state.currentTrackId == track.id
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clickable { state.playTrack(track) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (trackNumber != null) {
                Box(modifier = Modifier.width(26.dp), contentAlignment = Alignment.CenterStart) {
                    if (isCurrent) {
                        IosBouncyBarsGlyph(
                            isPlaying = state.isPlaying,
                            tint = AppleMusicCatalog.appleRed,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Text("$trackNumber", color = ink.copy(alpha = 0.55f), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            if (showArt) {
                Box(modifier = Modifier.size(46.dp)) {
                    AlbumArtwork(seed = track.seed, shape = RoundedCornerShape(7.dp), modifier = Modifier.fillMaxSize())
                    if (isCurrent) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color.Black.copy(alpha = 0.44f)),
                            contentAlignment = Alignment.Center
                        ) {
                            IosBouncyBarsGlyph(
                                isPlaying = state.isPlaying,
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
                        color = if (isCurrent) AppleMusicCatalog.appleRed else ink,
                        fontSize = 16.sp,
                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (track.explicit) {
                        Spacer(Modifier.width(5.dp))
                        ExplicitBadge(ink)
                    }
                }
                Text(
                    text = "${track.album} · ${track.year}",
                    color = ink.copy(alpha = 0.55f),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            var trackMoreAnchor by remember { mutableStateOf(Offset.Zero) }
            IconButton(
                onClick = {
                    state.openContextMenu(
                        kind = ContextMenuKind.TRACK,
                        anchorX = trackMoreAnchor.x,
                        anchorY = trackMoreAnchor.y,
                        track = track
                    )
                },
                modifier = Modifier.onGloballyPositioned { trackMoreAnchor = it.boundsInRoot().center }
            ) {
                Icon(Icons.Rounded.MoreHoriz, contentDescription = "More", tint = ink.copy(alpha = 0.65f), modifier = Modifier.size(20.dp))
            }
        }
        HorizontalDivider(
            color = ink.copy(alpha = 0.08f),
            thickness = 0.6.dp,
            modifier = Modifier.padding(start = if (showArt) 58.dp else 26.dp)
        )
    }
}
