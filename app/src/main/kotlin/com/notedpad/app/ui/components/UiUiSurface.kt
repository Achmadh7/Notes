package com.notedpad.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberCanvasBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.RoundedRectangularShape
import com.notedpad.app.ui.theme.UiUiColors
import com.notedpad.app.ui.theme.UiUiTheme

/** Glass presets derived from `ktiays/UiUi` `GlassMaterialProvider.cpp` & `LiquidLensView.cpp`. */
enum class UiUiGlassStyle {
    Clear,
    Regular,
    LiquidLens,
    Frosted,
    Tinted,
}

val LocalUiUiBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/** Synthetic canvas backdrop used inside standalone dialogs, PIN sheets, and `rememberCombinedBackdrop`. */
@Composable
fun rememberUiUiAmbientBackdrop(colors: UiUiColors = UiUiTheme.colors): Backdrop =
    rememberCanvasBackdrop {
        drawRect(colors.groupedBackground)
        val primaryAura = colors.primary.copy(alpha = if (colors.isDark) 0.14f else 0.10f)
        val indigoAura = colors.moveIndigo.copy(alpha = if (colors.isDark) 0.10f else 0.06f)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(primaryAura, Color.Transparent),
                center = Offset(size.width * 0.86f, size.height * 0.14f),
                radius = (size.maxDimension * 0.8f).coerceAtLeast(1f),
            ),
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(indigoAura, Color.Transparent),
                center = Offset(size.width * 0.16f, size.height * 0.84f),
                radius = (size.maxDimension * 0.7f).coerceAtLeast(1f),
            ),
        )
    }

/** Base grouped background wash paired with `UiUi` subtle top-right ambient tint. */
fun Modifier.uiUiAmbientCanvas(
    colors: UiUiColors,
    accentGlow: Boolean = true,
): Modifier = drawWithContent {
    drawRect(colors.groupedBackground)
    if (accentGlow) {
        val topTint = colors.primary.copy(alpha = if (colors.isDark) 0.07f else 0.055f)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(topTint, Color.Transparent),
                center = Offset(size.width * 0.88f, size.height * 0.06f),
                radius = (size.maxDimension * 0.65f).coerceAtLeast(1f),
            ),
        )
    }
    drawContent()
}

/**
 * Applies `ktiays/UiUi` `GlassMaterialProvider` recipes (`Regular` luminance clamp, `Clear`
 * crisp lens, `LiquidLens`, `Frosted`, and `Tinted` gold glaze) over Backdrop's offscreen engine.
 */
