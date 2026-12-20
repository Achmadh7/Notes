package com.notedpad.app.ui.components

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.ui.text.style.TextAlign
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.notedpad.app.ui.theme.NotesIcons
import com.notedpad.app.ui.theme.NotesTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.roundToInt

object IosShapes {
    val Pill: CornerBasedShape = RoundedCornerShape(percent = 50)
    val Card: CornerBasedShape = RoundedCornerShape(20.dp)
    val Control: CornerBasedShape = RoundedCornerShape(14.dp)
    val Toast: CornerBasedShape = RoundedCornerShape(22.dp)
    val Sheet: CornerBasedShape = RoundedCornerShape(24.dp)
    val Menu: CornerBasedShape = RoundedCornerShape(26.dp)
    val Dialog: CornerBasedShape = RoundedCornerShape(32.dp)
}

object IosRowHeights {
    val Small: Dp = 32.dp
    val Medium: Dp = 40.dp
    val Large: Dp = 48.dp
}

enum class IosGlassTempo { Default, Quick }

object IosMotion {
    val EaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

    fun <T> standardSpring(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) tween(durationMillis = 120)
        // Critically damped (no bounce), matching Apple's default for non-momentum UI transitions.
        else spring(dampingRatio = 1.0f, stiffness = 360f)

    /** Slightly elastic touch-response spring for liquid glass controls (Halus preset). */
    fun <T> fluidPressSpring(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) tween(durationMillis = 120)
        else spring(dampingRatio = 0.78f, stiffness = 360f)

    fun overlayEnterSpec(
        tempo: IosGlassTempo = IosGlassTempo.Default,
        reducedMotion: Boolean = false,
    ): FiniteAnimationSpec<Float> = when {
        reducedMotion -> tween(durationMillis = 110)
        tempo == IosGlassTempo.Quick -> tween(durationMillis = 250, easing = EaseOut)
        // Slight overshoot gives anchored glass overlays their physical settle.
        else -> spring(dampingRatio = 0.78f, stiffness = 340f)
    }

    fun overlayExitSpec(
        tempo: IosGlassTempo = IosGlassTempo.Default,
        reducedMotion: Boolean = false,
    ): FiniteAnimationSpec<Float> = when {
        reducedMotion -> tween(durationMillis = 90)
        tempo == IosGlassTempo.Quick -> tween(durationMillis = 200, easing = EaseOut)
        else -> tween(durationMillis = 180, easing = EaseOut)
    }

    @OptIn(ExperimentalSharedTransitionApi::class)
    fun morphBoundsTransform(reducedMotion: Boolean = false): BoundsTransform =
        BoundsTransform { _, _ ->
            if (reducedMotion) tween(durationMillis = 120)
            else spring(dampingRatio = 1.0f, stiffness = 360f)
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

    /** In-place swap of glass controls (e.g. "Edit" -> "Done", back pill -> "Select All"). */
    fun glassSwap(reducedMotion: Boolean = false): ContentTransform =
        if (reducedMotion) {
            fadeIn(fastFade(true)) togetherWith fadeOut(fastExit(true))
        } else {
            ContentTransform(
                targetContentEnter = fadeIn(fastFade(false)) + scaleIn(standardSpring(false), initialScale = 0.88f),
                initialContentExit = fadeOut(fastExit(false)) + scaleOut(fastExit(false), targetScale = 0.88f),
                sizeTransform = SizeTransform(clip = false) { _, _ -> standardSpring(false) },
            )
        }

    /** Bottom bars replacing each other: the outgoing sinks, the incoming rises from the bottom edge. */
    fun barSwap(reducedMotion: Boolean = false): ContentTransform =
        if (reducedMotion) {
            fadeIn(fastFade(true)) togetherWith fadeOut(fastExit(true))
        } else {
            ContentTransform(
                targetContentEnter = fadeIn(fastFade(false)) +
                    slideInVertically(standardSpring(false)) { it / 2 } +
                    scaleIn(standardSpring(false), initialScale = 0.94f, transformOrigin = TransformOrigin(0.5f, 1f)),
                initialContentExit = fadeOut(fastExit(false)) +
                    slideOutVertically(fastExit(false)) { it / 2 } +
                    scaleOut(fastExit(false), targetScale = 0.94f, transformOrigin = TransformOrigin(0.5f, 1f)),
                sizeTransform = SizeTransform(clip = false),
            )
        }

    /** A leading slot (selection circle, delete badge) that pushes row content aside as it appears. */
    fun slotEnter(reducedMotion: Boolean = false): EnterTransition =
        if (reducedMotion) {
            fadeIn(fastFade(true))
        } else {
            val slide = tween<IntSize>(durationMillis = 220, easing = EaseOut)
            fadeIn(tween(durationMillis = 180, easing = EaseOut)) +
                expandHorizontally(slide, expandFrom = Alignment.Start) +
                scaleIn(tween(durationMillis = 220, easing = EaseOut), initialScale = 0.90f)
        }

    fun slotExit(reducedMotion: Boolean = false): ExitTransition =
        if (reducedMotion) {
            fadeOut(fastExit(true))
        } else {
            val slide = tween<IntSize>(durationMillis = 160, easing = EaseOut)
            fadeOut(tween(durationMillis = 140, easing = EaseOut)) +
                shrinkHorizontally(slide, shrinkTowards = Alignment.Start) +
                scaleOut(tween(durationMillis = 160, easing = EaseOut), targetScale = 0.90f)
        }

    /** Small inline elements (badges, chips, suggestion pills) popping in and out. */
    fun popEnter(reducedMotion: Boolean = false): EnterTransition =
        if (reducedMotion) fadeIn(fastFade(true)) else fadeIn(fastFade(false)) + scaleIn(standardSpring(false), initialScale = 0.85f)

    fun popExit(reducedMotion: Boolean = false): ExitTransition =
        if (reducedMotion) fadeOut(fastExit(true)) else fadeOut(fastExit(false)) + scaleOut(fastExit(false), targetScale = 0.85f)

    /** Content that grows/shrinks vertically (sections, attachments under a block). */
    fun revealEnter(reducedMotion: Boolean = false): EnterTransition =
        if (reducedMotion) fadeIn(fastFade(true)) else fadeIn(fastFade(false)) + expandVertically(standardSpring(false))

    fun revealExit(reducedMotion: Boolean = false): ExitTransition =
        if (reducedMotion) fadeOut(fastExit(true)) else fadeOut(fastExit(false)) + shrinkVertically(fastExit(false))
}

/**
 * Animated selection circle: gold fill and border fade in, the checkmark springs from the centre.
 */
@Composable
fun IosSelectionCircle(
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    checkColor: Color = Color.Black,
    idleFill: Color = Color.Transparent,
    idleBorder: Color? = null,
) {
    val colors = NotesTheme.colors
    val reducedMotion = NotesTheme.reducedMotion
    val fill by animateColorAsState(
        targetValue = if (selected) colors.accentGold else idleFill,
        animationSpec = IosMotion.fastColorFade(reducedMotion),
        label = "SelectionFill",
    )
    val border by animateColorAsState(
        targetValue = if (selected) colors.accentGold else (idleBorder ?: colors.labelTertiary),
        animationSpec = IosMotion.fastColorFade(reducedMotion),
        label = "SelectionBorder",
    )
    val checkT by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = IosMotion.standardSpring(reducedMotion),
        label = "SelectionCheck",
    )
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(fill)
            .border(1.5.dp, border, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            imageVector = NotesIcons.Checkmark,
            contentDescription = null,
            colorFilter = ColorFilter.tint(checkColor),
            modifier = Modifier
                .size(size * 0.6f)
                .graphicsLayer {
                    val s = if (reducedMotion) 1f else 0.4f + 0.6f * checkT
                    scaleX = s
                    scaleY = s
                    alpha = checkT.coerceIn(0f, 1f)
                },
        )
    }
}

val LocalAppBackdrop = staticCompositionLocalOf<Backdrop?> { null }

val LocalParentGlassBackdrop = staticCompositionLocalOf<Backdrop?> { null }

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalAppSharedTransition = staticCompositionLocalOf<SharedTransitionScope?> { null }

val LocalAppAnimatedVisibility = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.iosSharedBounds(
    key: String,
    remeasure: Boolean = true,
    animatedVisibilityScope: AnimatedVisibilityScope? = LocalAppAnimatedVisibility.current,
): Modifier {
    if (NotesTheme.reducedMotion) return this
    val sharedScope = LocalAppSharedTransition.current ?: return this
    val visScope = animatedVisibilityScope ?: return this
    return with(sharedScope) {
        val state = rememberSharedContentState(key = key)
        val boundsTransform = IosMotion.morphBoundsTransform(false)
        val resizeMode = if (remeasure) {
            SharedTransitionScope.ResizeMode.RemeasureToBounds
        } else {
            SharedTransitionScope.ResizeMode.scaleToBounds(
                contentScale = ContentScale.FillWidth,
                alignment = Alignment.Center,
            )
        }
        this@iosSharedBounds.sharedBounds(
            sharedContentState = state,
            animatedVisibilityScope = visScope,
            boundsTransform = boundsTransform,
            resizeMode = resizeMode,
        )
    }
}

