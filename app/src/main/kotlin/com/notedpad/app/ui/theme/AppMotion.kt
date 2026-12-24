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
 * Combined COUI 17 motion interpolators (`COUIEaseInterpolators` + `folmeSpring`) and `UiUi`
 * damped harmonic spring parameters (`Spring::smooth`, `snappy`, `bouncy`).
 */
object AppMotion {
    val COUIEase: Easing = CubicBezierEasing(0.33f, 0f, 0.67f, 1f)
    val COUIInEase: Easing = CubicBezierEasing(0f, 0f, 0.1f, 1f)
    val COUIMoveEase: Easing = CubicBezierEasing(0.3f, 0f, 0.1f, 1f)

    fun <T> folmeSpring(
        damping: Float,
        response: Float,
        visibilityThreshold: T? = null,
    ): SpringSpec<T> {
        val omega = 2.0 * PI / response.coerceAtLeast(0.05f)
        return spring(
            dampingRatio = damping,
            stiffness = (omega * omega).toFloat(),
            visibilityThreshold = visibilityThreshold,
        )
    }

    fun <T> standardSpring(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) tween(durationMillis = 120)
        else folmeSpring(damping = 1.0f, response = 0.34f)

    fun <T> fluidPressSpring(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) tween(durationMillis = 120)
        else folmeSpring(damping = 0.72f, response = 0.32f)

    fun overlayEnterSpec(reducedMotion: Boolean = false): FiniteAnimationSpec<Float> =
        if (reducedMotion) tween(durationMillis = 110)
        else folmeSpring(damping = 0.76f, response = 0.34f)

    fun overlayExitSpec(reducedMotion: Boolean = false): FiniteAnimationSpec<Float> =
        tween(durationMillis = if (reducedMotion) 90 else 170, easing = COUIMoveEase)

    @OptIn(ExperimentalSharedTransitionApi::class)
    fun morphBoundsTransform(reducedMotion: Boolean = false): BoundsTransform =
        BoundsTransform { _, _ ->
            if (reducedMotion) tween(durationMillis = 120)
            else folmeSpring(damping = 0.96f, response = 0.36f)
        }

    fun <T> fastExit(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        tween(durationMillis = if (reducedMotion) 90 else 150, easing = COUIMoveEase)

    fun fastFade(reducedMotion: Boolean = false): FiniteAnimationSpec<Float> =
        tween(durationMillis = if (reducedMotion) 90 else 160, easing = COUIInEase)

    fun fastColorFade(reducedMotion: Boolean = false): FiniteAnimationSpec<Color> =
        tween(durationMillis = if (reducedMotion) 90 else 150, easing = COUIEase)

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
                targetContentEnter = fadeIn(fastFade(false)) + scaleIn(standardSpring(false), initialScale = 0.92f),
                initialContentExit = fadeOut(fastExit(false)) + scaleOut(fastExit(false), targetScale = 0.92f),
                sizeTransform = SizeTransform(clip = false) { _, _ -> standardSpring(false) },
            )
        }

    fun barSwap(reducedMotion: Boolean = false): ContentTransform =
        if (reducedMotion) {
            fadeIn(fastFade(true)) togetherWith fadeOut(fastExit(true))
        } else {
            ContentTransform(
                targetContentEnter = fadeIn(fastFade(false)) + slideInVertically(standardSpring(false)) { it / 2 },
                initialContentExit = fadeOut(fastExit(false)) + slideOutVertically(fastExit(false)) { it / 2 },
                sizeTransform = SizeTransform(clip = false),
            )
        }

    fun slotEnter(reducedMotion: Boolean = false): EnterTransition =
        if (reducedMotion) fadeIn(fastFade(true))
        else fadeIn(fastFade(false)) + expandHorizontally(tween(200, easing = COUIInEase), expandFrom = Alignment.Start)

    fun slotExit(reducedMotion: Boolean = false): ExitTransition =
        if (reducedMotion) fadeOut(fastExit(true))
        else fadeOut(fastExit(false)) + shrinkHorizontally(tween(150, easing = COUIMoveEase), shrinkTowards = Alignment.Start)

    fun popEnter(reducedMotion: Boolean = false): EnterTransition =
        if (reducedMotion) fadeIn(fastFade(true))
        else fadeIn(fastFade(false)) + scaleIn(standardSpring(false), initialScale = 0.88f)

    fun popExit(reducedMotion: Boolean = false): ExitTransition =
        if (reducedMotion) fadeOut(fastExit(true))
        else fadeOut(fastExit(false)) + scaleOut(fastExit(false), targetScale = 0.88f)

    fun revealEnter(reducedMotion: Boolean = false): EnterTransition =
        if (reducedMotion) fadeIn(fastFade(true))
        else fadeIn(fastFade(false)) + expandVertically(standardSpring(false))

    fun revealExit(reducedMotion: Boolean = false): ExitTransition =
        if (reducedMotion) fadeOut(fastExit(true))
        else fadeOut(fastExit(false)) + shrinkVertically(fastExit(false))
}
