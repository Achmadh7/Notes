package com.notedpad.app.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.notedpad.app.data.model.Folder
import com.notedpad.app.data.repository.SearchFilter
import com.notedpad.app.ui.theme.LocalUiUiColors
import com.notedpad.app.ui.theme.NotesIcons
import com.notedpad.app.ui.theme.UiUiMetrics
import com.notedpad.app.ui.theme.UiUiMotion
import com.notedpad.app.ui.theme.UiUiShapes
import com.notedpad.app.ui.theme.UiUiTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

/** Root overlay host keeping menus and platters in the same window/backdrop tree. */
class UiUiOverlayController {
    private val entries = mutableStateListOf<Pair<Any, @Composable () -> Unit>>()

    fun show(key: Any, content: @Composable () -> Unit) {
        val index = entries.indexOfFirst { it.first === key }
        if (index >= 0) entries[index] = key to content else entries.add(key to content)
    }

    fun dismiss(key: Any) {
        entries.removeAll { it.first === key }
    }

    @Composable
    fun RenderAll() {
        entries.forEach { (_, slot) -> slot() }
    }
}

val LocalAppOverlayHost = staticCompositionLocalOf<UiUiOverlayController?> { null }

@Composable
fun UiUiGroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = UiUiTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(UiUiShapes.Card)
            .background(colors.groupedCard)
            .then(
                if (colors.isDark) {
                    Modifier.border(0.5.dp, colors.galleryCardBorder, UiUiShapes.Card)
                } else {
                    Modifier
                },
            ),
        content = content,
    )
}

@Composable
fun UiUiTactileKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    shape: Shape = UiUiShapes.Control,
    accentColor: Color = UiUiTheme.colors.primary,
    hapticOnPress: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = UiUiTheme.colors
    val reducedMotion = UiUiTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reducedMotion) 0.94f else 1f,
        animationSpec = UiUiMotion.flexSpring(reducedMotion),
        label = "uiUiTactileScale",
    )
    val fillColor = when {
        selected -> accentColor.copy(alpha = if (colors.isDark) 0.28f else 0.18f)
        colors.isDark -> Color.White.copy(alpha = 0.10f)
        else -> Color.Black.copy(alpha = 0.06f)
    }
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(fillColor, shape)
            .alpha(if (enabled) 1f else 0.45f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
            ) {
                if (hapticOnPress) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun UiUiHairlineDivider(
    modifier: Modifier = Modifier,
    startInset: Dp = 16.dp,
    endInset: Dp = 0.dp,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startInset, end = endInset)
            .height(0.6.dp)
            .background(UiUiTheme.colors.separator.copy(alpha = 0.72f)),
    )
}

@Immutable
data class UiUiSelectOption<T>(
    val value: T,
    val label: String,
    val enabled: Boolean = true,
)