/**
 * Keeps overlay chrome (top bar, tool palette) above an active [iosSharedBounds] morph
 * (such as the sketch canvas expansion) so sibling chrome doesn't get covered by the
 * SharedTransitionLayout overlay while fading in sync.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.iosAboveSharedMorph(
    animatedVisibilityScope: AnimatedVisibilityScope? = LocalAppAnimatedVisibility.current,
): Modifier {
    if (NotesTheme.reducedMotion) return this
    val sharedScope = LocalAppSharedTransition.current ?: return this
    val visScope = animatedVisibilityScope ?: return this
    val enterFade = tween<Float>(durationMillis = 200, easing = IosMotion.EaseOut)
    val exitFade = tween<Float>(durationMillis = 220, easing = IosMotion.EaseOut)
    return with(sharedScope) {
        with(visScope) {
            this@iosAboveSharedMorph
                .renderInSharedTransitionScopeOverlay(
                    renderInOverlay = { isTransitionActive && visScope.transition.isRunning },
                    zIndexInOverlay = 1f,
                )
                .animateEnterExit(enter = fadeIn(enterFade), exit = fadeOut(exitFade))
        }
    }
}

@Composable
fun currentAppBackdrop(explicit: Backdrop? = null): Backdrop =
    explicit ?: LocalAppBackdrop.current ?: emptyBackdrop()

enum class IosGlassMaterial { Clear, Tinted, Frosted }

// Halus preset: clearer optical refraction and calm Fresnel rim on pure OLED #000000.
object IosGlassDefaults {
    val ClearBlur: Dp = 3.dp
    val TintedBlur: Dp = 8.dp
    val CardBlur: Dp = 3.dp
    val MenuBlur: Dp = 3.dp
    val PaneBlur: Dp = 10.dp
    const val ClearTintLight = 0.10f
    const val ClearTintDark = 0.045f
    const val CardTintLight = 0.64f
    const val CardTintDark = 0.30f
    const val MenuTintLight = 0.56f
    const val MenuTintDark = 0.18f
    const val PaneTintLight = 0.66f
    const val PaneTintDark = 0.36f
    const val DialogScrimAlpha = 0.28f
}

private val DarkClearGlassBase = Color(0xFFFFFFFF)
private val DarkFrostedPaneBase = Color(0xFF101014)

@Composable
private fun Modifier.kyantGlassSurface(
    backdrop: Backdrop,
    shape: CornerBasedShape,
    material: IosGlassMaterial,
    tintColor: Color,
    isDark: Boolean,
    density: Density,
    explicitAlpha: Float? = null,
    explicitBlurDp: Dp? = null,
    refractionHeightDp: Dp = 16.dp,
    refractionAmountDp: Dp = 32.dp,
    elevatedShadow: Boolean = false,
    chromatic: Boolean = true,
    forceChromatic: Boolean = false,
    backdropBrightness: Float? = null,
    backdropContrast: Float? = null,
    backdropSaturation: Float? = null,
    exportedBackdrop: LayerBackdrop? = null,
    layerBlock: (GraphicsLayerScope.() -> Unit)? = null,
): Modifier {
    val rimShader = rememberGlassRimShader()
    val lightAngleRad = LocalGlassLightAngle.current
    val isClear = material == IosGlassMaterial.Clear
    val isFrosted = material == IosGlassMaterial.Frosted
    val resolvedBlurDp = explicitBlurDp ?: when (material) {
        IosGlassMaterial.Clear -> IosGlassDefaults.ClearBlur
        IosGlassMaterial.Tinted -> IosGlassDefaults.TintedBlur
        IosGlassMaterial.Frosted -> IosGlassDefaults.CardBlur
    }
    val blurPx = with(density) { resolvedBlurDp.toPx() }
    val refH = with(density) { refractionHeightDp.toPx() }
    val refA = with(density) { refractionAmountDp.toPx() }
    val lensScale = when (material) {
        IosGlassMaterial.Clear -> 1f
        IosGlassMaterial.Tinted -> 0.70f
        IosGlassMaterial.Frosted -> 0.90f
    }
    val hasBlur = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
    val surfaceAlpha = when {
        !hasBlur -> explicitAlpha?.coerceAtLeast(0.76f) ?: if (isDark) 0.78f else 0.84f
        explicitAlpha != null -> explicitAlpha
        isClear -> if (isDark) IosGlassDefaults.ClearTintDark else IosGlassDefaults.ClearTintLight
        isFrosted -> if (isDark) IosGlassDefaults.CardTintDark else IosGlassDefaults.CardTintLight
        else -> if (isDark) 0.54f else 0.72f
    }
    val resolvedTint = when {
        isFrosted && !isDark -> Color.White
        isFrosted && isDark -> DarkFrostedPaneBase
        isClear && isDark -> DarkClearGlassBase
        else -> tintColor
    }
    val topSheenAlpha = when {
        isClear && isDark -> 0.13f
        isClear -> 0.20f
        isFrosted && isDark -> 0.06f
        isFrosted -> 0.14f
        else -> 0.16f
    }
    val bottomBounceAlpha = when {
        isClear && isDark -> 0.06f
        isClear -> 0.08f
        isFrosted && isDark -> 0.03f
        isFrosted -> 0.05f
        else -> 0.04f
    }
    // Whisper-thin directional hairline rim (no fat plastic halo on pure #000000).
    val rimTopAlpha = when {
        isClear && isDark -> 0.42f
        isClear -> 0.50f
        isFrosted && isDark -> 0.36f
        isFrosted -> 0.50f
        else -> 0.26f
    }
    // Diagonal rim: light catches the top-start and bottom-end edges, the sides in between stay faint.
    val rimEndAlpha = rimTopAlpha * 0.55f
    val rimMidAlpha = rimTopAlpha * 0.12f
    // Clear glass on dark: a thin dark veil keeps glyphs legible over bright content (photos)
    // while keeping pure OLED black calm and transparent.
    val darkVeilAlpha = if (isClear && isDark) 0.08f else 0f
    val fxBrightness = backdropBrightness ?: when {
        isClear && isDark -> 0.035f
        isClear -> -0.02f
        isFrosted && isDark -> -0.04f
        isFrosted -> 0.03f
        else -> 0f
    }
    val fxContrast = backdropContrast ?: when {
        isClear && isDark -> 1.12f
        isClear -> 1.04f
        isFrosted -> 0.88f
        else -> 0.96f
    }
    val fxSaturation = backdropSaturation ?: when {
        isClear -> 1.45f
        else -> 1.25f
    }
    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            colorControls(
                brightness = fxBrightness,
                contrast = fxContrast,
                saturation = fxSaturation,
            )
            if (blurPx > 0f) blur(blurPx, TileMode.Mirror)
            lens(
                refractionHeight = refH * lensScale,
                refractionAmount = refA * lensScale,
                depthEffect = isFrosted || (isClear && chromatic),
                chromaticAberration = chromatic && (isClear || forceChromatic),
            )
        },
        highlight = { null },
        shadow = if (elevatedShadow) {
            {
                Shadow(
                    radius = if (isFrosted) 18.dp else if (isClear) 12.dp else 14.dp,
                    color = Color.Black,
                    alpha = if (isDark) 0.28f else 0.12f,
                )
            }
        } else {
            { null }
        },
        innerShadow = if (isClear || isFrosted) {
            {
                InnerShadow(
                    radius = 2.5.dp,
                    color = Color.White,
                    alpha = if (isDark) 0.20f else 0.26f,
                )
            }
        } else {
            { null }
        },
        layerBlock = layerBlock,
        exportedBackdrop = exportedBackdrop,
        onDrawSurface = {
            if (darkVeilAlpha > 0f) drawRect(Color.Black.copy(alpha = darkVeilAlpha))
            drawRect(resolvedTint.copy(alpha = surfaceAlpha))
            // Keep sheen to thin 18dp/14dp edge bands so tall panels (menus/sheets) never show a 35% grey block.
            val hPx = size.height.coerceAtLeast(1f)
            val topStop = (18.dp.toPx() / hPx).coerceAtMost(0.35f)
            val botStop = (1f - (14.dp.toPx() / hPx)).coerceAtLeast(0.78f)
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.White.copy(alpha = topSheenAlpha),
                    topStop to Color.Transparent,
                    botStop to Color.Transparent,
                    1f to Color.White.copy(alpha = bottomBounceAlpha),
                ),
            )
            drawOutline(
                outline = shape.createOutline(size, layoutDirection, this),
                brush = buildGlassRimBrush(
                    shaderHolder = rimShader,
                    shape = shape,
                    size = size,
                    density = this,
                    lightAngleRad = lightAngleRad,
                    peakAlpha = rimTopAlpha,
                    backAlpha = rimEndAlpha,
                    baseAlpha = rimMidAlpha,
                ),
                style = Stroke(width = 0.65.dp.toPx()),
            )
        },
    )
}

@Composable
fun IosSurfaceCard(
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = IosShapes.Card,
    backgroundColor: Color? = null,
    material: IosGlassMaterial = if (backgroundColor != null) IosGlassMaterial.Tinted else IosGlassMaterial.Frosted,
    backdrop: Backdrop? = null,
    blurDp: Dp? = null,
    tintAlpha: Float? = null,
    elevatedShadow: Boolean = true,
    provideNestedGlass: Boolean = false,
    refractionHeightDp: Dp = 16.dp,
    refractionAmountDp: Dp = 32.dp,
    forceChromatic: Boolean = false,
    backdropBrightness: Float? = null,
    backdropContrast: Float? = null,
    backdropSaturation: Float? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = NotesTheme.colors
    val density = LocalDensity.current
    val resolvedBackdrop = backdrop ?: LocalParentGlassBackdrop.current ?: currentAppBackdrop()
    val panelLayer = if (provideNestedGlass) rememberLayerBackdrop() else null
    val fill = backgroundColor ?: colors.groupedCardElevated
    val glassModifier = modifier.kyantGlassSurface(
        backdrop = resolvedBackdrop,
        shape = shape,
        material = material,
        tintColor = fill,
        isDark = colors.isDark,
        density = density,
        explicitAlpha = tintAlpha ?: backgroundColor?.alpha,
        explicitBlurDp = blurDp,
        refractionHeightDp = refractionHeightDp,
        refractionAmountDp = refractionAmountDp,
        elevatedShadow = elevatedShadow,
        forceChromatic = forceChromatic,
        backdropBrightness = backdropBrightness,
        backdropContrast = backdropContrast,
        backdropSaturation = backdropSaturation,
        exportedBackdrop = panelLayer,
    )
    if (panelLayer != null) {
        CompositionLocalProvider(LocalParentGlassBackdrop provides panelLayer) {
            Box(modifier = glassModifier, content = content)
        }
    } else {
        Box(modifier = glassModifier, content = content)
    }
}

@Composable
fun IosPlainPanel(
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = IosShapes.Sheet,
    backgroundColor: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = NotesTheme.colors
    val fill = backgroundColor ?: colors.groupedCard.copy(alpha = if (colors.isDark) 0.94f else 0.96f)
    Box(
        modifier = modifier
            .clip(shape)
            .background(fill)
            .then(
                if (colors.isDark) {
                    Modifier.glassSpecularBorder(shape, width = 0.75.dp, peakAlpha = 0.22f, backAlpha = 0.12f, baseAlpha = 0.06f)
                } else {
                    Modifier.border(0.75.dp, colors.separator.copy(alpha = 0.55f), shape)
                },
            ),
        content = content,
    )
}

@Composable
fun IosPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: CornerBasedShape = CircleShape,
    containerColor: Color? = null,
    material: IosGlassMaterial = if (containerColor != null) IosGlassMaterial.Tinted else IosGlassMaterial.Clear,
    hapticOnPress: Boolean = true,
    backdrop: Backdrop? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = NotesTheme.colors
    val density = LocalDensity.current
    val reducedMotion = NotesTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val resolvedBackdrop = backdrop ?: LocalParentGlassBackdrop.current ?: currentAppBackdrop()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressProgress by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = IosMotion.fluidPressSpring(reducedMotion),
        label = "IosPillPressOptics",
    )
    val isCircle = shape == CircleShape
    val pressScaleX = if (reducedMotion) 1f else 1f + (if (isCircle) 0.065f else 0.07f) * pressProgress
    val pressScaleY = if (reducedMotion) 1f else 1f + (if (isCircle) 0.065f else 0.04f) * pressProgress
    val isTinted = material == IosGlassMaterial.Tinted
    val explicitAlpha = when {
        containerColor != null -> (containerColor.alpha + 0.05f * pressProgress).coerceAtMost(1f)
        isTinted -> (if (colors.isDark) 0.42f else 0.56f) + 0.05f * pressProgress
        else -> (if (colors.isDark) IosGlassDefaults.ClearTintDark else IosGlassDefaults.ClearTintLight) + 0.05f * pressProgress
    }
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = IosRowHeights.Small, minHeight = IosRowHeights.Small)
            .kyantGlassSurface(
                backdrop = resolvedBackdrop,
                shape = shape,
                material = material,
                tintColor = containerColor ?: colors.groupedCardElevated,
                isDark = colors.isDark,
                density = density,
                explicitAlpha = explicitAlpha,
                refractionHeightDp = 16.dp + 4.dp * pressProgress,
                refractionAmountDp = 32.dp + 8.dp * pressProgress,
                elevatedShadow = true,
                layerBlock = {
                    scaleX = pressScaleX
                    scaleY = pressScaleY
                    alpha = if (enabled) 1f else 0.45f
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
            ) {
                if (hapticOnPress) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            }
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (!enabled) disabled()
            },
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun IosButtonGroup(
    modifier: Modifier = Modifier,
    height: Dp = IosRowHeights.Medium,
    shape: CornerBasedShape = IosShapes.Pill,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(2.dp),
    horizontalPadding: Dp = 6.dp,
    material: IosGlassMaterial = IosGlassMaterial.Clear,
    tintColor: Color? = null,
    contentDescription: String? = null,
    backdrop: Backdrop? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = NotesTheme.colors
    val density = LocalDensity.current
    val reducedMotion = NotesTheme.reducedMotion
    val resolvedBackdrop = backdrop ?: LocalParentGlassBackdrop.current ?: currentAppBackdrop()
    val groupLayer = rememberLayerBackdrop()
    // Shared lens (Liquid Glass Button Group): pressing any item swells the whole body.
    var pressedItems by remember { mutableIntStateOf(0) }
    val pressTracker = remember { ButtonGroupPressTracker { delta -> pressedItems = (pressedItems + delta).coerceAtLeast(0) } }
    val pressProgress by animateFloatAsState(
        targetValue = if (pressedItems > 0) 1f else 0f,
        animationSpec = IosMotion.fluidPressSpring(reducedMotion),
        label = "IosButtonGroupSwell",
    )
    val swellX = if (reducedMotion) 1f else 1f + 0.035f * pressProgress
    val swellY = if (reducedMotion) 1f else 1f + 0.025f * pressProgress
    CompositionLocalProvider(
        LocalButtonGroupPress provides pressTracker,
        LocalParentGlassBackdrop provides groupLayer,
    ) {
    Row(
        modifier = modifier
            .height(height)
            .kyantGlassSurface(
                backdrop = resolvedBackdrop,
                shape = shape,
                material = material,
                tintColor = tintColor ?: colors.groupedCardElevated,
                isDark = colors.isDark,
                density = density,
                explicitAlpha = tintColor?.alpha?.let { it + 0.04f * pressProgress },
                refractionHeightDp = 14.dp + 3.dp * pressProgress,
                refractionAmountDp = 28.dp + 6.dp * pressProgress,
                exportedBackdrop = groupLayer,
                layerBlock = {
                    scaleX = swellX
                    scaleY = swellY
                },
            )
            .then(
                if (!contentDescription.isNullOrBlank()) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            )
            .padding(horizontal = horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = horizontalArrangement,
        content = content,
    )
    }
}

/** Lets items report presses to their [IosButtonGroup] so the shared glass body can react. */
class ButtonGroupPressTracker internal constructor(internal val onPressDelta: (Int) -> Unit)

