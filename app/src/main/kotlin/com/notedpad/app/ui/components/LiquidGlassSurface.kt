package com.notedpad.app.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.drawPlainBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.notedpad.app.ui.theme.AppTheme
import kotlin.math.abs
import kotlin.math.roundToInt

val LocalLiquidBackdrop = staticCompositionLocalOf<Backdrop?> { null }

val LocalNestedLiquidBackdrop = staticCompositionLocalOf<Backdrop?> { null }

val LocalLiquidLightAngle = staticCompositionLocalOf { 45f }

/**
 * Optical material presets combining `ktiays/UiUi` `GlassMaterialProvider` recipes (`Clear`,
 * `Regular`, `LiftedLens`) and `suqi8/coui` `MaterialBlurDefaults` (`Frosted` for popups/dialogs).
 */
enum class LiquidSurfaceStyle { Clear, Regular, LiftedLens, Frosted }

@Composable
fun currentLiquidBackdrop(explicit: Backdrop? = null): Backdrop =
    explicit ?: LocalNestedLiquidBackdrop.current ?: LocalLiquidBackdrop.current ?: emptyBackdrop()

/** Feeds HighlightStyle.Default angle from the rotation vector sensor; pauses on ON_STOP or reduced motion. */
@Composable
fun ProvideLiquidLightAngle(
    reducedMotion: Boolean,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var lightAngleDeg by remember { mutableFloatStateOf(45f) }

    DisposableEffect(context, lifecycleOwner, reducedMotion) {
        if (reducedMotion || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            lightAngleDeg = 45f
            return@DisposableEffect onDispose {}
        }
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (sensorManager == null || rotationSensor == null) {
            lightAngleDeg = 45f
            return@DisposableEffect onDispose {}
        }

        val rotMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        var smoothed = 45f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                SensorManager.getOrientation(rotMatrix, orientation)
                val rollDeg = Math.toDegrees(orientation[2].toDouble()).toFloat().coerceIn(-38f, 38f)
                val target = 45f + rollDeg * 0.85f
                smoothed += (target - smoothed) * 0.14f
                val quantized = (smoothed / 0.8f).roundToInt() * 0.8f
                if (abs(quantized - lightAngleDeg) >= 0.8f) {
                    lightAngleDeg = quantized
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        fun register() {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> register()
                Lifecycle.Event.ON_STOP -> sensorManager.unregisterListener(listener)
                else -> Unit
            }
        }

        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            register()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sensorManager.unregisterListener(listener)
        }
    }

    CompositionLocalProvider(LocalLiquidLightAngle provides lightAngleDeg, content = content)
}

fun Modifier.liquidAmbientCanvas(
    baseColor: Color,
    accentColor: Color,
    isDark: Boolean,
    strength: Float = 1f,
): Modifier = drawBehind {
    drawRect(baseColor)
    if (strength <= 0f) return@drawBehind
    val topGlow = if (isDark) accentColor.copy(alpha = 0.06f * strength) else accentColor.copy(alpha = 0.055f * strength)
    val botGlow = if (isDark) Color(0xFF1A2234).copy(alpha = 0.14f * strength) else Color.White.copy(alpha = 0.65f * strength)
    val topRadius = (size.maxDimension * 0.65f).coerceAtLeast(1f)
    val botRadius = (size.maxDimension * 0.70f).coerceAtLeast(1f)
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(topGlow, Color.Transparent),
            center = Offset(size.width * 0.18f, 0f),
            radius = topRadius,
        ),
    )
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(botGlow, Color.Transparent),
            center = Offset(size.width * 0.86f, size.height),
            radius = botRadius,
        ),
    )
}

