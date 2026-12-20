package com.notedpad.app.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SizeTransform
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.notedpad.app.ui.theme.NotesIcons
import com.notedpad.app.ui.theme.NotesTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

object IosShapes {
    val Pill: CornerBasedShape = RoundedCornerShape(percent = 50)
    val Card: CornerBasedShape = RoundedCornerShape(20.dp)
    val Control: CornerBasedShape = RoundedCornerShape(14.dp)
    val Toast: CornerBasedShape = RoundedCornerShape(22.dp)
    val Sheet: CornerBasedShape = RoundedCornerShape(24.dp)
    val Menu: CornerBasedShape = RoundedCornerShape(24.dp)
    val Dialog: CornerBasedShape = RoundedCornerShape(26.dp)
}

object IosRowHeights {
    val Small: Dp = 32.dp
    val Medium: Dp = 40.dp
    val Large: Dp = 48.dp
}

object IosMotion {
    val EaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

    fun <T> standardSpring(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) tween(durationMillis = 120)
        else spring(dampingRatio = 1.0f, stiffness = 360f)

    fun <T> fluidPressSpring(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) tween(durationMillis = 120)
        else spring(dampingRatio = 0.72f, stiffness = 360f)

    fun overlayEnterSpec(reducedMotion: Boolean = false): FiniteAnimationSpec<Float> =
        if (reducedMotion) tween(durationMillis = 110)
        else spring(dampingRatio = 0.74f, stiffness = 340f)

    fun overlayExitSpec(reducedMotion: Boolean = false): FiniteAnimationSpec<Float> =
        tween(durationMillis = if (reducedMotion) 90 else 170, easing = EaseOut)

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

    fun glassSwap(reducedMotion: Boolean = false): ContentTransform =
        if (reducedMotion) {
            fadeIn(fastFade(true)) togetherWith fadeOut(fastExit(true))
        } else {
            ContentTransform(
                targetContentEnter = fadeIn(fastFade(false)) + scaleIn(standardSpring(false), initialScale = 0.90f),
                initialContentExit = fadeOut(fastExit(false)) + scaleOut(fastExit(false), targetScale = 0.90f),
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
        if (reducedMotion) {
            fadeIn(fastFade(true))
        } else {
            fadeIn(fastFade(false)) + expandHorizontally(tween(200, easing = EaseOut), expandFrom = Alignment.Start)
        }

    fun slotExit(reducedMotion: Boolean = false): ExitTransition =
        if (reducedMotion) {
            fadeOut(fastExit(true))
        } else {
            fadeOut(fastExit(false)) + shrinkHorizontally(tween(150, easing = EaseOut), shrinkTowards = Alignment.Start)
        }

    fun popEnter(reducedMotion: Boolean = false): EnterTransition =
        if (reducedMotion) fadeIn(fastFade(true)) else fadeIn(fastFade(false)) + scaleIn(standardSpring(false), initialScale = 0.88f)

    fun popExit(reducedMotion: Boolean = false): ExitTransition =
        if (reducedMotion) fadeOut(fastExit(true)) else fadeOut(fastExit(false)) + scaleOut(fastExit(false), targetScale = 0.88f)

    fun revealEnter(reducedMotion: Boolean = false): EnterTransition =
        if (reducedMotion) fadeIn(fastFade(true)) else fadeIn(fastFade(false)) + expandVertically(standardSpring(false))

    fun revealExit(reducedMotion: Boolean = false): ExitTransition =
        if (reducedMotion) fadeOut(fastExit(true)) else fadeOut(fastExit(false)) + shrinkVertically(fastExit(false))
}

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
fun IosSurfaceCard(
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = IosShapes.Card,
    backgroundColor: Color? = null,
    style: LiquidSurfaceStyle = if (backgroundColor != null) LiquidSurfaceStyle.Tinted else LiquidSurfaceStyle.Frosted,
    backdrop: Backdrop? = null,
    blurDp: Dp? = null,
    tintAlpha: Float? = null,
    elevatedShadow: Boolean = true,
    provideNestedGlass: Boolean = false,
    refractionHeightDp: Dp = 14.dp,
    refractionAmountDp: Dp = 28.dp,
    brightness: Float? = null,
    contrast: Float? = null,
    saturation: Float? = null,
    forceDirectionalHighlight: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val panelLayer = if (provideNestedGlass) rememberLayerBackdrop() else null
    val glassModifier = modifier.liquidGlassSurface(
        shape = shape,
        style = style,
        tintColor = backgroundColor,
        tintAlpha = tintAlpha,
        backdrop = backdrop,
        blurDp = blurDp,
        refractionHeightDp = refractionHeightDp,
        refractionAmountDp = refractionAmountDp,
        brightness = brightness,
        contrast = contrast,
        saturation = saturation,
        forceDirectionalHighlight = forceDirectionalHighlight,
        elevatedShadow = elevatedShadow,
        exportedBackdrop = panelLayer,
    )
    if (panelLayer != null) {
        CompositionLocalProvider(LocalNestedLiquidBackdrop provides panelLayer) {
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
            .border(0.75.dp, colors.separator.copy(alpha = 0.50f), shape),
        content = content,
    )
}

/** Tracks pointer position without consuming events so click and drag modifiers still fire. */
private class InteractiveHighlightState {
    var pointerPosition by mutableStateOf(Offset.Unspecified)
}

private fun Modifier.trackInteractiveHighlight(
    state: InteractiveHighlightState,
    enabled: Boolean,
): Modifier = if (!enabled) {
    this
} else {
    pointerInput(state) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            state.pointerPosition = down.position
            while (true) {
                val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                val active = event.changes.firstOrNull { it.id == down.id }
                if (active == null || !active.pressed) break
                state.pointerPosition = active.position
            }
        }
    }
}

private fun DrawScope.drawInteractiveHighlight(
    state: InteractiveHighlightState,
    progress: Float,
    isDark: Boolean,
    tint: Color = Color.White,
) {
    if (progress <= 0.01f) return
    val spotCenter = if (state.pointerPosition != Offset.Unspecified) state.pointerPosition else center
    val radius = (size.maxDimension * 0.72f).coerceAtLeast(1f)
    val peakAlpha = (if (isDark) 0.24f else 0.38f) * progress.coerceIn(0f, 1f)
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                tint.copy(alpha = peakAlpha),
                tint.copy(alpha = peakAlpha * 0.28f),
                Color.Transparent,
            ),
            center = spotCenter,
            radius = radius,
        ),
        blendMode = BlendMode.Plus,
    )
}

