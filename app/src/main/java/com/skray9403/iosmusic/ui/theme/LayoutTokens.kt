package com.skray9403.iosmusic.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Extracted from 390x866 @2x iOS UI tree dumps (iOS_Assets/ComposeTokens/LayoutTokens.kt):
 * - Music: 01_Library.json, 02_Home.json, 03_Search.json, 07_NowPlaying.json
 * - Photos, Apple TV, Maps, SpringBoard / Widgets
 */
object LayoutTokens {

    // --- Shared Chrome (390x866 logical pt reference) ---
    val NavBarTopOffset: Dp = 47.dp
    val NavBarHeight: Dp = 54.dp
    val SearchBarExpandedNavHeight: Dp = 108.dp
    val SearchFieldHeight: Dp = 44.dp
    val ScopeControlHeight: Dp = 36.dp
    val ScopeControlRadius: Dp = 18.dp
    val ScreenHorizontalMarginMusic: Dp = 20.dp
    val ScreenHorizontalMarginPhotos: Dp = 16.dp
    val GlassActionButtonSize: Dp = 44.dp
    val GlassActionInnerSize: Dp = 36.dp
    val GlassActionGap: Dp = 12.dp

    // --- Floating Tab Bar & Liquid Lens ---
    val TabBarHorizontalInset: Dp = 21.dp
    val TabBarBottomMargin: Dp = 21.dp
    val TabBarHeight: Dp = 62.dp
    val TabLensHeight: Dp = 54.dp
    val TabLensRadius: Dp = 27.dp
    val TabLensShape = RoundedCornerShape(27.dp)
    val TabBarFourSlotWidth: Dp = 95.dp
    val TabBarFourSlotPitch: Dp = 81.7.dp
    val PhotosDetachedSearchSize: Dp = 62.dp
    val PhotosTabPillWidth: Dp = 191.dp
    val PhotosTabSlotWidth: Dp = 95.5.dp

    // --- Apple Music ---
    val MusicListRowPitch: Dp = 52.dp
    val MusicMiniPlayerHeight: Dp = 48.dp
    val MusicMiniPlayerGapAboveTab: Dp = 8.dp
    val MusicMiniPlayerArtSize: Dp = 30.dp
    val MusicMiniPlayerTransportSize: Dp = 32.dp
    val MusicNowPlayingArtInset: Dp = 24.dp
    val MusicNowPlayingArtSize: Dp = 342.dp
    val MusicNowPlayingPausedArtSize: Dp = 250.dp
    val MusicNowPlayingPausedScale: Float = 250f / 342f // 0.731f
    val MusicNowPlayingTitleInset: Dp = 32.dp
    val MusicNowPlayingTitleTop: Dp = 492.dp
    val MusicSliderTrackHeight: Dp = 7.dp
    val MusicSliderTrackRadius: Dp = 3.5.dp
    val MusicTransportButtonSize: Dp = 40.dp
    val MusicTransportPitch: Dp = 106.dp
    val MusicTransportTop: Dp = 630.dp
    val MusicVolumeTop: Dp = 738.5.dp
    val MusicBottomBarTop: Dp = 781.dp
    val MusicBottomBarHitSize: Dp = 38.dp
    val MusicBottomBarPitch: Dp = 114.dp

    // --- Typography Scale (captured .SFUI logical sizes) ---
    val LargeTitleSize = 34.sp
    val NowPlayingTitleSize = 20.sp
    val SearchPlaceholderSize = 17.sp
    val BodyMetaSize = 15.sp
    val MiniPlayerTitleSize = 13.sp
    val TimeLabelSize = 12.sp
    val TabLabelSize = 10.sp
}