@Composable
fun Modifier.liquidGlassSurface(
    shape: Shape,
    style: LiquidSurfaceStyle = LiquidSurfaceStyle.Clear,
    tintColor: Color? = null,
    tintAlpha: Float? = null,
    backdrop: Backdrop? = null,
    explicitBlurDp: Dp? = null,
    blurDp: Dp? = null,
    refractionHeightDp: Dp = 16.dp,
    refractionAmountDp: Dp = 32.dp,
    chromaticAberration: Boolean? = null,
    brightness: Float? = null,
    contrast: Float? = null,
    saturation: Float? = null,
    useVibrancy: Boolean = true,
    forceDirectionalHighlight: Boolean = false,
    elevatedShadow: Boolean = true,
    shadowTintColor: Color? = null,
    pressProgress: Float = 0f,
    exportedBackdrop: LayerBackdrop? = null,
    layerBlock: (GraphicsLayerScope.() -> Unit)? = null,
    onDrawSurface: (DrawScope.() -> Unit)? = null,
    onDrawFront: (DrawScope.() -> Unit)? = null,
): Modifier {
    val colors = AppTheme.colors
    val density = LocalDensity.current
    val lightAngle = LocalLiquidLightAngle.current
    val isDark = colors.isDark
    val resolvedBackdrop = currentLiquidBackdrop(backdrop)

    val resolvedTintColor = when {
        tintColor != null -> tintColor
        style == LiquidSurfaceStyle.Clear -> if (isDark) Color.White else Color.White
        style == LiquidSurfaceStyle.LiftedLens -> if (isDark) Color(0xFF42434A) else Color.White
        style == LiquidSurfaceStyle.Frosted -> colors.groupedCardElevated
        else -> if (isDark) Color(0xFF202126) else Color.White
    }
    val resolvedAlpha = tintAlpha ?: tintColor?.alpha?.takeIf { it < 0.999f } ?: when (style) {
        LiquidSurfaceStyle.Clear -> if (isDark) 0.06f else 0.14f
        LiquidSurfaceStyle.Regular -> if (isDark) 0.44f else 0.56f
        LiquidSurfaceStyle.LiftedLens -> if (isDark) 0.72f else 0.88f
        LiquidSurfaceStyle.Frosted -> if (isDark) 0.68f else 0.84f
    }

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        val fallbackAlpha = resolvedAlpha.coerceAtLeast(if (isDark) 0.84f else 0.90f)
        return this
            .clip(shape)
            .background(resolvedTintColor.copy(alpha = fallbackAlpha))
            .border(0.75.dp, colors.divider.copy(alpha = 0.65f), shape)
    }

    val blurPx = with(density) {
        (blurDp ?: explicitBlurDp ?: when (style) {
            LiquidSurfaceStyle.Clear -> 1.5.dp
            LiquidSurfaceStyle.Regular -> 8.dp
            LiquidSurfaceStyle.LiftedLens -> 2.dp
            LiquidSurfaceStyle.Frosted -> 18.dp
        }).toPx()
    }
    val refH = with(density) { refractionHeightDp.toPx() }
    val refA = with(density) { refractionAmountDp.toPx() }
    val lensScale = when (style) {
        LiquidSurfaceStyle.Clear -> 1.05f + 0.18f * pressProgress
        LiquidSurfaceStyle.Regular -> 0.78f + 0.12f * pressProgress
        LiquidSurfaceStyle.LiftedLens -> 1.12f + 0.22f * pressProgress
        LiquidSurfaceStyle.Frosted -> 0.85f
    }
    val useChromatic = chromaticAberration ?: (style == LiquidSurfaceStyle.Clear || style == LiquidSurfaceStyle.LiftedLens)
    val resolvedShadowColor = when {
        shadowTintColor != null -> shadowTintColor.copy(alpha = if (isDark) 0.28f else 0.16f)
        style == LiquidSurfaceStyle.LiftedLens -> colors.primary.copy(alpha = if (isDark) 0.26f else 0.16f)
        isDark -> Color.Black.copy(alpha = 0.34f)
        else -> Color.Black.copy(alpha = 0.11f)
    }

    return drawBackdrop(
        backdrop = resolvedBackdrop,
        shape = { shape },
        effects = {
            if (useVibrancy) vibrancy()
            // Calibrated to UiUi GlassMaterialProvider & luminance clamping for dark surfaces.
            when (style) {
                LiquidSurfaceStyle.Clear -> colorControls(
                    brightness = brightness ?: if (isDark) 0.02f else -0.01f,
                    contrast = contrast ?: if (isDark) 1.08f else 1.04f,
                    saturation = saturation ?: if (useVibrancy) 1.06f else 1.38f,
                )
                LiquidSurfaceStyle.Regular -> colorControls(
                    brightness = brightness ?: if (isDark) -0.05f else 0.01f,
                    contrast = contrast ?: if (isDark) 0.94f else 0.99f,
                    saturation = saturation ?: if (useVibrancy) 0.94f else 1.24f,
                )
                LiquidSurfaceStyle.LiftedLens -> colorControls(
                    brightness = brightness ?: if (isDark) 0.04f else 0.02f,
                    contrast = contrast ?: 1.06f,
                    saturation = saturation ?: if (useVibrancy) 1.10f else 1.35f,
                )
                LiquidSurfaceStyle.Frosted -> colorControls(
                    brightness = brightness ?: if (isDark) -0.04f else 0.03f,
                    contrast = contrast ?: 0.90f,
                    saturation = saturation ?: if (useVibrancy) 0.92f else 1.28f,
                )
            }
            if (blurPx > 0f) blur(blurPx, TileMode.Mirror)
            lens(
                refractionHeight = refH * lensScale,
                refractionAmount = refA * lensScale,
                depthEffect = true,
                chromaticAberration = useChromatic,
            )
        },
        highlight = {
            if (style == LiquidSurfaceStyle.Frosted && !forceDirectionalHighlight) {
                Highlight(
                    width = 0.65.dp,
                    blurRadius = 1.dp,
                    alpha = if (isDark) 0.34f else 0.50f,
                    style = HighlightStyle.Ambient(intensity = if (isDark) 0.45f else 0.65f),
                )
            } else {
                Highlight(
                    width = 0.65.dp,
                    blurRadius = 0.5.dp,
                    alpha = if (isDark) 0.54f else 0.72f,
                    style = HighlightStyle.Default(angle = lightAngle),
                )
            }
        },
        shadow = if (elevatedShadow) {
            {
                Shadow(
                    radius = when (style) {
                        LiquidSurfaceStyle.Frosted -> 22.dp
                        LiquidSurfaceStyle.LiftedLens -> 12.dp
                        else -> 14.dp
                    },
                    color = resolvedShadowColor,
                )
            }
        } else {
            { null }
        },
        innerShadow = if (pressProgress > 0.01f) {
            {
                InnerShadow(
                    radius = 8.dp * pressProgress,
                    alpha = (if (isDark) 0.24f else 0.16f) * pressProgress,
                )
            }
        } else {
            null
        },
        layerBlock = layerBlock,
        exportedBackdrop = exportedBackdrop,
        onDrawSurface = {
            drawRect(resolvedTintColor.copy(alpha = resolvedAlpha))
            onDrawSurface?.invoke(this)
        },
        onDrawFront = onDrawFront,
    )
}

