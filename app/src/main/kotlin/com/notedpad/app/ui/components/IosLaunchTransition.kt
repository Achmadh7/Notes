package com.notedpad.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.notedpad.app.ui.theme.NotesTheme

/**
 * Cold-launch default iOS SpringBoard card-expand transition: opens the initial screen
 * smoothly from a rounded card (0.86x -> 1.0x, 36dp -> 0dp) with zero floating icon overlay.
 */
@Composable
fun IosAppLaunchContainer(
    reducedMotion: Boolean = NotesTheme.reducedMotion,
    content: @Composable () -> Unit,
) {
    val colors = NotesTheme.colors
    val density = LocalDensity.current
    var hasPlayed by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (hasPlayed) 1f else 0f) }

    LaunchedEffect(Unit) {
        if (!hasPlayed) {
            val spec = if (reducedMotion) {
                tween<Float>(durationMillis = 90)
            } else {
                spring(dampingRatio = 0.90f, stiffness = 320f)
            }
            progress.animateTo(1f, spec)
            hasPlayed = true
        }
    }

    val p = progress.value
    val animating = !hasPlayed && p < 0.996f
    val dropOffsetPx = with(density) { 10.dp.toPx() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (animating) {
                        val contentAlpha = (p / 0.36f).coerceIn(0f, 1f)
                        if (reducedMotion) {
                            Modifier.graphicsLayer { alpha = contentAlpha }
                        } else {
                            val clamped = p.coerceIn(0f, 1f)
                            val radiusDp = (36f * (1f - clamped)).coerceAtLeast(0f).dp
                            val scale = 0.86f + 0.14f * p
                            val cardShape = RoundedCornerShape(radiusDp)
                            Modifier.graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationY = dropOffsetPx * (1f - clamped)
                                alpha = contentAlpha
                                if (radiusDp > 0.5.dp) {
                                    shape = cardShape
                                    clip = true
                                }
                            }
                        }
                    } else {
                        Modifier
                    },
                ),
        ) {
            content()
        }
    }
}