@Composable
fun <T> UiUiSelectDropdown(
    options: List<UiUiSelectOption<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "Select…",
    accentColor: Color = UiUiTheme.colors.primary,
    rowLabel: String? = null,
    rowIcon: ImageVector? = null,
    triggerHeight: Dp = UiUiMetrics.RowLarge,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    var expanded by remember { mutableStateOf(false) }
    val selectedOption = options.firstOrNull { it.value == selectedValue }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label != null) {
            BasicText(
                text = label,
                style = typography.caption.copy(
                    color = colors.labelSecondary,
                    fontWeight = FontWeight.SemiBold,
                ),
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = triggerHeight)
                    .uiUiGlassSurface(
                        style = UiUiGlassStyle.Clear,
                        shape = { UiUiShapes.Control },
                    )
                    .clickable(role = Role.Button) { expanded = !expanded }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (rowIcon != null) {
                    TintedIcon(
                        icon = rowIcon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (rowLabel != null) {
                    BasicText(
                        text = rowLabel,
                        style = typography.subheadline.copy(color = colors.labelPrimary, fontWeight = FontWeight.Medium),
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
                BasicText(
                    text = selectedOption?.label ?: placeholder,
                    style = typography.subheadline.copy(
                        color = if (selectedOption != null) colors.labelPrimary else colors.labelTertiary,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = if (rowLabel == null) Modifier.weight(1f) else Modifier,
                )
                TintedIcon(
                    icon = NotesIcons.ChevronDown,
                    contentDescription = null,
                    tint = colors.labelSecondary,
                    modifier = Modifier.size(15.dp),
                )
            }

            UiUiContextMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                alignment = Alignment.TopEnd,
                mode = UiUiDropdownMode.Anchored,
            ) {
                options.forEachIndexed { idx, opt ->
                    if (idx > 0) UiUiHairlineDivider(startInset = 14.dp, endInset = 14.dp)
                    UiUiMenuRow(
                        onClick = {
                            if (opt.enabled) {
                                expanded = false
                                onSelect(opt.value)
                            }
                        },
                        enabled = opt.enabled,
                        staggerIndex = idx,
                        trailing = if (opt.value == selectedValue) {
                            {
                                TintedIcon(
                                    icon = NotesIcons.Checkmark,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        } else null,
                    ) {
                        BasicText(
                            text = opt.label,
                            style = typography.subheadline.copy(
                                color = if (opt.value == selectedValue) accentColor else colors.labelPrimary,
                                fontWeight = if (opt.value == selectedValue) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                        )
                    }
                }
            }
        }
    }
}

enum class UiUiDropdownMode { Neck, Center, Anchored }

/** `UiUi` `MorphingPlatterView` context menu floating in the shared overlay tree or fallback Popup. */
@Composable
fun UiUiContextMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: IntOffset = IntOffset(0, 12),
    alignment: Alignment = Alignment.TopEnd,
    anchorBounds: Rect? = null,
    mode: UiUiDropdownMode = if (alignment == Alignment.Center) UiUiDropdownMode.Center else UiUiDropdownMode.Neck,
    content: @Composable ColumnScope.() -> Unit,
) {
    val overlayHost = LocalAppOverlayHost.current
    val capturedBackdrop = LocalUiUiBackdrop.current ?: rememberUiUiAmbientBackdrop()
    val colors = UiUiTheme.colors
    val reducedMotion = UiUiTheme.reducedMotion
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestContent by rememberUpdatedState(content)
    val animProgress = remember { Animatable(if (expanded) 1f else 0f) }
    var visible by remember { mutableStateOf(expanded) }
    val menuKey = remember { Any() }

    LaunchedEffect(expanded, reducedMotion) {
        if (expanded) {
            visible = true
            animProgress.animateTo(1f, UiUiMotion.overlayEnterSpec(reducedMotion))
        } else if (visible) {
            animProgress.animateTo(0f, UiUiMotion.overlayExitSpec(reducedMotion))
            visible = false
        }
    }

    val origin = when {
        mode == UiUiDropdownMode.Center -> TransformOrigin.Center
        alignment == Alignment.TopStart -> TransformOrigin(0.15f, 0f)
        alignment == Alignment.BottomEnd -> TransformOrigin(0.85f, 1f)
        alignment == Alignment.BottomStart -> TransformOrigin(0.15f, 1f)
        else -> TransformOrigin(0.85f, 0f)
    }

    val renderSurface: @Composable () -> Unit = {
        val p = animProgress.value
        val scale = lerp(0.84f, 1f, p)
        val alphaVal = p.coerceIn(0f, 1f)
        // Preserve caller palette (e.g. editor light paper) when rendered from root overlayHost.
        CompositionLocalProvider(LocalUiUiColors provides colors) {
            Column(
                modifier = modifier
                    .widthIn(min = 218.dp, max = 286.dp)
                    .graphicsLayer {
                        transformOrigin = origin
                        scaleX = scale
                        scaleY = scale
                        alpha = alphaVal
                    }
                    .uiUiGlassSurface(
                        backdrop = capturedBackdrop,
                        style = UiUiGlassStyle.Frosted,
                        shape = { UiUiShapes.Menu },
                        surfaceTintAlpha = if (colors.isDark) 0.62f else 0.74f,
                    )
                    .padding(vertical = 6.dp),
                content = latestContent,
            )
        }
    }

    if (overlayHost != null && mode != UiUiDropdownMode.Anchored) {
        val density = LocalDensity.current
        var menuHeightPx by remember { mutableIntStateOf(0) }
        BackHandler(enabled = expanded) { latestDismiss() }
        LaunchedEffect(visible, overlayHost, menuKey, alignment, offset, anchorBounds, mode) {
            if (visible) {
                overlayHost.show(menuKey) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) { detectTapGestures { latestDismiss() } },
                    ) {
                        val maxHeightPx = with(density) { maxHeight.roundToPx() }
                        val minTopPx = with(density) { 48.dp.roundToPx() }
                        val marginPx = with(density) { 16.dp.roundToPx() }
                        val boxAlign = if (mode == UiUiDropdownMode.Center) {
                            Alignment.Center
                        } else if (alignment == Alignment.TopStart || alignment == Alignment.BottomStart) {
                            Alignment.TopStart
                        } else {
                            Alignment.TopEnd
                        }
                        val desiredY = if (anchorBounds != null) {
                            anchorBounds.bottom.roundToInt() + offset.y
                        } else {
                            with(density) { 88.dp.roundToPx() } + offset.y
                        }
                        val maxAllowedY = (maxHeightPx - menuHeightPx - marginPx).coerceAtLeast(minTopPx)
                        val clampedY = desiredY.coerceIn(minTopPx, maxAllowedY)
                        Box(
                            modifier = Modifier
                                .align(boxAlign)
                                .then(
                                    if (mode == UiUiDropdownMode.Center) {
                                        Modifier.padding(20.dp)
                                    } else {
                                        Modifier
                                            .offset { IntOffset(offset.x, clampedY) }
                                            .padding(horizontal = 14.dp)
                                    },
                                )
                                .onSizeChanged { menuHeightPx = it.height },
                        ) {
                            renderSurface()
                        }
                    }
                }
            } else {
                overlayHost.dismiss(menuKey)
            }
        }
        DisposableEffect(overlayHost, menuKey) {
            onDispose { overlayHost.dismiss(menuKey) }
        }
    } else if (visible) {
        Popup(
            alignment = alignment,
            offset = offset,
            onDismissRequest = latestDismiss,
            properties = PopupProperties(focusable = true),
        ) {
            Box(modifier = Modifier.padding(4.dp)) {
                renderSurface()
            }
        }
    }
}

