package com.notedpad.app.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.notedpad.app.data.model.Folder
import com.notedpad.app.data.repository.SearchFilter
import com.notedpad.app.ui.theme.NotesIcons
import com.notedpad.app.ui.theme.NotesTheme
import kotlinx.coroutines.launch

@Composable
fun IosGroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = NotesTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(IosShapes.Card)
            .background(colors.groupedCard)
            .then(
                if (colors.isDark) {
                    Modifier.border(0.5.dp, colors.galleryCardBorder, IosShapes.Card)
                } else {
                    Modifier
                },
            ),
        content = content,
    )
}

@Composable
fun TactileKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    shape: Shape = IosShapes.Control,
    accentColor: Color = NotesTheme.colors.accentGold,
    hapticOnPress: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = NotesTheme.colors
    val haptic = LocalHapticFeedback.current
    val fillColor = when {
        selected -> accentColor.copy(alpha = if (colors.isDark) 0.30f else 0.20f)
        colors.isDark -> Color.White.copy(alpha = 0.10f)
        else -> Color.Black.copy(alpha = 0.06f)
    }
    val borderColor = if (selected) accentColor.copy(alpha = 0.65f) else colors.separator.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .graphicsLayer { alpha = if (enabled) 1f else 0.42f }
            .clip(shape)
            .background(fillColor)
            .border(width = 0.75.dp, color = borderColor, shape = shape)
            .clickable(enabled = enabled) {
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
fun IosHairlineDivider(
    modifier: Modifier = Modifier,
    startInset: Dp = 16.dp,
    endInset: Dp = 0.dp,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startInset, end = endInset)
            .height(0.5.dp)
            .background(NotesTheme.colors.separator.copy(alpha = 0.42f)),
    )
}

fun buildSearchLayerOptions(
    activeFilter: SearchFilter,
    onSelect: (SearchFilter) -> Unit,
): List<IosSearchLayerOption> = SearchFilter.entries.map { filter ->
    val icon = when (filter) {
        SearchFilter.ALL -> NotesIcons.ListView
        SearchFilter.PINNED -> NotesIcons.Pin
        SearchFilter.CHECKLISTS -> NotesIcons.Checklist
    }
    IosSearchLayerOption(
        key = filter.name,
        label = filter.label,
        icon = icon,
        selected = activeFilter == filter,
        isDefault = filter == SearchFilter.ALL,
        onClick = { onSelect(filter) },
    )
}