@Composable
fun Modifier.uiUiGlassSurface(
    backdrop: Backdrop? = LocalUiUiBackdrop.current,
    style: UiUiGlassStyle = UiUiGlassStyle.Regular,
    shape: () -> Shape,
    lightAngle: Float = 45f,
    reducedMotion: Boolean = UiUiTheme.reducedMotion,
    accentColor: Color? = null,
    layerBlock: (GraphicsLayerScope.() -> Unit)? = null,
    surfaceTintAlpha: Float? = null,
): Modifier {
    val colors = UiUiTheme.colors
    val isDark = colors.isDark
    val effectiveAccent = accentColor ?: colors.primary

    // Clear pills stay lightweight without running per-frame backdrop blur/lens shaders (antislop R-10).
    if (backdrop == null || style == UiUiGlassStyle.Clear) {
        val resolvedShape = shape()
        val fallbackBg = when (style) {
            UiUiGlassStyle.Tinted -> effectiveAccent.copy(alpha = 0.94f)
            UiUiGlassStyle.LiquidLens -> colors.groupedCardElevated.copy(alpha = if (isDark) 0.90f else 0.95f)
            UiUiGlassStyle.Clear -> if (isDark) colors.groupedCardElevated.copy(alpha = 0.72f) else colors.groupedCard.copy(alpha = 0.86f)
            UiUiGlassStyle.Regular -> colors.groupedCard.copy(alpha = if (isDark) 0.82f else 0.90f)
            UiUiGlassStyle.Frosted -> colors.groupedCardElevated.copy(alpha = if (isDark) 0.90f else 0.96f)
        }
        val rim = when {
            style == UiUiGlassStyle.Tinted -> Color.White.copy(alpha = if (isDark) 0.25f else 0.42f)
            isDark -> Color.White.copy(alpha = 0.14f)
            else -> colors.separator.copy(alpha = 0.55f)
        }
        return this
            .let { mod -> if (layerBlock != null) mod.graphicsLayer(layerBlock) else mod }
            .clip(resolvedShape)
            .background(fallbackBg, resolvedShape)
            .border(0.6.dp, rim, resolvedShape)
    }

    val blurDp = when (style) {
        UiUiGlassStyle.Clear -> 2.dp
        UiUiGlassStyle.Regular -> 5.dp
        UiUiGlassStyle.LiquidLens -> 1.5.dp
        UiUiGlassStyle.Frosted -> 16.dp
        UiUiGlassStyle.Tinted -> 5.dp
    }

    val lensHeightDp = 7.dp
    val lensAmountDp = 14.dp

    return this.drawBackdrop(
        backdrop = backdrop,
        shape = shape,
        layerBlock = layerBlock,
        effects = {
            vibrancy()
            when (style) {
                UiUiGlassStyle.Regular -> colorControls(
                    brightness = if (isDark) -0.05f else 0.04f,
                    contrast = if (isDark) 1.12f else 1.06f,
                    saturation = if (isDark) 1.25f else 1.18f,
                )
                UiUiGlassStyle.Frosted -> colorControls(
                    brightness = if (isDark) -0.04f else 0.05f,
                    contrast = 1.06f,
                    saturation = 1.08f,
                )
                UiUiGlassStyle.LiquidLens -> colorControls(
                    brightness = if (isDark) 0.03f else 0.06f,
                    contrast = 1.10f,
                    saturation = if (isDark) 1.26f else 1.16f,
                )
                UiUiGlassStyle.Tinted -> colorControls(
                    brightness = if (isDark) 0.04f else 0.02f,
                    contrast = 1.08f,
                    saturation = 1.12f,
                )
                UiUiGlassStyle.Clear -> Unit
            }
            val blurPx = blurDp.toPx()
            if (blurPx > 0.5f) blur(blurPx)
            val activeShape = this.shape
            val minDim = size.minDimension
            val supportsSdfLens = activeShape is RoundedRectangularShape || activeShape is CornerBasedShape
            if (style == UiUiGlassStyle.LiquidLens && !reducedMotion && supportsSdfLens && minDim > 4f) {
                val safeHeight = lensHeightDp.toPx().coerceIn(0f, minDim * 0.35f)
                val safeAmount = lensAmountDp.toPx().coerceIn(0f, minDim * 0.50f)
                if (safeHeight > 1f && safeAmount > 1f) {
                    lens(
                        refractionHeight = safeHeight,
                        refractionAmount = safeAmount,
                        depthEffect = true,
                        chromaticAberration = false,
                    )
                }
            }
        },
        highlight = {
            Highlight(
                width = if (style == UiUiGlassStyle.LiquidLens) 0.85.dp else 0.65.dp,
                blurRadius = 1.2.dp,
                alpha = when {
                    style == UiUiGlassStyle.Tinted -> if (isDark) 0.46f else 0.64f
                    isDark -> 0.36f
                    else -> 0.74f
                },
                style = HighlightStyle.Default(
                    color = Color.White,
                    blendMode = BlendMode.Plus,
                    angle = lightAngle,
                    falloff = 1.0f,
                ),
            )
        },
        shadow = {
            when (style) {
                UiUiGlassStyle.LiquidLens -> Shadow(
                    radius = 9.dp,
                    offset = DpOffset(0.dp, 3.dp),
                    color = Color.Black,
                    alpha = if (isDark) 0.34f else 0.16f,
                )
                UiUiGlassStyle.Frosted -> Shadow(
                    radius = 20.dp,
                    offset = DpOffset(0.dp, 8.dp),
                    color = Color.Black,
                    alpha = if (isDark) 0.44f else 0.16f,
                )
                else -> null
            }
        },
        innerShadow = {
            if (style == UiUiGlassStyle.LiquidLens) {
                InnerShadow(
                    radius = 3.dp,
                    offset = DpOffset(0.dp, 1.dp),
                    color = Color.White,
                    alpha = if (isDark) 0.14f else 0.36f,
                )
            } else {
                null
            }
        },
        onDrawBackdrop = { drawBackdrop ->
            drawBackdrop()
            if (style == UiUiGlassStyle.Tinted) {
                drawRect(
                    color = effectiveAccent.copy(alpha = if (isDark) 0.72f else 0.78f),
                    blendMode = BlendMode.Hue,
                )
                val glazeAlpha = surfaceTintAlpha ?: if (isDark) 0.64f else 0.68f
                drawRect(color = effectiveAccent.copy(alpha = glazeAlpha))
            } else {
                // `GlassMaterialProvider.cpp` size-dependent luminance clamp on dark regular surfaces
                val shorterDp = size.minDimension / density
                val sizeRatio = ((shorterDp - 64f) / 40f).coerceIn(0f, 1f)
                val defaultTint = when (style) {
                    UiUiGlassStyle.Clear -> if (isDark) 0.20f else 0.38f
                    UiUiGlassStyle.Regular -> if (isDark) lerp(0.58f, 0.74f, sizeRatio) else 0.66f
                    UiUiGlassStyle.LiquidLens -> if (isDark) 0.36f else 0.64f
                    UiUiGlassStyle.Frosted -> if (isDark) 0.78f else 0.88f
                    UiUiGlassStyle.Tinted -> 0.66f
                }
                val baseSurface = when (style) {
                    UiUiGlassStyle.LiquidLens -> accentColor ?: colors.groupedCardElevated
                    UiUiGlassStyle.Regular, UiUiGlassStyle.Frosted -> colors.groupedCardElevated
                    else -> colors.groupedCard
                }
                drawRect(color = baseSurface.copy(alpha = surfaceTintAlpha ?: defaultTint))
            }
        },
    )
}