private val LocalButtonGroupPress = staticCompositionLocalOf<ButtonGroupPressTracker?> { null }

@Composable
fun IosButtonGroupItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    shape: CornerBasedShape = IosShapes.Pill,
    selectedTint: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = NotesTheme.colors
    val reducedMotion = NotesTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val activeBg = selectedTint ?: if (colors.isDark) {
        Color.White.copy(alpha = 0.16f)
    } else {
        Color.Black.copy(alpha = 0.08f)
    }
    val bgColor by animateColorAsState(
        targetValue = if (selected) activeBg else Color.Transparent,
        animationSpec = IosMotion.fastColorFade(reducedMotion),
        label = "IosButtonGroupItemBg",
    )
    // Transient fluid glass lens: appears on press and fades smoothly on release.
    val density = LocalDensity.current
    val itemBackdrop = LocalParentGlassBackdrop.current ?: currentAppBackdrop()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressLens by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = if (pressed && enabled) IosMotion.fluidPressSpring(reducedMotion)
        else tween(durationMillis = if (reducedMotion) 90 else 200, easing = IosMotion.EaseOut),
        label = "IosButtonGroupItemLens",
    )
    val lensTint = if (colors.isDark) Color.White else Color.Black
    val lensScale = if (reducedMotion) 1f else 1f + 0.04f * pressLens
    val groupPress = LocalButtonGroupPress.current
    if (groupPress != null) {
        val reportPressed = pressed && enabled
        DisposableEffect(groupPress, reportPressed) {
            if (reportPressed) groupPress.onPressDelta(1)
            onDispose { if (reportPressed) groupPress.onPressDelta(-1) }
        }
    }
    Box(
        modifier = modifier
            .graphicsLayer {
                alpha = if (enabled) 1f else 0.40f
                scaleX = lensScale
                scaleY = lensScale
            }
            .clip(shape)
            .background(bgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (!enabled) disabled()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (pressLens > 0.01f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .kyantGlassSurface(
                        backdrop = itemBackdrop,
                        shape = shape,
                        material = IosGlassMaterial.Clear,
                        tintColor = lensTint,
                        isDark = colors.isDark,
                        density = density,
                        explicitAlpha = (if (colors.isDark) 0.13f else 0.07f) * pressLens,
                        explicitBlurDp = 0.dp,
                        refractionHeightDp = 8.dp * pressLens,
                        refractionAmountDp = 16.dp * pressLens,
                        chromatic = true,
                        elevatedShadow = false,
                    ),
            )
        }
        content()
    }
}

@Composable
fun IosButtonGroupSeparator(
    modifier: Modifier = Modifier,
    height: Dp = 20.dp,
) {
    val colors = NotesTheme.colors
    Box(
        modifier = modifier
            .width(1.dp)
            .height(height)
            .background(colors.separator.copy(alpha = 0.5f)),
    )
}

