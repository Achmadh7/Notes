package com.notedpad.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.notedpad.app.ui.theme.NotesIcons
import com.notedpad.app.ui.theme.UiUiMetrics
import com.notedpad.app.ui.theme.UiUiMotion
import com.notedpad.app.ui.theme.UiUiShapes
import com.notedpad.app.ui.theme.UiUiTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
internal fun TintedIcon(
    icon: ImageVector,
    contentDescription: String?,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Image(
        imageVector = icon,
        contentDescription = contentDescription,
        colorFilter = ColorFilter.tint(tint),
        modifier = modifier,
    )
}

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalAppSharedTransition = staticCompositionLocalOf<SharedTransitionScope?> { null }
val LocalAppAnimatedVisibility = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.appSharedBounds(
    key: String,
    remeasure: Boolean = true,
    animatedVisibilityScope: AnimatedVisibilityScope? = LocalAppAnimatedVisibility.current,
): Modifier {
    if (UiUiTheme.reducedMotion) return this
    val sharedScope = LocalAppSharedTransition.current ?: return this
    val visScope = animatedVisibilityScope ?: return this
    return with(sharedScope) {
        val state = rememberSharedContentState(key = key)
        val boundsTransform = UiUiMotion.morphBoundsTransform(false)
        val resizeMode = if (remeasure) {
            SharedTransitionScope.ResizeMode.RemeasureToBounds
        } else {
            SharedTransitionScope.ResizeMode.scaleToBounds(
                contentScale = ContentScale.FillWidth,
                alignment = Alignment.Center,
            )
        }
        this@appSharedBounds.sharedBounds(
            sharedContentState = state,
            animatedVisibilityScope = visScope,
            boundsTransform = boundsTransform,
            resizeMode = resizeMode,
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.appAboveSharedMorph(
    animatedVisibilityScope: AnimatedVisibilityScope? = LocalAppAnimatedVisibility.current,
): Modifier {
    if (UiUiTheme.reducedMotion) return this
    val sharedScope = LocalAppSharedTransition.current ?: return this
    val visScope = animatedVisibilityScope ?: return this
    val enterFade = tween<Float>(durationMillis = 190, easing = UiUiMotion.EaseOut)
    val exitFade = tween<Float>(durationMillis = 200, easing = UiUiMotion.EaseOut)
    return with(sharedScope) {
        with(visScope) {
            this@appAboveSharedMorph
                .renderInSharedTransitionScopeOverlay(
                    renderInOverlay = { isTransitionActive && visScope.transition.isRunning },
                    zIndexInOverlay = 1f,
                )
                .animateEnterExit(enter = fadeIn(enterFade), exit = fadeOut(exitFade))
        }
    }
}

@Composable
fun UiUiSelectionCircle(
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    checkColor: Color = UiUiTheme.colors.onPrimary,
    idleFill: Color = Color.Transparent,
    idleBorder: Color? = null,
) {
    val colors = UiUiTheme.colors
    val reducedMotion = UiUiTheme.reducedMotion
    val fill by animateColorAsState(
        targetValue = if (selected) colors.primary else idleFill,
        animationSpec = UiUiMotion.fastColorFade(reducedMotion),
        label = "uiUiSelectionFill",
    )
    val border by animateColorAsState(
        targetValue = if (selected) colors.primary else (idleBorder ?: colors.labelTertiary),
        animationSpec = UiUiMotion.fastColorFade(reducedMotion),
        label = "uiUiSelectionBorder",
    )
    val checkProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = UiUiMotion.snappy(reducedMotion),
        label = "uiUiSelectionCheck",
    )
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(fill, CircleShape)
            .border(1.5.dp, border, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (checkProgress > 0.02f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p1 = Offset(this.size.width * 0.27f, this.size.height * 0.52f)
                val p2 = Offset(this.size.width * 0.44f, this.size.height * 0.68f)
                val p3 = Offset(this.size.width * 0.74f, this.size.height * 0.34f)
                val firstLeg = (checkProgress * 2f).coerceIn(0f, 1f)
                val secondLeg = ((checkProgress - 0.5f) * 2f).coerceIn(0f, 1f)
                val strokeW = 2.dp.toPx()
                drawLine(
                    color = checkColor,
                    start = p1,
                    end = Offset(lerp(p1.x, p2.x, firstLeg), lerp(p1.y, p2.y, firstLeg)),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round,
                )
                if (secondLeg > 0f) {
                    drawLine(
                        color = checkColor,
                        start = p2,
                        end = Offset(lerp(p2.x, p3.x, secondLeg), lerp(p2.y, p3.y, secondLeg)),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
fun UiUiPlainPanel(
    modifier: Modifier = Modifier,
    shape: Shape = UiUiShapes.Sheet,
    backgroundColor: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = UiUiTheme.colors
    val fill = backgroundColor ?: colors.groupedCardElevated.copy(alpha = if (colors.isDark) 0.96f else 0.98f)
    Box(
        modifier = modifier
            .clip(shape)
            .background(fill)
            .border(0.75.dp, colors.separator.copy(alpha = 0.50f), shape),
        content = content,
    )
}

/**
 * Interactive capsule/pill button with zero-recomposition `Animatable` scale read inside `layerBlock`.
 */
@Composable
fun UiUiButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = UiUiShapes.Pill,
    containerColor: Color? = null,
    style: UiUiGlassStyle = if (containerColor != null) UiUiGlassStyle.Tinted else UiUiGlassStyle.Clear,
    hapticOnPress: Boolean = true,
    backdrop: Backdrop? = LocalUiUiBackdrop.current,
    content: @Composable BoxScope.() -> Unit,
) {
    val reducedMotion = UiUiTheme.reducedMotion
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressAnim = remember { Animatable(0f) }

    LaunchedEffect(interactionSource, enabled, reducedMotion) {
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> if (enabled && !reducedMotion) {
                    pressAnim.animateTo(1f, UiUiMotion.flexSpring(false))
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    pressAnim.animateTo(0f, UiUiMotion.flexSpring(reducedMotion))
                }
            }
        }
    }

    val expansionPx = with(density) { 10.dp.toPx() }
    val targetStyle = if (containerColor != null && style == UiUiGlassStyle.Clear) UiUiGlassStyle.Tinted else style

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
            .uiUiGlassSurface(
                backdrop = backdrop,
                style = targetStyle,
                shape = { shape },
                accentColor = containerColor,
                layerBlock = {
                    val p = pressAnim.value
                    if (p > 0.001f && size.width > 1f) {
                        val maxScale = ((size.width + expansionPx) / size.width).coerceAtMost(1.09f)
                        val scale = lerp(1f, maxScale, p)
                        scaleX = scale
                        scaleY = scale
                    }
                },
            )
            .alpha(if (enabled) 1f else 0.45f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    if (hapticOnPress) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

private val LocalUiUiGroupPressCallback = staticCompositionLocalOf<((Boolean) -> Unit)?> { null }

@Composable
fun UiUiButtonGroup(
    modifier: Modifier = Modifier,
    height: Dp = UiUiMetrics.RowMedium,
    shape: Shape = UiUiShapes.Pill,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(2.dp),
    horizontalPadding: Dp = 6.dp,
    tintColor: Color? = null,
    contentDescription: String? = null,
    backdrop: Backdrop? = LocalUiUiBackdrop.current,
    content: @Composable RowScope.() -> Unit,
) {
    val reducedMotion = UiUiTheme.reducedMotion
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    var pressedCount by remember { mutableIntStateOf(0) }
    val groupFlexAnim = remember { Animatable(0f) }
    val onItemPressChanged: (Boolean) -> Unit = remember(scope, reducedMotion) {
        { isPressed ->
            val next = (pressedCount + if (isPressed) 1 else -1).coerceAtLeast(0)
            pressedCount = next
            scope.launch {
                groupFlexAnim.animateTo(
                    if (next > 0 && !reducedMotion) 1f else 0f,
                    UiUiMotion.flexSpring(reducedMotion),
                )
            }
        }
    }

    val expandPx = with(density) { 8.dp.toPx() }

    Box(
        modifier = modifier
            .height(height)
            .let { mod ->
                if (contentDescription != null) mod.semantics { this.contentDescription = contentDescription } else mod
            }
            .uiUiGlassSurface(
                backdrop = backdrop,
                style = UiUiGlassStyle.Regular,
                shape = { shape },
                accentColor = tintColor,
                layerBlock = {
                    val p = groupFlexAnim.value
                    if (p > 0.001f && size.width > 1f) {
                        val maxScale = ((size.width + expandPx) / size.width).coerceAtMost(1.05f)
                        val s = lerp(1f, maxScale, p)
                        scaleX = s
                        scaleY = s
                    }
                },
            ),
        propagateMinConstraints = true,
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalUiUiGroupPressCallback provides onItemPressChanged) {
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
fun UiUiButtonGroupItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    shape: Shape = UiUiShapes.Pill,
    selectedTint: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = UiUiTheme.colors
    val reducedMotion = UiUiTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val notifyGroupPress = LocalUiUiGroupPressCallback.current
    val interactionSource = remember { MutableInteractionSource() }
    val itemScaleAnim = remember { Animatable(1f) }
    var isPressed by remember { mutableStateOf(false) }

    LaunchedEffect(interactionSource, enabled, reducedMotion) {
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> if (enabled) {
                    isPressed = true
                    notifyGroupPress?.invoke(true)
                    if (!reducedMotion) itemScaleAnim.animateTo(0.94f, UiUiMotion.flexSpring(false))
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    if (isPressed) {
                        isPressed = false
                        notifyGroupPress?.invoke(false)
                    }
                    itemScaleAnim.animateTo(1f, UiUiMotion.flexSpring(reducedMotion))
                }
            }
        }
    }

    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            if (isPressed) {
                isPressed = false
                notifyGroupPress?.invoke(false)
            }
        }
    }

    val itemBg by animateColorAsState(
        targetValue = when {
            selected -> (selectedTint ?: colors.primary).copy(alpha = if (colors.isDark) 0.24f else 0.16f)
            isPressed && enabled -> colors.systemFill
            else -> Color.Transparent
        },
        animationSpec = UiUiMotion.fastColorFade(reducedMotion),
        label = "uiUiItemSelectedBg",
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .defaultMinSize(minWidth = 44.dp)
            .graphicsLayer {
                val s = itemScaleAnim.value
                scaleX = s
                scaleY = s
            }
            .clip(shape)
            .background(itemBg, shape)
            .alpha(if (enabled) 1f else 0.4f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun UiUiButtonGroupSeparator(
    modifier: Modifier = Modifier,
    height: Dp = 20.dp,
) {
    Box(
        modifier = modifier
            .width(1.dp)
            .height(height)
            .background(UiUiTheme.colors.separator.copy(alpha = 0.7f)),
    )
}

/** `UiUi` `SegmentedControl` with continuous pointer tracking and `LiquidLensView` lifted thumb. */
@Composable
fun <T> UiUiSegmentedControl(
    items: List<T>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    labelOf: (T) -> String,
    modifier: Modifier = Modifier,
    height: Dp = UiUiMetrics.RowMedium,
    backdrop: Backdrop? = LocalUiUiBackdrop.current,
    iconOf: ((T) -> ImageVector?)? = null,
) {
    if (items.isEmpty()) return
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    val reducedMotion = UiUiTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)

    val trackBackdrop = rememberLayerBackdrop()
    val baseBackdrop = backdrop ?: rememberUiUiAmbientBackdrop(colors)
    val thumbBackdrop = rememberCombinedBackdrop(baseBackdrop, trackBackdrop)

    var dragIndexFloat by remember { mutableFloatStateOf(safeIndex.toFloat()) }
    var isDragging by remember { mutableStateOf(false) }

    val animatedIndex by animateFloatAsState(
        targetValue = if (isDragging) dragIndexFloat else safeIndex.toFloat(),
        animationSpec = if (isDragging || reducedMotion) UiUiMotion.fastFade(true) else UiUiMotion.liquidLensSpring(false),
        label = "uiUiSegPos",
    )
    val liftProgress by animateFloatAsState(
        targetValue = if (isDragging && !reducedMotion) 1f else 0f,
        animationSpec = UiUiMotion.liquidLensSpring(reducedMotion),
        label = "uiUiSegLift",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(UiUiShapes.Pill)
            .pointerInput(items.size) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        val segW = (size.width.toFloat() / items.size).coerceAtLeast(1f)
                        dragIndexFloat = (offset.x / segW - 0.5f).coerceIn(0f, items.lastIndex.toFloat())
                    },
                    onDragEnd = {
                        val target = dragIndexFloat.roundToInt().coerceIn(0, items.lastIndex)
                        isDragging = false
                        if (target != safeIndex) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(target)
                        }
                    },
                    onDragCancel = { isDragging = false },
                    onHorizontalDrag = { _, dragAmount ->
                        val segW = (size.width.toFloat() / items.size).coerceAtLeast(1f)
                        dragIndexFloat = (dragIndexFloat + dragAmount / segW).coerceIn(0f, items.lastIndex.toFloat())
                    },
                )
            },
    ) {
        val paddingPx = 3.dp
        val tabWidth = ((maxWidth - paddingPx * 2) / items.size).coerceAtLeast(1.dp)

        // Layer 1: Track-only backdrop (no text underneath lens -> eliminates rainbow/double-text ghosting)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(trackBackdrop)
                .clip(UiUiShapes.Pill)
                .background(colors.tertiaryFill, UiUiShapes.Pill)
                .border(0.5.dp, colors.separator.copy(alpha = 0.4f), UiUiShapes.Pill),
        )

        // Layer 2: Sliding LiquidLens capsule refracting track/backdrop cleanly
        Box(
            modifier = Modifier
                .padding(paddingPx)
                .offset(x = tabWidth * animatedIndex)
                .width(tabWidth)
                .fillMaxHeight()
                .uiUiGlassSurface(
                    backdrop = thumbBackdrop,
                    style = UiUiGlassStyle.LiquidLens,
                    shape = { UiUiShapes.Pill },
                    surfaceTintAlpha = if (colors.isDark) lerp(0.52f, 0.34f, liftProgress) else lerp(0.72f, 0.44f, liftProgress),
                    layerBlock = {
                        val s = lerp(1f, 1.05f, liftProgress)
                        scaleX = s
                        scaleY = s
                    },
                ),
        )

        // Layer 3: Single crisp label & icon row above the lens
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingPx)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == safeIndex
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) colors.labelPrimary else colors.labelSecondary,
                    animationSpec = UiUiMotion.fastColorFade(reducedMotion),
                    label = "uiUiSegText",
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(UiUiShapes.Pill)
                        .selectable(
                            selected = isSelected,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = {
                                if (index != safeIndex) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(index)
                                }
                            },
                        ),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val icon = iconOf?.invoke(item)
                    if (icon != null) {
                        TintedIcon(
                            icon = icon,
                            contentDescription = null,
                            tint = textColor,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                    }
                    BasicText(
                        text = labelOf(item),
                        style = typography.subheadline.copy(
                            color = textColor,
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

/** `UiUi` `Slider` with elongated capsule `LiquidLens` thumb. */
@Composable
fun UiUiSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
    step: Float = 0f,
    label: String? = null,
    valueLabel: String? = null,
    activeColor: Color = UiUiTheme.colors.primary,
    labelColor: Color? = null,
    enabled: Boolean = true,
    contentDescription: String? = label,
    backdrop: Backdrop? = LocalUiUiBackdrop.current,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    val reducedMotion = UiUiTheme.reducedMotion
    val latestOnChange by rememberUpdatedState(onValueChange)
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1e-4f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    val trackBackdrop = rememberLayerBackdrop()
    val baseBackdrop = backdrop ?: rememberUiUiAmbientBackdrop(colors)
    val thumbBackdrop = rememberCombinedBackdrop(baseBackdrop, trackBackdrop)

    var widthPx by remember { mutableFloatStateOf(1f) }
    var dragging by remember { mutableStateOf(false) }
    val liftAnim = remember { Animatable(0f) }

    LaunchedEffect(dragging, reducedMotion) {
        liftAnim.animateTo(
            if (dragging && !reducedMotion) 1f else 0f,
            UiUiMotion.liquidLensSpring(reducedMotion),
        )
    }

    fun mapOffsetToValue(x: Float): Float {
        val norm = (x / widthPx).coerceIn(0f, 1f)
        val raw = valueRange.start + norm * span
        return if (step > 0f) {
            val snapped = ((raw - valueRange.start) / step).roundToInt() * step + valueRange.start
            snapped.coerceIn(valueRange.start, valueRange.endInclusive)
        } else {
            raw
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f)
            .let { mod ->
                if (contentDescription != null) mod.semantics { this.contentDescription = contentDescription } else mod
            },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (label != null || valueLabel != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (label != null) {
                    BasicText(
                        text = label,
                        style = typography.subheadline.copy(color = labelColor ?: colors.labelPrimary, fontWeight = FontWeight.Medium),
                    )
                }
                if (valueLabel != null) {
                    BasicText(
                        text = valueLabel,
                        style = typography.footnote.copy(color = colors.labelSecondary),
                    )
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
                .semantics {
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        current = value.coerceIn(valueRange.start, valueRange.endInclusive),
                        range = valueRange,
                    )
                    if (enabled) {
                        setProgress { target ->
                            val clamped = target.coerceIn(valueRange.start, valueRange.endInclusive)
                            latestOnChange(clamped)
                            true
                        }
                    }
                }
                .pointerInput(enabled, valueRange, step) {
                    if (!enabled) return@pointerInput
                    detectTapGestures { pos -> latestOnChange(mapOffsetToValue(pos.x)) }
                }
                .pointerInput(enabled, valueRange, step) {
                    if (!enabled) return@pointerInput
                    detectDragGestures(
                        onDragStart = { offset ->
                            dragging = true
                            latestOnChange(mapOffsetToValue(offset.x))
                        },
                        onDragEnd = { dragging = false },
                        onDragCancel = { dragging = false },
                        onDrag = { change, _ ->
                            change.consume()
                            latestOnChange(mapOffsetToValue(change.position.x))
                        },
                    )
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            val thumbW = 34.dp
            val travel = (maxWidth - thumbW).coerceAtLeast(1.dp)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .layerBackdrop(trackBackdrop),
            ) {
                val r = size.height / 2f
                drawRoundRect(
                    color = colors.tertiaryFill,
                    cornerRadius = CornerRadius(r, r),
                )
                drawRoundRect(
                    color = activeColor,
                    size = Size(width = (size.width * fraction).coerceAtLeast(size.height), height = size.height),
                    cornerRadius = CornerRadius(r, r),
                )
            }

            Box(
                modifier = Modifier
                    .offset(x = travel * fraction)
                    .size(width = thumbW, height = 22.dp)
                    .then(
                        if (dragging) {
                            Modifier.uiUiGlassSurface(
                                backdrop = thumbBackdrop,
                                style = UiUiGlassStyle.LiquidLens,
                                shape = { UiUiShapes.Pill },
                                accentColor = Color.White,
                                surfaceTintAlpha = 0.70f,
                                layerBlock = {
                                    val p = liftAnim.value
                                    scaleX = lerp(1f, 1.24f, p)
                                    scaleY = lerp(1f, 1.14f, p)
                                },
                            )
                        } else {
                            Modifier
                                .graphicsLayer {
                                    val p = liftAnim.value
                                    scaleX = lerp(1f, 1.24f, p)
                                    scaleY = lerp(1f, 1.14f, p)
                                }
                                .clip(UiUiShapes.Pill)
                                .background(Color.White, UiUiShapes.Pill)
                                .border(0.5.dp, Color.Black.copy(alpha = 0.14f), UiUiShapes.Pill)
                        },
                    ),
            )
        }
    }
}

/**
 * Exact `ktiays/UiUi` `SwitchModernVisualElement.cpp`:
 * `63x28dp` track with elongated `37x24dp` pill knob that swells cleanly into transparent
 * `LiquidLens` glass on hold/drag using `wellSpring(0.68 / 0.40)` and `liquidLensSpring(0.25)`.
 */
@Composable
fun UiUiSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = UiUiTheme.colors.primary,
    contentDescription: String? = null,
    backdrop: Backdrop? = LocalUiUiBackdrop.current,
) {
    val colors = UiUiTheme.colors
    val reducedMotion = UiUiTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val latestOnChange by rememberUpdatedState(onCheckedChange)

    val trackBackdrop = rememberLayerBackdrop()
    val baseBackdrop = backdrop ?: rememberUiUiAmbientBackdrop(colors)
    val thumbBackdrop = rememberCombinedBackdrop(baseBackdrop, trackBackdrop)

    val wellAnim = remember { Animatable(if (checked) 1f else 0f) }
    val liftAnim = remember { Animatable(0f) }
    LaunchedEffect(checked, reducedMotion) {
        wellAnim.animateTo(
            if (checked) 1f else 0f,
            UiUiMotion.switchWellSpring(towardOn = checked, reducedMotion = reducedMotion),
        )
    }
    val trackColor by animateColorAsState(
        targetValue = if (checked) accentColor else colors.systemFill,
        animationSpec = UiUiMotion.fastColorFade(reducedMotion),
        label = "uiUiSwitchTrack",
    )
    var pressed by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableStateOf<Float?>(null) }

    LaunchedEffect(pressed, dragFraction != null, enabled, reducedMotion) {
        val target = if ((pressed || dragFraction != null) && enabled && !reducedMotion) 1f else 0f
        liftAnim.animateTo(target, UiUiMotion.liquidLensSpring(reducedMotion))
    }

    val trackW = UiUiMetrics.SwitchWidth
    val trackH = UiUiMetrics.SwitchHeight
    val knobW = UiUiMetrics.SwitchKnobRestingWidth
    val knobH = UiUiMetrics.SwitchKnobRestingHeight
    val pad = 2.dp
    val density = LocalDensity.current
    val travelPx = with(density) { (trackW - knobW - pad * 2).toPx() }

    Box(
        modifier = modifier
            .sizeIn(minWidth = trackW, minHeight = 44.dp)
            .semantics {
                if (contentDescription != null) this.contentDescription = contentDescription
                role = Role.Switch
                toggleableState = ToggleableState(checked)
                stateDescription = if (checked) "On" else "Off"
                if (enabled) {
                    onClick {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        latestOnChange(!checked)
                        true
                    }
                }
            }
            .alpha(if (enabled) 1f else 0.45f)
            .pointerInput(enabled, checked) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        latestOnChange(!checked)
                    },
                )
            }
            .pointerInput(enabled, checked) {
                if (!enabled) return@pointerInput
                val travelPx = (size.width - knobW.toPx() - pad.toPx() * 2).coerceAtLeast(1f)
                detectHorizontalDragGestures(
                    onDragStart = {
                        dragFraction = if (checked) 1f else 0f
                    },
                    onDragEnd = {
                        val finalProg = dragFraction ?: (if (checked) 1f else 0f)
                        dragFraction = null
                        val next = finalProg >= 0.5f
                        if (next != checked) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            latestOnChange(next)
                        }
                    },
                    onDragCancel = { dragFraction = null },
                    onHorizontalDrag = { _, dragAmount ->
                        val curr = dragFraction ?: (if (checked) 1f else 0f)
                        dragFraction = (curr + dragAmount / travelPx).coerceIn(0f, 1f)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(width = trackW, height = trackH),
            contentAlignment = Alignment.CenterStart,
        ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(trackBackdrop)
                .clip(UiUiShapes.Pill)
                .background(trackColor, UiUiShapes.Pill)
                .border(0.5.dp, colors.separator.copy(alpha = 0.3f), UiUiShapes.Pill),
        )

        // Zero-recomposition switch thumb: opaque white pill at rest -> transparent glass lens on press/drag.
        val isActiveLift = pressed || dragFraction != null
        Box(
            modifier = Modifier
                .padding(pad)
                .graphicsLayer {
                    val prog = dragFraction ?: wellAnim.value
                    translationX = travelPx * prog
                }
                .size(width = knobW, height = knobH)
                .then(
                    if (isActiveLift) {
                        Modifier.uiUiGlassSurface(
                            backdrop = thumbBackdrop,
                            style = UiUiGlassStyle.LiquidLens,
                            shape = { UiUiShapes.Pill },
                            accentColor = Color.White,
                            surfaceTintAlpha = 0.66f,
                            layerBlock = {
                                val p = liftAnim.value
                                scaleX = lerp(1f, 1.32f, p)
                                scaleY = lerp(1f, 1.38f, p)
                            },
                        )
                    } else {
                        Modifier
                            .graphicsLayer {
                                val p = liftAnim.value
                                scaleX = lerp(1f, 1.32f, p)
                                scaleY = lerp(1f, 1.38f, p)
                            }
                            .clip(UiUiShapes.Pill)
                            .background(Color.White, UiUiShapes.Pill)
                            .border(0.5.dp, Color.Black.copy(alpha = 0.08f), UiUiShapes.Pill)
                    },
                ),
        )
        }
    }
}