@Composable
fun IosPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: CornerBasedShape = CircleShape,
    containerColor: Color? = null,
    style: LiquidSurfaceStyle = if (containerColor != null) LiquidSurfaceStyle.Tinted else LiquidSurfaceStyle.Clear,
    hapticOnPress: Boolean = true,
    pull: Boolean = true,
    backdrop: Backdrop? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = NotesTheme.colors.isDark
    val density = LocalDensity.current
    val viewConfig = LocalViewConfiguration.current
    val scope = rememberCoroutineScope()
    val reducedMotion = NotesTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val highlightState = remember { InteractiveHighlightState() }
    val pressProgress by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = IosMotion.fluidPressSpring(reducedMotion),
        label = "LiquidPillPress",
    )

    val maxPullPx = with(density) { 10.dp.toPx() }
    val cancelDragPx = with(density) { 20.dp.toPx() }
    val pullX = remember { Animatable(0f) }
    val pullY = remember { Animatable(0f) }
    var pulledOut by remember { mutableStateOf(false) }

    val pullDist = hypot(pullX.value, pullY.value)
    val pullNorm = (pullDist / maxPullPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val pullAxisX = if (pullDist > 0.5f) abs(pullX.value) / pullDist else 0f
    val pullAxisY = if (pullDist > 0.5f) abs(pullY.value) / pullDist else 0f
    val baseScale = if (reducedMotion) 1f else 1f + 0.055f * pressProgress
    val stretchScaleX = if (reducedMotion) 1f else baseScale + (0.06f * pullAxisX - 0.02f * pullAxisY) * pullNorm
    val stretchScaleY = if (reducedMotion) 1f else baseScale + (0.06f * pullAxisY - 0.02f * pullAxisX) * pullNorm

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = IosRowHeights.Small, minHeight = IosRowHeights.Small)
            .trackInteractiveHighlight(highlightState, enabled = enabled && !reducedMotion)
            .then(
                if (enabled && pull && !reducedMotion) {
                    Modifier.pointerInput(maxPullPx, cancelDragPx) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            val start = down.position
                            var exceededSlop = false
                            pulledOut = false
                            while (true) {
                                val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                val active = event.changes.firstOrNull { it.id == down.id }
                                if (active == null || !active.pressed) break
                                val dx = active.position.x - start.x
                                val dy = active.position.y - start.y
                                val rawDist = hypot(dx, dy)
                                if (rawDist > viewConfig.touchSlop) exceededSlop = true
                                if (rawDist > cancelDragPx) pulledOut = true
                                if (exceededSlop) {
                                    val clamped = (maxPullPx * rawDist) / (maxPullPx * 2.2f + rawDist)
                                    val factor = if (rawDist > 0.001f) clamped / rawDist else 0f
                                    scope.launch {
                                        pullX.snapTo(dx * factor)
                                        pullY.snapTo(dy * factor)
                                    }
                                }
                            }
                            scope.launch {
                                launch { pullX.animateTo(0f, IosMotion.fluidPressSpring(false)) }
                                launch { pullY.animateTo(0f, IosMotion.fluidPressSpring(false)) }
                            }
                        }
                    }
                } else {
                    Modifier
                },
            )
            .liquidGlassSurface(
                shape = shape,
                style = style,
                tintColor = containerColor,
                backdrop = backdrop,
                refractionHeightDp = 16.dp,
                refractionAmountDp = 36.dp,
                pressProgress = (pressProgress + pullNorm * 0.5f).coerceIn(0f, 1.2f),
                layerBlock = {
                    translationX = pullX.value
                    translationY = pullY.value
                    scaleX = stretchScaleX
                    scaleY = stretchScaleY
                    alpha = if (enabled) 1f else 0.45f
                },
                onDrawSurface = {
                    if (!reducedMotion) {
                        drawInteractiveHighlight(highlightState, (pressProgress + pullNorm * 0.35f).coerceIn(0f, 1f), isDark)
                    }
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
            ) {
                if (pulledOut) {
                    pulledOut = false
                    return@clickable
                }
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

private class ButtonGroupTracker(
    val onPressDelta: (Int) -> Unit,
    val onReportItem: (id: Any, selected: Boolean, pressed: Boolean, coords: LayoutCoordinates) -> Unit,
    val onRemoveItem: (id: Any) -> Unit,
)

private val LocalButtonGroupTracker = staticCompositionLocalOf<ButtonGroupTracker?> { null }

@Composable
fun IosButtonGroup(
    modifier: Modifier = Modifier,
    height: Dp = IosRowHeights.Medium,
    shape: CornerBasedShape = IosShapes.Pill,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(2.dp),
    horizontalPadding: Dp = 6.dp,
    tintColor: Color? = null,
    contentDescription: String? = null,
    backdrop: Backdrop? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = NotesTheme.colors
    val density = LocalDensity.current
    val reducedMotion = NotesTheme.reducedMotion
    var groupCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var pressedItems by remember { mutableIntStateOf(0) }

    val itemBounds = remember { mutableStateMapOf<Any, Pair<Float, Float>>() }
    var selectedId by remember { mutableStateOf<Any?>(null) }
    var pressedId by remember { mutableStateOf<Any?>(null) }

    val tracker = remember {
        ButtonGroupTracker(
            onPressDelta = { delta -> pressedItems = (pressedItems + delta).coerceAtLeast(0) },
            onReportItem = { id, selected, pressed, coords ->
                val parent = groupCoords
                if (parent != null && parent.isAttached && coords.isAttached) {
                    val x = parent.localPositionOf(coords, Offset.Zero).x
                    itemBounds[id] = x to coords.size.width.toFloat()
                }
                if (pressed) {
                    pressedId = id
                } else if (pressedId === id) {
                    pressedId = null
                }
                if (selected) {
                    selectedId = id
                } else if (selectedId === id) {
                    selectedId = null
                }
            },
            onRemoveItem = { id ->
                itemBounds.remove(id)
                if (pressedId === id) pressedId = null
                if (selectedId === id) selectedId = null
            },
        )
    }

    val activeId = pressedId ?: selectedId
    val targetBounds = activeId?.let { itemBounds[it] }
    val dropletX = remember { Animatable(0f) }
    val dropletW = remember { Animatable(0f) }
    var dropletPlaced by remember { mutableStateOf(false) }

    LaunchedEffect(targetBounds, reducedMotion) {
        val (x, w) = targetBounds ?: return@LaunchedEffect
        if (!dropletPlaced || reducedMotion) {
            dropletX.snapTo(x)
            dropletW.snapTo(w)
            dropletPlaced = true
        } else {
            launch { dropletX.animateTo(x, IosMotion.fluidPressSpring(false)) }
            launch { dropletW.animateTo(w, IosMotion.fluidPressSpring(false)) }
        }
    }

    val dropletAlpha by animateFloatAsState(
        targetValue = if (targetBounds != null) 1f else 0f,
        animationSpec = IosMotion.fastFade(reducedMotion),
        label = "ButtonGroupDropletAlpha",
    )
    val stretchFactor = if (reducedMotion || targetBounds == null) 0f else {
        (abs(targetBounds.first - dropletX.value) / targetBounds.second.coerceAtLeast(1f)).coerceIn(0f, 1f)
    }

    val resolvedBackdrop = currentLiquidBackdrop(backdrop)
    val pressProgress by animateFloatAsState(
        targetValue = if (pressedItems > 0) 1f else 0f,
        animationSpec = IosMotion.fluidPressSpring(reducedMotion),
        label = "LiquidGroupSwell",
    )
    val swellX = if (reducedMotion) 1f else 1f + 0.045f * pressProgress
    val swellY = if (reducedMotion) 1f else 1f + 0.022f * pressProgress

    CompositionLocalProvider(
        LocalButtonGroupTracker provides tracker,
    ) {
        Box(
            modifier = modifier
                .height(height)
                .onGloballyPositioned { groupCoords = it }
                .liquidGlassSurface(
                    shape = shape,
                    style = if (tintColor != null) LiquidSurfaceStyle.Tinted else LiquidSurfaceStyle.Clear,
                    tintColor = tintColor,
                    backdrop = resolvedBackdrop,
                    blurDp = 2.dp,
                    refractionHeightDp = 18.dp,
                    refractionAmountDp = 38.dp,
                    pressProgress = pressProgress * 0.6f,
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
                ),
            contentAlignment = Alignment.CenterStart,
            propagateMinConstraints = true,
        ) {
            if (dropletPlaced && dropletAlpha > 0.01f && dropletW.value > 1f) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(dropletX.value.roundToInt(), 0) }
                        .width(with(density) { dropletW.value.toDp() })
                        .height((height - 6.dp).coerceAtLeast(24.dp))
                        .liquidGlassSurface(
                            shape = IosShapes.Pill,
                            style = LiquidSurfaceStyle.Clear,
                            tintAlpha = (if (colors.isDark) 0.14f else 0.18f) * dropletAlpha,
                            backdrop = resolvedBackdrop,
                            blurDp = 1.dp,
                            refractionHeightDp = 10.dp * dropletAlpha,
                            refractionAmountDp = 22.dp * dropletAlpha,
                            chromaticAberration = true,
                            elevatedShadow = false,
                            pressProgress = if (pressedItems > 0) 1f else 0.35f,
                            layerBlock = {
                                alpha = dropletAlpha
                                scaleX = 1f + 0.055f * stretchFactor
                                scaleY = 1f - 0.025f * stretchFactor
                            },
                        ),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = horizontalPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = horizontalArrangement,
                content = content,
            )
        }
    }
}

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
    val itemKey = remember { Any() }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val highlightState = remember { InteractiveHighlightState() }
    val pressProgress by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = IosMotion.fluidPressSpring(reducedMotion),
        label = "LiquidGroupItemLens",
    )
    val itemScale = if (reducedMotion) 1f else 1f + 0.04f * pressProgress
    val activeBg = selectedTint ?: if (colors.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.07f)
    val tracker = LocalButtonGroupTracker.current
    var latestCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    if (tracker != null) {
        val reportPressed = pressed && enabled
        DisposableEffect(tracker, reportPressed) {
            if (reportPressed) tracker.onPressDelta(1)
            onDispose { if (reportPressed) tracker.onPressDelta(-1) }
        }
        DisposableEffect(tracker, itemKey) {
            onDispose { tracker.onRemoveItem(itemKey) }
        }
        LaunchedEffect(tracker, itemKey, selected, reportPressed, latestCoords) {
            val coords = latestCoords
            if (coords != null && coords.isAttached) {
                tracker.onReportItem(itemKey, selected, reportPressed, coords)
            }
        }
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                latestCoords = coords
                tracker?.onReportItem(itemKey, selected, pressed && enabled, coords)
            }
            .graphicsLayer {
                alpha = if (enabled) 1f else 0.40f
                scaleX = itemScale
                scaleY = itemScale
            }
            .clip(shape)
            .background(if (selected && (tracker == null || selectedTint != null)) activeBg else Color.Transparent)
            .trackInteractiveHighlight(highlightState, enabled = enabled && !reducedMotion)
            .drawWithContent {
                drawContent()
                if (!reducedMotion && pressProgress > 0.01f) {
                    drawInteractiveHighlight(highlightState, pressProgress * 0.7f, colors.isDark)
                }
            }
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
        content = content,
    )
}

