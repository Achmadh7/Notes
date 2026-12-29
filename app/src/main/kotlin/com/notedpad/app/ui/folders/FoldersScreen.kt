package com.notedpad.app.ui.folders

import androidx.compose.animation.core.animateFloatAsState
import com.notedpad.app.ui.components.UiUiSelectionCircle
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import com.notedpad.app.ui.components.UiUiConfirmDialog
import com.notedpad.app.ui.components.UiUiContextMenu
import com.notedpad.app.ui.components.UiUiDropdownMode
import com.notedpad.app.ui.components.UiUiMenuRow
import com.notedpad.app.ui.components.UiUiToastKind
import com.notedpad.app.ui.components.LocalAppToastController
import com.notedpad.app.ui.components.rememberUiUiToastController
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notedpad.app.data.local.AppSettings
import com.notedpad.app.data.local.AppThemeMode
import com.notedpad.app.data.local.NEW_NOTE_START_STYLES
import com.notedpad.app.data.local.startStyleLabel
import com.notedpad.app.data.model.BlockStyle
import com.notedpad.app.data.model.Folder
import com.notedpad.app.data.model.FolderWithCount
import com.notedpad.app.data.model.Note
import com.notedpad.app.data.model.NoteSortOrder
import com.notedpad.app.data.model.PaperStyle
import com.notedpad.app.data.model.SmartFolderRule
import com.notedpad.app.data.model.TagWithCount
import com.notedpad.app.data.repository.AttachmentEntry
import com.notedpad.app.data.repository.AttachmentKind
import com.notedpad.app.ui.components.DateFormatting
import com.notedpad.app.ui.components.UiUiCountBadge
import com.notedpad.app.ui.components.UiUiDialogContainer
import com.notedpad.app.ui.components.UiUiGroupedCard
import com.notedpad.app.ui.components.UiUiHairlineDivider
import com.notedpad.app.ui.components.UiUiSwitch
import com.notedpad.app.ui.theme.UiUiMotion
import com.notedpad.app.ui.components.UiUiButton
import com.notedpad.app.ui.theme.UiUiMetrics
import com.notedpad.app.ui.components.UiUiSearchBottomBar
import com.notedpad.app.ui.components.UiUiSearchPillContent
import com.notedpad.app.ui.components.buildSearchLayerOptions
import com.notedpad.app.ui.components.UiUiSegmentedControl
import com.notedpad.app.ui.components.UiUiSelectDropdown
import com.notedpad.app.ui.components.UiUiSelectOption
import com.notedpad.app.ui.theme.UiUiShapes
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.notedpad.app.ui.components.UiUiTextField
import com.notedpad.app.ui.components.UiUiTextInputDialog
import com.notedpad.app.ui.components.LocalUiUiBackdrop
import com.notedpad.app.ui.components.appSharedBounds
import com.notedpad.app.ui.components.uiUiAmbientCanvas
import com.notedpad.app.ui.components.uiUiScrollEdgeEffect
import com.notedpad.app.ui.editor.NoteAudioStorage
import com.notedpad.app.ui.lock.BiometricUnlockHelper
import com.notedpad.app.ui.lock.PinDialog
import com.notedpad.app.ui.lock.PinPromptMode
import com.notedpad.app.ui.theme.NotesIcons
import com.notedpad.app.ui.theme.UiUiTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FoldersScreen(
    viewModel: FoldersViewModel,
    onOpenFolder: (folderId: String) -> Unit,
    onOpenNote: (noteId: String) -> Unit,
    onOpenTag: (tag: String) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography

    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 48
        }
    }

    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var showAttachmentsDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var settingsPinMode by remember { mutableStateOf<PinPromptMode?>(null) }
    var settingsPinAfterVerify by remember { mutableStateOf<(() -> Unit)?>(null) }
    val context = LocalContext.current
    val biometricAvailable = remember(context) { BiometricUnlockHelper.isAvailable(context) }
    var renamingFolder by remember { mutableStateOf<Folder?>(null) }
    // Hold a folder -> context menu next to it. Bounds in a plain map so scrolling doesn't recompose.
    var contextMenuFolder by remember { mutableStateOf<Folder?>(null) }
    var contextMenuFolderOpen by remember { mutableStateOf(false) }
    fun openFolderMenu(folder: Folder) {
        contextMenuFolder = folder
        contextMenuFolderOpen = true
    }
    val folderBounds = remember { HashMap<String, Rect>() }
    var pendingDeleteCount by remember { mutableStateOf(0) }
    val toastController = LocalAppToastController.current ?: rememberUiUiToastController()

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val reducedMotion = UiUiTheme.reducedMotion
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val dismissSearch = {
        focusManager.clearFocus()
        keyboardController?.hide()
        viewModel.setSearchActive(false)
    }

    BackHandler(enabled = state.isSearchActive, onBack = dismissSearch)
    BackHandler(enabled = state.isSelecting) { viewModel.setSelectionMode(false) }

    // The ViewModel clears results and query the moment search closes. Keep the last ones so the
    // search page fades out showing what the user saw, not the "Type to search" empty state.
    var retainedSearchResults by remember { mutableStateOf(state.searchResults) }
    var retainedSearchQuery by remember { mutableStateOf(state.searchQuery) }
    val shownSearchResults = if (state.isSearchActive) state.searchResults else retainedSearchResults
    val shownSearchQuery = if (state.isSearchActive) state.searchQuery else retainedSearchQuery
    SideEffect {
        if (state.isSearchActive) {
            retainedSearchResults = state.searchResults
            retainedSearchQuery = state.searchQuery
        }
    }
    val screenBg = colors.groupedBackground
    val screenBackdrop = rememberLayerBackdrop {
        drawRect(screenBg)
        drawContent()
    }
    val searchListState = rememberLazyListState()

    CompositionLocalProvider(LocalUiUiBackdrop provides screenBackdrop) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg),
    ) {
        CompositionLocalProvider(LocalUiUiBackdrop provides null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(screenBackdrop)
                .uiUiAmbientCanvas(
                    colors = colors,
                ),
        ) {
            AnimatedContent(
                targetState = state.isSearchActive,
                transitionSpec = {
                    val enterFade = UiUiMotion.fastFade(reducedMotion)
                    val exitFade = UiUiMotion.fastExit<Float>(reducedMotion)
                    fadeIn(enterFade) togetherWith fadeOut(exitFade)
                },
                label = "FoldersSearchCrossfade",
            ) { searchActive ->
                LazyColumn(
                    state = if (searchActive) searchListState else listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (searchActive) {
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
                        bottom = navBottomPadding + 96.dp,
                        start = 16.dp,
                        end = 16.dp,
                    ),
                ) {
                    if (!searchActive) {
                        item(key = "large_title") {
                            BasicText(
                                text = "Folders",
                                style = typography.largeTitle.copy(color = colors.labelPrimary),
                                modifier = Modifier.padding(start = 4.dp, bottom = 14.dp),
                            )
                        }

                        if (!state.isEditing && !state.isSelecting && state.recentNotes.isNotEmpty()) {
                            item(key = "recent_notes_header") {
                                BasicText(
                                    text = "RECENT NOTES",
                                    style = typography.caption.copy(
                                        color = colors.labelSecondary,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    modifier = Modifier.padding(start = 12.dp, bottom = 8.dp),
                                )
                            }
                            item(key = "recent_notes_card") {
                                UiUiGroupedCard(
                                    modifier = Modifier
                                        .animateItem()
                                        .padding(bottom = 18.dp),
                                ) {
                                    state.recentNotes.forEachIndexed { idx, recent ->
                                        val isUnlocked = !recent.isLocked || recent.id in state.unlockedNoteIds
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onOpenNote(recent.id) }
                                                .padding(horizontal = 16.dp, vertical = 11.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            BasicText(
                                                text = recent.displayTitle(),
                                                style = typography.callout.copy(
                                                    color = colors.labelPrimary,
                                                    fontWeight = FontWeight.Medium,
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            BasicText(
                                                text = if (!isUnlocked) "Locked" else DateFormatting.formatListTimestamp(recent.updatedAt),
                                                style = typography.caption.copy(color = colors.labelSecondary),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Image(
                                                imageVector = NotesIcons.ChevronRight,
                                                contentDescription = null,
                                                colorFilter = ColorFilter.tint(colors.labelTertiary),
                                                modifier = Modifier.size(15.dp),
                                            )
                                        }
                                        if (idx < state.recentNotes.lastIndex) {
                                            UiUiHairlineDivider(startInset = 16.dp)
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "section_header_icloud") {
                            BasicText(
                                text = "ON MY DEVICE",
                                style = typography.caption.copy(
                                    color = colors.labelSecondary,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp),
                            )
                        }

                        item(key = "primary_folders_card") {
                            UiUiGroupedCard(
                                modifier = Modifier.animateItem(),
                            ) {
                                val rows = state.folderTreeRows.ifEmpty {
                                    state.primaryFolders.map { FolderTreeRow(it, 0, false, true) }
                                }
                                rows.forEachIndexed { index, row ->
                                    FolderRow(
                                        item = row.item,
                                        depth = row.depth,
                                        hasChildren = row.hasChildren,
                                        isExpanded = row.isExpanded,
                                        isEditing = state.isEditing,
                                        isSelecting = state.isSelecting,
                                        isSelected = row.item.folder.id in state.selectedFolderIds,
                                        onToggleExpand = { viewModel.toggleFolderExpanded(row.item.folder.id) },
                                        onClick = {
                                            when {
                                                state.isSelecting -> viewModel.toggleFolderSelection(row.item.folder.id)
                                                state.isEditing && !row.item.folder.isSystem -> renamingFolder = row.item.folder
                                                else -> onOpenFolder(row.item.folder.id)
                                            }
                                        },
                                        onLongClick = if (state.isEditing || state.isSelecting) {
                                            null
                                        } else {
                                            { openFolderMenu(row.item.folder) }
                                        },
                                        onBoundsChanged = { folderBounds[row.item.folder.id] = it },
                                        onDelete = { viewModel.deleteFolder(row.item.folder.id) },
                                        onMoveUp = { viewModel.moveFolderOrder(row.item.folder.id, -1) },
                                        onMoveDown = { viewModel.moveFolderOrder(row.item.folder.id, 1) },
                                    )
                                    if (index < rows.lastIndex) {
                                        UiUiHairlineDivider(startInset = (52 + row.depth * 20).dp)
                                    }
                                }
                            }
                        }

                        if (state.attachmentsCount > 0) {
                            item(key = "attachments_spacer") {
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                            item(key = "attachments_card") {
                                UiUiGroupedCard(modifier = Modifier.animateItem()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showAttachmentsDialog = true }
                                            .padding(horizontal = 16.dp, vertical = 13.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Image(
                                            imageVector = NotesIcons.Photo,
                                            contentDescription = null,
                                            colorFilter = ColorFilter.tint(colors.primary),
                                            modifier = Modifier.size(21.dp),
                                        )
                                        Spacer(modifier = Modifier.width(14.dp))
                                        BasicText(
                                            text = "Attachments",
                                            style = typography.body.copy(color = colors.labelPrimary),
                                            modifier = Modifier.weight(1f),
                                        )
                                        UiUiCountBadge(value = state.attachmentsCount) { count ->
                                            BasicText(
                                                text = count.toString(),
                                                style = typography.subheadline.copy(
                                                    color = colors.labelSecondary,
                                                    fontWeight = FontWeight.Medium,
                                                ),
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Image(
                                            imageVector = NotesIcons.ChevronRight,
                                            contentDescription = null,
                                            colorFilter = ColorFilter.tint(colors.labelTertiary),
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }

                        state.deletedFolder?.let { deleted ->
                            item(key = "deleted_spacer") {
                                Spacer(modifier = Modifier.height(22.dp))
                            }
                            item(key = "deleted_card") {
                                UiUiGroupedCard(modifier = Modifier.animateItem()) {
                                    FolderRow(
                                        item = deleted,
                                        isEditing = false,
                                        isTrash = true,
                                        isSelecting = state.isSelecting,
                                        onClick = { if (!state.isSelecting) onOpenFolder(deleted.folder.id) },
                                        onDelete = {},
                                    )
                                }
                            }
                        }

                        if (state.tags.isNotEmpty()) {
                            item(key = "tags_header") {
                                Spacer(modifier = Modifier.height(22.dp))
                                BasicText(
                                    text = "TAGS",
                                    style = typography.caption.copy(
                                        color = colors.labelSecondary,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    modifier = Modifier.padding(start = 12.dp, bottom = 8.dp),
                                )
                            }
                            item(key = "tags_browser_card") {
                                UiUiGroupedCard(
                                    modifier = Modifier.animateItem(),
                                ) {
                                    FlowRow(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        state.tags.forEach { tagItem ->
                                            TagBrowserChip(
                                                item = tagItem,
                                                onClick = { onOpenTag(tagItem.tag) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        item(key = "search_header") {
                            BasicText(
                                text = "Search",
                                style = typography.largeTitle.copy(color = colors.labelPrimary),
                                modifier = Modifier.padding(start = 4.dp, bottom = 12.dp),
                            )
                        }

                        if (shownSearchResults.isEmpty()) {
                            item(key = "search_empty") {
                                Box(
                                    modifier = Modifier
                                        .animateItem()
                                        .fillMaxWidth()
                                        .padding(vertical = 48.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BasicText(
                                        text = if (shownSearchQuery.isBlank()) "Type to search across all notes"
                                        else "No matching notes",
                                        style = typography.subheadline.copy(color = colors.labelSecondary),
                                    )
                                }
                            }
                        } else {
                            item(key = "search_results_card") {
                                UiUiGroupedCard(
                                    modifier = Modifier.animateItem(),
                                ) {
                                    shownSearchResults.forEachIndexed { idx, note ->
                                        SearchResultRow(
                                            note = note,
                                            folderName = state.folderNameMap[note.folderId] ?: "Notes",
                                            isUnlocked = !note.isLocked || note.id in state.unlockedNoteIds,
                                            onClick = { onOpenNote(note.id) },
                                        )
                                        if (idx < shownSearchResults.lastIndex) {
                                            UiUiHairlineDivider(startInset = 16.dp)
                                        }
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
                .uiUiScrollEdgeEffect(
                    topHeight = statusPadding + 52.dp,
                    blurRadius = 12.dp,
                ),
        )

        val navSpring = UiUiMotion.smooth<Float>(reducedMotion)
        val navFade = tween<Float>(durationMillis = if (reducedMotion) 90 else 180)
        val slideSpring = UiUiMotion.smooth<androidx.compose.ui.unit.IntOffset>(reducedMotion)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = statusPadding + 8.dp, start = 16.dp, end = 16.dp),
        ) {
            AnimatedVisibility(
                visible = !state.isSearchActive,
                enter = if (reducedMotion) fadeIn(navFade) else scaleIn(navSpring, initialScale = 0.88f) + fadeIn(navFade),
                exit = if (reducedMotion) fadeOut(navFade) else scaleOut(navSpring, targetScale = 0.88f) + fadeOut(navFade),
                modifier = Modifier.align(Alignment.CenterStart),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UiUiButton(
                        onClick = { showCreateFolderDialog = true },
                        modifier = Modifier.size(UiUiMetrics.RowMedium),
                        shape = CircleShape,
                    ) {
                        Image(
                            imageVector = NotesIcons.FolderPlus,
                            contentDescription = "New Folder",
                            colorFilter = ColorFilter.tint(colors.primary),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    UiUiButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier.size(UiUiMetrics.RowMedium),
                        shape = CircleShape,
                    ) {
                        Image(
                            imageVector = NotesIcons.Settings,
                            contentDescription = "Settings",
                            colorFilter = ColorFilter.tint(colors.primary),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isScrolled && !state.isSearchActive,
                enter = if (reducedMotion) {
                    fadeIn(navFade)
                } else {
                    scaleIn(navSpring, initialScale = 0.84f) +
                        slideInVertically(slideSpring) { -it / 3 } +
                        fadeIn(navFade)
                },
                exit = if (reducedMotion) {
                    fadeOut(navFade)
                } else {
                    scaleOut(navSpring, targetScale = 0.84f) +
                        slideOutVertically(slideSpring) { -it / 3 } +
                        fadeOut(navFade)
                },
                modifier = Modifier.align(Alignment.Center),
            ) {
                BasicText(
                    text = "Folders",
                    style = typography.headline.copy(color = colors.labelPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 104.dp),
                )
            }

            AnimatedVisibility(
                visible = !state.isSearchActive,
                enter = if (reducedMotion) fadeIn(navFade) else scaleIn(navSpring, initialScale = 0.88f) + fadeIn(navFade),
                exit = if (reducedMotion) fadeOut(navFade) else scaleOut(navSpring, targetScale = 0.88f) + fadeOut(navFade),
                modifier = Modifier.align(Alignment.CenterEnd),
            ) {
                UiUiButton(
                    onClick = {
                        if (state.isSelecting) viewModel.setSelectionMode(false) else viewModel.toggleEditMode()
                    },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 72.dp)
                        .height(UiUiMetrics.RowMedium),
                    shape = UiUiShapes.Pill,
                ) {
                    AnimatedContent(
                        targetState = state.isEditing || state.isSelecting,
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(UiUiMotion.fastFade(true)) togetherWith fadeOut(UiUiMotion.fastExit(true))
                            } else {
                                (fadeIn(tween(160, easing = UiUiMotion.EaseOut)) +
                                    scaleIn(tween(180, easing = UiUiMotion.EaseOut), initialScale = 0.94f)) togetherWith
                                    (fadeOut(tween(120, easing = UiUiMotion.EaseOut)) +
                                        scaleOut(tween(120, easing = UiUiMotion.EaseOut), targetScale = 0.94f))
                            }
                        },
                        contentAlignment = Alignment.Center,
                        label = "FoldersEditDone",
                    ) { done ->
                        BasicText(
                            text = if (done) "Done" else "Edit",
                            style = typography.headline.copy(
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
            }
        }

        val searchLayers = remember(state.searchFilter) {
            buildSearchLayerOptions(state.searchFilter, viewModel::setSearchFilter)
        }

        val barReducedMotion = UiUiTheme.reducedMotion
        AnimatedContent(
            targetState = state.isSelecting,
            transitionSpec = { UiUiMotion.barSwap(barReducedMotion) },
            modifier = Modifier.align(Alignment.BottomCenter),
            contentAlignment = Alignment.BottomCenter,
            label = "FoldersBottomBar",
        ) { selecting ->
        if (selecting) {
            val count = state.selectedFolderIds.size
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    BasicText(
                        text = if (count == 0) "Select folders" else "$count Selected",
                        style = typography.subheadline.copy(color = colors.labelSecondary),
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
                UiUiButton(
                    onClick = { pendingDeleteCount = count },
                    enabled = count > 0,
                    modifier = Modifier.height(UiUiMetrics.RowLarge),
                    shape = UiUiShapes.Pill,
                    containerColor = if (count > 0) {
                        colors.destructiveRed.copy(alpha = if (colors.isDark) 0.28f else 0.18f)
                    } else {
                        null
                    },
                ) {
                    BasicText(
                        text = "Delete",
                        style = typography.headline.copy(
                            color = if (count > 0) colors.destructiveRed else colors.labelTertiary,
                        ),
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                }
            }
        } else {
        UiUiSearchBottomBar(
            isSearchActive = state.isSearchActive,
            layers = searchLayers,
            onActionClick = {
                val created = viewModel.createQuickNote()
                onOpenNote(created.id)
            },
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            searchContent = {
                UiUiSearchPillContent(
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
                    colorFilter = ColorFilter.tint(colors.onPrimary),
                    modifier = Modifier.size(22.dp),
                )
            },
        )
        }
        }
    }

    contextMenuFolder?.let { target ->
        val anchor = folderBounds[target.id]
        UiUiContextMenu(
            expanded = contextMenuFolderOpen,
            onDismissRequest = { contextMenuFolderOpen = false },
            anchorBounds = anchor,
            mode = if (anchor != null) UiUiDropdownMode.Anchored else UiUiDropdownMode.Center,
            alignment = if (anchor != null) Alignment.TopStart else Alignment.Center,
        ) {
            UiUiMenuRow(
                staggerIndex = 0,
                onClick = {
                    contextMenuFolderOpen = false
                    onOpenFolder(target.id)
                },
                trailing = {
                    Image(
                        imageVector = NotesIcons.Folder,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.primary),
                        modifier = Modifier.size(18.dp),
                    )
                },
            ) {
                BasicText(text = "Open", style = typography.callout.copy(color = colors.labelPrimary))
            }
            if (!target.isSystem) {
                UiUiHairlineDivider(startInset = 0.dp)
                UiUiMenuRow(
                    staggerIndex = 1,
                    onClick = {
                        contextMenuFolderOpen = false
                        viewModel.setSelectionMode(true)
                        viewModel.toggleFolderSelection(target.id)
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
                    BasicText(text = "Select", style = typography.callout.copy(color = colors.labelPrimary))
                }
                UiUiHairlineDivider(startInset = 0.dp)
                UiUiMenuRow(
                    staggerIndex = 2,
                    onClick = {
                        contextMenuFolderOpen = false
                        renamingFolder = target
                    },
                    trailing = {
                        Image(
                            imageVector = NotesIcons.SquareAndPencil,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.primary),
                            modifier = Modifier.size(18.dp),
                        )
                    },
                ) {
                    BasicText(text = "Rename", style = typography.callout.copy(color = colors.labelPrimary))
                }
                UiUiHairlineDivider(startInset = 0.dp)
                UiUiMenuRow(
                    staggerIndex = 3,
                    destructive = true,
                    onClick = {
                        contextMenuFolderOpen = false
                        viewModel.setSelectionMode(true)
                        viewModel.toggleFolderSelection(target.id)
                        pendingDeleteCount = 1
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
                    BasicText(text = "Delete", style = typography.callout.copy(color = colors.destructiveRed))
                }
            }
        }
    }

    if (pendingDeleteCount > 0) {
        val count = pendingDeleteCount
        UiUiConfirmDialog(
            title = if (count == 1) "Delete folder?" else "Delete $count folders?",
            message = "Notes inside will move to Recently Deleted.",
            confirmLabel = "Delete",
            onDismiss = {
                pendingDeleteCount = 0
                // Cancelling a single delete started from the hold menu leaves selection mode too.
                if (count == 1 && state.selectedFolderIds.size <= 1) viewModel.setSelectionMode(false)
            },
            // The dialog closes itself (animated) after onConfirm; onDismiss then resets the state.
            onConfirm = {
                val deleted = viewModel.deleteSelectedFolders()
                if (deleted > 0) {
                    toastController.show(
                        title = if (deleted == 1) "Folder deleted" else "$deleted folders deleted",
                        kind = UiUiToastKind.Delete,
                    )
                }
            },
        )
    }

    if (showCreateFolderDialog) {
        CreateFolderOrSmartDialog(
            parentCandidates = state.parentCandidates,
            availableTags = state.tags,
            onDismiss = { showCreateFolderDialog = false },
            onCreateFolder = { name, parentId ->
                viewModel.createFolder(name, parentId)
            },
            onCreateSmartFolder = { name, rule ->
                viewModel.createSmartFolder(name, rule)
            },
        )
    }

    renamingFolder?.let { target ->
        UiUiTextInputDialog(
            title = "Rename Folder",
            initialValue = target.name,
            placeholder = "Folder Name",
            confirmLabel = "Rename",
            onDismiss = { renamingFolder = null },
            onConfirm = { name ->
                viewModel.renameFolder(target.id, name)
            },
        )
    }

    if (showAttachmentsDialog) {
        val allAttachments = remember(state.attachmentsCount) { viewModel.collectAttachments() }
        AttachmentsBrowserDialog(
            items = allAttachments,
            onDismiss = { showAttachmentsDialog = false },
            onOpenNote = { noteId ->
                showAttachmentsDialog = false
                onOpenNote(noteId)
            },
        )
    }

    val activeSettingsPinMode = settingsPinMode
    val settingsLayerBackdrop = rememberLayerBackdrop()
    if (showSettingsDialog) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (activeSettingsPinMode != null) {
                        Modifier.layerBackdrop(settingsLayerBackdrop)
                    } else {
                        Modifier
                    },
                ),
        ) {
            NotesSettingsDialog(
                settings = state.settings,
                hasPasscode = state.hasPasscode,
                biometricAvailable = biometricAvailable,
                biometricEnabled = state.biometricEnabled,
                onSelectThemeMode = viewModel::setThemeMode,
                onToggleLightEditorPaper = viewModel::setUseLightEditorPaper,
                onSelectSortOrder = viewModel::setDefaultSortOrder,
                onSelectPaperStyle = viewModel::setDefaultPaperStyle,
                onSelectNewNoteStartStyle = viewModel::setNewNoteStartStyle,
                onToggleAutoSortChecklist = viewModel::setAutoSortChecklist,
                onToggleGroupByDate = viewModel::setGroupByDate,
                onToggleBiometric = viewModel::setBiometricEnabled,
                onSetPasscode = {
                    settingsPinAfterVerify = null
                    settingsPinMode = PinPromptMode.SETUP
                },
                onChangePasscode = {
                    settingsPinAfterVerify = { settingsPinMode = PinPromptMode.SETUP }
                    settingsPinMode = PinPromptMode.UNLOCK
                },
                onClearPasscode = {
                    settingsPinAfterVerify = {
                        viewModel.clearPasscode()
                        toastController.show(title = "Passcode cleared")
                    }
                    settingsPinMode = PinPromptMode.REMOVE_LOCK
                },
                onDismiss = { showSettingsDialog = false },
            )
        }
    }

    if (activeSettingsPinMode != null) {
        val stackedPinBackdrop = if (showSettingsDialog) {
            rememberCombinedBackdrop(screenBackdrop, settingsLayerBackdrop)
        } else {
            screenBackdrop
        }
        val runVerifiedAction: () -> Unit = {
            val next = settingsPinAfterVerify
            settingsPinMode = null
            settingsPinAfterVerify = null
            next?.invoke()
        }
        PinDialog(
            mode = activeSettingsPinMode,
            biometricAvailable = biometricAvailable,
            biometricEnabled = state.biometricEnabled,
            onVerifyPin = viewModel::verifyPasscode,
            getLockoutSeconds = viewModel::lockoutRemainingSeconds,
            backdrop = stackedPinBackdrop,
            onSetupComplete = { pin, enableBio ->
                viewModel.setupPasscode(pin, enableBio)
                settingsPinMode = null
                settingsPinAfterVerify = null
                toastController.show(title = "Passcode saved")
            },
            onUnlockSuccess = runVerifiedAction,
            onRequestBiometric = {
                BiometricUnlockHelper.authenticate(
                    context = context,
                    title = "Verify Passcode",
                    subtitle = "Confirm identity to update note lock settings.",
                    onSuccess = runVerifiedAction,
                    onFallbackToPasscode = {},
                )
            },
            onDismiss = {
                settingsPinMode = null
                settingsPinAfterVerify = null
            },
        )
    }
    }
}

@Composable
private fun TagBrowserChip(
    item: TagWithCount,
    onClick: () -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    Row(
        modifier = Modifier
            .clip(UiUiShapes.Chip)
            .background(colors.tertiaryFill)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                text = "#",
                style = typography.subheadline.copy(
                    color = colors.primary,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
            BasicText(
                text = item.tag,
                style = typography.subheadline.copy(
                    color = colors.labelPrimary,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
                softWrap = false,
            )
        }
        BasicText(
            text = item.noteCount.toString(),
            style = typography.caption.copy(color = colors.labelSecondary),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateFolderOrSmartDialog(
    parentCandidates: List<Folder>,
    availableTags: List<TagWithCount>,
    onDismiss: () -> Unit,
    onCreateFolder: (name: String, parentId: String?) -> Unit,
    onCreateSmartFolder: (name: String, rule: SmartFolderRule) -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    var modeTab by remember { mutableIntStateOf(0) } // 0 = Folder, 1 = Smart Folder
    var name by remember { mutableStateOf("") }
    var selectedParentId by remember { mutableStateOf<String?>(null) }

    var onlyPinned by remember { mutableStateOf(false) }
    var onlyLocked by remember { mutableStateOf(false) }
    var onlyWithChecklists by remember { mutableStateOf(false) }
    var onlyWithAttachments by remember { mutableStateOf(false) }
    var selectedTags by remember { mutableStateOf<Set<String>>(emptySet()) }

    val smartRule = SmartFolderRule(
        tags = selectedTags,
        onlyPinned = onlyPinned,
        onlyLocked = onlyLocked,
        onlyWithChecklists = onlyWithChecklists,
        onlyWithAttachments = onlyWithAttachments,
    )
    val canSave = name.isNotBlank() && (modeTab == 0 || !smartRule.isEmpty())
    var shakeTrigger by remember { mutableIntStateOf(0) }
    var nameError by remember { mutableStateOf<String?>(null) }

    UiUiDialogContainer(
        horizontalPadding = 16.dp,
        scrimMaxAlpha = 0.54f,
        cardTintAlpha = if (colors.isDark) 0.86f else 0.92f,
        cardShape = UiUiShapes.Dialog,
        onDismiss = onDismiss,
    ) { dismiss ->
        Column(
            modifier = Modifier
                .padding(18.dp)
                .animateContentSize(UiUiMotion.smooth(UiUiTheme.reducedMotion)),
        ) {
            BasicText(
                text = if (modeTab == 0) "New Folder" else "New Smart Folder",
                style = typography.title2.copy(
                    color = colors.labelPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = Modifier.height(14.dp))
            UiUiSegmentedControl(
                items = listOf("Folder", "Smart Folder"),
                selectedIndex = modeTab,
                onSelect = {
                    modeTab = it
                    nameError = null
                },
                labelOf = { it },
                iconOf = { if (it == "Folder") NotesIcons.Folder else NotesIcons.SmartFolder },
                height = 36.dp,
            )
            Spacer(modifier = Modifier.height(14.dp))
            UiUiTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (nameError != null) nameError = null
                },
                placeholder = if (modeTab == 0) "Folder Name" else "Smart Folder Name",
                accentColor = colors.primary,
                errorMessage = nameError,
                shakeTrigger = shakeTrigger,
                reserveErrorSpace = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            )

            Spacer(modifier = Modifier.height(4.dp))
            if (modeTab == 0) {
                if (parentCandidates.isNotEmpty()) {
                    val parentOptions = remember(parentCandidates) {
                        listOf(UiUiSelectOption<String?>(value = null, label = "Top Level")) +
                            parentCandidates.map { UiUiSelectOption<String?>(value = it.id, label = it.name) }
                    }
                    UiUiSelectDropdown(
                        options = parentOptions,
                        selectedValue = selectedParentId,
                        onSelect = { selectedParentId = it },
                        label = "Location",
                        placeholder = "Top Level",
                        accentColor = colors.primary,
                        rowLabel = "Inside",
                        rowIcon = NotesIcons.Folder,
                        triggerHeight = 46.dp,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
            } else {
                SectionCaption("Include Notes That Are")
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SmartRuleTile("Pinned", NotesIcons.Pin, onlyPinned, Modifier.weight(1f)) { onlyPinned = !onlyPinned }
                        SmartRuleTile("Locked", NotesIcons.LockClosed, onlyLocked, Modifier.weight(1f)) { onlyLocked = !onlyLocked }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SmartRuleTile("Checklists", NotesIcons.Checklist, onlyWithChecklists, Modifier.weight(1f)) {
                            onlyWithChecklists = !onlyWithChecklists
                        }
                        SmartRuleTile("Attachments", NotesIcons.Photo, onlyWithAttachments, Modifier.weight(1f)) {
                            onlyWithAttachments = !onlyWithAttachments
                        }
                    }
                }
                if (availableTags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    SectionCaption("Tags")
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        availableTags.take(6).forEach { tagItem ->
                            val active = tagItem.tag in selectedTags
                            FilterOptionChip("#${tagItem.tag}", active) {
                                selectedTags = if (active) selectedTags - tagItem.tag else selectedTags + tagItem.tag
                            }
                        }
                    }
                }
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
                    shape = UiUiShapes.Pill,
                ) {
                    BasicText(
                        text = "Cancel",
                        style = typography.headline.copy(
                            color = colors.labelPrimary,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
                // Stays tappable while incomplete so validation can explain why.
                UiUiButton(
                    onClick = {
                        when {
                            name.isBlank() -> {
                                nameError = "Enter a folder name."
                                shakeTrigger++
                            }
                            modeTab == 1 && smartRule.isEmpty() -> {
                                nameError = "Choose at least one rule or #tag."
                                shakeTrigger++
                            }
                            else -> {
                                if (modeTab == 0) onCreateFolder(name, selectedParentId)
                                else onCreateSmartFolder(name, smartRule)
                                dismiss()
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .graphicsLayer { alpha = if (canSave) 1f else 0.45f },
                    shape = UiUiShapes.Pill,
                    containerColor = colors.primary.copy(alpha = 0.88f),
                ) {
                    BasicText(
                        text = "Create",
                        style = typography.headline.copy(
                            color = colors.onPrimary,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionCaption(text: String) {
    val colors = UiUiTheme.colors
    BasicText(
        text = text,
        style = UiUiTheme.typography.footnote.copy(
            color = colors.labelSecondary,
            fontWeight = FontWeight.SemiBold,
        ),
        modifier = Modifier.padding(start = 2.dp, bottom = 8.dp),
    )
}

@Composable
private fun SmartRuleTile(
    label: String,
    icon: ImageVector,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onToggle: () -> Unit,
) {
    val colors = UiUiTheme.colors
    val reducedMotion = UiUiTheme.reducedMotion
    val shape = RoundedCornerShape(12.dp)
    val bg by animateColorAsState(
        targetValue = if (checked) {
            colors.primary.copy(alpha = if (colors.isDark) 0.18f else 0.20f)
        } else if (colors.isDark) {
            Color.White.copy(alpha = 0.07f)
        } else {
            Color.Black.copy(alpha = 0.05f)
        },
        animationSpec = UiUiMotion.fastColorFade(reducedMotion),
        label = "SmartRuleTileBg",
    )
    val checkAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = UiUiMotion.fastFade(reducedMotion),
        label = "SmartRuleTileCheck",
    )
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(shape)
            .background(bg)
            .border(
                width = if (checked) 1.dp else 0.dp,
                color = if (checked) colors.primary.copy(alpha = 0.45f) else Color.Transparent,
                shape = shape,
            )
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            imageVector = icon,
            contentDescription = null,
            colorFilter = ColorFilter.tint(if (checked) colors.primary else colors.labelSecondary),
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        BasicText(
            text = label,
            style = UiUiTheme.typography.subheadline.copy(color = colors.labelPrimary),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .size(18.dp)
                .graphicsLayer {
                    alpha = checkAlpha
                    val s = if (reducedMotion) 1f else 0.72f + 0.28f * checkAlpha
                    scaleX = s
                    scaleY = s
                }
                .clip(CircleShape)
                .background(colors.primary),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                imageVector = NotesIcons.Checkmark,
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color.Black),
                modifier = Modifier.size(12.dp),
            )
        }
    }
}

@Composable
private fun FilterOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    Box(
        modifier = Modifier
            .clip(UiUiShapes.Control)
            .background(
                if (selected) colors.primary.copy(alpha = if (colors.isDark) 0.24f else 0.20f)
                else if (colors.isDark) Color.White.copy(alpha = 0.08f)
                else Color.Black.copy(alpha = 0.05f),
            )
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) colors.primary.copy(alpha = 0.55f) else Color.Transparent,
                shape = UiUiShapes.Control,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp),
    ) {
        BasicText(
            text = label,
            style = typography.footnote.copy(
                color = if (selected) colors.primary else colors.labelPrimary,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderRow(
    item: FolderWithCount,
    depth: Int = 0,
    hasChildren: Boolean = false,
    isExpanded: Boolean = true,
    isEditing: Boolean,
    isTrash: Boolean = false,
    isSelecting: Boolean = false,
    isSelected: Boolean = false,
    onToggleExpand: () -> Unit = {},
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onBoundsChanged: ((Rect) -> Unit)? = null,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit = {},
    onMoveDown: () -> Unit = {},
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    // System folders (All Notes, Notes, Recently Deleted) cannot be selected.
    val selectable = isSelecting && !item.folder.isSystem
    val reducedMotion = UiUiTheme.reducedMotion
    val rowAlpha by animateFloatAsState(
        targetValue = if (isSelecting && !selectable) 0.45f else 1f,
        animationSpec = UiUiMotion.fastFade(reducedMotion),
        label = "FolderRowDim",
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 90f else 0f,
        animationSpec = UiUiMotion.smooth(reducedMotion),
        label = "FolderExpandChevron",
    )
    val icon = when {
        isTrash -> NotesIcons.Trash
        item.folder.isSmart -> NotesIcons.SmartFolder
        else -> NotesIcons.Folder
    }
    val iconTint = if (isTrash) colors.labelSecondary else colors.primary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onBoundsChanged != null) {
                    Modifier.onGloballyPositioned { onBoundsChanged(it.boundsInRoot()) }
                } else {
                    Modifier
                },
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .graphicsLayer { alpha = rowAlpha }
            .padding(
                start = (16 + depth * 20).dp,
                end = 16.dp,
                top = 13.dp,
                bottom = 13.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Leading slots grow in from the edge and push the folder icon aside.
        AnimatedVisibility(
            visible = isSelecting,
            enter = UiUiMotion.slotEnter(reducedMotion),
            exit = UiUiMotion.slotExit(reducedMotion),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                UiUiSelectionCircle(selected = isSelected)
                Spacer(modifier = Modifier.width(12.dp))
            }
        }
        AnimatedVisibility(
            visible = isEditing && !isSelecting && !item.folder.isSystem,
            enter = UiUiMotion.slotEnter(reducedMotion),
            exit = UiUiMotion.slotExit(reducedMotion),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(colors.destructiveRed)
                        .clickable(onClick = onDelete),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(10.dp)
                            .height(2.dp)
                            .background(Color.White),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
            }
        }

        Image(
            imageVector = icon,
            contentDescription = null,
            colorFilter = ColorFilter.tint(iconTint),
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))

        Box(modifier = Modifier.weight(1f)) {
            BasicText(
                text = item.folder.name,
                style = typography.body.copy(color = colors.labelPrimary),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.appSharedBounds("folder_title_${item.folder.id}", remeasure = false),
            )
        }

        // Single trailing slot swaps in place so the folder title never jumps sideways.
        val trailingMode = when {
            isSelecting -> 2
            isEditing && !item.folder.isSystem -> 1
            !isEditing -> 0
            else -> 2
        }
        Box(
            modifier = Modifier.defaultMinSize(minWidth = 52.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            AnimatedContent(
                targetState = trailingMode,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(UiUiMotion.fastFade(true)) togetherWith fadeOut(UiUiMotion.fastExit(true))
                    } else {
                        (fadeIn(tween(180, easing = UiUiMotion.EaseOut)) +
                            scaleIn(tween(200, easing = UiUiMotion.EaseOut), initialScale = 0.92f)) togetherWith
                            (fadeOut(tween(140, easing = UiUiMotion.EaseOut)) +
                                scaleOut(tween(140, easing = UiUiMotion.EaseOut), targetScale = 0.92f))
                    }
                },
                contentAlignment = Alignment.CenterEnd,
                label = "FolderRowTrailing",
            ) { mode ->
                when (mode) {
                    0 -> Row(verticalAlignment = Alignment.CenterVertically) {
                        UiUiCountBadge(
                            value = item.noteCount,
                        ) { count ->
                            BasicText(
                                text = count.toString(),
                                style = typography.subheadline.copy(
                                    color = colors.labelSecondary,
                                    fontWeight = FontWeight.Medium,
                                ),
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (hasChildren) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable(onClick = onToggleExpand),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    imageVector = NotesIcons.ChevronRight,
                                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                                    colorFilter = ColorFilter.tint(colors.primary),
                                    modifier = Modifier
                                        .size(16.dp)
                                        .graphicsLayer { rotationZ = chevronRotation },
                                )
                            }
                        } else {
                            Image(
                                imageVector = NotesIcons.ChevronRight,
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(colors.labelTertiary),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    1 -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onMoveUp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                imageVector = NotesIcons.ChevronUp,
                                contentDescription = "Move Up",
                                colorFilter = ColorFilter.tint(colors.labelSecondary),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onMoveDown),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                imageVector = NotesIcons.ChevronDown,
                                contentDescription = "Move Down",
                                colorFilter = ColorFilter.tint(colors.labelSecondary),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        BasicText(
                            text = "Rename",
                            style = typography.footnote.copy(
                                color = colors.primary,
                                fontWeight = FontWeight.Medium,
                            ),
                        )
                    }
                    else -> Spacer(modifier = Modifier.size(1.dp))
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    note: Note,
    folderName: String,
    isUnlocked: Boolean,
    onClick: () -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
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
            if (note.isPinned) {
                Image(
                    imageVector = NotesIcons.Pin,
                    contentDescription = "Pinned",
                    colorFilter = ColorFilter.tint(colors.pinOrange),
                    modifier = Modifier
                        .size(14.dp)
                        .padding(end = 2.dp),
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
                text = folderName,
                style = typography.caption.copy(color = colors.labelSecondary),
            )
        }
    }
}

@Composable
private fun AttachmentsBrowserDialog(
    items: List<AttachmentEntry>,
    onDismiss: () -> Unit,
    onOpenNote: (String) -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    var filter by remember { mutableStateOf(AttachmentKind.ALL) }
    val filtered = remember(items, filter) {
        if (filter == AttachmentKind.ALL) items else items.filter { it.kind == filter }
    }

    UiUiDialogContainer(
        horizontalPadding = 16.dp,
        scrimMaxAlpha = 0.56f,
        onDismiss = onDismiss,
    ) { dismiss ->
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    text = "Attachments",
                    style = typography.title2.copy(
                        color = colors.labelPrimary,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                UiUiButton(
                    onClick = dismiss,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 64.dp, minHeight = 44.dp)
                        .height(44.dp),
                    shape = UiUiShapes.Pill,
                ) {
                    BasicText(
                        text = "Done",
                        style = typography.headline.copy(
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp),
                    )
                }
            }

            UiUiSegmentedControl(
                items = AttachmentKind.entries,
                selectedIndex = AttachmentKind.entries.indexOf(filter),
                onSelect = { idx -> filter = AttachmentKind.entries[idx] },
                labelOf = { it.label },
            )

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = "No matching attachments",
                        style = typography.footnote.copy(color = colors.labelSecondary),
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filtered.size, key = { idx -> filtered[idx].id }) { idx ->
                        val item = filtered[idx]
                        val icon = when (item.kind) {
                            AttachmentKind.PHOTO -> NotesIcons.Photo
                            AttachmentKind.SKETCH -> NotesIcons.SketchPen
                            AttachmentKind.AUDIO -> NotesIcons.Mic
                            AttachmentKind.ALL -> NotesIcons.Photo
                        }
                        val subtitle = when (item.kind) {
                            AttachmentKind.AUDIO -> NoteAudioStorage.formatDuration(item.durationMs)
                            AttachmentKind.SKETCH -> "Vector Sketch"
                            AttachmentKind.PHOTO -> item.caption.ifBlank { "Photo" }
                            AttachmentKind.ALL -> ""
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(UiUiShapes.Control)
                                .background(
                                    if (colors.isDark) Color.White.copy(alpha = 0.06f)
                                    else Color.Black.copy(alpha = 0.04f),
                                )
                                .clickable { onOpenNote(item.noteId) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Image(
                                imageVector = icon,
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(colors.primary),
                                modifier = Modifier.size(18.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                BasicText(
                                    text = item.noteTitle,
                                    style = typography.callout.copy(
                                        color = colors.labelPrimary,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                BasicText(
                                    text = "$subtitle · ${DateFormatting.formatListTimestamp(item.updatedAt)}",
                                    style = typography.caption.copy(color = colors.labelSecondary),
                                    maxLines = 1,
                                )
                            }
                            Image(
                                imageVector = NotesIcons.ChevronRight,
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(colors.labelTertiary),
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesSettingsDialog(
    settings: AppSettings,
    hasPasscode: Boolean,
    biometricAvailable: Boolean,
    biometricEnabled: Boolean,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onToggleLightEditorPaper: (Boolean) -> Unit,
    onSelectSortOrder: (NoteSortOrder) -> Unit,
    onSelectPaperStyle: (PaperStyle) -> Unit,
    onSelectNewNoteStartStyle: (BlockStyle) -> Unit,
    onToggleAutoSortChecklist: (Boolean) -> Unit,
    onToggleGroupByDate: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onSetPasscode: () -> Unit,
    onChangePasscode: () -> Unit,
    onClearPasscode: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography

    UiUiDialogContainer(
        horizontalPadding = 16.dp,
        scrimMaxAlpha = 0.56f,
        onDismiss = onDismiss,
    ) { dismiss ->
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    text = "Notes Settings",
                    style = typography.title2.copy(
                        color = colors.labelPrimary,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                UiUiButton(
                    onClick = dismiss,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 64.dp, minHeight = 44.dp)
                        .height(44.dp),
                    shape = UiUiShapes.Pill,
                ) {
                    BasicText(
                        text = "Done",
                        style = typography.headline.copy(
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BasicText(
                    text = "APPEARANCE",
                    style = typography.caption.copy(
                        color = colors.labelSecondary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
                UiUiSegmentedControl(
                    items = AppThemeMode.entries,
                    selectedIndex = AppThemeMode.entries.indexOf(settings.themeMode),
                    onSelect = { idx -> onSelectThemeMode(AppThemeMode.entries[idx]) },
                    labelOf = { it.label },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    text = "Light Note Background",
                    style = typography.callout.copy(color = colors.labelPrimary),
                    modifier = Modifier.weight(1f),
                )
                UiUiSwitch(
                    checked = settings.useLightEditorPaper,
                    onCheckedChange = onToggleLightEditorPaper,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BasicText(
                    text = "DEFAULT SORT ORDER",
                    style = typography.caption.copy(
                        color = colors.labelSecondary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
                UiUiSegmentedControl(
                    items = NoteSortOrder.entries,
                    selectedIndex = NoteSortOrder.entries.indexOf(settings.defaultSortOrder),
                    onSelect = { idx -> onSelectSortOrder(NoteSortOrder.entries[idx]) },
                    labelOf = { it.label },
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BasicText(
                    text = "DEFAULT PAPER STYLE",
                    style = typography.caption.copy(
                        color = colors.labelSecondary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
                UiUiSegmentedControl(
                    items = PaperStyle.entries,
                    selectedIndex = PaperStyle.entries.indexOf(settings.defaultPaperStyle),
                    onSelect = { idx -> onSelectPaperStyle(PaperStyle.entries[idx]) },
                    labelOf = { it.label },
                )
            }

            UiUiSelectDropdown(
                options = NEW_NOTE_START_STYLES.map { UiUiSelectOption(it, it.startStyleLabel()) },
                selectedValue = settings.newNoteStartStyle,
                onSelect = onSelectNewNoteStartStyle,
                label = "NEW NOTES START WITH",
                triggerHeight = UiUiMetrics.RowLarge,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    text = "Auto-Sort Checked Items",
                    style = typography.callout.copy(color = colors.labelPrimary),
                    modifier = Modifier.weight(1f),
                )
                UiUiSwitch(
                    checked = settings.autoSortChecklist,
                    onCheckedChange = onToggleAutoSortChecklist,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    text = "Group Notes by Date",
                    style = typography.callout.copy(color = colors.labelPrimary),
                    modifier = Modifier.weight(1f),
                )
                UiUiSwitch(
                    checked = settings.groupByDate,
                    onCheckedChange = onToggleGroupByDate,
                )
            }

            UiUiHairlineDivider(startInset = 0.dp, endInset = 0.dp)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BasicText(
                    text = "PASSCODE & LOCK",
                    style = typography.caption.copy(
                        color = colors.labelSecondary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )

                if (!hasPasscode) {
                    UiUiButton(
                        onClick = onSetPasscode,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = UiUiShapes.Pill,
                    ) {
                        BasicText(
                            text = "Set Passcode",
                            style = typography.callout.copy(
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                } else {
                    if (biometricAvailable) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BasicText(
                                text = "Unlock with Biometrics",
                                style = typography.callout.copy(color = colors.labelPrimary),
                                modifier = Modifier.weight(1f),
                            )
                            UiUiSwitch(
                                checked = biometricEnabled,
                                onCheckedChange = onToggleBiometric,
                            )
                        }
                    }

                    UiUiButton(
                        onClick = onChangePasscode,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = UiUiShapes.Pill,
                    ) {
                        BasicText(
                            text = "Change Passcode",
                            style = typography.callout.copy(
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }

                    UiUiButton(
                        onClick = onClearPasscode,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = UiUiShapes.Pill,
                        containerColor = colors.destructiveRed.copy(alpha = if (colors.isDark) 0.24f else 0.16f),
                    ) {
                        BasicText(
                            text = "Clear Notes Passcode",
                            style = typography.callout.copy(
                                color = colors.destructiveRed,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                }
            }
        }
    }
}