/**
 * Soft top/bottom edge pocket fade avoiding double-blur mud behind floating glass buttons.
 */
@Composable
fun Modifier.uiUiScrollEdgeEffect(
    @Suppress("UNUSED_PARAMETER") backdrop: Backdrop? = LocalUiUiBackdrop.current,
    topHeight: Dp = 0.dp,
    bottomHeight: Dp = 0.dp,
    @Suppress("UNUSED_PARAMETER") blurRadius: Dp = 16.dp,
): Modifier {
    val colors = UiUiTheme.colors
    val pocketColor = colors.groupedBackground
    val midAlpha = if (colors.isDark) 0.62f else 0.54f
    if (topHeight <= 0.dp && bottomHeight <= 0.dp) return this

    return drawWithContent {
        val topPx = topHeight.toPx().coerceAtLeast(0f)
        val bottomPx = bottomHeight.toPx().coerceAtLeast(0f)
        if (topPx > 1f && size.height > 0f) {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to pocketColor.copy(alpha = 0.94f),
                    0.55f to pocketColor.copy(alpha = midAlpha),
                    1f to Color.Transparent,
                    startY = 0f,
                    endY = topPx,
                ),
            )
        }
        if (bottomPx > 1f && size.height > 0f) {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.45f to pocketColor.copy(alpha = midAlpha),
                    1f to pocketColor.copy(alpha = 0.94f),
                    startY = (size.height - bottomPx).coerceAtLeast(0f),
                    endY = size.height,
                ),
            )
        }
        drawContent()
    }
}
