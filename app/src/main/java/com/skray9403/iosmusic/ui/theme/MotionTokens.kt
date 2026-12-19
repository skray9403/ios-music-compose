package com.skray9403.iosmusic.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 * Extracted from iOS_Assets:
 * - SpringSpy v5/v5.1 captures (28,257 events; 9,003 Music, 10,466 SpringBoard, 2,470 Maps, etc.)
 * - CoreAnimation archives: PlayPauseStop.caar, ForwardBackward.caar, Volume.ca/main.caml
 * - Internal PrototypeTools dump: MotionDumps/pt_settings.json (92 domains)
 */
object MotionTokens {

    // --- Core Spring Profiles (SpringSpy + .caar) ---

    /** Now Playing expand/collapse, glass lens morphs, backdrop settles (k=333.3, c=36.5, zeta=1.0). */
    const val NowPlayingSpringStiffness = 333.3f
    const val NowPlayingSpringDampingRatio = 1.0f

    /** Soft/lifted backdrop & sheet settle (k=333.3, c=29.2, zeta=0.80). */
    const val GlassBackdropDampingRatio = 0.80f

    /** Tab/list cell & shelf layout spring (k=438.6, c=41.9, zeta=1.0). */
    const val LayoutSpringStiffness = 438.6f
    const val LayoutSpringDampingRatio = 1.0f

    /** Fluid slider touchDown / interaction (k=288.0, c=26.5, zeta=0.781). */
    const val SliderTouchStiffness = 288.0f
    const val SliderTouchDampingRatio = 0.781f

    /** Button highlight snap-back (k=845.74, c=58.163, m=1.0, zeta=1.0). */
    const val ButtonSnapStiffness = 845.74f
    const val ButtonSnapDampingRatio = 1.0f

    /** Ultra-fast icon/opacity swap from ForwardBackward.caar (k=1311.13, c=72.419, m=1.0, zeta=1.0). */
    const val FastFadeStiffness = 1311.13f
    const val FastFadeDampingRatio = 1.0f

    /** Bouncy transport/glyph settle from .caar (m=2.0, k=300.0, c=30.0, zeta=0.612). */
    const val BouncyGlyphStiffness = 300.0f
    const val BouncyGlyphDampingRatio = 0.612f

    /** Overdamped glyph settle from .caar (m=2.0, k=300.0, c=50.0, zeta=1.021). */
    const val OverdampedGlyphDampingRatio = 1.021f

    // --- PrototypeTools: SwiftUI.GlassContainerPTDomain ---
    object GlassContainerPT {
        const val ScaleUpSpringDuration = 0.292f
        const val ScaleUpSpringBounce = 0.5f
        const val ScaleDownWidthSpringDuration = 0.416f
        const val ScaleDownHeightSpringDuration = 0.416f
        const val MaxScaleWidth = 1.2f
        const val MaxScaleHeight = 1.2f
        val TransitionBlurRadius: Dp = 10.dp
        /** Derived from duration 0.292s -> omega = 2*pi/0.292 ~= 21.5 -> k ~= 463f, zeta = 1 - bounce/2 ~= 0.75f. */
        const val ScalePulseStiffness = 463f
        const val ScalePulseDampingRatio = 0.75f
    }

    // --- PrototypeTools: _UIFluidSliderSettingsDomain ---
    object FluidSliderPT {
        const val DefaultStretchAmount = 50f
        const val SliderDriftFactor = 0.27f
        val MinSquishHeight: Dp = 4.dp
        const val PressScaleDampingRatio = 0.9f
        const val HorizontalVolumeUpScale = 1.03f
        const val HorizontalVolumeDownScale = 0.96f
    }

    // --- PrototypeTools: UIKit._UITabBarAnimationSettingsDomain ---
    object TabBarPT {
        const val ExpansionHysteresis = 4f
        const val CollapsedSpringDampingRatio = 0.75f
        const val ExpandIntermediateDampingRatio = 0.72f
        const val ScrollAwayDampingRatio = 0.80f
        /** Derived from trackingResponse = 0.15s -> k = (2*pi/0.15)^2 ~= 1754f. */
        const val TrackingStiffness = 1754f
        const val TrackingDampingRatio = 0.86f
        /** Derived from response = 0.50s -> k = (2*pi/0.50)^2 ~= 158f; faster settle at 0.32s ~= 385f. */
        const val SettleStiffness = 385f
    }

    // --- PrototypeTools: _UIFluidNavigationTransitionsDomain ---
    object FluidNavPT {
        const val EdgeFlickBoostThreshold = 1.5f
        const val EdgeFlickVelocityBoostFactor = 4.25f
        const val InteractiveDampingRatio = 0.85f
        const val NonInteractiveDampingRatio = 1.0f
    }

    // --- CoreAnimation: Music/Volume.ca/main.caml ---
    object VolumeCaPT {
        /** m=2, k=300, c=36 -> zeta = 36 / (2 * sqrt(600)) = 0.7348f */
        const val WaveStiffness = 300f
        const val WaveDampingRatio = 0.735f
        /** m=2, k=300, c=40 -> zeta = 40 / (2 * sqrt(600)) = 0.8165f */
        const val SpeakerDampingRatio = 0.816f
    }

    // --- Durations & Easings ---
    const val NavTransitionDurationMs = 350
    const val CancelFadeDurationMs = 200
    const val ScrollIndicatorFadeDurationMs = 250

    val LinearEasing: Easing = CubicBezierEasing(0.0f, 0.0f, 1.0f, 1.0f)
    val StandardDecelEasing: Easing = CubicBezierEasing(0.42f, 0.0f, 0.58f, 1.0f)

    // --- Compose SpringSpec Builders ---

    fun <T> nowPlayingSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = NowPlayingSpringDampingRatio,
        stiffness = NowPlayingSpringStiffness,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> glassBackdropSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = GlassBackdropDampingRatio,
        stiffness = NowPlayingSpringStiffness,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> layoutSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = LayoutSpringDampingRatio,
        stiffness = LayoutSpringStiffness,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> fluidSliderSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = SliderTouchDampingRatio,
        stiffness = SliderTouchStiffness,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> buttonSnapSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = ButtonSnapDampingRatio,
        stiffness = ButtonSnapStiffness,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> fastFadeSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = FastFadeDampingRatio,
        stiffness = FastFadeStiffness,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> bouncyGlyphSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = BouncyGlyphDampingRatio,
        stiffness = BouncyGlyphStiffness,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> glassPulseSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = GlassContainerPT.ScalePulseDampingRatio,
        stiffness = GlassContainerPT.ScalePulseStiffness,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> tabBarTrackingSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = TabBarPT.TrackingDampingRatio,
        stiffness = TabBarPT.TrackingStiffness,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> tabBarSettleSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = TabBarPT.ExpandIntermediateDampingRatio,
        stiffness = TabBarPT.SettleStiffness,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> volumeWaveSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = VolumeCaPT.WaveDampingRatio,
        stiffness = VolumeCaPT.WaveStiffness,
        visibilityThreshold = visibilityThreshold
    )

    fun navPositionSpec(): FiniteAnimationSpec<IntOffset> = tween(
        durationMillis = NavTransitionDurationMs,
        easing = LinearEasing
    )

    fun cancelFadeSpec(): FiniteAnimationSpec<Float> = tween(
        durationMillis = CancelFadeDurationMs,
        easing = StandardDecelEasing
    )

    fun fallbackSpring(): SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = NowPlayingSpringStiffness
    )
}
