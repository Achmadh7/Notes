package com.notedpad.app.ui.theme

import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import kotlin.math.PI

/**
 * Analytic spring physics adapted from `ktiays/UiUi` (`Spring::fromResponse`, `SwitchModernVisualElement`
 * well springs, `LiquidLensView` lift springs, `FlexAnimation`, and rubber-band momentum helpers).
 */
object UiUiMotion {
    val EaseOut: Easing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

    /** Matches `uiui::Spring::fromResponse(response, dampingRatio)`. */
    fun <T> fromResponse(
        response: Float = 0.36f,
        dampingRatio: Float = 1.0f,
        visibilityThreshold: T? = null,
    ): SpringSpec<T> {
        val omega = (2.0 * PI) / response.coerceAtLeast(0.05f)
        return spring(
            dampingRatio = dampingRatio.coerceIn(0.15f, 1.5f),
            stiffness = (omega * omega).toFloat(),
            visibilityThreshold = visibilityThreshold,
        )
    }

    /** Exact `SwitchModernVisualElement::wellSpring(towardOn)`: 0.68s toward On, 0.40s toward Off. */
    fun switchWellSpring(towardOn: Boolean, reducedMotion: Boolean = false): FiniteAnimationSpec<Float> =
        if (reducedMotion) tween(110)
        else fromResponse(response = if (towardOn) 0.68f else 0.40f, dampingRatio = 1.0f)

    /** Exact `LiquidLensView` spring: `Spring::fromResponse(0.25, 1.0)`. */
    fun liquidLensSpring(reducedMotion: Boolean = false): FiniteAnimationSpec<Float> =
        if (reducedMotion) tween(90)
        else fromResponse(response = 0.25f, dampingRatio = 1.0f)

    /** 4-channel `FlexInteraction` retarget spring for touch squash/stretch. */
    fun flexSpring(reducedMotion: Boolean = false): FiniteAnimationSpec<Float> =
        if (reducedMotion) tween(90)
        else fromResponse(response = 0.28f, dampingRatio = 0.82f)

    fun <T> smooth(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) tween(durationMillis = 120)
        else fromResponse(response = 0.35f, dampingRatio = 1.0f)

    fun <T> snappy(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) tween(durationMillis = 110)
        else fromResponse(response = 0.32f, dampingRatio = 0.78f)

    fun <T> bouncy(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) tween(durationMillis = 120)
        else fromResponse(response = 0.34f, dampingRatio = 0.72f)

    fun overlayEnterSpec(reducedMotion: Boolean = false): FiniteAnimationSpec<Float> =
        if (reducedMotion) tween(durationMillis = 110)
        else fromResponse(response = 0.32f, dampingRatio = 0.78f)

    fun overlayExitSpec(reducedMotion: Boolean = false): FiniteAnimationSpec<Float> =
        tween(durationMillis = if (reducedMotion) 90 else 160, easing = EaseOut)

    @OptIn(ExperimentalSharedTransitionApi::class)
    fun morphBoundsTransform(reducedMotion: Boolean = false): BoundsTransform =
        BoundsTransform { _, _ ->
            if (reducedMotion) tween(durationMillis = 120)
            else fromResponse(response = 0.36f, dampingRatio = 0.96f)
        }

    fun <T> fastExit(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        tween(durationMillis = if (reducedMotion) 90 else 150, easing = EaseOut)

    fun fastFade(reducedMotion: Boolean = false): FiniteAnimationSpec<Float> =
        tween(durationMillis = if (reducedMotion) 90 else 160, easing = EaseOut)

    fun fastColorFade(reducedMotion: Boolean = false): FiniteAnimationSpec<Color> =
        tween(durationMillis = if (reducedMotion) 90 else 150, easing = EaseOut)

    fun rubberBand(offset: Float, limit: Float, coefficient: Float = 0.3f): Float {
        if (limit <= 0f) return 0f
        if (offset in 0f..limit) return offset
        val overscroll = if (offset < 0f) -offset else offset - limit
        val damped = (1f - 1f / (overscroll * coefficient / limit + 1f)) * limit
        return if (offset < 0f) -damped else limit + damped
    }

    fun projectMomentum(
        position: Float,
        velocityPerSecond: Float,
        decelerationRate: Float = 0.992f,
    ): Float {
        val clampedRate = decelerationRate.coerceIn(0.90f, 0.999f)
        val delta = (velocityPerSecond / 1000f) * clampedRate / (1f - clampedRate)
        return position + delta
    }

    fun glassSwap(reducedMotion: Boolean = false): ContentTransform =
        if (reducedMotion) {
            fadeIn(fastFade(true)) togetherWith fadeOut(fastExit(true))
        } else {
            ContentTransform(
                targetContentEnter = fadeIn(fastFade(false)) + scaleIn(smooth(false), initialScale = 0.92f),
                initialContentExit = fadeOut(fastExit(false)) + scaleOut(fastExit(false), targetScale = 0.92f),
                sizeTransform = SizeTransform(clip = false) { _, _ -> smooth(false) },
            )
        }

    fun barSwap(reducedMotion: Boolean = false): ContentTransform =
        if (reducedMotion) {
            fadeIn(fastFade(true)) togetherWith fadeOut(fastExit(true))
        } else {
            ContentTransform(
                targetContentEnter = fadeIn(fastFade(false)) + slideInVertically(smooth(false)) { it / 2 },
                initialContentExit = fadeOut(fastExit(false)) + slideOutVertically(fastExit(false)) { it / 2 },
                sizeTransform = SizeTransform(clip = false),
            )
        }

    fun slotEnter(reducedMotion: Boolean = false): EnterTransition =
        if (reducedMotion) fadeIn(fastFade(true))
        else fadeIn(fastFade(false)) + expandHorizontally(tween(200, easing = EaseOut), expandFrom = Alignment.Start)

    fun slotExit(reducedMotion: Boolean = false): ExitTransition =
        if (reducedMotion) fadeOut(fastExit(true))
        else fadeOut(fastExit(false)) + shrinkHorizontally(tween(150, easing = EaseOut), shrinkTowards = Alignment.Start)

    fun popEnter(reducedMotion: Boolean = false): EnterTransition =
        if (reducedMotion) fadeIn(fastFade(true))
        else fadeIn(fastFade(false)) + scaleIn(smooth(false), initialScale = 0.88f)

    fun popExit(reducedMotion: Boolean = false): ExitTransition =
        if (reducedMotion) fadeOut(fastExit(true))
        else fadeOut(fastExit(false)) + scaleOut(fastExit(false), targetScale = 0.88f)

    fun revealEnter(reducedMotion: Boolean = false): EnterTransition =
        if (reducedMotion) fadeIn(fastFade(true))
        else fadeIn(fastFade(false)) + expandVertically(smooth(false))

    fun revealExit(reducedMotion: Boolean = false): ExitTransition =
        if (reducedMotion) fadeOut(fastExit(true))
        else fadeOut(fastExit(false)) + shrinkVertically(fastExit(false))
}