@Composable
fun IosSearchPillContent(
    query: String,
    isActive: Boolean,
    onQueryChange: (String) -> Unit,
    onActivate: () -> Unit,
    onCancel: () -> Unit,
    placeholder: String = "Search",
) {
    val colors = NotesTheme.colors
    val typography = NotesTheme.typography
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(isActive) {
        if (isActive) {
            withFrameNanos {}
            runCatching { focusRequester.requestFocus() }
            keyboardController?.show()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (!isActive) {
                        onActivate()
                    } else {
                        runCatching { focusRequester.requestFocus() }
                        keyboardController?.show()
                    }
                },
            )
            .padding(start = 16.dp, end = if (isActive) 6.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            imageVector = NotesIcons.MagnifyingGlass,
            contentDescription = "Search",
            colorFilter = ColorFilter.tint(colors.labelSecondary),
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))

        val pillReducedMotion = NotesTheme.reducedMotion
        AnimatedContent(
            targetState = isActive,
            transitionSpec = {
                fadeIn(IosMotion.fastFade(pillReducedMotion)) togetherWith fadeOut(IosMotion.fastExit(pillReducedMotion))
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.CenterStart,
            label = "SearchPillField",
        ) { active ->
            if (active) {
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = typography.callout.copy(color = colors.labelPrimary),
                    cursorBrush = SolidColor(colors.accentGold),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {}),
                    modifier = Modifier
                        .fillMaxSize()
                        .focusRequester(focusRequester),
                    decorationBox = { inner ->
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (query.isEmpty()) {
                                BasicText(
                                    text = placeholder,
                                    style = typography.callout.copy(color = colors.labelSecondary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            inner()
                        }
                    },
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicText(
                        text = placeholder,
                        style = typography.callout.copy(color = colors.labelSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = isActive,
            enter = IosMotion.popEnter(pillReducedMotion),
            exit = IosMotion.popExit(pillReducedMotion),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable {
                        if (query.isNotEmpty()) onQueryChange("") else onCancel()
                    }
                    .semantics { role = Role.Button },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    imageVector = if (query.isNotEmpty()) NotesIcons.XmarkCircleFill else NotesIcons.Close,
                    contentDescription = if (query.isNotEmpty()) "Clear" else "Close Search",
                    colorFilter = ColorFilter.tint(colors.labelSecondary),
                    modifier = Modifier.size(if (query.isNotEmpty()) 18.dp else 15.dp),
                )
            }
        }
    }
}

@Stable
class IosOverlayController {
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

val LocalAppOverlayHost = staticCompositionLocalOf<IosOverlayController?> { null }

@Composable
fun IosDialogContainer(
    horizontalPadding: Dp = 28.dp,
    scrimMaxAlpha: Float = 0.45f,
    cardColor: Color? = null,
    cardTintAlpha: Float? = null,
    cardBlurDp: Dp? = null,
    cardShape: CornerBasedShape = IosShapes.Dialog,
    backdropBrightness: Float? = null,
    backdropContrast: Float? = null,
    backdropSaturation: Float? = null,
    onDismiss: () -> Unit,
    content: @Composable (requestDismiss: () -> Unit) -> Unit,
) {
    val reducedMotion = NotesTheme.reducedMotion
    val scope = rememberCoroutineScope()
    val latestOnDismiss by rememberUpdatedState(onDismiss)
    val latestContent by rememberUpdatedState(content)
    val progressAnim = remember { Animatable(0f) }
    var isClosing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        progressAnim.animateTo(1f, IosMotion.standardSpring(reducedMotion))
    }

    fun requestDismiss() {
        if (isClosing) return
        isClosing = true
        scope.launch {
            progressAnim.animateTo(0f, IosMotion.fastExit(reducedMotion))
            latestOnDismiss()
        }
    }

    val overlayHost = LocalAppOverlayHost.current
    val capturedBackdrop = currentLiquidBackdrop()
    if (overlayHost != null) {
        val entryKey = remember { Any() }
        val latestOverlay by rememberUpdatedState<@Composable () -> Unit> {
            BackHandler(enabled = !isClosing) { requestDismiss() }
            IosDialogOverlayContent(
                alpha = progressAnim.value.coerceIn(0f, 1f),
                reducedMotion = reducedMotion,
                horizontalPadding = horizontalPadding,
                scrimMaxAlpha = scrimMaxAlpha,
                cardColor = cardColor,
                cardTintAlpha = cardTintAlpha,
                cardBlurDp = cardBlurDp,
                cardShape = cardShape,
                backdropBrightness = backdropBrightness,
                backdropContrast = backdropContrast,
                backdropSaturation = backdropSaturation,
                backdrop = capturedBackdrop,
                onDismiss = ::requestDismiss,
                content = { latestContent(::requestDismiss) },
            )
        }
        DisposableEffect(overlayHost, entryKey) {
            overlayHost.show(entryKey) { latestOverlay.invoke() }
            onDispose { overlayHost.dismiss(entryKey) }
        }
    } else {
        Dialog(
            onDismissRequest = ::requestDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            IosDialogOverlayContent(
                alpha = progressAnim.value.coerceIn(0f, 1f),
                reducedMotion = reducedMotion,
                horizontalPadding = horizontalPadding,
                scrimMaxAlpha = scrimMaxAlpha,
                cardColor = cardColor,
                cardTintAlpha = cardTintAlpha,
                cardBlurDp = cardBlurDp,
                cardShape = cardShape,
                backdropBrightness = backdropBrightness,
                backdropContrast = backdropContrast,
                backdropSaturation = backdropSaturation,
                backdrop = emptyBackdrop(),
                onDismiss = ::requestDismiss,
                content = { latestContent(::requestDismiss) },
            )
        }
    }
}

@Composable
private fun IosDialogOverlayContent(
    alpha: Float,
    reducedMotion: Boolean,
    horizontalPadding: Dp,
    scrimMaxAlpha: Float,
    cardColor: Color?,
    cardTintAlpha: Float?,
    cardBlurDp: Dp?,
    cardShape: CornerBasedShape,
    backdropBrightness: Float?,
    backdropContrast: Float?,
    backdropSaturation: Float?,
    backdrop: Backdrop,
    onDismiss: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = NotesTheme.colors
    val scale = if (reducedMotion) 1f else 0.94f + 0.06f * alpha
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = scrimMaxAlpha * alpha))
            .imePadding()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        IosSurfaceCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding, vertical = 16.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                }
                .semantics { isTraversalGroup = true }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            shape = cardShape,
            style = if (cardColor != null) LiquidSurfaceStyle.Tinted else LiquidSurfaceStyle.Frosted,
            backgroundColor = cardColor,
            blurDp = cardBlurDp ?: 18.dp,
            tintAlpha = cardTintAlpha ?: if (colors.isDark) 0.62f else 0.78f,
            backdrop = backdrop,
            provideNestedGlass = true,
            brightness = backdropBrightness,
            contrast = backdropContrast,
            saturation = backdropSaturation,
            content = content,
        )
    }
}