@Composable
fun IosButtonGroupSeparator(
    modifier: Modifier = Modifier,
    height: Dp = 20.dp,
) {
    Box(
        modifier = modifier
            .width(1.dp)
            .height(height)
            .background(NotesTheme.colors.separator.copy(alpha = 0.5f)),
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
    val resolvedBackdrop = currentLiquidBackdrop(backdrop)
    val trackBackdrop = rememberLayerBackdrop()
    val combinedLensBackdrop = rememberCombinedBackdrop(resolvedBackdrop, trackBackdrop)

    var trackWidthPx by remember { mutableIntStateOf(1) }
    var isDragging by remember { mutableStateOf(false) }
    var velocityStretch by remember { mutableFloatStateOf(0f) }
    val animIndex = remember { Animatable(safeIndex.toFloat()) }
    LaunchedEffect(safeIndex, isDragging) {
        if (!isDragging) {
            animIndex.animateTo(safeIndex.toFloat(), IosMotion.fluidPressSpring(reducedMotion))
        }
    }
    val lensActive = isDragging || (!reducedMotion && animIndex.isRunning)
    val stretchT = if (reducedMotion) 0f else {
        (abs(safeIndex.toFloat() - animIndex.value) + velocityStretch).coerceIn(0f, 1.35f)
    }
    val lensScaleX by animateFloatAsState(
        targetValue = if (lensActive && !reducedMotion) 1.08f else 1f,
        animationSpec = IosMotion.fluidPressSpring(reducedMotion),
        label = "LiquidTabsScaleX",
    )
    val lensScaleY by animateFloatAsState(
        targetValue = if (lensActive && !reducedMotion) 1.04f else 1f,
        animationSpec = IosMotion.fluidPressSpring(reducedMotion),
        label = "LiquidTabsScaleY",
    )

    val insetPx = with(density) { 3.dp.toPx() }
    val innerWidthPx = (trackWidthPx - insetPx * 2f).coerceAtLeast(1f)
    val slotWidthPx = innerWidthPx / items.size
    val troughBg = if (colors.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .onSizeChanged { if (it.width > 0) trackWidthPx = it.width }
            .clip(IosShapes.Pill)
            .pointerInput(items.size, slotWidthPx, safeIndex) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        isDragging = true
                        velocityStretch = 0f
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        velocityStretch = (velocityStretch * 0.6f + (abs(dragAmount) / slotWidthPx) * 1.4f).coerceIn(0f, 0.45f)
                        val next = (animIndex.value + dragAmount / slotWidthPx).coerceIn(0f, items.lastIndex.toFloat())
                        scope.launch { animIndex.snapTo(next) }
                    },
                    onDragEnd = {
                        isDragging = false
                        velocityStretch = 0f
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
                        velocityStretch = 0f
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
                .liquidGlassSurface(
                    shape = IosShapes.Pill,
                    style = LiquidSurfaceStyle.Clear,
                    tintColor = if (colors.isDark) Color.White else Color.White,
                    tintAlpha = when {
                        lensActive -> if (colors.isDark) 0.08f else 0.22f
                        colors.isDark -> 0.14f
                        else -> 0.82f
                    },
                    backdrop = combinedLensBackdrop,
                    blurDp = if (lensActive) 0.dp else 4.dp,
                    refractionHeightDp = 12.dp,
                    refractionAmountDp = 24.dp,
                    chromaticAberration = true,
                    elevatedShadow = false,
                    layerBlock = {
                        scaleX = lensScaleX + 0.06f * stretchT
                        scaleY = lensScaleY - 0.03f * stretchT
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
    val resolvedBackdrop = currentLiquidBackdrop(backdrop)
    val trackBackdrop = rememberLayerBackdrop()
    val combinedThumbBackdrop = rememberCombinedBackdrop(resolvedBackdrop, trackBackdrop)

    var trackWidthPx by remember { mutableIntStateOf(1) }
    var isPressed by remember { mutableStateOf(false) }
    var lastHapticValue by remember { mutableFloatStateOf(value) }
    val pressProgress by animateFloatAsState(
        targetValue = if (isPressed && enabled) 1f else 0f,
        animationSpec = IosMotion.fluidPressSpring(reducedMotion),
        label = "LiquidSliderPress",
    )
    val thumbScale = if (reducedMotion) 1f else 1f + 0.24f * pressProgress

    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val thumbWidthDp = 30.dp
    val thumbHeightDp = 22.dp
    val thumbWidthPx = with(density) { thumbWidthDp.toPx() }
    val maxTravel = (trackWidthPx - thumbWidthPx).coerceAtLeast(1f)
    val inactiveTrack = if (colors.isDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.12f)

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
                        style = TextStyle(color = resolvedLabel.copy(alpha = 0.72f), fontSize = 12.sp),
                    )
                }
                if (!valueLabel.isNullOrEmpty()) {
                    BasicText(
                        text = valueLabel,
                        style = TextStyle(
                            color = resolvedLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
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
                    .liquidGlassSurface(
                        shape = IosShapes.Pill,
                        style = if (isPressed) LiquidSurfaceStyle.Clear else LiquidSurfaceStyle.Tinted,
                        tintColor = Color.White,
                        tintAlpha = if (isPressed) 0.14f else 0.88f,
                        backdrop = combinedThumbBackdrop,
                        blurDp = if (isPressed) 0.dp else 4.dp,
                        refractionHeightDp = 8.dp,
                        refractionAmountDp = 18.dp,
                        chromaticAberration = isPressed,
                        pressProgress = pressProgress,
                        layerBlock = {
                            scaleX = thumbScale
                            scaleY = thumbScale
                        },
                    ),
            )
        }
    }
}

@Composable
fun IosLiquidToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = NotesTheme.colors.accentGold,
    contentDescription: String? = null,
    backdrop: Backdrop? = null,
) {
    val colors = NotesTheme.colors
    val density = LocalDensity.current
    val reducedMotion = NotesTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val latestOnCheckedChange by rememberUpdatedState(onCheckedChange)
    val resolvedBackdrop = currentLiquidBackdrop(backdrop)
    val trackBackdrop = rememberLayerBackdrop()
    val combinedThumbBackdrop = rememberCombinedBackdrop(resolvedBackdrop, trackBackdrop)

    val trackW = 54.dp
    val trackH = 30.dp
    val thumbW = 32.dp
    val thumbH = 24.dp
    val insetDp = 3.dp
    val travelPx = with(density) { (trackW - thumbW - insetDp * 2).toPx() }.coerceAtLeast(1f)

    var isDragging by remember { mutableStateOf(false) }
    val fractionAnim = remember { Animatable(if (checked) 1f else 0f) }
    LaunchedEffect(checked, isDragging) {
        if (!isDragging) {
            fractionAnim.animateTo(if (checked) 1f else 0f, IosMotion.fluidPressSpring(reducedMotion))
        }
    }

    val currentFraction = fractionAnim.value.coerceIn(0f, 1f)
    val trackColor by animateColorAsState(
        targetValue = if (currentFraction >= 0.5f) accentColor else {
            if (colors.isDark) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.14f)
        },
        animationSpec = IosMotion.fastColorFade(reducedMotion),
        label = "LiquidToggleTrack",
    )
    val isRefractive = isDragging || (!reducedMotion && fractionAnim.isRunning)
    val thumbScale by animateFloatAsState(
        targetValue = if (isRefractive && !reducedMotion) 1.16f else 1f,
        animationSpec = IosMotion.fluidPressSpring(reducedMotion),
        label = "LiquidToggleThumbScale",
    )

    Box(
        modifier = modifier
            .size(width = trackW, height = trackH)
            .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
            .semantics(mergeDescendants = true) {
                role = Role.Switch
                toggleableState = ToggleableState(checked)
                if (!contentDescription.isNullOrBlank()) this.contentDescription = contentDescription
                if (!enabled) disabled()
                onClick {
                    if (enabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        latestOnCheckedChange(!checked)
                        true
                    } else {
                        false
                    }
                }
            }
            .pointerInput(enabled, checked, travelPx, reducedMotion) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { isDragging = true },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        val next = (fractionAnim.value + dragAmount / travelPx).coerceIn(0f, 1f)
                        scope.launch { fractionAnim.snapTo(next) }
                    },
                    onDragEnd = {
                        isDragging = false
                        val nextChecked = fractionAnim.value >= 0.5f
                        if (nextChecked != checked) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            latestOnCheckedChange(nextChecked)
                        }
                        scope.launch {
                            fractionAnim.animateTo(
                                if (nextChecked) 1f else 0f,
                                IosMotion.fluidPressSpring(reducedMotion),
                            )
                        }
                    },
                    onDragCancel = {
                        isDragging = false
                        scope.launch {
                            fractionAnim.animateTo(
                                if (checked) 1f else 0f,
                                IosMotion.fluidPressSpring(reducedMotion),
                            )
                        }
                    },
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                latestOnCheckedChange(!checked)
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(trackBackdrop)
                .clip(IosShapes.Pill)
                .background(trackColor),
        )

        Box(
            modifier = Modifier
                .padding(horizontal = insetDp)
                .offset { IntOffset((currentFraction * travelPx).roundToInt(), 0) }
                .size(width = thumbW, height = thumbH)
                .liquidGlassSurface(
                    shape = IosShapes.Pill,
                    style = if (isRefractive) LiquidSurfaceStyle.Clear else LiquidSurfaceStyle.Frosted,
                    tintColor = Color.White,
                    tintAlpha = if (isRefractive) 0.14f else 0.94f,
                    backdrop = combinedThumbBackdrop,
                    blurDp = if (isRefractive) 0.dp else 2.dp,
                    refractionHeightDp = 8.dp,
                    refractionAmountDp = 16.dp,
                    chromaticAberration = isRefractive,
                    layerBlock = {
                        scaleX = thumbScale
                        scaleY = thumbScale
                    },
                ),
        )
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
        label = "CheckboxFill",
    )
    val borderCol = if (checked) accentColor else colors.separator
    val boxScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.94f,
        animationSpec = IosMotion.standardSpring(reducedMotion),
        label = "CheckboxScale",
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
                style = TextStyle(color = colors.labelPrimary, fontSize = 15.sp),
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
            if (clearable && value.isNotEmpty() && enabled) {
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
        } else if (!errorMessage.isNullOrBlank()) {
            BasicText(
                text = errorMessage,
                style = TextStyle(color = colors.destructiveRed, fontSize = 12.sp, fontWeight = FontWeight.Medium),
                modifier = Modifier.padding(horizontal = 4.dp),
            )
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
    rowLabel: String? = null,
    rowIcon: ImageVector? = null,
    triggerHeight: Dp = IosRowHeights.Large,
) {
    val colors = NotesTheme.colors
    val reducedMotion = NotesTheme.reducedMotion
    val density = LocalDensity.current
    val overlayHost = LocalAppOverlayHost.current
    val capturedBackdrop = currentLiquidBackdrop()

    var expanded by remember { mutableStateOf(false) }
    var triggerWidthPx by remember { mutableIntStateOf(0) }
    var anchorBounds by remember { mutableStateOf<Rect?>(null) }
    val selectedOption = options.firstOrNull { it.value == selectedValue }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = IosMotion.standardSpring(reducedMotion),
        label = "LiquidSelectChevron",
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
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coords ->
                    triggerWidthPx = coords.size.width
                    anchorBounds = coords.boundsInRoot()
                },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(triggerHeight)
                    .liquidGlassSurface(
                        shape = IosShapes.Control,
                        style = LiquidSurfaceStyle.Clear,
                        backdrop = capturedBackdrop,
                        blurDp = 3.dp,
                        refractionHeightDp = 10.dp,
                        refractionAmountDp = 20.dp,
                    )
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (!rowLabel.isNullOrBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                            style = TextStyle(color = colors.labelPrimary, fontSize = 15.sp),
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BasicText(
                            text = selectedOption?.label ?: placeholder,
                            style = TextStyle(color = colors.labelSecondary, fontSize = 15.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Image(
                            imageVector = NotesIcons.ChevronDown,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.labelSecondary),
                            modifier = Modifier
                                .size(14.dp)
                                .rotate(chevronRotation),
                        )
                    }
                } else {
                    BasicText(
                        text = selectedOption?.label ?: placeholder,
                        style = TextStyle(
                            color = if (selectedOption != null) colors.labelPrimary else colors.labelSecondary,
                            fontSize = 15.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Image(
                        imageVector = NotesIcons.ChevronDown,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.labelSecondary),
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(chevronRotation),
                    )
                }
            }
        }

        if (expanded && overlayHost != null) {
            val popupKey = remember { Any() }
            val openAnim = remember { Animatable(0f) }
            LaunchedEffect(expanded) {
                openAnim.animateTo(1f, IosMotion.overlayEnterSpec(reducedMotion))
            }
            val latestOverlay by rememberUpdatedState<@Composable () -> Unit> {
                BackHandler { expanded = false }
                val t = openAnim.value.coerceIn(0f, 1f)
                val popupWidthDp = with(density) { triggerWidthPx.coerceAtLeast(180).toDp() }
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
                    val anchor = anchorBounds
                    val gapPx = with(density) { 8.dp.roundToPx() }
                    val x = (anchor?.left?.roundToInt() ?: 16).coerceIn(16, (maxW - triggerWidthPx - 16).coerceAtLeast(16))
                    val y = ((anchor?.bottom?.roundToInt() ?: (maxH / 2)) + gapPx).coerceIn(16, (maxH - 220).coerceAtLeast(16))

                    IosSurfaceCard(
                        modifier = Modifier
                            .offset { IntOffset(x, y) }
                            .width(popupWidthDp)
                            .heightIn(max = 240.dp)
                            .graphicsLayer {
                                val s = if (reducedMotion) 1f else 0.92f + 0.08f * t
                                scaleX = s
                                scaleY = s
                                alpha = t
                                transformOrigin = TransformOrigin(0.5f, 0f)
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {},
                            ),
                        shape = IosShapes.Card,
                        style = LiquidSurfaceStyle.Clear,
                        backgroundColor = if (colors.isDark) Color(0xFF141418) else Color.White,
                        blurDp = 4.5.dp,
                        tintAlpha = if (colors.isDark) 0.14f else 0.24f,
                        contrast = 1.04f,
                        forceDirectionalHighlight = true,
                        refractionHeightDp = 16.dp,
                        refractionAmountDp = 32.dp,
                        backdrop = capturedBackdrop,
                    ) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 4.dp),
                        ) {
                            options.forEachIndexed { index, option ->
                                val isChosen = option.value == selectedValue
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 44.dp)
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
                                if (index < options.lastIndex) {
                                    IosHairlineDivider(startInset = 14.dp)
                                }
                            }
                        }
                    }
                }
            }
            DisposableEffect(overlayHost, popupKey) {
                overlayHost.show(popupKey) { latestOverlay.invoke() }
                onDispose { overlayHost.dismiss(popupKey) }
            }
        }
    }
}