@Composable
fun <T> IosSegmentedTabs(
    items: List<T>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    labelOf: (T) -> String,
    modifier: Modifier = Modifier,
    height: Dp = IosRowHeights.Medium,
    backdrop: Backdrop? = null,
    iconOf: ((T) -> ImageVector?)? = null,
) {
    if (items.isEmpty()) return
    val colors = NotesTheme.colors
    val density = LocalDensity.current
    val reducedMotion = NotesTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val resolvedBackdrop = backdrop ?: LocalParentGlassBackdrop.current ?: currentAppBackdrop()
    val trackBackdrop = rememberLayerBackdrop()

    var trackWidthPx by remember { mutableIntStateOf(1) }
    var isDragging by remember { mutableStateOf(false) }
    val animIndex = remember { Animatable(safeIndex.toFloat()) }
    LaunchedEffect(safeIndex, isDragging) {
        if (!isDragging) {
            animIndex.animateTo(safeIndex.toFloat(), IosMotion.fluidPressSpring(reducedMotion))
        }
    }
    val lensActive = isDragging || (!reducedMotion && animIndex.isRunning)
    val stretchT = if (isDragging || reducedMotion) 0f else abs(safeIndex.toFloat() - animIndex.value).coerceIn(0f, 1f)
    val lensScale by animateFloatAsState(
        targetValue = if (lensActive && !reducedMotion) 1.06f else 1f,
        animationSpec = IosMotion.fluidPressSpring(reducedMotion),
        label = "IosSegmentedLensScale",
    )
    val lensScaleY by animateFloatAsState(
        targetValue = if (lensActive && !reducedMotion) 1.03f else 1f,
        animationSpec = IosMotion.fluidPressSpring(reducedMotion),
        label = "IosSegmentedLensScaleY",
    )

    val insetPx = with(density) { 3.dp.toPx() }
    val innerWidthPx = (trackWidthPx - insetPx * 2f).coerceAtLeast(1f)
    val slotWidthPx = innerWidthPx / items.size
    val troughBg = if (colors.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
    val combinedLensBackdrop = rememberCombinedBackdrop(resolvedBackdrop, trackBackdrop)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .onSizeChanged { if (it.width > 0) trackWidthPx = it.width }
            .clip(IosShapes.Pill)
            .pointerInput(items.size, slotWidthPx, safeIndex) {
                detectHorizontalDragGestures(
                    onDragStart = { isDragging = true },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        val next = (animIndex.value + dragAmount / slotWidthPx)
                            .coerceIn(0f, items.lastIndex.toFloat())
                        scope.launch { animIndex.snapTo(next) }
                    },
                    onDragEnd = {
                        isDragging = false
                        val target = animIndex.value.roundToInt().coerceIn(0, items.lastIndex)
                        if (target != safeIndex) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(target)
                        }
                        scope.launch {
                            animIndex.animateTo(target.toFloat(), IosMotion.fluidPressSpring(reducedMotion))
                        }
                    },
                    onDragCancel = {
                        isDragging = false
                        scope.launch {
                            animIndex.animateTo(safeIndex.toFloat(), IosMotion.fluidPressSpring(reducedMotion))
                        }
                    },
                )
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(trackBackdrop)
                .background(troughBg),
        )

        val thumbWidthDp = with(density) { slotWidthPx.toDp() }
        Box(
            modifier = Modifier
                .padding(vertical = 3.dp)
                .offset { IntOffset((insetPx + animIndex.value * slotWidthPx).roundToInt(), 0) }
                .width(thumbWidthDp)
                .fillMaxHeight()
                .kyantGlassSurface(
                    backdrop = combinedLensBackdrop,
                    shape = IosShapes.Pill,
                    material = IosGlassMaterial.Clear,
                    tintColor = Color.White,
                    isDark = colors.isDark,
                    density = density,
                    explicitAlpha = when {
                        lensActive -> if (colors.isDark) 0.06f else 0.14f
                        colors.isDark -> 0.09f
                        else -> 0.80f
                    },
                    explicitBlurDp = 0.dp,
                    refractionHeightDp = if (lensActive) 12.dp else 10.dp,
                    refractionAmountDp = if (lensActive) 24.dp else 20.dp,
                    chromatic = true,
                    elevatedShadow = false,
                    layerBlock = {
                        scaleX = lensScale + 0.08f * stretchT
                        scaleY = lensScaleY - 0.04f * stretchT
                    },
                ),
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == safeIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(IosShapes.Pill)
                        .clickable {
                            if (!isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(index)
                            }
                        }
                        .semantics(mergeDescendants = true) {
                            role = Role.Tab
                            selected = isSelected
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val icon = iconOf?.invoke(item)
                        if (icon != null) {
                            Image(
                                imageVector = icon,
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(
                                    if (isSelected) colors.accentGold else colors.labelSecondary,
                                ),
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        BasicText(
                            text = labelOf(item),
                            style = TextStyle(
                                color = if (isSelected) colors.labelPrimary else colors.labelSecondary,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IosRangeSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
    step: Float = 0f,
    label: String? = null,
    valueLabel: String? = null,
    activeColor: Color = Color(0xFF3291FF),
    labelColor: Color? = null,
    enabled: Boolean = true,
    contentDescription: String? = label,
    backdrop: Backdrop? = null,
) {
    val colors = NotesTheme.colors
    val density = LocalDensity.current
    val reducedMotion = NotesTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val resolvedLabel = labelColor ?: colors.labelPrimary
    val resolvedBackdrop = backdrop ?: LocalParentGlassBackdrop.current ?: currentAppBackdrop()
    val trackBackdrop = rememberLayerBackdrop()

    var trackWidthPx by remember { mutableIntStateOf(1) }
    var isPressed by remember { mutableStateOf(false) }
    var lastHapticValue by remember { mutableFloatStateOf(value) }
    val thumbScale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !reducedMotion) 1.22f else 1f,
        animationSpec = IosMotion.standardSpring(reducedMotion),
        label = "IosSliderThumbScale",
    )

    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val thumbWidthDp = 30.dp
    val thumbHeightDp = 22.dp
    val thumbWidthPx = with(density) { thumbWidthDp.toPx() }
    val maxTravel = (trackWidthPx - thumbWidthPx).coerceAtLeast(1f)
    val inactiveTrack = if (colors.isDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.12f)
    val combinedThumbBackdrop = rememberCombinedBackdrop(resolvedBackdrop, trackBackdrop)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (!label.isNullOrEmpty() || !valueLabel.isNullOrEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!label.isNullOrEmpty()) {
                    BasicText(
                        text = label,
                        style = TextStyle(
                            color = resolvedLabel.copy(alpha = 0.72f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
                if (!valueLabel.isNullOrEmpty()) {
                    BasicText(
                        text = valueLabel,
                        style = TextStyle(
                            color = resolvedLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .onSizeChanged { if (it.width > 0) trackWidthPx = it.width }
                .semantics {
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        current = value.coerceIn(valueRange.start, valueRange.endInclusive),
                        range = valueRange,
                        steps = if (step > 0f) ((span / step).roundToInt() - 1).coerceAtLeast(0) else 0,
                    )
                    if (!contentDescription.isNullOrBlank()) {
                        this.contentDescription = contentDescription
                    }
                    if (!enabled) disabled()
                    setProgress { target ->
                        if (!enabled) {
                            false
                        } else {
                            latestOnValueChange(target.coerceIn(valueRange.start, valueRange.endInclusive))
                            true
                        }
                    }
                }
                .pointerInput(enabled, valueRange, step, trackWidthPx) {
                    if (!enabled) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        isPressed = true

                        fun updateFromX(x: Float) {
                            val f = ((x - thumbWidthPx * 0.5f) / maxTravel).coerceIn(0f, 1f)
                            val raw = valueRange.start + f * (valueRange.endInclusive - valueRange.start)
                            val out = if (step > 0f) {
                                (valueRange.start + ((raw - valueRange.start) / step).roundToInt() * step)
                                    .coerceIn(valueRange.start, valueRange.endInclusive)
                            } else {
                                raw.coerceIn(valueRange.start, valueRange.endInclusive)
                            }
                            if (step > 0f && out != lastHapticValue) {
                                lastHapticValue = out
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            latestOnValueChange(out)
                        }

                        updateFromX(down.position.x)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            change.consume()
                            updateFromX(change.position.x)
                        }
                        isPressed = false
                    }
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .layerBackdrop(trackBackdrop)
                    .clip(IosShapes.Pill)
                    .background(inactiveTrack),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceAtLeast(0.01f))
                        .height(6.dp)
                        .clip(IosShapes.Pill)
                        .background(activeColor),
                )
            }

            Box(
                modifier = Modifier
                    .offset { IntOffset((fraction * maxTravel).roundToInt(), 0) }
                    .size(width = thumbWidthDp, height = thumbHeightDp)
                    .kyantGlassSurface(
                        backdrop = combinedThumbBackdrop,
                        shape = IosShapes.Pill,
                        material = if (isPressed) IosGlassMaterial.Clear else IosGlassMaterial.Tinted,
                        tintColor = Color.White,
                        isDark = colors.isDark,
                        density = density,
                        explicitAlpha = if (isPressed) 0.18f else 0.78f,
                        refractionHeightDp = 7.dp,
                        refractionAmountDp = 16.dp,
                        chromatic = isPressed,
                        layerBlock = {
                            scaleX = thumbScale
                            scaleY = thumbScale
                        },
                    ),
            )
        }
    }
}

enum class IosCheckboxShape { Rounded, Circle }

@Composable
fun IosCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
    accentColor: Color = Color(0xFFD6A015),
    shapeStyle: IosCheckboxShape = IosCheckboxShape.Rounded,
    size: Dp = 22.dp,
) {
    val colors = NotesTheme.colors
    val reducedMotion = NotesTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val boxShape = if (shapeStyle == IosCheckboxShape.Circle) CircleShape else RoundedCornerShape(7.dp)
    val fill by animateColorAsState(
        targetValue = if (checked) accentColor else Color.Transparent,
        animationSpec = IosMotion.fastColorFade(reducedMotion),
        label = "IosCheckboxFill",
    )
    val borderCol = if (checked) accentColor else colors.separator
    val boxScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.94f,
        animationSpec = IosMotion.standardSpring(reducedMotion),
        label = "IosCheckboxScale",
    )

    Row(
        modifier = modifier
            .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
            .clickable(enabled = enabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            }
            .semantics(mergeDescendants = true) {
                role = Role.Checkbox
                toggleableState = ToggleableState(checked)
                if (!enabled) disabled()
                onClick {
                    if (enabled) {
                        onCheckedChange(!checked)
                        true
                    } else {
                        false
                    }
                }
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    if (!reducedMotion) {
                        scaleX = boxScale
                        scaleY = boxScale
                    }
                }
                .clip(boxShape)
                .background(fill)
                .border(1.5.dp, borderCol, boxShape),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
                    val path = Path().apply {
                        moveTo(this@Canvas.size.width * 0.10f, this@Canvas.size.height * 0.54f)
                        lineTo(this@Canvas.size.width * 0.40f, this@Canvas.size.height * 0.82f)
                        lineTo(this@Canvas.size.width * 0.90f, this@Canvas.size.height * 0.20f)
                    }
                    drawPath(
                        path = path,
                        color = if (colors.isDark) Color.Black else Color.White,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
            }
        }
        if (!label.isNullOrEmpty()) {
            BasicText(
                text = label,
                style = TextStyle(
                    color = colors.labelPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                ),
            )
        }
    }
}

@Composable
fun IosTextInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    errorMessage: String? = null,
    shakeTrigger: Int = 0,
    clearable: Boolean = true,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    accentColor: Color = Color(0xFFD6A015),
    focusRequester: FocusRequester? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    reserveErrorSpace: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = NotesTheme.colors
    val reducedMotion = NotesTheme.reducedMotion
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0 && !reducedMotion) {
            for (target in floatArrayOf(-10f, 10f, -6f, 6f, 0f)) {
                shakeOffset.animateTo(target, tween(45))
            }
        }
    }

    val wellBg = if (colors.isDark) Color(0xFF1C1C1E) else Color(0xFFEFEFF4)
    val borderColor = if (!errorMessage.isNullOrBlank()) colors.destructiveRed else colors.separator.copy(alpha = 0.6f)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = IosRowHeights.Medium)
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                .clip(IosShapes.Control)
                .background(wellBg)
                .border(1.dp, borderColor, IosShapes.Control)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (leading != null) leading()
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    BasicText(
                        text = placeholder,
                        style = TextStyle(color = colors.labelSecondary, fontSize = 15.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    enabled = enabled,
                    singleLine = singleLine,
                    textStyle = TextStyle(color = colors.labelPrimary, fontSize = 15.sp),
                    cursorBrush = SolidColor(accentColor),
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
                )
            }
            AnimatedVisibility(
                visible = clearable && value.isNotEmpty() && enabled,
                enter = fadeIn(IosMotion.fastFade(reducedMotion)) +
                    scaleIn(IosMotion.standardSpring(reducedMotion), initialScale = 0.72f),
                exit = fadeOut(IosMotion.fastExit(reducedMotion)) +
                    scaleOut(IosMotion.fastExit(reducedMotion), targetScale = 0.72f),
            ) {
                Image(
                    imageVector = NotesIcons.XmarkCircleFill,
                    contentDescription = "Clear",
                    colorFilter = ColorFilter.tint(colors.labelSecondary),
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onValueChange("") },
                )
            }
            if (trailing != null) trailing()
        }
        if (reserveErrorSpace) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = !errorMessage.isNullOrBlank(),
                    enter = fadeIn(IosMotion.fastFade(reducedMotion)),
                    exit = fadeOut(IosMotion.fastExit(reducedMotion)),
                ) {
                    BasicText(
                        text = errorMessage.orEmpty(),
                        style = TextStyle(color = colors.destructiveRed, fontSize = 12.sp, fontWeight = FontWeight.Medium),
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
            }
        } else {
            AnimatedVisibility(
                visible = !errorMessage.isNullOrBlank(),
                enter = fadeIn(IosMotion.fastFade(reducedMotion)) + expandVertically(IosMotion.standardSpring(reducedMotion)),
                exit = fadeOut(IosMotion.fastExit(reducedMotion)) + shrinkVertically(IosMotion.fastExit(reducedMotion)),
            ) {
                BasicText(
                    text = errorMessage.orEmpty(),
                    style = TextStyle(color = colors.destructiveRed, fontSize = 12.sp, fontWeight = FontWeight.Medium),
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}

data class IosSelectOption<T>(
    val value: T,
    val label: String,
    val enabled: Boolean = true,
)

@Composable
fun <T> IosSelectDropdown(
    options: List<IosSelectOption<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "Select…",
    accentColor: Color = Color(0xFFD6A015),
    tempo: IosGlassTempo = IosGlassTempo.Default,
    // When set, the trigger reads as a list row: icon + label on the left, selected value on the right.
    rowLabel: String? = null,
    rowIcon: ImageVector? = null,
    triggerHeight: Dp = IosRowHeights.Large,
) {
    val colors = NotesTheme.colors
    val reducedMotion = NotesTheme.reducedMotion
    val density = LocalDensity.current
    val overlayHost = LocalAppOverlayHost.current
    val capturedBackdrop = LocalParentGlassBackdrop.current ?: currentAppBackdrop()

    var expanded by remember { mutableStateOf(false) }
    var triggerWidthPx by remember { mutableIntStateOf(0) }
    var triggerHeightPx by remember { mutableIntStateOf(0) }
    var anchorBounds by remember { mutableStateOf<Rect?>(null) }
    val selectedOption = options.firstOrNull { it.value == selectedValue }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = IosMotion.standardSpring(reducedMotion),
        label = "IosSelectChevron",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!label.isNullOrEmpty()) {
            BasicText(
                text = label,
                style = TextStyle(
                    color = colors.labelSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp,
                ),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { anchorBounds = it.boundsInRoot() }
                .onSizeChanged {
                    triggerWidthPx = it.width
                    triggerHeightPx = it.height
                },
        ) {
            IosPillButton(
                onClick = { expanded = !expanded },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(triggerHeight),
                shape = IosShapes.Control,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (rowLabel != null) {
                        // List-row style: [icon] label ........ value ⌄
                        if (rowIcon != null) {
                            Image(
                                imageVector = rowIcon,
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(accentColor),
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        BasicText(
                            text = rowLabel,
                            style = TextStyle(color = colors.labelPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium),
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    BasicText(
                        text = selectedOption?.label ?: placeholder,
                        style = TextStyle(
                            color = when {
                                rowLabel != null -> colors.labelSecondary
                                selectedOption != null -> colors.labelPrimary
                                else -> colors.labelSecondary
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = if (rowLabel != null) TextAlign.End else TextAlign.Start,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = if (rowLabel != null) 6.dp else 0.dp),
                    )
                    Canvas(
                        modifier = Modifier
                            .size(14.dp)
                            .rotate(chevronRotation),
                    ) {
                        val path = Path().apply {
                            moveTo(size.width * 0.2f, size.height * 0.35f)
                            lineTo(size.width * 0.5f, size.height * 0.68f)
                            lineTo(size.width * 0.8f, size.height * 0.35f)
                        }
                        drawPath(
                            path = path,
                            color = colors.labelSecondary,
                            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    }
                }
            }

            val popupWidthDp = with(density) { triggerWidthPx.toDp() }.coerceAtLeast(180.dp)
            val optionList: @Composable (animProgress: () -> Float) -> Unit = { animProgress ->
                val staggerOffsetPx = with(density) { 6.dp.toPx() }
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 6.dp),
                ) {
                    options.forEachIndexed { index, option ->
                        val isChosen = option.value == selectedValue
                        val delay = (index * 0.06f).coerceAtMost(0.30f)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp)
                                .graphicsLayer {
                                    val t = animProgress().coerceIn(0f, 1f)
                                    val itemT = if (reducedMotion) {
                                        t
                                    } else {
                                        ((t - 0.18f - delay) / 0.45f).coerceIn(0f, 1f)
                                    }
                                    alpha = itemT
                                    translationY = if (reducedMotion) 0f else (1f - itemT) * staggerOffsetPx
                                }
                                .clickable(enabled = option.enabled) {
                                    onSelect(option.value)
                                    expanded = false
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            BasicText(
                                text = option.label,
                                style = TextStyle(
                                    color = if (isChosen) accentColor else colors.labelPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = if (isChosen) FontWeight.SemiBold else FontWeight.Normal,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (isChosen) {
                                Image(
                                    imageVector = NotesIcons.Checkmark,
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(accentColor),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (overlayHost != null) {
                val popupKey = remember { Any() }
                val openAnim = remember { Animatable(0f) }
                var isMounted by remember { mutableStateOf(false) }

                LaunchedEffect(expanded, tempo, reducedMotion) {
                    if (expanded) {
                        isMounted = true
                        openAnim.animateTo(1f, IosMotion.overlayEnterSpec(tempo, reducedMotion))
                    } else if (isMounted) {
                        openAnim.animateTo(0f, IosMotion.overlayExitSpec(tempo, reducedMotion))
                        isMounted = false
                    }
                }

                if (isMounted) {
                    val latestOverlay by rememberUpdatedState<@Composable () -> Unit> {
                        BackHandler(enabled = expanded) { expanded = false }
                        val rawT = openAnim.value
                        val clampedT = rawT.coerceIn(0f, 1f)
                        val gapPx = with(density) { 10.dp.roundToPx() }
                        val edgePad = with(density) { 12.dp.roundToPx() }
                        val neckFillColor = if (colors.isDark) {
                            DarkFrostedPaneBase.copy(alpha = IosGlassDefaults.PaneTintDark)
                        } else {
                            Color.White.copy(alpha = IosGlassDefaults.PaneTintLight)
                        }
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { expanded = false },
                                ),
                        ) {
                            val maxW = with(density) { maxWidth.roundToPx() }
                            val maxH = with(density) { maxHeight.roundToPx() }
                            var popupSize by remember { mutableStateOf(IntSize.Zero) }
                            val bounds = anchorBounds
                            val ready = bounds == null || popupSize != IntSize.Zero

                            val spaceBelow = if (bounds != null) {
                                maxH - bounds.bottom.roundToInt() - edgePad - gapPx
                            } else {
                                maxH
                            }
                            val spaceAbove = if (bounds != null) {
                                bounds.top.roundToInt() - edgePad - gapPx
                            } else {
                                0
                            }
                            val openAbove = bounds != null && popupSize.height > spaceBelow && spaceAbove > spaceBelow

                            val placedOffset = if (bounds != null) {
                                val x = bounds.left.roundToInt()
                                    .coerceIn(edgePad, (maxW - popupSize.width - edgePad).coerceAtLeast(edgePad))
                                val y = if (openAbove) {
                                    (bounds.top.roundToInt() - gapPx - popupSize.height)
                                        .coerceIn(edgePad, (maxH - popupSize.height - edgePad).coerceAtLeast(edgePad))
                                } else {
                                    (bounds.bottom.roundToInt() + gapPx)
                                        .coerceIn(edgePad, (maxH - popupSize.height - edgePad).coerceAtLeast(edgePad))
                                }
                                IntOffset(x, y)
                            } else {
                                IntOffset.Zero
                            }

                            val stretchSx = if (reducedMotion) 1f else 0.92f + 0.08f * rawT
                            val stretchSy = if (reducedMotion) 1f else (0.28f + 0.72f * rawT).coerceAtLeast(0.18f)
                            val pullDir = if (openAbove) 1f else -1f
                            val translateY = if (reducedMotion) 0f else (1f - rawT) * gapPx * pullDir
                            val shellAlpha = if (!ready) 0f else if (reducedMotion) clampedT else (clampedT / 0.25f).coerceIn(0f, 1f)

                            // Elastic hourglass neck joining trigger and list until it snaps around t = 0.68.
                            if (!reducedMotion && bounds != null && popupSize != IntSize.Zero && clampedT in 0.04f..0.72f) {
                                val endY = if (openAbove) {
                                    placedOffset.y + popupSize.height + translateY
                                } else {
                                    placedOffset.y + translateY
                                }
                                GlassNeckBridge(
                                    bounds = bounds,
                                    endY = endY,
                                    openAbove = openAbove,
                                    clampedT = clampedT,
                                    fillColor = neckFillColor,
                                )
                            }

                            IosSurfaceCard(
                                modifier = Modifier
                                    .onSizeChanged { popupSize = it }
                                    .offset { placedOffset }
                                    .width(popupWidthDp)
                                    .heightIn(max = 240.dp)
                                    .graphicsLayer {
                                        scaleX = stretchSx
                                        scaleY = stretchSy
                                        translationY = translateY
                                        alpha = shellAlpha
                                        transformOrigin = TransformOrigin(0.5f, if (openAbove) 1f else 0f)
                                    }
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {},
                                    ),
                                shape = IosShapes.Card,
                                material = IosGlassMaterial.Frosted,
                                blurDp = IosGlassDefaults.PaneBlur,
                                tintAlpha = if (colors.isDark) IosGlassDefaults.PaneTintDark else IosGlassDefaults.PaneTintLight,
                                backdrop = capturedBackdrop,
                            ) {
                                optionList { openAnim.value }
                            }
                        }
                    }
                    DisposableEffect(overlayHost, popupKey) {
                        overlayHost.show(popupKey) { latestOverlay.invoke() }
                        onDispose { overlayHost.dismiss(popupKey) }
                    }
                }
            } else if (expanded) {
                val yOffset = triggerHeightPx + with(density) { 10.dp.roundToPx() }
                Popup(
                    alignment = Alignment.TopStart,
                    offset = IntOffset(0, yOffset),
                    onDismissRequest = { expanded = false },
                    properties = PopupProperties(focusable = true),
                ) {
                    IosSurfaceCard(
                        modifier = Modifier
                            .width(popupWidthDp)
                            .heightIn(max = 240.dp),
                        shape = IosShapes.Card,
                        material = IosGlassMaterial.Frosted,
                        blurDp = IosGlassDefaults.PaneBlur,
                        tintAlpha = if (colors.isDark) IosGlassDefaults.PaneTintDark else IosGlassDefaults.PaneTintLight,
                        backdrop = emptyBackdrop(),
                    ) {
                        optionList { 1f }
                    }
                }
            }
        }
    }
}

/**
 * Neck: swells out of a button trigger on a glass neck. Center: middle of the screen.
 * Anchored: context menu for a held list row or card, placed under it (or above when there
 * is no room), aligned to its leading edge, without a neck.
 */
enum class IosDropdownMode { Neck, Center, Anchored }

private val LocalMenuRevealProgress = staticCompositionLocalOf<(() -> Float)?> { null }

@Composable
private fun GlassNeckBridge(
    bounds: Rect,
    endY: Float,
    openAbove: Boolean,
    clampedT: Float,
    fillColor: Color,
) {
    val neckProgress = ((clampedT - 0.04f) / 0.64f).coerceIn(0f, 1f)
    val neckAlpha = (1f - neckProgress * neckProgress).coerceIn(0f, 1f)
    val startY = if (openAbove) bounds.top else bounds.bottom
    val bridgeH = abs(endY - startY)
    if (bridgeH <= 1f || neckAlpha <= 0.01f) return
    val centerX = bounds.center.x
    val baseHalfW = (bounds.width * 0.30f) * (1f - 0.45f * neckProgress)
    val waistHalfW = baseHalfW * (1f - neckProgress).coerceAtLeast(0.06f)
    val midY = (startY + endY) * 0.5f
    Canvas(modifier = Modifier.fillMaxSize()) {
        val neckPath = Path().apply {
            moveTo(centerX - baseHalfW, startY)
            cubicTo(
                centerX - waistHalfW, midY,
                centerX - waistHalfW, midY,
                centerX - baseHalfW, endY,
            )
            lineTo(centerX + baseHalfW, endY)
            cubicTo(
                centerX + waistHalfW, midY,
                centerX + waistHalfW, midY,
                centerX + baseHalfW, startY,
            )
            close()
        }
        drawPath(
            path = neckPath,
            color = fillColor.copy(alpha = fillColor.alpha * neckAlpha),
        )
    }
}

@Composable
fun IosContextMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: IntOffset = IntOffset(0, 12),
    alignment: Alignment = Alignment.TopEnd,
    anchorBounds: Rect? = null,
    mode: IosDropdownMode = if (alignment == Alignment.Center) IosDropdownMode.Center else IosDropdownMode.Neck,
    tempo: IosGlassTempo = IosGlassTempo.Default,
    content: @Composable ColumnScope.() -> Unit,
) {
    val overlayHost = LocalAppOverlayHost.current
    val capturedBackdrop = currentAppBackdrop()
    val colors = NotesTheme.colors
    val reducedMotion = NotesTheme.reducedMotion
    val scope = rememberCoroutineScope()
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestContent by rememberUpdatedState(content)
    val density = LocalDensity.current

    if (overlayHost != null) {
        val menuKey = remember { Any() }
        val openAnim = remember { Animatable(0f) }
        var isMounted by remember { mutableStateOf(expanded) }
        var isClosing by remember { mutableStateOf(false) }

        LaunchedEffect(expanded, tempo, reducedMotion) {
            if (expanded) {
                isClosing = false
                isMounted = true
                openAnim.animateTo(1f, IosMotion.overlayEnterSpec(tempo, reducedMotion))
            } else if (isMounted) {
                isClosing = true
                openAnim.animateTo(0f, IosMotion.overlayExitSpec(tempo, reducedMotion))
                isMounted = false
                isClosing = false
            }
        }

        fun requestDismiss() {
            if (isClosing) return
            isClosing = true
            scope.launch {
                openAnim.animateTo(0f, IosMotion.overlayExitSpec(tempo, reducedMotion))
                latestDismiss()
            }
        }

        if (!isMounted) return

        val latestOverlay by rememberUpdatedState<@Composable () -> Unit> {
            BackHandler(enabled = !isClosing, onBack = ::requestDismiss)
            val rawT = openAnim.value
            val clampedT = rawT.coerceIn(0f, 1f)
            val isCentered = mode == IosDropdownMode.Center || alignment == Alignment.Center || anchorBounds == null
            val neckFillColor = if (colors.isDark) {
                DarkFrostedPaneBase.copy(alpha = IosGlassDefaults.MenuTintDark)
            } else {
                Color.White.copy(alpha = IosGlassDefaults.MenuTintLight)
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = ::requestDismiss,
                    ),
            ) {
                val maxW = with(density) { maxWidth.roundToPx() }
                val maxH = with(density) { maxHeight.roundToPx() }
                val edgePad = with(density) { 16.dp.roundToPx() }
                val gapPx = with(density) { 12.dp.roundToPx() }
                var menuSize by remember { mutableStateOf(IntSize.Zero) }
                val ready = isCentered || menuSize != IntSize.Zero
                val anchor = anchorBounds

                val spaceBelow = if (anchor != null) {
                    maxH - anchor.bottom.roundToInt() - edgePad - gapPx - offset.y
                } else {
                    maxH
                }
                val spaceAbove = if (anchor != null) {
                    anchor.top.roundToInt() - edgePad - gapPx
                } else {
                    0
                }
                val openAbove = !isCentered && anchor != null && menuSize != IntSize.Zero &&
                    menuSize.height > spaceBelow && spaceAbove > spaceBelow
                val isAnchoredRow = mode == IosDropdownMode.Anchored
                val isTrailing = !isAnchoredRow && anchor != null && anchor.center.x > maxW * 0.5f

                val placedOffset = if (!isCentered && anchor != null && menuSize != IntSize.Zero) {
                    val maxX = (maxW - menuSize.width - edgePad).coerceAtLeast(edgePad)
                    val x = if (isAnchoredRow) {
                        // Leading edge of the held row/card.
                        (anchor.left.roundToInt() + offset.x).coerceIn(edgePad, maxX)
                    } else {
                        // Keep trailing-side menus flush with the screen edge even when sibling buttons (e.g. Done) shift the trigger left.
                        val desiredRight = if (isTrailing) {
                            maxW - edgePad
                        } else {
                            anchor.right.roundToInt() + offset.x
                        }
                        (desiredRight - menuSize.width).coerceIn(edgePad, maxX)
                    }
                    val y = if (openAbove) {
                        (anchor.top.roundToInt() - gapPx - menuSize.height)
                            .coerceIn(edgePad, (maxH - menuSize.height - edgePad).coerceAtLeast(edgePad))
                    } else {
                        (anchor.bottom.roundToInt() + gapPx + offset.y)
                            .coerceIn(edgePad, (maxH - menuSize.height - edgePad).coerceAtLeast(edgePad))
                    }
                    IntOffset(x, y)
                } else {
                    IntOffset.Zero
                }

                // Neck mode: swell out of the still-visible trigger joined by a stretching neck bridge.
                val hasNeckMorph = !reducedMotion && !isCentered && !isAnchoredRow && anchor != null && menuSize != IntSize.Zero
                val pullDir = if (openAbove) 1f else -1f
                val ty = if (hasNeckMorph) (1f - rawT) * gapPx * pullDir else 0f
                val sx = if (hasNeckMorph) {
                    0.90f + 0.10f * rawT
                } else if (reducedMotion) {
                    1f
                } else {
                    0.92f + 0.08f * rawT
                }
                val sy = if (hasNeckMorph) {
                    (0.28f + 0.72f * rawT).coerceAtLeast(0.18f)
                } else if (reducedMotion) {
                    1f
                } else {
                    0.92f + 0.08f * rawT
                }
                // Anchored menus grow from the corner nearest the held item.
                val growsFromAnchor = hasNeckMorph || (isAnchoredRow && anchor != null)
                val originX = when {
                    !growsFromAnchor -> 0.5f
                    isTrailing -> 0.85f
                    else -> 0.15f
                }
                val originY = when {
                    !growsFromAnchor -> 0.5f
                    openAbove -> 1f
                    else -> 0f
                }
                val shellAlpha = if (!ready) 0f else if (reducedMotion) clampedT else (clampedT / 0.25f).coerceIn(0f, 1f)
                val contentAlpha = if (reducedMotion) clampedT else ((clampedT - 0.16f) / 0.52f).coerceIn(0f, 1f)

                if (hasNeckMorph && anchor != null && clampedT in 0.04f..0.72f) {
                    val endY = if (openAbove) {
                        placedOffset.y + menuSize.height + ty
                    } else {
                        placedOffset.y + ty
                    }
                    GlassNeckBridge(
                        bounds = anchor,
                        endY = endY,
                        openAbove = openAbove,
                        clampedT = clampedT,
                        fillColor = neckFillColor,
                    )
                }

                IosSurfaceCard(
                    modifier = modifier
                        .then(
                            if (isCentered) {
                                Modifier.align(Alignment.Center)
                            } else {
                                Modifier
                                    .onSizeChanged { menuSize = it }
                                    .offset { placedOffset }
                            },
                        )
                        .widthIn(min = 210.dp, max = 270.dp)
                        .graphicsLayer {
                            translationY = ty
                            scaleX = sx
                            scaleY = sy
                            alpha = shellAlpha
                            transformOrigin = TransformOrigin(originX, originY)
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                    shape = IosShapes.Menu,
                    material = IosGlassMaterial.Frosted,
                    blurDp = IosGlassDefaults.MenuBlur,
                    tintAlpha = if (colors.isDark) IosGlassDefaults.MenuTintDark else IosGlassDefaults.MenuTintLight,
                    backdrop = capturedBackdrop,
                    provideNestedGlass = true,
                    refractionHeightDp = 10.dp,
                    refractionAmountDp = 14.dp,
                    forceChromatic = true,
                    backdropBrightness = 0.15f,
                    backdropContrast = 1.25f,
                    backdropSaturation = 1.00f,
                ) {
                    val lightAngle = LocalGlassLightAngle.current
                    val sweepAlpha = if (reducedMotion) 0f else ((1f - (clampedT - 0.15f).coerceAtLeast(0f)) * clampedT * 0.24f).coerceIn(0f, 0.16f)
                    CompositionLocalProvider(LocalMenuRevealProgress provides { openAnim.value }) {
                        Column(
                            modifier = Modifier
                                .drawBehind {
                                    // Dynamic optical light pulse flowing from the trigger angle on open + subtle tilt glare.
                                    val tiltShiftX = ((kotlin.math.cos(lightAngle.toDouble()).toFloat()) * 0.28f + 0.5f).coerceIn(0.15f, 0.85f)
                                    val tiltShiftY = ((kotlin.math.sin(lightAngle.toDouble()).toFloat()) * 0.22f + 0.25f).coerceIn(0.08f, 0.65f)
                                    val pulseAlpha = sweepAlpha + if (colors.isDark) 0.035f else 0.05f
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(Color.White.copy(alpha = pulseAlpha), Color.Transparent),
                                            center = Offset(size.width * tiltShiftX, size.height * tiltShiftY),
                                            radius = (size.maxDimension * 0.58f).coerceAtLeast(1f),
                                        ),
                                        center = Offset(size.width * tiltShiftX, size.height * tiltShiftY),
                                        radius = (size.maxDimension * 0.58f).coerceAtLeast(1f),
                                    )
                                }
                                .padding(vertical = 6.dp)
                                .graphicsLayer { alpha = contentAlpha },
                            content = latestContent,
                        )
                    }
                }
            }
        }
        DisposableEffect(overlayHost, menuKey) {
            overlayHost.show(menuKey) { latestOverlay.invoke() }
            onDispose { overlayHost.dismiss(menuKey) }
        }
        return
    }

    if (!expanded) return

    Popup(
        alignment = alignment,
        offset = offset,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        IosSurfaceCard(
            modifier = modifier.widthIn(min = 210.dp, max = 270.dp),
            shape = IosShapes.Menu,
            material = IosGlassMaterial.Frosted,
            blurDp = IosGlassDefaults.MenuBlur,
            tintAlpha = if (colors.isDark) IosGlassDefaults.MenuTintDark else IosGlassDefaults.MenuTintLight,
            backdrop = emptyBackdrop(),
            provideNestedGlass = true,
            refractionHeightDp = 10.dp,
            refractionAmountDp = 14.dp,
            forceChromatic = true,
            backdropBrightness = 0.15f,
            backdropContrast = 1.25f,
            backdropSaturation = 1.00f,
        ) {
            Column(
                modifier = Modifier.padding(vertical = 6.dp),
                content = content,
            )
        }
    }
}

@Composable
fun IosMenuRow(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
    staggerIndex: Int = -1,
    trailing: (@Composable () -> Unit)? = null,
    label: @Composable () -> Unit,
) {
    val colors = NotesTheme.colors
    val reducedMotion = NotesTheme.reducedMotion
    val revealProgress = LocalMenuRevealProgress.current
    val density = LocalDensity.current
    val staggerOffsetPx = with(density) { 6.dp.toPx() }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressT by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = if (pressed && enabled) IosMotion.fluidPressSpring(reducedMotion)
        else tween(durationMillis = if (reducedMotion) 80 else 180, easing = IosMotion.EaseOut),
        label = "IosMenuRowPress",
    )
    val pressHighlight = if (colors.isDark) Color.White.copy(alpha = 0.12f * pressT)
    else Color.Black.copy(alpha = 0.06f * pressT)
    val pressRim = Color.White.copy(alpha = (if (colors.isDark) 0.28f else 0.42f) * pressT)
    val rowShape = remember { RoundedCornerShape(10.dp) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .padding(horizontal = 4.dp)
            .graphicsLayer {
                val baseAlpha = if (enabled) 1f else 0.45f
                val pressScale = if (reducedMotion) 1f else 1f - 0.02f * pressT
                scaleX = pressScale
                scaleY = pressScale
                if (revealProgress != null && staggerIndex >= 0 && !reducedMotion) {
                    val t = revealProgress().coerceIn(0f, 1f)
                    val delay = (staggerIndex * 0.055f).coerceAtMost(0.32f)
                    val itemT = ((t - 0.14f - delay) / 0.46f).coerceIn(0f, 1f)
                    alpha = baseAlpha * itemT
                    translationY = (1f - itemT) * staggerOffsetPx
                } else {
                    alpha = baseAlpha
                }
            }
            .clip(rowShape)
            .then(
                if (pressT > 0.01f) {
                    Modifier
                        .background(
                            Brush.radialGradient(
                                colors = listOf(pressHighlight, pressHighlight.copy(alpha = pressHighlight.alpha * 0.55f)),
                            ),
                            rowShape,
                        )
                        .border(0.5.dp, pressRim, rowShape)
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .then(
                if (destructive) {
                    Modifier.semantics { role = Role.Button }
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(modifier = Modifier.weight(1f)) { label() }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailing()
        }
    }
}

enum class IosToastKind { Info, Success, Delete, Warning }

data class IosToastMessage(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String? = null,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
    val kind: IosToastKind = IosToastKind.Info,
    val durationMs: Long = 3500L,
)

@Stable
class IosToastController(private val maxVisible: Int = 3) {
    private val _messages = mutableStateListOf<IosToastMessage>()
    val current: IosToastMessage? get() = _messages.lastOrNull()

    fun show(
        title: String,
        description: String? = null,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null,
        kind: IosToastKind = IosToastKind.Info,
        durationMs: Long = 3500L,
    ): String {
        val msg = IosToastMessage(
            title = title,
            description = description,
            actionLabel = actionLabel,
            onAction = onAction,
            kind = kind,
            durationMs = durationMs,
        )
        _messages.add(msg)
        while (_messages.size > maxVisible) {
            _messages.removeAt(0)
        }
        return msg.id
    }

    fun dismiss(id: String) {
        _messages.removeAll { it.id == id }
    }
}

val LocalAppToastController = staticCompositionLocalOf<IosToastController?> { null }

@Composable
fun rememberIosToastController(maxVisible: Int = 3): IosToastController =
    remember(maxVisible) { IosToastController(maxVisible) }

@Composable
fun IosToastHost(
    controller: IosToastController,
    modifier: Modifier = Modifier,
    fromTop: Boolean = true,
    backdrop: Backdrop? = null,
    accentColor: Color = Color(0xFFD6A015),
) {
    val colors = NotesTheme.colors
    val reducedMotion = NotesTheme.reducedMotion
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val active = controller.current

    LaunchedEffect(active?.id) {
        val item = active ?: return@LaunchedEffect
        if (item.durationMs > 0L) {
            delay(item.durationMs)
            controller.dismiss(item.id)
        }
    }

    AnimatedVisibility(
        visible = active != null,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        enter = fadeIn(IosMotion.fastFade(reducedMotion)) +
            slideInVertically(IosMotion.standardSpring(reducedMotion)) {
                if (fromTop) -it else it / 2
            } +
            scaleIn(IosMotion.overlayEnterSpec(IosGlassTempo.Default, reducedMotion), initialScale = 0.92f),
        exit = fadeOut(IosMotion.fastExit(reducedMotion)) +
            slideOutVertically(IosMotion.fastExit(reducedMotion)) {
                if (fromTop) -it else it / 2
            } +
            scaleOut(IosMotion.fastExit(reducedMotion), targetScale = 0.94f),
    ) {
        val msg = active ?: return@AnimatedVisibility
        val swipeOffset = remember(msg.id) { Animatable(0f) }
        val dismissThresholdPx = with(density) { 80.dp.toPx() }
        val swipeAlpha = (1f - (abs(swipeOffset.value) / (dismissThresholdPx * 1.8f))).coerceIn(0.35f, 1f)
        val badgeIcon = when (msg.kind) {
            IosToastKind.Success -> NotesIcons.Checkmark
            IosToastKind.Delete -> NotesIcons.Trash
            IosToastKind.Warning -> NotesIcons.LockClosed
            IosToastKind.Info -> null
        }
        val badgeTint = when (msg.kind) {
            IosToastKind.Success -> Color(0xFF30D158)
            IosToastKind.Delete -> colors.destructiveRed
            IosToastKind.Warning -> colors.pinOrange
            IosToastKind.Info -> accentColor
        }
        val paneShape = if (msg.description.isNullOrBlank()) IosShapes.Pill else IosShapes.Toast

        IosSurfaceCard(
            modifier = Modifier
                .wrapContentWidth()
                .widthIn(max = 320.dp)
                .graphicsLayer {
                    translationX = swipeOffset.value
                    alpha = swipeAlpha
                }
                .pointerInput(msg.id) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch { swipeOffset.snapTo(swipeOffset.value + dragAmount) }
                        },
                        onDragEnd = {
                            if (abs(swipeOffset.value) >= dismissThresholdPx) {
                                controller.dismiss(msg.id)
                            } else {
                                scope.launch { swipeOffset.animateTo(0f, IosMotion.standardSpring(reducedMotion)) }
                            }
                        },
                        onDragCancel = {
                            scope.launch { swipeOffset.animateTo(0f, IosMotion.standardSpring(reducedMotion)) }
                        },
                    )
                },
            shape = paneShape,
            material = IosGlassMaterial.Frosted,
            blurDp = 8.dp,
            tintAlpha = if (colors.isDark) 0.36f else 0.72f,
            backdrop = backdrop,
        ) {
            val hasAction = !msg.actionLabel.isNullOrBlank() && msg.onAction != null
            Row(
                modifier = Modifier
                    .wrapContentWidth()
                    .padding(
                        start = 8.dp,
                        end = if (hasAction) 8.dp else 14.dp,
                        top = 6.dp,
                        bottom = 6.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (badgeIcon != null) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(badgeTint.copy(alpha = if (colors.isDark) 0.22f else 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            imageVector = badgeIcon,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(badgeTint),
                            modifier = Modifier.size(13.dp),
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    BasicText(
                        text = msg.title,
                        style = TextStyle(
                            color = colors.labelPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!msg.description.isNullOrBlank()) {
                        BasicText(
                            text = msg.description,
                            style = TextStyle(color = colors.labelSecondary, fontSize = 11.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (hasAction) {
                    // Extra breathing room so Undo never crowds the toast message.
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 30.dp)
                            .clip(IosShapes.Pill)
                            .background(accentColor.copy(alpha = if (colors.isDark) 0.24f else 0.16f))
                            .clickable {
                                msg.onAction.invoke()
                                controller.dismiss(msg.id)
                            }
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(
                            text = msg.actionLabel.orEmpty(),
                            style = TextStyle(
                                color = accentColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                }
            }
        }
    }
}

data class IosSearchLayerOption(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val onClick: () -> Unit,
)

@Composable
fun IosSearchBottomBar(
    isSearchActive: Boolean,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false,
    queryIsEmpty: Boolean = true,
    layers: List<IosSearchLayerOption> = emptyList(),
    layersDelayMs: Long = 600L,
    backdrop: Backdrop? = null,
    searchContent: @Composable RowScope.() -> Unit,
    actionIcon: @Composable () -> Unit,
) {
    val colors = NotesTheme.colors
    val density = LocalDensity.current
    val reducedMotion = NotesTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val resolvedBackdrop = backdrop ?: currentAppBackdrop()
    val scope = rememberCoroutineScope()
    val latestOnAction by rememberUpdatedState(onActionClick)

    var isDraggingCompose by remember { mutableStateOf(false) }
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val pullX = remember { Animatable(0f) }
    val pullY = remember { Animatable(0f) }
    var composePressed by remember { mutableStateOf(false) }
    val maxPullPx = with(density) { 10.dp.toPx() }
    val restingGapPx = with(density) { 10.dp.toPx() }
    val meltStartGapPx = with(density) { 6.dp.toPx() }
    val meltFullGapPx = with(density) { 2.dp.toPx() }

    val composePressProgress by animateFloatAsState(
        targetValue = if (composePressed) 1f else 0f,
        animationSpec = IosMotion.standardSpring(reducedMotion),
        label = "SearchComposePressOptics",
    )
    val composeScale = if (reducedMotion) 1f else 1f + 0.06f * composePressProgress
    val compactProgress by animateFloatAsState(
        targetValue = if (isCompact && !isSearchActive && !reducedMotion) 1f else 0f,
        animationSpec = IosMotion.standardSpring(reducedMotion),
        label = "SearchBarCompact",
    )
    val compactDropPx = with(density) { 4.dp.toPx() }
    val barScale = 1f - 0.06f * compactProgress

    // GlassSearch delayed layer budding: empty active field lets up to 4 filter droplets bud off its end.
    val visibleLayers = remember(layers) { layers.take(4) }
    var showLayers by remember { mutableStateOf(false) }
    val dropletsProgress = remember { Animatable(0f) }
    LaunchedEffect(isSearchActive, queryIsEmpty, visibleLayers.size, layersDelayMs, reducedMotion) {
        if (isSearchActive && queryIsEmpty && visibleLayers.isNotEmpty()) {
            if (!reducedMotion && layersDelayMs > 0L) {
                delay(layersDelayMs)
            }
            showLayers = true
        } else {
            showLayers = false
        }
    }
    LaunchedEffect(showLayers, reducedMotion) {
        if (showLayers) {
            dropletsProgress.animateTo(
                targetValue = 1f,
                animationSpec = IosMotion.overlayEnterSpec(IosGlassTempo.Default, reducedMotion),
            )
        } else {
            dropletsProgress.animateTo(
                targetValue = 0f,
                animationSpec = IosMotion.overlayExitSpec(IosGlassTempo.Quick, reducedMotion),
            )
        }
    }

    val currentPullX = if (isDraggingCompose) dragX else pullX.value
    val currentPullY = if (isDraggingCompose) dragY else pullY.value
    val effectiveGapPx = restingGapPx + currentPullX
    val meltT = if (!isSearchActive && !reducedMotion && effectiveGapPx < meltStartGapPx) {
        ((meltStartGapPx - effectiveGapPx) / (meltStartGapPx - meltFullGapPx).coerceAtLeast(1f)).coerceIn(0f, 1f)
    } else {
        0f
    }

    val searchTintAlpha = when {
        colors.isDark && isSearchActive -> 0.08f
        colors.isDark -> IosGlassDefaults.ClearTintDark
        isSearchActive -> 0.16f
        else -> IosGlassDefaults.ClearTintLight
    }
    val searchBlurDp = if (isSearchActive) 2.dp else IosGlassDefaults.ClearBlur

    val dropletSizeDp = 40.dp
    val dropletGapDp = 6.dp
    val dropletsFullWidthPx = with(density) {
        if (visibleLayers.isEmpty()) 0f
        else ((dropletSizeDp * visibleLayers.size) + (dropletGapDp * (visibleLayers.size - 1)) + 8.dp).toPx()
    }
    val bridgeFillColor = if (colors.isDark) {
        DarkClearGlassBase.copy(alpha = IosGlassDefaults.ClearTintDark + 0.04f)
    } else {
        Color.White.copy(alpha = IosGlassDefaults.ClearTintLight + 0.08f)
    }
    val bridgeRimColor = Color.White.copy(alpha = if (colors.isDark) 0.42f else 0.50f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = barScale
                scaleY = barScale
                translationY = compactDropPx * compactProgress
                alpha = 1f - 0.08f * compactProgress
                transformOrigin = TransformOrigin(0.5f, 1f)
            }
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .height(IosRowHeights.Large),
    ) {
        var searchRightPx by remember { mutableFloatStateOf(0f) }

        // GlassButton proximity cohesion bridge (gap < 6.dp) drawn as a calm silhouette/rim meniscus.
        if (meltT > 0.01f && searchRightPx > 0f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val h = size.height
                val midY = h * 0.5f
                val leftX = (searchRightPx - 10.dp.toPx()).coerceAtLeast(0f)
                val composeLeftX = (searchRightPx + effectiveGapPx + 10.dp.toPx()).coerceAtMost(size.width)
                val neckHalfH = (h * (0.14f + 0.24f * meltT))
                val waistHalfH = neckHalfH * (0.48f + 0.34f * meltT)
                val midX = (leftX + composeLeftX) * 0.5f
                val bridgePath = Path().apply {
                    moveTo(leftX, midY - neckHalfH)
                    cubicTo(midX, midY - waistHalfH, midX, midY - waistHalfH, composeLeftX, midY - neckHalfH)
                    lineTo(composeLeftX, midY + neckHalfH)
                    cubicTo(midX, midY + waistHalfH, midX, midY + waistHalfH, leftX, midY + neckHalfH)
                    close()
                }
                drawPath(
                    path = bridgePath,
                    brush = Brush.verticalGradient(
                        0f to bridgeFillColor.copy(alpha = (bridgeFillColor.alpha + 0.08f) * meltT),
                        0.5f to bridgeFillColor.copy(alpha = bridgeFillColor.alpha * meltT),
                        1f to bridgeFillColor.copy(alpha = (bridgeFillColor.alpha + 0.03f) * meltT),
                        startY = midY - neckHalfH,
                        endY = midY + neckHalfH,
                    ),
                )
                val topRim = Path().apply {
                    moveTo(leftX, midY - neckHalfH)
                    cubicTo(midX, midY - waistHalfH, midX, midY - waistHalfH, composeLeftX, midY - neckHalfH)
                }
                val botRim = Path().apply {
                    moveTo(leftX, midY + neckHalfH)
                    cubicTo(midX, midY + waistHalfH, midX, midY + waistHalfH, composeLeftX, midY + neckHalfH)
                }
                val rimStroke = Stroke(width = 0.65.dp.toPx())
                drawPath(topRim, bridgeRimColor.copy(alpha = bridgeRimColor.alpha * meltT), style = rimStroke)
                drawPath(botRim, bridgeRimColor.copy(alpha = bridgeRimColor.alpha * meltT * 0.45f), style = rimStroke)
            }
        }

        // Concave neck linking the Search pill's right edge to the first budding droplet.
        val dropRawT = dropletsProgress.value.coerceIn(0f, 1f)
        if (isSearchActive && visibleLayers.isNotEmpty() && !reducedMotion && dropRawT in 0.05f..0.72f && searchRightPx > 0f) {
            val neckP = ((dropRawT - 0.05f) / 0.67f).coerceIn(0f, 1f)
            val neckA = (1f - neckP * neckP).coerceIn(0f, 1f)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val midY = size.height * 0.5f
                val startX = (searchRightPx - 6.dp.toPx()).coerceAtLeast(0f)
                val endX = (searchRightPx + 10.dp.toPx()).coerceAtMost(size.width)
                val baseHalfH = 12.dp.toPx() * (1f - 0.4f * neckP)
                val waistHalfH = baseHalfH * (1f - neckP).coerceAtLeast(0.08f)
                val midX = (startX + endX) * 0.5f
                val p = Path().apply {
                    moveTo(startX, midY - baseHalfH)
                    cubicTo(midX, midY - waistHalfH, midX, midY - waistHalfH, endX, midY - baseHalfH)
                    lineTo(endX, midY + baseHalfH)
                    cubicTo(midX, midY + waistHalfH, midX, midY + waistHalfH, startX, midY + baseHalfH)
                    close()
                }
                drawPath(p, bridgeFillColor.copy(alpha = bridgeFillColor.alpha * neckA))
            }
        }

        // The 10.dp gap lives inside the compose button's AnimatedVisibility so it grows and
        // shrinks with the button instead of snapping when search opens or closes.
        val composeGap = 10.dp
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .onSizeChanged { searchRightPx = it.width.toFloat() }
                    .kyantGlassSurface(
                        backdrop = resolvedBackdrop,
                        shape = IosShapes.Pill,
                        material = IosGlassMaterial.Clear,
                        tintColor = colors.groupedCardElevated,
                        isDark = colors.isDark,
                        density = density,
                        explicitAlpha = searchTintAlpha,
                        explicitBlurDp = searchBlurDp,
                        refractionHeightDp = 16.dp,
                        refractionAmountDp = 32.dp,
                        elevatedShadow = true,
                    )
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = searchContent,
            )

            // Reserve animated trailing slot so the Search field pulls back as droplets bud off its end.
            val reserveWidthPx = (dropletsFullWidthPx * dropletsProgress.value.coerceIn(0f, 1.05f)).roundToInt()
            // Gated on progress only (not isSearchActive) so the droplets retract when search closes
            // instead of vanishing on the first frame.
            if (visibleLayers.isNotEmpty() && reserveWidthPx > 0) {
                Box(
                    modifier = Modifier
                        .width(with(density) { reserveWidthPx.toDp() })
                        .fillMaxHeight(),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(dropletGapDp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 8.dp),
                    ) {
                        visibleLayers.forEachIndexed { idx, layer ->
                            val rawT = dropletsProgress.value
                            val stagger = idx * 0.14f
                            val itemT = if (reducedMotion) {
                                rawT.coerceIn(0f, 1f)
                            } else {
                                ((rawT - stagger) / (1f - stagger).coerceAtLeast(0.25f)).coerceIn(0f, 1f)
                            }
                            val slidePx = with(density) { (-14.dp).toPx() * (1f - itemT) }
                            val activeBg = if (layer.selected) {
                                colors.accentGold.copy(alpha = if (colors.isDark) 0.22f else 0.16f)
                            } else {
                                null
                            }
                            Box(
                                modifier = Modifier
                                    .size(dropletSizeDp)
                                    .graphicsLayer {
                                        alpha = itemT
                                        scaleX = 0.38f + 0.62f * itemT
                                        scaleY = 0.38f + 0.62f * itemT
                                        translationX = slidePx
                                    }
                                    .kyantGlassSurface(
                                        backdrop = resolvedBackdrop,
                                        shape = CircleShape,
                                        material = if (activeBg != null) IosGlassMaterial.Tinted else IosGlassMaterial.Clear,
                                        tintColor = activeBg ?: colors.groupedCardElevated,
                                        isDark = colors.isDark,
                                        density = density,
                                        explicitAlpha = activeBg?.alpha ?: searchTintAlpha,
                                        refractionHeightDp = 10.dp,
                                        refractionAmountDp = 20.dp,
                                        elevatedShadow = true,
                                    )
                                    .clickable(enabled = showLayers) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        layer.onClick()
                                    }
                                    .semantics(mergeDescendants = true) {
                                        role = Role.Tab
                                        selected = layer.selected
                                        contentDescription = layer.label
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    imageVector = layer.icon,
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(
                                        if (layer.selected) colors.accentGold else colors.labelSecondary,
                                    ),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Expand/shrink so the Search pill's width animates instead of jumping by the button width.
            AnimatedVisibility(
                visible = !isSearchActive,
                enter = fadeIn(IosMotion.fastFade(reducedMotion)) +
                    expandHorizontally(IosMotion.standardSpring(reducedMotion), expandFrom = Alignment.Start),
                exit = fadeOut(IosMotion.fastExit(reducedMotion)) +
                    shrinkHorizontally(IosMotion.fastExit(reducedMotion), shrinkTowards = Alignment.Start),
            ) {
                Box(
                    modifier = Modifier
                        .padding(start = composeGap)
                        .size(IosRowHeights.Large)
                        .kyantGlassSurface(
                            backdrop = resolvedBackdrop,
                            shape = CircleShape,
                            material = IosGlassMaterial.Clear,
                            tintColor = colors.groupedCardElevated,
                            isDark = colors.isDark,
                            density = density,
                            explicitAlpha = (if (colors.isDark) IosGlassDefaults.ClearTintDark else IosGlassDefaults.ClearTintLight) + 0.05f * composePressProgress,
                            refractionHeightDp = 12.dp + 3.dp * composePressProgress,
                            refractionAmountDp = 24.dp + 4.dp * composePressProgress,
                            elevatedShadow = true,
                            layerBlock = {
                                val px = if (isDraggingCompose) dragX else pullX.value
                                val py = if (isDraggingCompose) dragY else pullY.value
                                val mag = (kotlin.math.hypot(px, py) / maxPullPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                                translationX = px
                                translationY = py
                                // Subtle gel stretch along pull axis when dragging Compose.
                                scaleX = composeScale + if (abs(px) >= abs(py)) mag * 0.06f else -mag * 0.03f
                                scaleY = composeScale + if (abs(py) > abs(px)) mag * 0.06f else -mag * 0.03f
                            },
                        )
                        // GlassButton rubber-band pull: follows pointer up to 10.dp and springs back on release.
                        .pointerInput(reducedMotion, maxPullPx) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                down.consume()
                                composePressed = true
                                isDraggingCompose = true
                                dragX = 0f
                                dragY = 0f
                                val startPos = down.position
                                var draggedFar = false
                                val releaseLimitPx = size.width * 0.72f
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        val endX = dragX
                                        val endY = dragY
                                        val dist = (change.position - startPos).getDistance()
                                        composePressed = false
                                        isDraggingCompose = false
                                        val gelSpring = spring<Float>(dampingRatio = 0.55f, stiffness = 380f)
                                        scope.launch {
                                            pullX.snapTo(endX)
                                            pullX.animateTo(0f, gelSpring)
                                        }
                                        scope.launch {
                                            pullY.snapTo(endY)
                                            pullY.animateTo(0f, gelSpring)
                                        }
                                        if (!draggedFar && dist <= releaseLimitPx) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            latestOnAction()
                                        }
                                        break
                                    }
                                    change.consume()
                                    val delta = change.position - startPos
                                    val dist = delta.getDistance()
                                    if (dist > maxPullPx * 2.2f) draggedFar = true
                                    if (!reducedMotion) {
                                        dragX = (delta.x / (1f + abs(delta.x) / maxPullPx)).coerceIn(-maxPullPx, maxPullPx)
                                        dragY = (delta.y / (1f + abs(delta.y) / maxPullPx)).coerceIn(-maxPullPx, maxPullPx)
                                    }
                                }
                            }
                        }
                        .semantics(mergeDescendants = true) {
                            role = Role.Button
                            onClick {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                latestOnAction()
                                true
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    actionIcon()
                }
            }
        }
    }
}

@Composable
fun IosSwipeConfirmBar(
    label: String,
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = Color(0xFFFF453A),
    threshold: Float = 0.90f,
    backdrop: Backdrop? = null,
    thumbContent: @Composable BoxScope.() -> Unit,
) {
    val colors = NotesTheme.colors
    val density = LocalDensity.current
    val reducedMotion = NotesTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val latestConfirm by rememberUpdatedState(onConfirmed)
    val resolvedBackdrop = backdrop ?: currentAppBackdrop()
    val trackBackdrop = rememberLayerBackdrop()
    val combinedThumbBackdrop = rememberCombinedBackdrop(resolvedBackdrop, trackBackdrop)

    var trackWidthPx by remember { mutableIntStateOf(1) }
    var isDragging by remember { mutableStateOf(false) }
    val thumbSizeDp = IosRowHeights.Medium
    val thumbSizePx = with(density) { thumbSizeDp.toPx() }
    val paddingPx = with(density) { 4.dp.toPx() }
    val maxDragPx = (trackWidthPx - thumbSizePx - paddingPx * 2f).coerceAtLeast(1f)
    val offsetX = remember { Animatable(0f) }
    val dragProgress = (offsetX.value / maxDragPx).coerceIn(0f, 1f)
    val clampedThreshold = threshold.coerceIn(0.5f, 1f)

    val shimmerProgress = if (!reducedMotion && !isDragging) {
        val transition = rememberInfiniteTransition(label = "SwipeShimmer")
        transition.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "SwipeShimmerPos",
        ).value
    } else {
        -1f
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(IosRowHeights.Large)
            .onSizeChanged { if (it.width > 0) trackWidthPx = it.width }
            .semantics {
                contentDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo(dragProgress, 0f..1f)
                onClick(label = label) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    latestConfirm()
                    true
                }
            }
            .kyantGlassSurface(
                backdrop = resolvedBackdrop,
                shape = IosShapes.Pill,
                material = IosGlassMaterial.Tinted,
                tintColor = accentColor,
                isDark = colors.isDark,
                density = density,
                explicitAlpha = if (colors.isDark) 0.22f else 0.14f,
                refractionHeightDp = 12.dp,
                refractionAmountDp = 22.dp,
                exportedBackdrop = trackBackdrop,
            )
            .padding(4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        // Trailing fill bridging the start edge to the dragged thumb.
        val fillWidthDp = with(density) { (offsetX.value + thumbSizePx).coerceAtLeast(0f).toDp() }
        if (dragProgress > 0.01f) {
            Box(
                modifier = Modifier
                    .width(fillWidthDp)
                    .fillMaxHeight()
                    .clip(IosShapes.Pill)
                    .background(accentColor.copy(alpha = 0.28f + 0.50f * dragProgress)),
            )
        }

    val labelBrush = if (shimmerProgress >= -0.35f) {
            val w = trackWidthPx.toFloat().coerceAtLeast(1f)
            Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.62f),
                    accentColor.copy(alpha = 1f),
                    Color.White.copy(alpha = if (colors.isDark) 0.92f else 0.80f),
                    accentColor.copy(alpha = 0.62f),
                ),
                start = Offset((shimmerProgress - 0.22f) * w, 0f),
                end = Offset((shimmerProgress + 0.22f) * w, 0f),
            )
        } else {
            SolidColor(accentColor.copy(alpha = 0.85f))
        }

        BasicText(
            text = label,
            style = TextStyle(
                brush = labelBrush,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer { alpha = (1f - dragProgress * 1.15f).coerceIn(0f, 1f) },
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .size(thumbSizeDp)
                .kyantGlassSurface(
                    backdrop = combinedThumbBackdrop,
                    shape = CircleShape,
                    material = if (isDragging) IosGlassMaterial.Clear else IosGlassMaterial.Frosted,
                    tintColor = if (isDragging) accentColor else Color.White,
                    isDark = colors.isDark,
                    density = density,
                    explicitAlpha = if (isDragging) 0.16f else if (colors.isDark) 0.88f else 0.94f,
                    refractionHeightDp = 8.dp,
                    refractionAmountDp = 18.dp,
                    chromatic = isDragging,
                    elevatedShadow = true,
                )
                .pointerInput(maxDragPx, clampedThreshold, reducedMotion) {
                    detectHorizontalDragGestures(
                        onDragStart = { isDragging = true },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val next = (offsetX.value + dragAmount).coerceIn(0f, maxDragPx)
                            scope.launch { offsetX.snapTo(next) }
                        },
                        onDragEnd = {
                            isDragging = false
                            if (offsetX.value >= maxDragPx * clampedThreshold) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                latestConfirm()
                            }
                            scope.launch { offsetX.animateTo(0f, IosMotion.standardSpring(reducedMotion)) }
                        },
                        onDragCancel = {
                            isDragging = false
                            scope.launch { offsetX.animateTo(0f, IosMotion.standardSpring(reducedMotion)) }
                        },
                    )
                },
            contentAlignment = Alignment.Center,
            content = thumbContent,
        )
    }
}

@Composable
fun <T> IosCountBadge(
    value: T,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    val colors = NotesTheme.colors
    val reducedMotion = NotesTheme.reducedMotion
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 28.dp, minHeight = 22.dp)
            .clip(IosShapes.Pill)
            .background(if (colors.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = value,
            transitionSpec = {
                fadeIn(IosMotion.fastFade(reducedMotion)) togetherWith fadeOut(IosMotion.fastExit(reducedMotion))
            },
            label = "IosCountBadge",
        ) { target ->
            content(target)
        }
    }
}