@Composable
fun IosTextInputDialog(
    title: String,
    subtitle: String? = null,
    initialValue: String = "",
    placeholder: String = "Folder Name",
    confirmLabel: String = "Save",
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val colors = NotesTheme.colors
    val typography = NotesTheme.typography
    var text by remember(initialValue) { mutableStateOf(initialValue) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        withFrameNanos {}
        runCatching { focusRequester.requestFocus() }
    }

    IosDialogContainer(
        horizontalPadding = 28.dp,
        onDismiss = onDismiss,
    ) { dismiss ->
        Column(
            modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 23.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(
                text = title,
                style = typography.headline.copy(color = colors.labelPrimary),
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                BasicText(
                    text = subtitle,
                    style = typography.footnote.copy(color = colors.labelSecondary),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            IosTextInput(
                value = text,
                onValueChange = { text = it },
                placeholder = placeholder,
                accentColor = colors.accentGold,
                focusRequester = focusRequester,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (text.isNotBlank()) {
                            onConfirm(text.trim())
                            dismiss()
                        }
                    },
                ),
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TactileKey(
                    onClick = dismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(IosRowHeights.Medium),
                    shape = IosShapes.Pill,
                ) {
                    BasicText(
                        text = "Cancel",
                        style = typography.headline.copy(
                            color = colors.labelPrimary,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
                TactileKey(
                    onClick = {
                        if (text.isNotBlank()) {
                            onConfirm(text.trim())
                            dismiss()
                        }
                    },
                    enabled = text.isNotBlank(),
                    selected = true,
                    modifier = Modifier
                        .weight(1f)
                        .height(IosRowHeights.Medium),
                    shape = IosShapes.Pill,
                ) {
                    BasicText(
                        text = confirmLabel,
                        style = typography.headline.copy(
                            color = if (colors.isDark) Color.White else Color.Black,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
fun IosConfirmDialog(
    title: String,
    message: String? = null,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val colors = NotesTheme.colors
    val typography = NotesTheme.typography
    IosDialogContainer(
        horizontalPadding = 28.dp,
        onDismiss = onDismiss,
    ) { dismiss ->
        Column(
            modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 23.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(
                text = title,
                style = typography.headline.copy(color = colors.labelPrimary),
            )
            if (!message.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                BasicText(
                    text = message,
                    style = typography.footnote.copy(color = colors.labelSecondary),
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TactileKey(
                    onClick = dismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(IosRowHeights.Medium),
                    shape = IosShapes.Pill,
                ) {
                    BasicText(
                        text = "Cancel",
                        style = typography.headline.copy(
                            color = colors.labelPrimary,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
                TactileKey(
                    onClick = {
                        onConfirm()
                        dismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(IosRowHeights.Medium),
                    shape = IosShapes.Pill,
                ) {
                    BasicText(
                        text = confirmLabel,
                        style = typography.headline.copy(
                            color = colors.destructiveRed,
                            fontWeight = FontWeight.SemiBold,
                        ),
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
    val colors = NotesTheme.colors
    val typography = NotesTheme.typography

    IosDialogContainer(
        horizontalPadding = 28.dp,
        onDismiss = onDismiss,
    ) { dismiss ->
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            BasicText(
                text = "Move to Folder",
                style = typography.headline.copy(color = colors.labelPrimary),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            folders.forEachIndexed { idx, folder ->
                val isCurrent = folder.id == currentFolderId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isCurrent) {
                            onSelectFolder(folder)
                            dismiss()
                        }
                        .padding(horizontal = 20.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        imageVector = NotesIcons.Folder,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(
                            if (isCurrent) colors.labelSecondary else colors.accentGold,
                        ),
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    BasicText(
                        text = folder.name,
                        style = typography.body.copy(
                            color = if (isCurrent) colors.labelSecondary else colors.labelPrimary,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    if (isCurrent) {
                        Image(
                            imageVector = NotesIcons.Checkmark,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.labelSecondary),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                if (idx < folders.lastIndex) {
                    IosHairlineDivider(startInset = 52.dp)
                }
            }
        }
    }
}