enum class IosDropdownMode { Neck, Center, Anchored }

@Composable
fun IosContextMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: IntOffset = IntOffset(0, 12),
    alignment: Alignment = Alignment.TopEnd,
    anchorBounds: Rect? = null,
    mode: IosDropdownMode = if (alignment == Alignment.Center) IosDropdownMode.Center else IosDropdownMode.Neck,
    content: @Composable ColumnScope.() -> Unit,
) {
    val overlayHost = LocalAppOverlayHost.current
    val capturedBackdrop = currentLiquidBackdrop()
    val colors = NotesTheme.colors
    val reducedMotion = NotesTheme.reducedMotion
    val scope = rememberCoroutineScope()
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestContent by rememberUpdatedState(content)
    val density = LocalDensity.current

    if (overlayHost != null) {
        val menuKey = remember { Any() }
        val openAnim = remember { Animatable(0f) }
        var isMounted by remember { mutableStateOf(false) }
        var isClosing by remember { mutableStateOf(false) }

        LaunchedEffect(expanded, reducedMotion) {
            if (expanded) {
                isClosing = false
                isMounted = true
                openAnim.animateTo(1f, IosMotion.overlayEnterSpec(reducedMotion))
            } else if (isMounted) {
                isClosing = true
                openAnim.animateTo(0f, IosMotion.overlayExitSpec(reducedMotion))
                isMounted = false
                isClosing = false
            }
        }

        fun requestDismiss() {
            if (isClosing) return
            isClosing = true
            scope.launch {
                openAnim.animateTo(0f, IosMotion.overlayExitSpec(reducedMotion))
                latestDismiss()
            }
        }

        if (!isMounted) return

        val latestOverlay by rememberUpdatedState<@Composable () -> Unit> {
            BackHandler(enabled = !isClosing, onBack = ::requestDismiss)
            val rawT = openAnim.value
            val clampedT = rawT.coerceIn(0f, 1f)
            val isCentered = mode == IosDropdownMode.Center || alignment == Alignment.Center || anchorBounds == null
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
                val gapPx = with(density) { 10.dp.roundToPx() }
                var menuSize by remember { mutableStateOf(IntSize.Zero) }
                val ready = isCentered || menuSize != IntSize.Zero
                val anchor = anchorBounds

                val spaceBelow = if (anchor != null) maxH - anchor.bottom.roundToInt() - edgePad - gapPx - offset.y else maxH
                val spaceAbove = if (anchor != null) anchor.top.roundToInt() - edgePad - gapPx else 0
                val openAbove = !isCentered && anchor != null && menuSize != IntSize.Zero &&
                    menuSize.height > spaceBelow && spaceAbove > spaceBelow
                val isAnchoredRow = mode == IosDropdownMode.Anchored
                val isTrailing = !isAnchoredRow && anchor != null && anchor.center.x > maxW * 0.5f

                val placedOffset = if (!isCentered && anchor != null && menuSize != IntSize.Zero) {
                    val maxX = (maxW - menuSize.width - edgePad).coerceAtLeast(edgePad)
                    val x = if (isAnchoredRow) {
                        (anchor.left.roundToInt() + offset.x).coerceIn(edgePad, maxX)
                    } else {
                        val desiredRight = if (isTrailing) maxW - edgePad else anchor.right.roundToInt() + offset.x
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

                val scale = if (reducedMotion) 1f else 0.90f + 0.10f * rawT
                val originX = when {
                    isCentered -> 0.5f
                    isTrailing -> 0.88f
                    else -> 0.12f
                }
                val originY = when {
                    isCentered -> 0.5f
                    openAbove -> 1f
                    else -> 0f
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
                            scaleX = scale
                            scaleY = scale
                            alpha = if (!ready) 0f else clampedT
                            transformOrigin = TransformOrigin(originX, originY)
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                    shape = IosShapes.Menu,
                    style = LiquidSurfaceStyle.Clear,
                    backgroundColor = if (colors.isDark) Color(0xFF141418) else Color.White,
                    blurDp = 4.5.dp,
                    tintAlpha = if (colors.isDark) 0.14f else 0.24f,
                    contrast = 1.04f,
                    forceDirectionalHighlight = true,
                    backdrop = capturedBackdrop,
                    provideNestedGlass = true,
                    refractionHeightDp = 18.dp,
                    refractionAmountDp = 36.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 6.dp),
                        content = latestContent,
                    )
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
            style = LiquidSurfaceStyle.Clear,
            backgroundColor = if (colors.isDark) Color(0xFF141418) else Color.White,
            blurDp = 4.5.dp,
            tintAlpha = if (colors.isDark) 0.14f else 0.24f,
            forceDirectionalHighlight = true,
            backdrop = emptyBackdrop(),
            provideNestedGlass = true,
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
    val reducedMotion = NotesTheme.reducedMotion
    val revealAnim = remember { Animatable(if (reducedMotion || staggerIndex < 0) 1f else 0f) }
    LaunchedEffect(staggerIndex, reducedMotion) {
        if (!reducedMotion && staggerIndex >= 0) {
            delay((staggerIndex.coerceAtMost(8) * 24).toLong())
            revealAnim.animateTo(1f, IosMotion.standardSpring(false))
        } else {
            revealAnim.snapTo(1f)
        }
    }
    val t = revealAnim.value.coerceIn(0f, 1f)
    val rowAlpha = (if (enabled) 1f else 0.45f) * t

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .padding(horizontal = 4.dp)
            .graphicsLayer {
                alpha = rowAlpha
                if (!reducedMotion && staggerIndex >= 0) {
                    translationY = (1f - t) * 10f
                    val s = 0.96f + 0.04f * t
                    scaleX = s
                    scaleY = s
                }
            }
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            label()
        }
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

class IosToastController(private val maxVisible: Int = 3) {
    private val _messages = mutableStateListOf<IosToastMessage>()
    val current: IosToastMessage? get() = _messages.lastOrNull()
    val items: List<IosToastMessage> get() = _messages.toList()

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
            slideInVertically(IosMotion.standardSpring(reducedMotion)) { if (fromTop) -it else it / 2 } +
            scaleIn(IosMotion.overlayEnterSpec(reducedMotion), initialScale = 0.92f),
        exit = fadeOut(IosMotion.fastExit(reducedMotion)) +
            slideOutVertically(IosMotion.fastExit(reducedMotion)) { if (fromTop) -it else it / 2 } +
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
        val stackDepth = (controller.items.size - 1).coerceIn(0, 2)

        Box(contentAlignment = Alignment.TopCenter) {
            // Render stacked backing cards peeking behind the active toast (from oldest to newest).
            for (depth in stackDepth downTo 1) {
                val peekDp = (depth * if (fromTop) 7 else -7).dp
                val backScale = (1f - depth * 0.055f).coerceAtLeast(0.84f)
                val backAlpha = (1f - depth * 0.28f).coerceAtLeast(0.25f)
                Box(
                    modifier = Modifier
                        .offset(y = peekDp)
                        .width(240.dp)
                        .height(34.dp)
                        .graphicsLayer {
                            scaleX = backScale
                            scaleY = backScale
                            alpha = backAlpha
                        }
                        .clip(paneShape)
                        .background(
                            (if (colors.isDark) Color(0xFF1A1A1E) else Color.White).copy(
                                alpha = if (colors.isDark) 0.56f else 0.78f,
                            ),
                        )
                        .border(0.65.dp, colors.separator.copy(alpha = 0.35f), paneShape),
                )
            }

            IosSurfaceCard(
                modifier = Modifier
                    .wrapContentWidth()
                    .widthIn(max = 320.dp)
                    .graphicsLayer {
                        translationX = swipeOffset.value
                        alpha = swipeAlpha
                        val s = 0.94f + 0.06f * swipeAlpha
                        scaleX = s
                        scaleY = s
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
                style = LiquidSurfaceStyle.Frosted,
                blurDp = 10.5.dp,
                tintAlpha = if (colors.isDark) 0.52f else 0.76f,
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
}

data class IosSearchLayerOption(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val isDefault: Boolean = false,
    val onClick: () -> Unit,
)

@Composable
fun IosSearchBottomBar(
    isSearchActive: Boolean,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    layers: List<IosSearchLayerOption> = emptyList(),
    backdrop: Backdrop? = null,
    searchContent: @Composable RowScope.() -> Unit,
    actionIcon: @Composable () -> Unit,
) {
    val colors = NotesTheme.colors
    val reducedMotion = NotesTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val resolvedBackdrop = currentLiquidBackdrop(backdrop)
    val visibleLayers = remember(layers) { layers.take(4) }

    val searchHighlight = remember { InteractiveHighlightState() }
    val searchSwell by animateFloatAsState(
        targetValue = if (isSearchActive && !reducedMotion) 1.015f else 1f,
        animationSpec = IosMotion.fluidPressSpring(reducedMotion),
        label = "SearchActiveSwell",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .height(IosRowHeights.Large),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .trackInteractiveHighlight(searchHighlight, enabled = !reducedMotion)
                .liquidGlassSurface(
                    shape = IosShapes.Pill,
                    style = LiquidSurfaceStyle.Clear,
                    backdrop = resolvedBackdrop,
                    blurDp = 2.5.dp,
                    refractionHeightDp = 18.dp,
                    refractionAmountDp = 38.dp,
                    pressProgress = if (isSearchActive) 0.35f else 0f,
                    layerBlock = {
                        scaleX = searchSwell
                        scaleY = searchSwell
                    },
                    onDrawSurface = {
                        if (!reducedMotion && isSearchActive) {
                            drawInteractiveHighlight(searchHighlight, 0.55f, colors.isDark)
                        }
                    },
                ),
            verticalAlignment = Alignment.CenterVertically,
            content = searchContent,
        )

        val showFilterCapsule = isSearchActive && visibleLayers.isNotEmpty()
        AnimatedContent(
            targetState = when {
                showFilterCapsule -> 1
                !isSearchActive -> 0
                else -> -1
            },
            transitionSpec = {
                val enter = fadeIn(IosMotion.fastFade(reducedMotion)) +
                    scaleIn(IosMotion.fluidPressSpring(reducedMotion), initialScale = 0.88f)
                val exit = fadeOut(IosMotion.fastExit(reducedMotion)) +
                    scaleOut(IosMotion.fastExit(reducedMotion), targetScale = 0.88f)
                (enter togetherWith exit).using(SizeTransform(clip = false))
            },
            contentAlignment = Alignment.CenterEnd,
            label = "SearchBarTrailingSlot",
        ) { trailingMode ->
            when (trailingMode) {
                1 -> {
                    Row(
                        modifier = Modifier
                            .height(IosRowHeights.Large)
                            .liquidGlassSurface(
                                shape = IosShapes.Pill,
                                style = LiquidSurfaceStyle.Clear,
                                backdrop = resolvedBackdrop,
                                blurDp = 2.5.dp,
                                refractionHeightDp = 16.dp,
                                refractionAmountDp = 32.dp,
                            )
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        visibleLayers.forEach { layer ->
                            val pillFill = when {
                                !layer.selected -> Color.Transparent
                                layer.isDefault -> if (colors.isDark) {
                                    Color.White.copy(alpha = 0.12f)
                                } else {
                                    Color.Black.copy(alpha = 0.08f)
                                }
                                else -> colors.accentGold.copy(alpha = if (colors.isDark) 0.22f else 0.16f)
                            }
                            val iconTint = when {
                                !layer.selected -> colors.labelSecondary
                                layer.isDefault -> colors.labelPrimary
                                else -> colors.accentGold
                            }
                            Box(
                                modifier = Modifier
                                    .size(width = 42.dp, height = IosRowHeights.Large)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                    ) {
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
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(pillFill),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Image(
                                        imageVector = layer.icon,
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(iconTint),
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                0 -> {
                    IosPillButton(
                        onClick = onActionClick,
                        modifier = Modifier.size(IosRowHeights.Large),
                        shape = CircleShape,
                        backdrop = resolvedBackdrop,
                    ) {
                        actionIcon()
                    }
                }
                else -> Unit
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
    threshold: Float = 0.78f,
    backdrop: Backdrop? = null,
    thumbContent: @Composable BoxScope.() -> Unit,
) {
    val colors = NotesTheme.colors
    val density = LocalDensity.current
    val reducedMotion = NotesTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val latestConfirm by rememberUpdatedState(onConfirmed)
    val resolvedBackdrop = currentLiquidBackdrop(backdrop)
    val trackBackdrop = rememberLayerBackdrop()
    val combinedThumbBackdrop = rememberCombinedBackdrop(resolvedBackdrop, trackBackdrop)

    var trackWidthPx by remember { mutableIntStateOf(1) }
    var isDragging by remember { mutableStateOf(false) }
    val thumbSizeDp = IosRowHeights.Medium
    val thumbSizePx = with(density) { thumbSizeDp.toPx() }
    val paddingPx = with(density) { 4.dp.toPx() }
    val maxDragPx = (trackWidthPx - thumbSizePx - paddingPx * 2f).coerceAtLeast(1f)
    val offsetX = remember { Animatable(0f) }
    val wallSquash = remember { Animatable(0f) }
    val dragProgress = (offsetX.value / maxDragPx).coerceIn(0f, 1f)
    val clampedThreshold = threshold.coerceIn(0.5f, 1f)
    val shimmerTransition = rememberInfiniteTransition(label = "SwipeConfirmShimmer")
    val shimmerProgress by shimmerTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "SwipeShimmerOffset",
    )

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
            .liquidGlassSurface(
                shape = IosShapes.Pill,
                style = LiquidSurfaceStyle.Tinted,
                tintColor = accentColor,
                tintAlpha = if (colors.isDark) 0.24f else 0.16f,
                backdrop = resolvedBackdrop,
                refractionHeightDp = 12.dp,
                refractionAmountDp = 22.dp,
                exportedBackdrop = trackBackdrop,
                layerBlock = {
                    if (!reducedMotion && wallSquash.value > 0.01f) {
                        scaleX = 1f - 0.025f * wallSquash.value
                        translationX = -4f * wallSquash.value
                    }
                },
                onDrawSurface = {
                    if (!reducedMotion && !isDragging && size.width > 1f) {
                        val bandX = size.width * shimmerProgress
                        val bandHalf = size.width * 0.22f
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = if (colors.isDark) 0.14f else 0.26f),
                                    Color.Transparent,
                                ),
                                startX = bandX - bandHalf,
                                endX = bandX + bandHalf,
                            ),
                            blendMode = BlendMode.Plus,
                        )
                    }
                },
            )
            .padding(4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        BasicText(
            text = label,
            style = TextStyle(
                color = accentColor,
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
                .liquidGlassSurface(
                    shape = CircleShape,
                    style = if (isDragging) LiquidSurfaceStyle.Clear else LiquidSurfaceStyle.Frosted,
                    tintColor = if (isDragging) accentColor else Color.White,
                    tintAlpha = if (isDragging) 0.16f else if (colors.isDark) 0.88f else 0.94f,
                    backdrop = combinedThumbBackdrop,
                    blurDp = if (isDragging) 0.dp else 4.dp,
                    refractionHeightDp = 8.dp,
                    refractionAmountDp = 18.dp,
                    chromaticAberration = isDragging,
                )
                .pointerInput(maxDragPx, clampedThreshold, reducedMotion) {
                    detectHorizontalDragGestures(
                        onDragStart = { isDragging = true },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val raw = offsetX.value + dragAmount
                            val next = raw.coerceIn(0f, maxDragPx)
                            val negPull = if (raw < 0f && !reducedMotion) ((-raw) / 40f).coerceIn(0f, 1f) else 0f
                            scope.launch {
                                offsetX.snapTo(next)
                                wallSquash.snapTo(negPull)
                            }
                        },
                        onDragEnd = {
                            isDragging = false
                            if (offsetX.value >= maxDragPx * clampedThreshold) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                latestConfirm()
                            }
                            scope.launch {
                                launch { offsetX.animateTo(0f, IosMotion.standardSpring(reducedMotion)) }
                                launch { wallSquash.animateTo(0f, IosMotion.fluidPressSpring(reducedMotion)) }
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            scope.launch {
                                launch { offsetX.animateTo(0f, IosMotion.standardSpring(reducedMotion)) }
                                launch { wallSquash.animateTo(0f, IosMotion.fluidPressSpring(reducedMotion)) }
                            }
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