/**
 * COUI 17 condensed-light top/bottom edge fog + progressive blur overlay (`TopAppBarGlow`).
 * Light stops follow [0, 0.7, 1], dark stops [0, 0.42] against scrolled content.
 */
@Composable
fun Modifier.couiTopAppBarGlow(
    edgeColor: Color,
    fromBottom: Boolean = false,
    blurDp: Dp = 12.dp,
    backdrop: Backdrop? = null,
): Modifier {
    val isDark = AppTheme.colors.isDark
    val density = LocalDensity.current
    val resolvedBackdrop = currentLiquidBackdrop(backdrop)
    val tintStops = if (fromBottom) {
        if (isDark) {
            arrayOf(0f to Color.Transparent, 1f to edgeColor.copy(alpha = 0.58f))
        } else {
            arrayOf(0f to Color.Transparent, 0.4f to edgeColor.copy(alpha = 0.56f), 1f to edgeColor.copy(alpha = 0.88f))
        }
    } else {
        if (isDark) {
            arrayOf(0f to edgeColor.copy(alpha = 0.58f), 1f to Color.Transparent)
        } else {
            arrayOf(0f to edgeColor.copy(alpha = 0.92f), 0.6f to edgeColor.copy(alpha = 0.62f), 1f to Color.Transparent)
        }
    }

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return background(Brush.verticalGradient(*tintStops))
    }

    val blurPx = with(density) { blurDp.toPx() }
    val alphaMaskStops = if (fromBottom) {
        arrayOf(
            0f to Color.Transparent,
            0.35f to Color.Black.copy(alpha = 0.55f),
            0.78f to Color.Black.copy(alpha = 0.94f),
            1f to Color.Black,
        )
    } else {
        arrayOf(
            0f to Color.Black,
            0.40f to Color.Black.copy(alpha = 0.90f),
            0.80f to Color.Black.copy(alpha = 0.35f),
            1f to Color.Transparent,
        )
    }

    return drawPlainBackdrop(
        backdrop = resolvedBackdrop,
        shape = { RectangleShape },
        effects = {
            vibrancy()
            if (blurPx > 0f) blur(blurPx, TileMode.Clamp)
        },
        layerBlock = {
            compositingStrategy = CompositingStrategy.Offscreen
        },
        onDrawSurface = {
            drawRect(Brush.verticalGradient(*tintStops))
        },
        onDrawFront = {
            drawRect(
                brush = Brush.verticalGradient(*alphaMaskStops),
                blendMode = BlendMode.DstIn,
            )
        },
    )
}