enum class UiUiCheckboxShape { Rounded, Circle }

@Composable
fun UiUiCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
    accentColor: Color = UiUiTheme.colors.primary,
    shapeStyle: UiUiCheckboxShape = UiUiCheckboxShape.Rounded,
    size: Dp = 22.dp,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    val reducedMotion = UiUiTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val boxShape = if (shapeStyle == UiUiCheckboxShape.Circle) CircleShape else RoundedCornerShape(7.dp)
    val fill by animateColorAsState(
        targetValue = if (checked) accentColor else Color.Transparent,
        animationSpec = UiUiMotion.fastColorFade(reducedMotion),
        label = "uiUiCheckFill",
    )
    val border by animateColorAsState(
        targetValue = if (checked) accentColor else colors.labelTertiary,
        animationSpec = UiUiMotion.fastColorFade(reducedMotion),
        label = "uiUiCheckBorder",
    )
    val checkProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = UiUiMotion.snappy(reducedMotion),
        label = "uiUiCheckProg",
    )

    Row(
        modifier = modifier
            .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.Checkbox,
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(boxShape)
                .background(fill, boxShape)
                .border(1.5.dp, border, boxShape),
            contentAlignment = Alignment.Center,
        ) {
            if (checkProgress > 0.02f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val p1 = Offset(this.size.width * 0.27f, this.size.height * 0.52f)
                    val p2 = Offset(this.size.width * 0.44f, this.size.height * 0.68f)
                    val p3 = Offset(this.size.width * 0.74f, this.size.height * 0.34f)
                    val first = (checkProgress * 2f).coerceIn(0f, 1f)
                    val second = ((checkProgress - 0.5f) * 2f).coerceIn(0f, 1f)
                    val strokeW = 2.dp.toPx()
                    drawLine(
                        color = colors.onPrimary,
                        start = p1,
                        end = Offset(lerp(p1.x, p2.x, first), lerp(p1.y, p2.y, first)),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round,
                    )
                    if (second > 0f) {
                        drawLine(
                            color = colors.onPrimary,
                            start = p2,
                            end = Offset(lerp(p2.x, p3.x, second), lerp(p2.y, p3.y, second)),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
        }
        if (label != null) {
            BasicText(
                text = label,
                style = typography.body.copy(color = colors.labelPrimary),
            )
        }
    }
}

@Composable
fun UiUiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    errorMessage: String? = null,
    shakeTrigger: Int = 0,
    clearable: Boolean = true,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    accentColor: Color = UiUiTheme.colors.primary,
    focusRequester: FocusRequester? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    reserveErrorSpace: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    val reducedMotion = UiUiTheme.reducedMotion
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0 && !reducedMotion) {
            listOf(-10f, 10f, -7f, 7f, -3f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(45))
            }
        }
    }

    val borderColor by animateColorAsState(
        targetValue = when {
            errorMessage != null -> colors.destructiveRed
            focused -> accentColor
            else -> colors.separator.copy(alpha = 0.7f)
        },
        animationSpec = UiUiMotion.fastColorFade(reducedMotion),
        label = "uiUiInputBorder",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (focused || errorMessage != null) 1.4.dp else 0.75.dp,
        animationSpec = tween(durationMillis = if (reducedMotion) 90 else 150, easing = UiUiMotion.EaseOut),
        label = "uiUiInputBorderW",
    )

    Column(modifier = modifier.graphicsLayer { translationX = shakeOffset.value }) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = UiUiMetrics.RowLarge)
                .clip(UiUiShapes.Control)
                .background(colors.tertiaryFill, UiUiShapes.Control)
                .border(borderWidth, borderColor, UiUiShapes.Control)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (leading != null) leading()
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    BasicText(
                        text = placeholder,
                        style = typography.body.copy(color = colors.labelTertiary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    enabled = enabled,
                    singleLine = singleLine,
                    textStyle = typography.body.copy(color = colors.labelPrimary),
                    cursorBrush = SolidColor(accentColor),
                    interactionSource = interactionSource,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { mod -> if (focusRequester != null) mod.focusRequester(focusRequester) else mod },
                )
            }
            if (clearable && value.isNotEmpty() && enabled) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable { onValueChange("") },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(colors.systemFill),
                        contentAlignment = Alignment.Center,
                    ) {
                        TintedIcon(
                            icon = NotesIcons.Close,
                            contentDescription = "Clear",
                            tint = colors.labelSecondary,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }
            if (trailing != null) trailing()
        }

        AnimatedVisibility(
            visible = errorMessage != null,
            enter = fadeIn(UiUiMotion.fastFade(reducedMotion)) + expandVertically(),
            exit = fadeOut(UiUiMotion.fastExit(reducedMotion)) + shrinkVertically(),
        ) {
            BasicText(
                text = errorMessage.orEmpty(),
                style = typography.caption.copy(color = colors.destructiveRed),
                modifier = Modifier.padding(start = 6.dp, top = 4.dp),
            )
        }
        if (errorMessage == null && reserveErrorSpace) {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