@Composable
fun UiUiMenuRow(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
    staggerIndex: Int = -1,
    trailing: (@Composable () -> Unit)? = null,
    label: @Composable () -> Unit,
) {
    val reducedMotion = UiUiTheme.reducedMotion
    val revealAnim = remember { Animatable(if (reducedMotion || staggerIndex < 0) 1f else 0f) }
    LaunchedEffect(staggerIndex, reducedMotion) {
        if (!reducedMotion && staggerIndex >= 0) {
            delay((staggerIndex.coerceAtMost(8) * 18).toLong())
            revealAnim.animateTo(1f, UiUiMotion.smooth(false))
        } else {
            revealAnim.snapTo(1f)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .graphicsLayer {
                alpha = revealAnim.value * (if (enabled) 1f else 0.4f)
                translationY = (1f - revealAnim.value) * 6f
            }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(modifier = Modifier.weight(1f)) { label() }
        if (trailing != null) trailing()
    }
}

enum class UiUiToastKind { Info, Success, Delete, Warning }

@Immutable
data class UiUiToastMessage(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String? = null,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
    val kind: UiUiToastKind = UiUiToastKind.Info,
    val durationMs: Long = 3500L,
)

class UiUiToastController(private val maxVisible: Int = 3) {
    private val _messages = mutableStateListOf<UiUiToastMessage>()
    val current: UiUiToastMessage? get() = _messages.lastOrNull()
    val items: List<UiUiToastMessage> get() = _messages.toList()

    fun show(
        title: String,
        description: String? = null,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null,
        kind: UiUiToastKind = UiUiToastKind.Info,
        durationMs: Long = 3500L,
    ): String {
        val msg = UiUiToastMessage(
            title = title,
            description = description,
            actionLabel = actionLabel,
            onAction = onAction,
            kind = kind,
            durationMs = durationMs,
        )
        _messages.add(msg)
        while (_messages.size > maxVisible) _messages.removeAt(0)
        return msg.id
    }

    fun dismiss(id: String) {
        _messages.removeAll { it.id == id }
    }
}

val LocalAppToastController = staticCompositionLocalOf<UiUiToastController?> { null }

@Composable
fun rememberUiUiToastController(maxVisible: Int = 3): UiUiToastController =
    remember(maxVisible) { UiUiToastController(maxVisible) }

@Composable
fun UiUiToastHost(
    controller: UiUiToastController,
    modifier: Modifier = Modifier,
    fromTop: Boolean = true,
    backdrop: Backdrop? = LocalUiUiBackdrop.current,
    accentColor: Color = UiUiTheme.colors.primary,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    val reducedMotion = UiUiTheme.reducedMotion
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
        modifier = modifier
            .fillMaxWidth()
            .then(if (fromTop) Modifier.statusBarsPadding() else Modifier)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        enter = fadeIn(UiUiMotion.fastFade(reducedMotion)) +
            slideInVertically(UiUiMotion.snappy(reducedMotion)) { if (fromTop) -it else it },
        exit = fadeOut(UiUiMotion.fastExit(reducedMotion)) +
            slideOutVertically(UiUiMotion.fastExit(reducedMotion)) { if (fromTop) -it else it },
    ) {
        val item = active ?: return@AnimatedVisibility
        val badgeColor = when (item.kind) {
            UiUiToastKind.Info -> accentColor
            UiUiToastKind.Success -> colors.successGreen
            UiUiToastKind.Delete -> colors.destructiveRed
            UiUiToastKind.Warning -> colors.pinOrange
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .uiUiGlassSurface(
                    backdrop = backdrop ?: rememberUiUiAmbientBackdrop(colors),
                    style = UiUiGlassStyle.Frosted,
                    shape = { UiUiShapes.Toast },
                    surfaceTintAlpha = if (colors.isDark) 0.78f else 0.90f,
                )
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
            )
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = item.title,
                    style = typography.subheadline.copy(
                        color = colors.labelPrimary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!item.description.isNullOrBlank()) {
                    BasicText(
                        text = item.description,
                        style = typography.caption.copy(color = colors.labelSecondary),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (item.actionLabel != null && item.onAction != null) {
                BasicText(
                    text = item.actionLabel,
                    style = typography.subheadline.copy(
                        color = accentColor,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    modifier = Modifier
                        .clip(UiUiShapes.Pill)
                        .clickable {
                            item.onAction.invoke()
                            controller.dismiss(item.id)
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Immutable
data class UiUiSearchLayerOption(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val isDefault: Boolean = false,
    val onClick: () -> Unit,
)

fun buildSearchLayerOptions(
    activeFilter: SearchFilter,
    onSelect: (SearchFilter) -> Unit,
): List<UiUiSearchLayerOption> = SearchFilter.entries.map { filter ->
    val icon = when (filter) {
        SearchFilter.ALL -> NotesIcons.ListView
        SearchFilter.PINNED -> NotesIcons.Pin
        SearchFilter.CHECKLISTS -> NotesIcons.Checklist
    }
    UiUiSearchLayerOption(
        key = filter.name,
        label = filter.label,
        icon = icon,
        selected = activeFilter == filter,
        isDefault = filter == SearchFilter.ALL,
        onClick = { onSelect(filter) },
    )
}

@Composable
fun UiUiSearchPillContent(
    query: String,
    isActive: Boolean,
    onQueryChange: (String) -> Unit,
    onActivate: () -> Unit,
    onCancel: () -> Unit,
    placeholder: String = "Search",
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(isActive) {
        if (isActive) {
            withFrameNanos {}
            runCatching { focusRequester.requestFocus() }
            keyboardController?.show()
        } else {
            keyboardController?.hide()
        }
    }

    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TintedIcon(
            icon = NotesIcons.Search,
            contentDescription = null,
            tint = if (isActive) colors.primary else colors.labelSecondary,
            modifier = Modifier.size(18.dp),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !isActive,
                ) { onActivate() },
            contentAlignment = Alignment.CenterStart,
        ) {
            if (query.isEmpty()) {
                BasicText(
                    text = placeholder,
                    style = typography.body.copy(color = colors.labelTertiary),
                    maxLines = 1,
                )
            }
            if (isActive) {
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = typography.body.copy(color = colors.labelPrimary),
                    cursorBrush = SolidColor(colors.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                )
            }
        }
        if (isActive) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) {
                        if (query.isNotEmpty()) onQueryChange("") else onCancel()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(colors.tertiaryFill),
                    contentAlignment = Alignment.Center,
                ) {
                    TintedIcon(
                        icon = NotesIcons.Close,
                        contentDescription = if (query.isNotEmpty()) "Clear search" else "Cancel search",
                        tint = colors.labelSecondary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun UiUiSearchBottomBar(
    isSearchActive: Boolean,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    layers: List<UiUiSearchLayerOption> = emptyList(),
    backdrop: Backdrop? = LocalUiUiBackdrop.current,
    searchContent: @Composable RowScope.() -> Unit,
    actionIcon: @Composable () -> Unit,
) {
    val colors = UiUiTheme.colors
    val reducedMotion = UiUiTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val resolvedBackdrop = backdrop ?: rememberUiUiAmbientBackdrop(colors)
    val visibleLayers = remember(layers) { layers.take(4) }
    val searchPressed = remember { MutableInteractionSource() }
    val isPressed by searchPressed.collectIsPressedAsState()
    val searchScale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) 1.035f else 1f,
        animationSpec = UiUiMotion.flexSpring(reducedMotion),
        label = "uiUiSearchSwell",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AnimatedVisibility(
            visible = isSearchActive && visibleLayers.isNotEmpty(),
            enter = fadeIn(UiUiMotion.fastFade(reducedMotion)) + slideInVertically(UiUiMotion.snappy(reducedMotion)) { it / 2 },
            exit = fadeOut(UiUiMotion.fastExit(reducedMotion)) + slideOutVertically(UiUiMotion.fastExit(reducedMotion)) { it / 2 },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                visibleLayers.forEach { layer ->
                    val contentColor = if (layer.selected) colors.onPrimary else colors.labelPrimary
                    Row(
                        modifier = Modifier
                            .height(44.dp)
                            .uiUiGlassSurface(
                                backdrop = resolvedBackdrop,
                                style = if (layer.selected) UiUiGlassStyle.Tinted else UiUiGlassStyle.Clear,
                                shape = { UiUiShapes.Chip },
                                accentColor = if (layer.selected) colors.primary else null,
                            )
                            .clickable(role = Role.Button) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                layer.onClick()
                            }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        TintedIcon(
                            icon = layer.icon,
                            contentDescription = null,
                            tint = if (layer.selected) colors.onPrimary else colors.labelSecondary,
                            modifier = Modifier.size(14.dp),
                        )
                        BasicText(
                            text = layer.label,
                            style = UiUiTheme.typography.caption.copy(
                                color = contentColor,
                                fontWeight = if (layer.selected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .uiUiGlassSurface(
                        backdrop = resolvedBackdrop,
                        style = UiUiGlassStyle.Regular,
                        shape = { UiUiShapes.Pill },
                        layerBlock = {
                            scaleX = searchScale
                            scaleY = searchScale
                        },
                    )
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = searchContent,
            )
            UiUiButton(
                onClick = onActionClick,
                modifier = Modifier.size(48.dp),
                shape = UiUiShapes.Pill,
                containerColor = colors.primary,
                backdrop = resolvedBackdrop,
            ) {
                actionIcon()
            }
        }
    }
}

@Composable
fun UiUiSwipeConfirmBar(
    label: String,
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = UiUiTheme.colors.destructiveRed,
    threshold: Float = 0.78f,
    backdrop: Backdrop? = LocalUiUiBackdrop.current,
    thumbContent: @Composable BoxScope.() -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    val density = LocalDensity.current
    val reducedMotion = UiUiTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val latestConfirm by rememberUpdatedState(onConfirmed)

    val trackBackdrop = rememberLayerBackdrop()
    val baseBackdrop = backdrop ?: rememberUiUiAmbientBackdrop(colors)
    val thumbBackdrop = rememberCombinedBackdrop(baseBackdrop, trackBackdrop)
    val offsetX = remember { Animatable(0f) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        val thumbSize = 46.dp
        val padding = 4.dp
        val maxOffsetPx = with(density) { (maxWidth - thumbSize - padding * 2).toPx().coerceAtLeast(1f) }
        val progress = (offsetX.value / maxOffsetPx).coerceIn(0f, 1f)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(trackBackdrop)
                .clip(UiUiShapes.Pill)
                .background(accentColor.copy(alpha = lerp(0.14f, 0.34f, progress)), UiUiShapes.Pill)
                .border(0.75.dp, accentColor.copy(alpha = 0.42f), UiUiShapes.Pill),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = label,
                style = typography.subheadline.copy(
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold,
                ),
                modifier = Modifier.alpha((1f - progress * 1.4f).coerceIn(0f, 1f)),
            )
        }

        Box(
            modifier = Modifier
                .padding(padding)
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .size(thumbSize)
                .uiUiGlassSurface(
                    backdrop = thumbBackdrop,
                    style = UiUiGlassStyle.LiquidLens,
                    shape = { UiUiShapes.Pill },
                    surfaceTintAlpha = if (colors.isDark) 0.40f else 0.78f,
                )
                .pointerInput(maxOffsetPx, threshold) {
                    detectDragGestures(
                        onDragEnd = {
                            scope.launch {
                                if (offsetX.value / maxOffsetPx >= threshold) {
                                    offsetX.animateTo(maxOffsetPx, UiUiMotion.snappy(reducedMotion))
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    latestConfirm()
                                } else {
                                    offsetX.animateTo(0f, UiUiMotion.snappy(reducedMotion))
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch { offsetX.animateTo(0f, UiUiMotion.snappy(reducedMotion)) }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo((offsetX.value + dragAmount.x).coerceIn(0f, maxOffsetPx))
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
fun <T> UiUiCountBadge(
    value: T,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    val colors = UiUiTheme.colors
    val reducedMotion = UiUiTheme.reducedMotion
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 28.dp, minHeight = 22.dp)
            .clip(UiUiShapes.Pill)
            .background(colors.tertiaryFill)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = value,
            transitionSpec = {
                ContentTransform(
                    targetContentEnter = fadeIn(UiUiMotion.fastFade(reducedMotion)),
                    initialContentExit = fadeOut(UiUiMotion.fastExit(reducedMotion)),
                    sizeTransform = SizeTransform(clip = false),
                )
            },
            label = "uiUiCountBadge",
        ) { target ->
            content(target)
        }
    }
}

@Composable
fun UiUiDialogContainer(
    horizontalPadding: Dp = 24.dp,
    scrimMaxAlpha: Float = 0.42f,
    cardShape: Shape = UiUiShapes.Dialog,
    cardTintAlpha: Float? = null,
    backdrop: Backdrop? = LocalUiUiBackdrop.current,
    onDismiss: () -> Unit,
    content: @Composable (requestDismiss: () -> Unit) -> Unit,
) {
    val colors = UiUiTheme.colors
    val reducedMotion = UiUiTheme.reducedMotion
    val scope = rememberCoroutineScope()
    val latestOnDismiss by rememberUpdatedState(onDismiss)
    val latestContent by rememberUpdatedState(content)
    val dialogBackdrop = backdrop ?: rememberUiUiAmbientBackdrop(colors)
    val progress = remember { Animatable(0f) }

    LaunchedEffect(reducedMotion) {
        progress.animateTo(1f, UiUiMotion.overlayEnterSpec(reducedMotion))
    }

    val requestDismiss: () -> Unit = {
        scope.launch {
            progress.animateTo(0f, UiUiMotion.overlayExitSpec(reducedMotion))
            latestOnDismiss()
        }
    }

    BackHandler(enabled = true, onBack = requestDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = scrimMaxAlpha * progress.value))
            .pointerInput(Unit) { detectTapGestures { requestDismiss() } },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = horizontalPadding, vertical = 20.dp)
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .semantics { isTraversalGroup = true }
                .graphicsLayer {
                    val s = lerp(0.92f, 1f, progress.value)
                    scaleX = s
                    scaleY = s
                    alpha = progress.value.coerceIn(0f, 1f)
                }
                .uiUiGlassSurface(
                    backdrop = dialogBackdrop,
                    style = UiUiGlassStyle.Frosted,
                    shape = { cardShape },
                    surfaceTintAlpha = cardTintAlpha ?: if (colors.isDark) 0.78f else 0.88f,
                )
                .pointerInput(Unit) {
                    detectTapGestures { /* Consume taps inside the dialog */ }
                },
        ) {
            CompositionLocalProvider(LocalUiUiBackdrop provides dialogBackdrop) {
                latestContent(requestDismiss)
            }
        }
    }
}

@Composable
fun UiUiTextInputDialog(
    title: String,
    subtitle: String? = null,
    initialValue: String = "",
    placeholder: String = "Folder Name",
    confirmLabel: String = "Save",
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    var text by remember(initialValue) { mutableStateOf(initialValue) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        withFrameNanos {}
        runCatching { focusRequester.requestFocus() }
    }

    UiUiDialogContainer(onDismiss = onDismiss) { dismiss ->
        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BasicText(
                text = title,
                style = typography.headline.copy(color = colors.labelPrimary),
            )
            if (subtitle != null) {
                BasicText(
                    text = subtitle,
                    style = typography.footnote.copy(color = colors.labelSecondary),
                )
            }
            UiUiTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = placeholder,
                focusRequester = focusRequester,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        val trimmed = text.trim()
                        if (trimmed.isNotEmpty()) {
                            onConfirm(trimmed)
                            dismiss()
                        }
                    },
                ),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                UiUiButton(
                    onClick = dismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    style = UiUiGlassStyle.Clear,
                ) {
                    BasicText(
                        text = "Cancel",
                        style = typography.headline.copy(color = colors.labelPrimary),
                    )
                }
                UiUiButton(
                    onClick = {
                        val trimmed = text.trim()
                        if (trimmed.isNotEmpty()) {
                            onConfirm(trimmed)
                            dismiss()
                        }
                    },
                    enabled = text.trim().isNotEmpty(),
                    containerColor = colors.primary,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                ) {
                    BasicText(
                        text = confirmLabel,
                        style = typography.headline.copy(color = colors.onPrimary),
                    )
                }
            }
        }
    }
}

@Composable
fun UiUiConfirmDialog(
    title: String,
    message: String? = null,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography

    UiUiDialogContainer(onDismiss = onDismiss) { dismiss ->
        Column(
            modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(
                text = title,
                style = typography.headline.copy(color = colors.labelPrimary),
                modifier = Modifier.fillMaxWidth(),
            )
            if (!message.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                BasicText(
                    text = message,
                    style = typography.subheadline.copy(color = colors.labelSecondary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                UiUiButton(
                    onClick = dismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    style = UiUiGlassStyle.Clear,
                ) {
                    BasicText(
                        text = "Cancel",
                        style = typography.headline.copy(color = colors.labelPrimary),
                    )
                }
                UiUiButton(
                    onClick = {
                        onConfirm()
                        dismiss()
                    },
                    containerColor = Color(0xFFB80012),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                ) {
                    BasicText(
                        text = confirmLabel,
                        style = typography.headline.copy(color = Color.White),
                    )
                }
            }
        }
    }
}

@Composable
fun MoveFolderDialog(
    folders: List<Folder>,
    currentFolderId: String?,
    onDismiss: () -> Unit,
    onSelectFolder: (Folder) -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography

    UiUiDialogContainer(onDismiss = onDismiss) { dismiss ->
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            BasicText(
                text = "Move to Folder",
                style = typography.headline.copy(color = colors.labelPrimary),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                folders.forEachIndexed { idx, folder ->
                    if (idx > 0) UiUiHairlineDivider(startInset = 20.dp, endInset = 20.dp)
                    val isCurrent = folder.id == currentFolderId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isCurrent) {
                                onSelectFolder(folder)
                                dismiss()
                            }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        TintedIcon(
                            icon = NotesIcons.Folder,
                            contentDescription = null,
                            tint = if (isCurrent) colors.labelTertiary else colors.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        BasicText(
                            text = folder.name,
                            style = typography.body.copy(
                                color = if (isCurrent) colors.labelSecondary else colors.labelPrimary,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        if (isCurrent) {
                            TintedIcon(
                                icon = NotesIcons.Checkmark,
                                contentDescription = "Current folder",
                                tint = colors.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            UiUiButton(
                onClick = dismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(44.dp),
                style = UiUiGlassStyle.Clear,
            ) {
                BasicText(
                    text = "Cancel",
                    style = typography.headline.copy(
                        color = colors.labelPrimary,
                        textAlign = TextAlign.Center,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
