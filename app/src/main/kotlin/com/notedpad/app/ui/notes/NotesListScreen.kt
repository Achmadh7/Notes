package com.notedpad.app.ui.notes

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import com.notedpad.app.ui.components.CouiSelectionCircle
import androidx.compose.animation.AnimatedContent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notedpad.app.data.model.Note
import com.notedpad.app.data.model.NoteBlock
import com.notedpad.app.data.model.NoteSortOrder
import com.notedpad.app.data.model.NotesViewMode
import com.notedpad.app.data.model.TimeBucket
import com.notedpad.app.ui.components.DateFormatting
import com.notedpad.app.ui.components.CouiContextMenu
import com.notedpad.app.ui.components.CouiDropdownMode
import com.notedpad.app.ui.components.CouiCard
import com.notedpad.app.ui.components.CouiHairlineDivider
import com.notedpad.app.ui.components.CouiMenuRow
import com.notedpad.app.ui.theme.AppMotion
import com.notedpad.app.ui.components.CouiGlassPillButton
import com.notedpad.app.ui.theme.CouiRowHeights
import com.notedpad.app.ui.components.CouiSearchBottomBar
import com.notedpad.app.ui.components.CouiSearchPillContent
import com.notedpad.app.ui.components.buildSearchLayerOptions
import com.notedpad.app.ui.components.CouiSegmentedTabs
import com.notedpad.app.ui.theme.CouiShapes
import com.notedpad.app.ui.components.CouiSwipeConfirmBar
import com.notedpad.app.ui.components.CouiToastKind
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.notedpad.app.ui.components.LocalAppToastController
import com.notedpad.app.ui.components.LocalLiquidBackdrop
import com.notedpad.app.ui.components.MoveFolderDialog
import com.notedpad.app.ui.components.appSharedBounds
import com.notedpad.app.ui.components.liquidAmbientCanvas
import com.notedpad.app.ui.components.couiTopAppBarGlow
import com.notedpad.app.ui.components.rememberCouiToastController
import com.notedpad.app.ui.lock.BiometricUnlockHelper
import com.notedpad.app.ui.lock.PinDialog
import com.notedpad.app.ui.lock.PinPromptMode
import com.notedpad.app.ui.theme.NotesIcons
import com.notedpad.app.ui.theme.AppTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotesListScreen(
    viewModel: NotesListViewModel,
    onBack: () -> Unit,
    onOpenNote: (noteId: String) -> Unit,
    initialOpenSearch: Boolean = false,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val context = LocalContext.current

    LaunchedEffect(initialOpenSearch) {
        if (initialOpenSearch) {
            viewModel.setSearchActive(true)
        }
    }

    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 48
        }
    }

    var showFolderOptionsMenu by remember { mutableStateOf(false) }
    var contextMenuNote by remember { mutableStateOf<Note?>(null) }
    // The target stays set while the menu plays its close animation; only the open flag flips.
    var contextMenuOpen by remember { mutableStateOf(false) }
    fun openNoteMenu(note: Note) {
        contextMenuNote = note
        contextMenuOpen = true
    }
    // Last on-screen bounds of each note row/card, so its context menu opens next to it.
    // Plain map: positions change on every scroll frame and must not trigger recomposition.
    val noteBounds = remember { HashMap<String, Rect>() }
    var movingNote by remember { mutableStateOf<Note?>(null) }
    var movingBatch by remember { mutableStateOf(false) }
    var pinDialogMode by remember { mutableStateOf<PinPromptMode?>(null) }
    var pendingPinNote by remember { mutableStateOf<Note?>(null) }
    var pendingAfterUnlock by remember { mutableStateOf<(() -> Unit)?>(null) }
    val biometricAvailable = remember(context) { BiometricUnlockHelper.isAvailable(context) }

    fun requestUnlockThen(target: Note, mode: PinPromptMode, after: () -> Unit) {
        pendingPinNote = target
        pendingAfterUnlock = after
        if (state.biometricEnabled && biometricAvailable) {
            BiometricUnlockHelper.authenticate(
                context = context,
                title = "Unlock Note",
                subtitle = target.displayTitle(),
                onSuccess = {
                    viewModel.markUnlocked(target.id)
                    after()
                    pendingPinNote = null
                    pendingAfterUnlock = null
                },
                onFallbackToPasscode = {
                    pinDialogMode = mode
                },
            )
        } else {
            pinDialogMode = mode
        }
    }

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val toastController = LocalAppToastController.current ?: rememberCouiToastController()
    val dismissSearch = {
        focusManager.clearFocus()
        keyboardController?.hide()
        viewModel.setSearchActive(false)
    }
    BackHandler(enabled = state.isSearchActive, onBack = dismissSearch)

    val screenBg = colors.groupedBackground
    val screenBackdrop = rememberLayerBackdrop {
        drawRect(screenBg)
        drawContent()
    }

    CompositionLocalProvider(LocalLiquidBackdrop provides screenBackdrop) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg),
    ) {
        CompositionLocalProvider(LocalLiquidBackdrop provides null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(screenBackdrop)
                .liquidAmbientCanvas(
                    baseColor = screenBg,
                    accentColor = colors.primary,
                    isDark = colors.isDark,
                ),
        ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (state.isSearchActive) {
                        Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = dismissSearch,
                        )
                    } else {
                        Modifier
                    },
                ),
            contentPadding = PaddingValues(
                top = statusPadding + 66.dp,
                bottom = navBottomPadding + 104.dp,
                start = 16.dp,
                end = 16.dp,
            ),
        ) {
            item(key = "folder_large_title") {
                Column(modifier = Modifier.padding(start = 4.dp, bottom = 14.dp)) {
                    BasicText(
                        text = state.headerTitle,
                        style = typography.largeTitle.copy(color = colors.labelPrimary),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (!state.isTagMode && state.folderIdKey.isNotBlank()) {
                            Modifier.appSharedBounds("folder_title_${state.folderIdKey}", remeasure = false)
                        } else {
                            Modifier
                        },
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    BasicText(
                        text = "${state.totalCount} ${if (state.totalCount == 1) "Note" else "Notes"}",
                        style = typography.footnote.copy(color = colors.labelSecondary),
                    )
                }
            }

            if (state.isTagMode && state.availableTags.isNotEmpty()) {
                item(key = "tag_filter_bar") {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        state.availableTags.forEach { tagItem ->
                            val active = tagItem.tag in state.selectedTags
                            val chipColor by animateColorAsState(
                                targetValue = if (active) {
                                    colors.primary.copy(alpha = if (colors.isDark) 0.34f else 0.24f)
                                } else {
                                    colors.groupedCardElevated
                                },
                                animationSpec = AppMotion.fastColorFade(AppTheme.reducedMotion),
                                label = "TagFilterChip",
                            )
                            CouiGlassPillButton(
                                onClick = { viewModel.toggleTagFilter(tagItem.tag) },
                                modifier = Modifier.height(CouiRowHeights.Small),
                                shape = CouiShapes.Pill,
                                containerColor = chipColor,
                            ) {
                                BasicText(
                                    text = "#${tagItem.tag}",
                                    style = typography.footnote.copy(
                                        color = if (active) {
                                            if (colors.isDark) Color.White else Color.Black
                                        } else {
                                            colors.labelPrimary
                                        },
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                    ),
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (state.isTrash) {
                item(key = "trash_notice") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                            .clip(CouiShapes.Control)
                            .background(colors.groupedCard)
                            .border(0.75.dp, colors.galleryCardBorder, CouiShapes.Control),
                    ) {
                        BasicText(
                            text = "Notes are permanently deleted after 30 days. Swipe left on a note to Recover or Delete.",
                            style = typography.footnote.copy(color = colors.labelSecondary),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            if (state.sections.isEmpty()) {
                item(key = "empty_notes") {
                    Column(
                        modifier = Modifier
                            .animateItem()
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BasicText(
                            text = when {
                                state.isSearchActive -> "No matching notes"
                                state.isTrash -> "Trash is empty"
                                else -> "This folder is empty"
                            },
                            style = typography.headline.copy(color = colors.labelPrimary),
                        )
                        BasicText(
                            text = when {
                                state.isSearchActive -> "Try a different keyword or clear the active filter."
                                state.isTrash -> "Deleted notes stay here for 30 days before removal."
                                else -> "Create a note or checklist to start writing."
                            },
                            style = typography.footnote.copy(
                                color = colors.labelSecondary,
                                textAlign = TextAlign.Center,
                            ),
                        )
                        if (!state.isSearchActive && !state.isTrash) {
                            Spacer(modifier = Modifier.height(6.dp))
                            CouiGlassPillButton(
                                onClick = {
                                    val created = viewModel.createNewNote()
                                    onOpenNote(created.id)
                                },
                                modifier = Modifier.height(44.dp),
                                shape = CouiShapes.Pill,
                                containerColor = colors.primary,
                            ) {
                                BasicText(
                                    text = "New Note",
                                    style = typography.headline.copy(
                                        color = Color.Black,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    modifier = Modifier.padding(horizontal = 20.dp),
                                )
                            }
                        }
                    }
                }
            } else {
                state.sections.forEach { section ->
                    if (section.bucket != TimeBucket.ALL) {
                        item(key = "header_${section.bucket.name}") {
                            BasicText(
                                text = section.bucket.label,
                                style = typography.headline.copy(color = colors.labelPrimary),
                                modifier = Modifier
                                    .animateItem()
                                    .padding(start = 4.dp, top = 10.dp, bottom = 8.dp),
                            )
                        }
                    }

                    if (state.viewMode == NotesViewMode.LIST) {
                        item(key = "list_card_${section.bucket.name}") {
                            // animateItem: list <-> gallery and section changes fade/slide;
                            // animateContentSize: rows added/removed inside the card resize it smoothly.
                            CouiCard(
                                modifier = Modifier
                                    .animateItem()
                                    .padding(bottom = 12.dp)
                                    .animateContentSize(AppMotion.standardSpring(AppTheme.reducedMotion)),
                            ) {
                                section.notes.forEachIndexed { idx, note ->
                                    val isUnlocked = !note.isLocked || note.id in state.unlockedNoteIds
                                    SwipeableNoteRow(
                                        note = note,
                                        onBoundsChanged = { noteBounds[note.id] = it },
                                        folderLabel = if (state.isAllNotes) state.folderNameMap[note.folderId] else null,
                                        isTrash = state.isTrash,
                                        isUnlocked = isUnlocked,
                                        isSelecting = state.isSelecting,
                                        isSelected = note.id in state.selectedNoteIds,
                                        isFirstInGroup = idx == 0,
                                        isLastInGroup = idx == section.notes.lastIndex,
                                        onClick = {
                                            if (state.isSelecting) {
                                                viewModel.toggleNoteSelection(note.id)
                                            } else if (state.isTrash) {
                                                openNoteMenu(note)
                                            } else {
                                                onOpenNote(note.id)
                                            }
                                        },
                                        onLongClick = { openNoteMenu(note) },
                                        onPinOrRestore = {
                                            if (state.isTrash) {
                                                viewModel.restoreNote(note.id)
                                                toastController.show(
                                                    title = "Restored",
                                                    kind = CouiToastKind.Success,
                                                )
                                            } else {
                                                viewModel.togglePin(note.id)
                                            }
                                        },
                                        onMove = { movingNote = note },
                                        onDelete = {
                                            if (state.isTrash) {
                                                viewModel.deleteNotePermanently(note.id)
                                                toastController.show(
                                                    title = "Permanently deleted",
                                                    kind = CouiToastKind.Delete,
                                                )
                                            } else {
                                                viewModel.softDeleteNote(note.id)
                                                toastController.show(
                                                    title = "Deleted",
                                                    kind = CouiToastKind.Delete,
                                                    actionLabel = "Undo",
                                                    onAction = { viewModel.restoreNote(note.id) },
                                                )
                                            }
                                        },
                                    )
                                    if (idx < section.notes.lastIndex) {
                                        CouiHairlineDivider(startInset = 16.dp)
                                    }
                                }
                            }
                        }
                    } else {
                        val rows = section.notes.chunked(2)
                        items(rows.size, key = { rowIdx -> "gallery_${section.bucket.name}_$rowIdx" }) { rowIdx ->
                            val pair = rows[rowIdx]
                            Row(
                                modifier = Modifier
                                    .animateItem()
                                    .fillMaxWidth()
                                    .padding(bottom = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                pair.forEach { note ->
                                    val isUnlocked = !note.isLocked || note.id in state.unlockedNoteIds
                                    NoteGalleryCard(
                                        note = note,
                                        onBoundsChanged = { noteBounds[note.id] = it },
                                        isUnlocked = isUnlocked,
                                        isSelecting = state.isSelecting,
                                        isSelected = note.id in state.selectedNoteIds,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            if (state.isSelecting) {
                                                viewModel.toggleNoteSelection(note.id)
                                            } else if (state.isTrash) {
                                                openNoteMenu(note)
                                            } else {
                                                onOpenNote(note.id)
                                            }
                                        },
                                        onLongClick = { openNoteMenu(note) },
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
        }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(statusPadding + 52.dp)
                .couiTopAppBarGlow(
                    edgeColor = screenBg,
                    fromBottom = false,
                    blurDp = 8.dp,
                ),
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = statusPadding + 8.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val topSwapReducedMotion = AppTheme.reducedMotion
            AnimatedContent(
                targetState = state.isSelecting,
                transitionSpec = { AppMotion.glassSwap(topSwapReducedMotion) },
                contentAlignment = Alignment.CenterStart,
                label = "NotesTopLeading",
            ) { selecting ->
            if (selecting) {
                CouiGlassPillButton(
                    onClick = { viewModel.selectAllVisible() },
                    modifier = Modifier.height(CouiRowHeights.Medium),
                    shape = CouiShapes.Pill,
                ) {
                    BasicText(
                        text = "Select All",
                        style = typography.headline.copy(color = colors.primary),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            } else {
                CouiGlassPillButton(
                    onClick = onBack,
                    modifier = Modifier.height(CouiRowHeights.Medium),
                    shape = CouiShapes.Pill,
                ) {
                    Row(
                        modifier = Modifier.padding(start = 10.dp, end = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(
                            imageVector = NotesIcons.ChevronLeft,
                            contentDescription = "Folders",
                            colorFilter = ColorFilter.tint(colors.primary),
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        BasicText(
                            text = "Folders",
                            style = typography.headline.copy(color = colors.primary),
                        )
                    }
                }
            }
            }

            val reducedMotion = AppTheme.reducedMotion
            val titleScale = AppMotion.standardSpring<Float>(reducedMotion)
            val titleFade = tween<Float>(durationMillis = if (reducedMotion) 90 else 180)
            val titleSlide = AppMotion.standardSpring<IntOffset>(reducedMotion)
            AnimatedVisibility(
                visible = isScrolled,
                enter = if (reducedMotion) {
                    fadeIn(titleFade)
                } else {
                    scaleIn(titleScale, initialScale = 0.88f) +
                        slideInVertically(titleSlide) { -it / 3 } +
                        fadeIn(titleFade)
                },
                exit = if (reducedMotion) {
                    fadeOut(titleFade)
                } else {
                    scaleOut(titleScale, targetScale = 0.88f) +
                        slideOutVertically(titleSlide) { -it / 3 } +
                        fadeOut(titleFade)
                },
            ) {
                BasicText(
                    text = state.headerTitle,
                    style = typography.headline.copy(color = colors.labelPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }

            AnimatedContent(
                targetState = state.isSelecting,
                transitionSpec = { AppMotion.glassSwap(topSwapReducedMotion) },
                contentAlignment = Alignment.CenterEnd,
                label = "NotesTopTrailing",
            ) { selecting ->
            if (selecting) {
                CouiGlassPillButton(
                    onClick = { viewModel.setSelectionMode(false) },
                    modifier = Modifier.height(CouiRowHeights.Medium),
                    shape = CouiShapes.Pill,
                ) {
                    BasicText(
                        text = "Done",
                        style = typography.headline.copy(
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            } else {
                var optionsMenuAnchor by remember { mutableStateOf<Rect?>(null) }
                Box(modifier = Modifier.onGloballyPositioned { optionsMenuAnchor = it.boundsInRoot() }) {
                    // Keep the trigger visible so GlassDropdownMenu visibly swells out of it on a neck.
                    CouiGlassPillButton(
                        onClick = { showFolderOptionsMenu = !showFolderOptionsMenu },
                        modifier = Modifier.size(CouiRowHeights.Medium),
                        shape = CircleShape,
                    ) {
                        Image(
                            imageVector = NotesIcons.EllipsisCircle,
                            contentDescription = "Folder Options",
                            colorFilter = ColorFilter.tint(colors.primary),
                            modifier = Modifier.size(21.dp),
                        )
                    }

                    CouiContextMenu(
                        expanded = showFolderOptionsMenu,
                        onDismissRequest = { showFolderOptionsMenu = false },
                        anchorBounds = optionsMenuAnchor,
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            val modes = NotesViewMode.entries
                            CouiSegmentedTabs(
                                items = modes,
                                selectedIndex = modes.indexOf(state.viewMode),
                                onSelect = { idx ->
                                    viewModel.setViewMode(modes[idx])
                                },
                                labelOf = { if (it == NotesViewMode.LIST) "List" else "Gallery" },
                            )
                        }

                        CouiHairlineDivider(startInset = 16.dp, endInset = 16.dp)

                        CouiMenuRow(
                            staggerIndex = 0,
                            onClick = {
                                showFolderOptionsMenu = false
                                viewModel.setSelectionMode(true)
                            },
                            trailing = {
                                Image(
                                    imageVector = NotesIcons.Checklist,
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(colors.labelPrimary),
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                        ) {
                            BasicText(
                                text = "Select Notes",
                                style = typography.callout.copy(color = colors.labelPrimary),
                            )
                        }

                        CouiHairlineDivider(startInset = 14.dp, endInset = 14.dp)

                        BasicText(
                            text = "SORT BY",
                            style = typography.caption.copy(color = colors.labelSecondary),
                            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 2.dp),
                        )

                        NoteSortOrder.entries.forEachIndexed { idx, order ->
                            CouiMenuRow(
                                staggerIndex = idx + 1,
                                onClick = {
                                    viewModel.setSortOrder(order)
                                    showFolderOptionsMenu = false
                                },
                                trailing = {
                                    AnimatedVisibility(
                                        visible = state.sortOrder == order,
                                        enter = AppMotion.popEnter(topSwapReducedMotion),
                                        exit = AppMotion.popExit(topSwapReducedMotion),
                                    ) {
                                        Image(
                                            imageVector = NotesIcons.Checkmark,
                                            contentDescription = null,
                                            colorFilter = ColorFilter.tint(colors.primary),
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                },
                            ) {
                                BasicText(
                                    text = order.label,
                                    style = typography.callout.copy(color = colors.labelPrimary),
                                )
                            }
                        }

                        CouiHairlineDivider(startInset = 14.dp, endInset = 14.dp)

                        CouiMenuRow(
                            staggerIndex = 4,
                            onClick = {
                                viewModel.toggleGroupByDate()
                                showFolderOptionsMenu = false
                            },
                            trailing = {
                                AnimatedVisibility(
                                    visible = state.groupByDate,
                                    enter = AppMotion.popEnter(topSwapReducedMotion),
                                    exit = AppMotion.popExit(topSwapReducedMotion),
                                ) {
                                    Image(
                                        imageVector = NotesIcons.Checkmark,
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(colors.primary),
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            },
                        ) {
                            BasicText(
                                text = "Group by Date",
                                style = typography.callout.copy(color = colors.labelPrimary),
                            )
                        }
                    }
                }
            }
            }
        }

        val bottomBarMode = when {
            state.isSelecting -> BottomBarMode.Selecting
            state.isTrash && state.totalCount > 0 -> BottomBarMode.EmptyTrash
            !state.isTrash -> BottomBarMode.Search
            else -> BottomBarMode.None
        }
        val barReducedMotion = AppTheme.reducedMotion
        AnimatedContent(
            targetState = bottomBarMode,
            transitionSpec = { AppMotion.barSwap(barReducedMotion) },
            modifier = Modifier.align(Alignment.BottomCenter),
            contentAlignment = Alignment.BottomCenter,
            label = "NotesBottomBar",
        ) { mode ->
        when (mode) {
            BottomBarMode.Selecting -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = navBottomPadding + 14.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CouiGlassPillButton(
                        onClick = {
                            if (state.isTrash) {
                                val count = state.selectedNoteIds.size
                                state.selectedNoteIds.forEach { viewModel.restoreNote(it) }
                                viewModel.setSelectionMode(false)
                                toastController.show(
                                    title = "$count restored",
                                    kind = CouiToastKind.Success,
                                )
                            } else {
                                movingBatch = true
                            }
                        },
                        enabled = state.selectedNoteIds.isNotEmpty(),
                        modifier = Modifier.height(CouiRowHeights.Large),
                        shape = CouiShapes.Pill,
                    ) {
                        BasicText(
                            text = if (state.isTrash) "Recover" else "Move",
                            style = typography.headline.copy(
                                color = if (state.selectedNoteIds.isNotEmpty()) colors.primary else colors.labelTertiary,
                            ),
                            modifier = Modifier.padding(horizontal = 18.dp),
                        )
                    }
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(
                            text = "${state.selectedNoteIds.size} Selected",
                            style = typography.subheadline.copy(color = colors.labelSecondary),
                        )
                    }
                    CouiGlassPillButton(
                        onClick = {
                            val deletedIds = state.selectedNoteIds.toList()
                            val count = deletedIds.size
                            viewModel.deleteSelectedNotes()
                            if (count > 0) {
                                if (state.isTrash) {
                                    toastController.show(
                                        title = "$count deleted",
                                        kind = CouiToastKind.Delete,
                                    )
                                } else {
                                    toastController.show(
                                        title = "$count deleted",
                                        kind = CouiToastKind.Delete,
                                        actionLabel = "Undo",
                                        onAction = { deletedIds.forEach { viewModel.restoreNote(it) } },
                                    )
                                }
                            }
                        },
                        enabled = state.selectedNoteIds.isNotEmpty(),
                        modifier = Modifier.height(CouiRowHeights.Large),
                        shape = CouiShapes.Pill,
                        containerColor = if (state.selectedNoteIds.isNotEmpty()) {
                            colors.destructiveRed.copy(alpha = if (colors.isDark) 0.28f else 0.18f)
                        } else {
                            null
                        },
                    ) {
                        BasicText(
                            text = "Delete",
                            style = typography.headline.copy(
                                color = if (state.selectedNoteIds.isNotEmpty()) colors.destructiveRed else colors.labelTertiary,
                            ),
                            modifier = Modifier.padding(horizontal = 18.dp),
                        )
                    }
                }
            }

            BottomBarMode.EmptyTrash -> {
                CouiSwipeConfirmBar(
                    label = "Slide to Empty Trash",
                    onConfirmed = {
                        viewModel.emptyTrash()
                        toastController.show(
                            title = "Trash emptied",
                            kind = CouiToastKind.Delete,
                        )
                    },
                    modifier = Modifier
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = navBottomPadding + 14.dp,
                        ),
                    accentColor = colors.destructiveRed,
                    thumbContent = {
                        Image(
                            imageVector = NotesIcons.Trash,
                            contentDescription = "Empty Trash",
                            colorFilter = ColorFilter.tint(colors.destructiveRed),
                            modifier = Modifier.size(20.dp),
                        )
                    },
                )
            }

            BottomBarMode.Search -> {
                val searchLayers = remember(state.searchFilter) {
                    buildSearchLayerOptions(state.searchFilter, viewModel::setSearchFilter)
                }
                CouiSearchBottomBar(
                    isSearchActive = state.isSearchActive,
                    layers = searchLayers,
                    onActionClick = {
                        val created = viewModel.createNewNote()
                        onOpenNote(created.id)
                    },
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                        .padding(bottom = 4.dp),
                    searchContent = {
                        CouiSearchPillContent(
                            query = state.searchQuery,
                            isActive = state.isSearchActive,
                            onQueryChange = viewModel::updateSearchQuery,
                            onActivate = { viewModel.setSearchActive(true) },
                            onCancel = dismissSearch,
                            placeholder = "Search",
                        )
                    },
                    actionIcon = {
                        Image(
                            imageVector = NotesIcons.SquareAndPencil,
                            contentDescription = "New Note",
                            colorFilter = ColorFilter.tint(colors.primary),
                            modifier = Modifier.size(22.dp),
                        )
                    },
                )
            }
            BottomBarMode.None -> Unit
        }
        }
    }

    contextMenuNote?.let { target ->
        CouiContextMenu(
            expanded = contextMenuOpen,
            onDismissRequest = { contextMenuOpen = false },
            // Placed at the held note (falls back to the screen centre if its bounds are unknown).
            anchorBounds = noteBounds[target.id],
            mode = if (noteBounds[target.id] != null) CouiDropdownMode.Anchored else CouiDropdownMode.Center,
            alignment = if (noteBounds[target.id] != null) Alignment.TopStart else Alignment.Center,
        ) {
            CouiMenuRow(
                onClick = {
                    contextMenuOpen = false
                    viewModel.setSelectionMode(true)
                    viewModel.toggleNoteSelection(target.id)
                },
                trailing = {
                    Image(
                        imageVector = NotesIcons.Checkmark,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.primary),
                        modifier = Modifier.size(18.dp),
                    )
                },
            ) {
                BasicText(
                    text = "Select",
                    style = typography.callout.copy(color = colors.labelPrimary),
                )
            }
            CouiHairlineDivider(startInset = 0.dp)
            if (state.isTrash) {
                CouiMenuRow(
                    onClick = {
                        viewModel.restoreNote(target.id)
                        contextMenuOpen = false
                        toastController.show(
                            title = "Restored",
                            kind = CouiToastKind.Success,
                        )
                    },
                    trailing = {
                        Image(
                            imageVector = NotesIcons.TrashRestore,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.primary),
                            modifier = Modifier.size(18.dp),
                        )
                    },
                ) {
                    BasicText(
                        text = "Recover Note",
                        style = typography.callout.copy(color = colors.labelPrimary),
                    )
                }
                CouiHairlineDivider(startInset = 0.dp)
                CouiMenuRow(
                    onClick = {
                        viewModel.deleteNotePermanently(target.id)
                        contextMenuOpen = false
                        toastController.show(
                            title = "Permanently deleted",
                            kind = CouiToastKind.Delete,
                        )
                    },
                    trailing = {
                        Image(
                            imageVector = NotesIcons.Trash,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.destructiveRed),
                            modifier = Modifier.size(18.dp),
                        )
                    },
                ) {
                    BasicText(
                        text = "Delete Permanently",
                        style = typography.callout.copy(color = colors.destructiveRed),
                    )
                }
            } else {
                CouiMenuRow(
                    onClick = {
                        viewModel.togglePin(target.id)
                        contextMenuOpen = false
                    },
                    trailing = {
                        Image(
                            imageVector = NotesIcons.Pin,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.pinOrange),
                            modifier = Modifier.size(18.dp),
                        )
                    },
                ) {
                    BasicText(
                        text = if (target.isPinned) "Unpin Note" else "Pin Note",
                        style = typography.callout.copy(color = colors.labelPrimary),
                    )
                }
                CouiHairlineDivider(startInset = 0.dp)
                CouiMenuRow(
                    onClick = {
                        contextMenuOpen = false
                        if (target.isLocked) {
                            requestUnlockThen(target, PinPromptMode.REMOVE_LOCK) {
                                viewModel.setNoteLocked(target.id, false)
                            }
                        } else if (!state.hasPasscode) {
                            pendingPinNote = target
                            pinDialogMode = PinPromptMode.SETUP
                        } else {
                            viewModel.setNoteLocked(target.id, true)
                        }
                    },
                    trailing = {
                        Image(
                            imageVector = if (target.isLocked) NotesIcons.LockOpen else NotesIcons.LockClosed,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.primary),
                            modifier = Modifier.size(18.dp),
                        )
                    },
                ) {
                    BasicText(
                        text = if (target.isLocked) "Remove Lock" else "Lock Note",
                        style = typography.callout.copy(color = colors.labelPrimary),
                    )
                }
                CouiHairlineDivider(startInset = 0.dp)
                CouiMenuRow(
                    onClick = {
                        movingNote = target
                        contextMenuOpen = false
                    },
                    trailing = {
                        Image(
                            imageVector = NotesIcons.Folder,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.moveViolet),
                            modifier = Modifier.size(18.dp),
                        )
                    },
                ) {
                    BasicText(
                        text = "Move to Folder",
                        style = typography.callout.copy(color = colors.labelPrimary),
                    )
                }
                CouiHairlineDivider(startInset = 0.dp)
                CouiMenuRow(
                    onClick = {
                        contextMenuOpen = false
                        val isUnlocked = !target.isLocked || target.id in state.unlockedNoteIds
                        if (isUnlocked) {
                            viewModel.duplicateNote(target.id)
                        } else {
                            requestUnlockThen(target, PinPromptMode.UNLOCK) {
                                viewModel.duplicateNote(target.id)
                            }
                        }
                    },
                    trailing = {
                        Image(
                            imageVector = NotesIcons.Duplicate,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.labelPrimary),
                            modifier = Modifier.size(18.dp),
                        )
                    },
                ) {
                    BasicText(
                        text = "Duplicate",
                        style = typography.callout.copy(color = colors.labelPrimary),
                    )
                }
                CouiHairlineDivider(startInset = 0.dp)
                CouiMenuRow(
                    onClick = {
                        contextMenuOpen = false
                        val isUnlocked = !target.isLocked || target.id in state.unlockedNoteIds
                        if (isUnlocked) {
                            shareMarkdown(context, target)
                        } else {
                            requestUnlockThen(target, PinPromptMode.UNLOCK) {
                                shareMarkdown(context, target)
                            }
                        }
                    },
                    trailing = {
                        Image(
                            imageVector = NotesIcons.Share,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.labelPrimary),
                            modifier = Modifier.size(18.dp),
                        )
                    },
                ) {
                    BasicText(
                        text = "Share Markdown",
                        style = typography.callout.copy(color = colors.labelPrimary),
                    )
                }
                CouiHairlineDivider(startInset = 0.dp)
                CouiMenuRow(
                    onClick = {
                        viewModel.softDeleteNote(target.id)
                        contextMenuOpen = false
                        toastController.show(
                            title = "Deleted",
                            kind = CouiToastKind.Delete,
                            actionLabel = "Undo",
                            onAction = { viewModel.restoreNote(target.id) },
                        )
                    },
                    trailing = {
                        Image(
                            imageVector = NotesIcons.Trash,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.destructiveRed),
                            modifier = Modifier.size(18.dp),
                        )
                    },
                ) {
                    BasicText(
                        text = "Delete",
                        style = typography.callout.copy(color = colors.destructiveRed),
                    )
                }
            }
        }
    }

    movingNote?.let { target ->
        MoveFolderDialog(
            folders = state.availableMoveTargets,
            currentFolderId = target.folderId,
            onDismiss = { movingNote = null },
            onSelectFolder = { dest ->
                viewModel.moveNote(target.id, dest.id)
            },
        )
    }

    if (movingBatch) {
        MoveFolderDialog(
            folders = state.availableMoveTargets,
            currentFolderId = null,
            onDismiss = { movingBatch = false },
            onSelectFolder = { dest ->
                viewModel.moveSelectedNotes(dest.id)
            },
        )
    }

    val activePinMode = pinDialogMode
    val activePinTarget = pendingPinNote
    if (activePinMode != null && activePinTarget != null) {
        PinDialog(
            mode = activePinMode,
            biometricAvailable = biometricAvailable,
            biometricEnabled = state.biometricEnabled,
            onVerifyPin = viewModel::verifyPasscode,
            getLockoutSeconds = viewModel::lockoutRemainingSeconds,
            onSetupComplete = { pin, enableBio ->
                viewModel.setupPasscodeAndLock(activePinTarget.id, pin, enableBio)
                pinDialogMode = null
                pendingPinNote = null
                pendingAfterUnlock = null
            },
            onUnlockSuccess = {
                viewModel.markUnlocked(activePinTarget.id)
                pendingAfterUnlock?.invoke()
                pinDialogMode = null
                pendingPinNote = null
                pendingAfterUnlock = null
            },
            onRequestBiometric = {
                BiometricUnlockHelper.authenticate(
                    context = context,
                    title = "Unlock Note",
                    subtitle = activePinTarget.displayTitle(),
                    onSuccess = {
                        viewModel.markUnlocked(activePinTarget.id)
                        pendingAfterUnlock?.invoke()
                        pinDialogMode = null
                        pendingPinNote = null
                        pendingAfterUnlock = null
                    },
                    onFallbackToPasscode = {},
                )
            },
            onDismiss = {
                pinDialogMode = null
                pendingPinNote = null
                pendingAfterUnlock = null
            },
        )
    }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SwipeableNoteRow(
    note: Note,
    onBoundsChanged: (Rect) -> Unit,
    folderLabel: String?,
    isTrash: Boolean,
    isUnlocked: Boolean,
    isSelecting: Boolean,
    isSelected: Boolean,
    isFirstInGroup: Boolean,
    isLastInGroup: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onPinOrRestore: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val reducedMotion = AppTheme.reducedMotion
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val cardCorner = androidx.compose.foundation.shape.CornerSize(24.dp)
    val noCorner = CornerSize(0.dp)
    val rowShape = RoundedCornerShape(
        topStart = if (isFirstInGroup) cardCorner else noCorner,
        topEnd = if (isFirstInGroup) cardCorner else noCorner,
        bottomEnd = if (isLastInGroup) cardCorner else noCorner,
        bottomStart = if (isLastInGroup) cardCorner else noCorner,
    )

    val actionPanelWidthDp = if (isTrash) 136.dp else 196.dp
    val maxSwipePx = with(density) { actionPanelWidthDp.toPx() }
    val offsetX = remember(note.id) { Animatable(0f) }
    var rawDragX by remember(note.id) { mutableFloatStateOf(0f) }
    val velocityTracker = remember(note.id) { VelocityTracker() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(0.dp)),
    ) {
        // Hidden at offsetX == 0 so colored swipe tiles never bleed beneath translucent glass rows.
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(actionPanelWidthDp)
                .matchParentSize()
                .graphicsLayer { alpha = if (offsetX.value < -0.5f) 1f else 0f },
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(if (isTrash) colors.primary else colors.pinOrange)
                    .clickable {
                        scope.launch { offsetX.animateTo(0f, AppMotion.standardSpring(reducedMotion)) }
                        onPinOrRestore()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    imageVector = if (isTrash) NotesIcons.TrashRestore else NotesIcons.Pin,
                    contentDescription = if (isTrash) "Recover" else "Pin",
                    colorFilter = ColorFilter.tint(Color.White),
                    modifier = Modifier.size(20.dp),
                )
            }
            if (!isTrash) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(colors.moveViolet)
                        .clickable {
                            scope.launch { offsetX.animateTo(0f, AppMotion.standardSpring(reducedMotion)) }
                            onMove()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        imageVector = NotesIcons.Folder,
                        contentDescription = "Move",
                        colorFilter = ColorFilter.tint(Color.White),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(colors.destructiveRed)
                    .clickable {
                        scope.launch { offsetX.animateTo(0f, AppMotion.standardSpring(reducedMotion)) }
                        onDelete()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    imageVector = NotesIcons.Trash,
                    contentDescription = "Delete",
                    colorFilter = ColorFilter.tint(Color.White),
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Row(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .fillMaxWidth()
                .onGloballyPositioned { onBoundsChanged(it.boundsInRoot()) }
                .clip(rowShape)
                .background(colors.groupedCard)
                .pointerInput(isSelecting, maxSwipePx, reducedMotion) {
                    if (isSelecting) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = {
                            rawDragX = offsetX.value
                            velocityTracker.resetTracking()
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                            rawDragX += dragAmount
                            val rubber = -AppMotion.rubberBand(
                                offset = -rawDragX,
                                limit = maxSwipePx,
                                coefficient = 0.25f,
                            )
                            scope.launch {
                                offsetX.snapTo(rubber)
                            }
                        },
                        onDragEnd = {
                            val vx = velocityTracker.calculateVelocity().x
                            val projected = AppMotion.projectMomentum(
                                position = offsetX.value,
                                velocityPerSecond = vx,
                                decelerationRate = 0.990f,
                            )
                            val shouldOpen = offsetX.value < -maxSwipePx * 0.42f ||
                                (projected < -maxSwipePx * 0.65f && vx < -350f)
                            scope.launch {
                                val target = if (shouldOpen) -maxSwipePx else 0f
                                offsetX.animateTo(
                                    targetValue = target,
                                    animationSpec = AppMotion.standardSpring(reducedMotion),
                                    initialVelocity = if (reducedMotion) 0f else vx,
                                )
                            }
                        },
                        onDragCancel = {
                            scope.launch { offsetX.animateTo(0f, AppMotion.standardSpring(reducedMotion)) }
                        },
                    )
                }
                .combinedClickable(
                    onClick = {
                        if (offsetX.value < -10f) {
                            scope.launch { offsetX.animateTo(0f, AppMotion.standardSpring(reducedMotion)) }
                        } else {
                            onClick()
                        }
                    },
                    onLongClick = onLongClick,
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Selection circle grows in from the leading edge and pushes the text aside smoothly.
            AnimatedVisibility(
                visible = isSelecting,
                enter = AppMotion.slotEnter(reducedMotion),
                exit = AppMotion.slotExit(reducedMotion),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CouiSelectionCircle(selected = isSelected)
                    Spacer(modifier = Modifier.width(12.dp))
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (note.isLocked) {
                        Image(
                            imageVector = if (isUnlocked) NotesIcons.LockOpen else NotesIcons.LockClosed,
                            contentDescription = "Locked",
                            colorFilter = ColorFilter.tint(colors.primary),
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    BasicText(
                        text = note.displayTitle(),
                        style = typography.headline.copy(color = colors.labelPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicText(
                        text = DateFormatting.formatListTimestamp(note.updatedAt),
                        style = typography.subheadline.copy(color = colors.labelSecondary),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicText(
                        text = note.visibleSnippet(isUnlocked),
                        style = typography.subheadline.copy(color = colors.labelSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (folderLabel != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            imageVector = NotesIcons.Folder,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.labelSecondary),
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        BasicText(
                            text = folderLabel,
                            style = typography.caption.copy(color = colors.labelSecondary),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NoteGalleryCard(
    note: Note,
    onBoundsChanged: (Rect) -> Unit,
    isUnlocked: Boolean,
    isSelecting: Boolean,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val reducedMotion = AppTheme.reducedMotion
    val cardBorderWidth by animateDpAsState(
        targetValue = if (isSelected) 2.dp else 0.75.dp,
        animationSpec = AppMotion.standardSpring(reducedMotion),
        label = "GalleryCardBorderWidth",
    )
    val cardBorderColor by animateColorAsState(
        targetValue = if (isSelected) colors.primary else colors.galleryCardBorder,
        animationSpec = AppMotion.fastColorFade(reducedMotion),
        label = "GalleryCardBorderColor",
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.84f)
                .onGloballyPositioned { onBoundsChanged(it.boundsInRoot()) }
                .clip(CouiShapes.Card)
                .background(colors.groupedCard)
                .border(
                    width = cardBorderWidth,
                    color = cardBorderColor,
                    shape = CouiShapes.Card,
                )
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                .padding(12.dp),
        ) {
            if (note.isLocked && !isUnlocked) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        imageVector = NotesIcons.LockClosed,
                        contentDescription = "Locked",
                        colorFilter = ColorFilter.tint(colors.primary),
                        modifier = Modifier.size(28.dp),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    BasicText(
                        text = "Locked",
                        style = typography.footnote.copy(
                            color = colors.labelSecondary,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    BasicText(
                        text = note.displayTitle(),
                        style = typography.footnote.copy(
                            color = colors.labelPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    note.blocks.drop(1).take(5).forEach { block ->
                        val line = when (block) {
                            is NoteBlock.ChecklistBlock -> block.text.takeIf { it.isNotBlank() }
                                ?.let { "${if (block.isChecked) "☑" else "☐"} $it" }
                            is NoteBlock.TextBlock -> block.text.takeIf { it.isNotBlank() }
                                ?.let { com.notedpad.app.data.model.NoteLinkParser.displayText(it) }
                            is NoteBlock.TableBlock -> "Table (${block.rows.size}×${block.rows.firstOrNull()?.size ?: 0})"
                            is NoteBlock.ImageBlock -> block.caption.ifBlank { "Photo" }
                            is NoteBlock.SketchBlock -> if (block.strokes.isNotEmpty()) "Sketch" else null
                            is NoteBlock.AudioBlock -> block.label.ifBlank { "Voice Memo" }
                        }
                        if (line != null) {
                            BasicText(
                                text = line,
                                style = typography.caption.copy(color = colors.labelSecondary),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(bottom = 2.dp),
                            )
                        }
                    }
                }
            }

            // Fully qualified: the enclosing Column's scoped overload would otherwise be picked.
            androidx.compose.animation.AnimatedVisibility(
                visible = isSelecting,
                enter = AppMotion.popEnter(reducedMotion),
                exit = AppMotion.popExit(reducedMotion),
                modifier = Modifier.align(Alignment.BottomEnd),
            ) {
                CouiSelectionCircle(
                    selected = isSelected,
                    size = 20.dp,
                    checkColor = Color.Black,
                    idleFill = colors.groupedBackground,
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        BasicText(
            text = note.displayTitle(),
            style = typography.footnote.copy(
                color = colors.labelPrimary,
                fontWeight = FontWeight.SemiBold,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        BasicText(
            text = DateFormatting.formatListTimestamp(note.updatedAt),
            style = typography.caption.copy(
                color = colors.labelSecondary,
                textAlign = TextAlign.Center,
            ),
        )
    }
}

private enum class BottomBarMode { Selecting, EmptyTrash, Search, None }

fun shareMarkdown(context: android.content.Context, note: Note) {
    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(android.content.Intent.EXTRA_SUBJECT, note.displayTitle())
        putExtra(android.content.Intent.EXTRA_TEXT, note.toMarkdown())
    }
    context.startActivity(android.content.Intent.createChooser(intent, "Share Note"))
}
