package com.notedpad.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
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

/** Flat neutral canvas backdrop used inside standalone dialogs, PIN sheets, and `rememberCombinedBackdrop`. */
@Composable
fun rememberUiUiAmbientBackdrop(colors: UiUiColors = UiUiTheme.colors): Backdrop =
    rememberCanvasBackdrop {
        drawRect(colors.groupedBackground)
    }

/** Clean, flat base canvas free of radial aurora or decorative background glows. */
fun Modifier.uiUiAmbientCanvas(
    colors: UiUiColors,
    baseColor: Color = colors.groupedBackground,
): Modifier = drawWithContent {
    drawRect(baseColor)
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

    // Fall back to flat fill when no backdrop exists or Clear glass runs under reduced motion.
    if (backdrop == null || (style == UiUiGlassStyle.Clear && reducedMotion)) {
        val resolvedShape = shape()
        val fallbackBg = when (style) {
            UiUiGlassStyle.Tinted -> effectiveAccent.copy(alpha = 0.94f)
            UiUiGlassStyle.LiquidLens -> colors.groupedCardElevated.copy(alpha = if (isDark) 0.84f else 0.95f)
            UiUiGlassStyle.Clear -> if (isDark) colors.groupedCardElevated.copy(alpha = 0.62f) else colors.groupedCard.copy(alpha = 0.84f)
            UiUiGlassStyle.Regular -> colors.groupedCardElevated.copy(alpha = if (isDark) 0.78f else 0.90f)
            UiUiGlassStyle.Frosted -> colors.groupedCardElevated.copy(alpha = if (isDark) 0.88f else 0.96f)
        }
        val rim = when {
            style == UiUiGlassStyle.Tinted -> Color.White.copy(alpha = if (isDark) 0.18f else 0.42f)
            isDark -> Color.White.copy(alpha = 0.12f)
            else -> colors.separator.copy(alpha = 0.42f)
        }
        return this
            .let { mod -> if (layerBlock != null) mod.graphicsLayer(layerBlock) else mod }
            .clip(resolvedShape)
            .background(fallbackBg, resolvedShape)
            .border(if (isDark) 0.55.dp else 0.6.dp, rim, resolvedShape)
    }

    val blurDp = when (style) {
        UiUiGlassStyle.Clear -> 3.dp
        UiUiGlassStyle.Regular -> 8.dp
        UiUiGlassStyle.LiquidLens -> 1.5.dp
        UiUiGlassStyle.Frosted -> 18.dp
        UiUiGlassStyle.Tinted -> 6.dp
    }

    val lensHeightDp = if (style == UiUiGlassStyle.Clear) 5.dp else 7.dp
    val lensAmountDp = if (style == UiUiGlassStyle.Clear) 10.dp else 14.dp

    return this.drawBackdrop(
        backdrop = backdrop,
        shape = shape,
        layerBlock = layerBlock,
        effects = {
            // Clear pills skip vibrancy/colorControls shaders to keep GPU load minimal while retaining edge lens refraction.
            if (style != UiUiGlassStyle.Clear) {
                vibrancy()
                when (style) {
                    UiUiGlassStyle.Regular -> colorControls(
                        brightness = if (isDark) 0.05f else 0.04f,
                        contrast = if (isDark) 1.08f else 1.06f,
                        saturation = if (isDark) 1.15f else 1.18f,
                    )
                    UiUiGlassStyle.Frosted -> colorControls(
                        brightness = if (isDark) 0.04f else 0.05f,
                        contrast = if (isDark) 1.05f else 1.06f,
                        saturation = 1.08f,
                    )
                    UiUiGlassStyle.LiquidLens -> colorControls(
                        brightness = if (isDark) 0.07f else 0.06f,
                        contrast = 1.10f,
                        saturation = if (isDark) 1.20f else 1.16f,
                    )
                    UiUiGlassStyle.Tinted -> colorControls(
                        brightness = if (isDark) 0.04f else 0.02f,
                        contrast = 1.08f,
                        saturation = 1.12f,
                    )
                    UiUiGlassStyle.Clear -> Unit
                }
            }
            val blurPx = blurDp.toPx()
            if (blurPx > 0.5f) blur(blurPx)
            val activeShape = this.shape
            val minDim = size.minDimension
            val supportsSdfLens = activeShape is RoundedRectangularShape || activeShape is CornerBasedShape
            val useLens = style == UiUiGlassStyle.LiquidLens || style == UiUiGlassStyle.Clear
            if (useLens && !reducedMotion && supportsSdfLens && minDim > 4f) {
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
                width = when {
                    style == UiUiGlassStyle.LiquidLens -> if (isDark) 0.7.dp else 0.85.dp
                    isDark -> 0.55.dp
                    else -> 0.75.dp
                },
                blurRadius = 1.2.dp,
                alpha = when {
                    style == UiUiGlassStyle.Tinted -> if (isDark) 0.28f else 0.64f
                    style == UiUiGlassStyle.LiquidLens -> if (isDark) 0.26f else 0.74f
                    isDark -> 0.22f
                    else -> 0.74f
                },
                style = HighlightStyle.Default(
                    color = Color.White,
                    blendMode = BlendMode.Plus,
                    angle = lightAngle,
                    falloff = if (isDark) 1.4f else 1.0f,
                ),
            )
        },
        shadow = {
            when (style) {
                UiUiGlassStyle.Regular -> Shadow(
                    radius = 12.dp,
                    offset = DpOffset(0.dp, 4.dp),
                    color = Color.Black,
                    alpha = if (isDark) 0.24f else 0.10f,
                )
                UiUiGlassStyle.LiquidLens -> Shadow(
                    radius = 9.dp,
                    offset = DpOffset(0.dp, 3.dp),
                    color = Color.Black,
                    alpha = if (isDark) 0.30f else 0.16f,
                )
                UiUiGlassStyle.Frosted -> Shadow(
                    radius = 20.dp,
                    offset = DpOffset(0.dp, 8.dp),
                    color = Color.Black,
                    alpha = if (isDark) 0.38f else 0.16f,
                )
                else -> null
            }
        },
        innerShadow = {
            when (style) {
                UiUiGlassStyle.LiquidLens -> InnerShadow(
                    radius = 3.dp,
                    offset = DpOffset(0.dp, 1.dp),
                    color = Color.White,
                    alpha = if (isDark) 0.16f else 0.36f,
                )
                UiUiGlassStyle.Regular -> InnerShadow(
                    radius = 2.5.dp,
                    offset = DpOffset(0.dp, 1.dp),
                    color = Color.White,
                    alpha = if (isDark) 0.10f else 0.24f,
                )
                else -> null
            }
        },
        onDrawBackdrop = { drawBackdrop ->
            drawBackdrop()
            if (style == UiUiGlassStyle.Tinted) {
                drawRect(
                    color = effectiveAccent.copy(alpha = if (isDark) 0.72f else 0.78f),
                    blendMode = BlendMode.Hue,
                )
                val glazeAlpha = surfaceTintAlpha ?: if (isDark) 0.64f else 0.92f
                drawRect(color = effectiveAccent.copy(alpha = glazeAlpha))
            } else {
                // `GlassMaterialProvider.cpp` size-dependent luminance clamp on dark regular surfaces
                val shorterDp = size.minDimension / density
                val sizeRatio = ((shorterDp - 64f) / 40f).coerceIn(0f, 1f)
                val defaultTint = when (style) {
                    UiUiGlassStyle.Clear -> if (isDark) 0.14f else 0.30f
                    UiUiGlassStyle.Regular -> if (isDark) lerp(0.38f, 0.52f, sizeRatio) else 0.56f
                    UiUiGlassStyle.LiquidLens -> if (isDark) 0.26f else 0.52f
                    UiUiGlassStyle.Frosted -> if (isDark) 0.68f else 0.86f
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
    edgeColor: Color = UiUiTheme.colors.groupedBackground,
): Modifier {
    val colors = UiUiTheme.colors
    val pocketColor = edgeColor
    val edgeAlpha = if (colors.isDark) 0.58f else 0.52f
    val midAlpha = if (colors.isDark) 0.28f else 0.24f
    if (topHeight <= 0.dp && bottomHeight <= 0.dp) return this

    return drawWithContent {
        val topPx = topHeight.toPx().coerceAtLeast(0f)
        val bottomPx = bottomHeight.toPx().coerceAtLeast(0f)
        if (topPx > 1f && size.height > 0f) {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to pocketColor.copy(alpha = edgeAlpha),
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
                    1f to pocketColor.copy(alpha = edgeAlpha),
                    startY = (size.height - bottomPx).coerceAtLeast(0f),
                    endY = size.height,
                ),
            )
        }
        drawContent()
    }
}
