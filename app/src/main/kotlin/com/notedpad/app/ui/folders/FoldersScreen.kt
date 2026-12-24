package com.notedpad.app.ui.folders

import androidx.compose.animation.core.animateFloatAsState
import com.notedpad.app.ui.components.CouiSelectionCircle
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
import com.notedpad.app.ui.components.CouiConfirmDialog
import com.notedpad.app.ui.components.CouiContextMenu
import com.notedpad.app.ui.components.CouiDropdownMode
import com.notedpad.app.ui.components.CouiMenuRow
import com.notedpad.app.ui.components.CouiToastKind
import com.notedpad.app.ui.components.LocalAppToastController
import com.notedpad.app.ui.components.rememberCouiToastController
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
import android.os.Build
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notedpad.app.data.local.AccentPreset
import com.notedpad.app.data.local.AppSettings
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
import com.notedpad.app.ui.components.CouiCountBadge
import com.notedpad.app.ui.components.CouiDialogContainer
import com.notedpad.app.ui.components.CouiCard
import com.notedpad.app.ui.components.CouiHairlineDivider
import com.notedpad.app.ui.components.CouiSwitch
import com.notedpad.app.ui.theme.AppMotion
import com.notedpad.app.ui.components.CouiGlassPillButton
import com.notedpad.app.ui.theme.CouiRowHeights
import com.notedpad.app.ui.components.CouiSearchBottomBar
import com.notedpad.app.ui.components.CouiSearchPillContent
import com.notedpad.app.ui.components.buildSearchLayerOptions
import com.notedpad.app.ui.components.CouiSegmentedTabs
import com.notedpad.app.ui.components.CouiSelectDropdown
import com.notedpad.app.ui.components.CouiSelectOption
import com.notedpad.app.ui.theme.CouiShapes
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.notedpad.app.ui.components.CouiTextInput
import com.notedpad.app.ui.components.CouiTextInputDialog
import com.notedpad.app.ui.components.LocalLiquidBackdrop
import com.notedpad.app.ui.components.appSharedBounds
import com.notedpad.app.ui.components.liquidAmbientCanvas
import com.notedpad.app.ui.components.couiTopAppBarGlow
import com.notedpad.app.ui.editor.NoteAudioStorage
import com.notedpad.app.ui.theme.NotesIcons
import com.notedpad.app.ui.theme.AppTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FoldersScreen(
    viewModel: FoldersViewModel,
    onOpenFolder: (folderId: String) -> Unit,
    onOpenNote: (noteId: String) -> Unit,
    onOpenTag: (tag: String) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = AppTheme.colors
    val typography = AppTheme.typography

    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 48
        }
    }

    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var showAttachmentsDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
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
    val toastController = LocalAppToastController.current ?: rememberCouiToastController()

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val reducedMotion = AppTheme.reducedMotion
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
            AnimatedContent(
                targetState = state.isSearchActive,
                transitionSpec = {
                    val enterFade = AppMotion.fastFade(reducedMotion)
                    val exitFade = AppMotion.fastExit<Float>(reducedMotion)
                    fadeIn(enterFade) togetherWith fadeOut(exitFade)
                },
                label = "FoldersSearchCrossfade",
            ) { searchActive ->
                LazyColumn(
                    state = if (searchActive) rememberLazyListState() else listState,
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
                                CouiCard(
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
                                            CouiHairlineDivider(startInset = 16.dp)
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
                            // Sub-folders expanding/collapsing resize the card smoothly.
                            CouiCard(
                                modifier = Modifier
                                    .animateItem()
                                    .animateContentSize(AppMotion.standardSpring(reducedMotion)),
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
                                        CouiHairlineDivider(startInset = (52 + row.depth * 20).dp)
                                    }
                                }
                            }
                        }

                        if (state.attachmentsCount > 0) {
                            item(key = "attachments_spacer") {
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                            item(key = "attachments_card") {
                                CouiCard(modifier = Modifier.animateItem()) {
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
                                        CouiCountBadge(value = state.attachmentsCount) { count ->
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
                                CouiCard(modifier = Modifier.animateItem()) {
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
                                CouiCard(
                                    modifier = Modifier
                                        .animateItem()
                                        .animateContentSize(AppMotion.standardSpring(reducedMotion)),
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
                                CouiCard(
                                    modifier = Modifier
                                        .animateItem()
                                        .animateContentSize(AppMotion.standardSpring(reducedMotion)),
                                ) {
                                    shownSearchResults.forEachIndexed { idx, note ->
                                        SearchResultRow(
                                            note = note,
                                            folderName = state.folderNameMap[note.folderId] ?: "Notes",
                                            isUnlocked = !note.isLocked || note.id in state.unlockedNoteIds,
                                            onClick = { onOpenNote(note.id) },
                                        )
                                        if (idx < shownSearchResults.lastIndex) {
                                            CouiHairlineDivider(startInset = 16.dp)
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
                .couiTopAppBarGlow(
                    edgeColor = screenBg,
                    fromBottom = false,
                    blurDp = 8.dp,
                ),
        )

        val navSpring = AppMotion.standardSpring<Float>(reducedMotion)
        val navFade = tween<Float>(durationMillis = if (reducedMotion) 90 else 180)
        val slideSpring = AppMotion.standardSpring<androidx.compose.ui.unit.IntOffset>(reducedMotion)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = statusPadding + 8.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            AnimatedVisibility(
                visible = !state.isSearchActive,
                enter = if (reducedMotion) fadeIn(navFade) else scaleIn(navSpring, initialScale = 0.88f) + fadeIn(navFade),
                exit = if (reducedMotion) fadeOut(navFade) else scaleOut(navSpring, targetScale = 0.88f) + fadeOut(navFade),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CouiGlassPillButton(
                        onClick = { showCreateFolderDialog = true },
                        modifier = Modifier.size(CouiRowHeights.Medium),
                        shape = CircleShape,
                    ) {
                        Image(
                            imageVector = NotesIcons.FolderPlus,
                            contentDescription = "New Folder",
                            colorFilter = ColorFilter.tint(colors.primary),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    CouiGlassPillButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier.size(CouiRowHeights.Medium),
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
            ) {
                BasicText(
                    text = "Folders",
                    style = typography.headline.copy(color = colors.labelPrimary),
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }

            AnimatedVisibility(
                visible = !state.isSearchActive,
                enter = if (reducedMotion) fadeIn(navFade) else scaleIn(navSpring, initialScale = 0.88f) + fadeIn(navFade),
                exit = if (reducedMotion) fadeOut(navFade) else scaleOut(navSpring, targetScale = 0.88f) + fadeOut(navFade),
            ) {
                CouiGlassPillButton(
                    onClick = {
                        if (state.isSelecting) viewModel.setSelectionMode(false) else viewModel.toggleEditMode()
                    },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 72.dp)
                        .height(CouiRowHeights.Medium),
                    shape = CouiShapes.Pill,
                ) {
                    AnimatedContent(
                        targetState = state.isEditing || state.isSelecting,
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(AppMotion.fastFade(true)) togetherWith fadeOut(AppMotion.fastExit(true))
                            } else {
                                (fadeIn(tween(160, easing = AppMotion.COUIMoveEase)) +
                                    scaleIn(tween(180, easing = AppMotion.COUIMoveEase), initialScale = 0.94f)) togetherWith
                                    (fadeOut(tween(120, easing = AppMotion.COUIMoveEase)) +
                                        scaleOut(tween(120, easing = AppMotion.COUIMoveEase), targetScale = 0.94f))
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

        val barReducedMotion = AppTheme.reducedMotion
        AnimatedContent(
            targetState = state.isSelecting,
            transitionSpec = { AppMotion.barSwap(barReducedMotion) },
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
                CouiGlassPillButton(
                    onClick = { pendingDeleteCount = count },
                    enabled = count > 0,
                    modifier = Modifier.height(CouiRowHeights.Large),
                    shape = CouiShapes.Pill,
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
        CouiSearchBottomBar(
            isSearchActive = state.isSearchActive,
            layers = searchLayers,
            onActionClick = {
                val created = viewModel.createQuickNote()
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
        }
    }

    contextMenuFolder?.let { target ->
        val anchor = folderBounds[target.id]
        CouiContextMenu(
            expanded = contextMenuFolderOpen,
            onDismissRequest = { contextMenuFolderOpen = false },
            anchorBounds = anchor,
            mode = if (anchor != null) CouiDropdownMode.Anchored else CouiDropdownMode.Center,
            alignment = if (anchor != null) Alignment.TopStart else Alignment.Center,
        ) {
            CouiMenuRow(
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
                CouiHairlineDivider(startInset = 0.dp)
                CouiMenuRow(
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
                CouiHairlineDivider(startInset = 0.dp)
                CouiMenuRow(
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
                CouiHairlineDivider(startInset = 0.dp)
                CouiMenuRow(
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
        CouiConfirmDialog(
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
                        kind = CouiToastKind.Delete,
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
        CouiTextInputDialog(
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

    if (showSettingsDialog) {
        NotesSettingsDialog(
            settings = state.settings,
            hasPasscode = state.hasPasscode,
            onSelectSortOrder = viewModel::setDefaultSortOrder,
            onSelectPaperStyle = viewModel::setDefaultPaperStyle,
            onToggleAutoSortChecklist = viewModel::setAutoSortChecklist,
            onToggleGroupByDate = viewModel::setGroupByDate,
            onSelectAccentPreset = viewModel::setAccentPreset,
            onClearPasscode = {
                viewModel.clearPasscode()
                toastController.show(title = "Passcode cleared")
            },
            onDismiss = { showSettingsDialog = false },
        )
    }
    }
}

@Composable
private fun TagBrowserChip(
    item: TagWithCount,
    onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    Row(
        modifier = Modifier
            .clip(CouiShapes.Chip)
            .background(colors.container8)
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
    val colors = AppTheme.colors
    val typography = AppTheme.typography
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

    CouiDialogContainer(
        horizontalPadding = 16.dp,
        scrimMaxAlpha = 0.54f,
        cardColor = colors.groupedCardElevated,
        cardTintAlpha = if (colors.isDark) 0.88f else 0.94f,
        cardBlurDp = 24.dp,
        cardShape = CouiShapes.Dialog,
        backdropBrightness = if (colors.isDark) -0.06f else 0.04f,
        backdropContrast = 0.84f,
        backdropSaturation = 1.25f,
        onDismiss = onDismiss,
    ) { dismiss ->
        Column(
            modifier = Modifier
                .padding(18.dp)
                .animateContentSize(AppMotion.standardSpring(AppTheme.reducedMotion)),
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
            CouiSegmentedTabs(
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
            CouiTextInput(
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
                        listOf(CouiSelectOption<String?>(value = null, label = "Top Level")) +
                            parentCandidates.map { CouiSelectOption<String?>(value = it.id, label = it.name) }
                    }
                    CouiSelectDropdown(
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
                CouiGlassPillButton(
                    onClick = dismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = CouiShapes.Pill,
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
                CouiGlassPillButton(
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
                    shape = CouiShapes.Pill,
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
    val colors = AppTheme.colors
    BasicText(
        text = text,
        style = AppTheme.typography.footnote.copy(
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
    val colors = AppTheme.colors
    val reducedMotion = AppTheme.reducedMotion
    val shape = RoundedCornerShape(12.dp)
    val bg by animateColorAsState(
        targetValue = if (checked) {
            colors.primary.copy(alpha = if (colors.isDark) 0.18f else 0.20f)
        } else if (colors.isDark) {
            Color.White.copy(alpha = 0.07f)
        } else {
            Color.Black.copy(alpha = 0.05f)
        },
        animationSpec = AppMotion.fastColorFade(reducedMotion),
        label = "SmartRuleTileBg",
    )
    val checkAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = AppMotion.fastFade(reducedMotion),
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
            style = AppTheme.typography.subheadline.copy(color = colors.labelPrimary),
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
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    Box(
        modifier = Modifier
            .clip(CouiShapes.Control)
            .background(
                if (selected) colors.primary.copy(alpha = if (colors.isDark) 0.24f else 0.20f)
                else if (colors.isDark) Color.White.copy(alpha = 0.08f)
                else Color.Black.copy(alpha = 0.05f),
            )
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) colors.primary.copy(alpha = 0.55f) else Color.Transparent,
                shape = CouiShapes.Control,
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
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    // System folders (All Notes, Notes, Recently Deleted) cannot be selected.
    val selectable = isSelecting && !item.folder.isSystem
    val reducedMotion = AppTheme.reducedMotion
    val rowAlpha by animateFloatAsState(
        targetValue = if (isSelecting && !selectable) 0.45f else 1f,
        animationSpec = AppMotion.fastFade(reducedMotion),
        label = "FolderRowDim",
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 90f else 0f,
        animationSpec = AppMotion.standardSpring(reducedMotion),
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
            enter = AppMotion.slotEnter(reducedMotion),
            exit = AppMotion.slotExit(reducedMotion),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CouiSelectionCircle(selected = isSelected)
                Spacer(modifier = Modifier.width(12.dp))
            }
        }
        AnimatedVisibility(
            visible = isEditing && !isSelecting && !item.folder.isSystem,
            enter = AppMotion.slotEnter(reducedMotion),
            exit = AppMotion.slotExit(reducedMotion),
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
                        fadeIn(AppMotion.fastFade(true)) togetherWith fadeOut(AppMotion.fastExit(true))
                    } else {
                        (fadeIn(tween(180, easing = AppMotion.COUIMoveEase)) +
                            scaleIn(tween(200, easing = AppMotion.COUIMoveEase), initialScale = 0.92f)) togetherWith
                            (fadeOut(tween(140, easing = AppMotion.COUIMoveEase)) +
                                scaleOut(tween(140, easing = AppMotion.COUIMoveEase), targetScale = 0.92f))
                    }
                },
                contentAlignment = Alignment.CenterEnd,
                label = "FolderRowTrailing",
            ) { mode ->
                when (mode) {
                    0 -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CouiCountBadge(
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
    val colors = AppTheme.colors
    val typography = AppTheme.typography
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
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    var filter by remember { mutableStateOf(AttachmentKind.ALL) }
    val filtered = remember(items, filter) {
        if (filter == AttachmentKind.ALL) items else items.filter { it.kind == filter }
    }

    CouiDialogContainer(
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
                BasicText(
                    text = "Done",
                    style = typography.headline.copy(
                        color = colors.primary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    modifier = Modifier.clickable(onClick = dismiss),
                )
            }

            CouiSegmentedTabs(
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
                                .clip(CouiShapes.Control)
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
    onSelectSortOrder: (NoteSortOrder) -> Unit,
    onSelectPaperStyle: (PaperStyle) -> Unit,
    onToggleAutoSortChecklist: (Boolean) -> Unit,
    onToggleGroupByDate: (Boolean) -> Unit,
    onSelectAccentPreset: (AccentPreset) -> Unit,
    onClearPasscode: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography

    CouiDialogContainer(
        horizontalPadding = 16.dp,
        scrimMaxAlpha = 0.56f,
        onDismiss = onDismiss,
    ) { dismiss ->
        Column(
            modifier = Modifier.padding(18.dp),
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
                BasicText(
                    text = "Done",
                    style = typography.headline.copy(
                        color = colors.primary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    modifier = Modifier.clickable(onClick = dismiss),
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
                CouiSegmentedTabs(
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
                CouiSegmentedTabs(
                    items = PaperStyle.entries,
                    selectedIndex = PaperStyle.entries.indexOf(settings.defaultPaperStyle),
                    onSelect = { idx -> onSelectPaperStyle(PaperStyle.entries[idx]) },
                    labelOf = { it.label },
                )
            }

            val accentOptions = remember {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    AccentPreset.entries
                } else {
                    AccentPreset.entries.filter { it != AccentPreset.MONET }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BasicText(
                    text = "THEME ACCENT",
                    style = typography.caption.copy(
                        color = colors.labelSecondary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
                CouiSegmentedTabs(
                    items = accentOptions,
                    selectedIndex = accentOptions.indexOf(settings.accentPreset).coerceAtLeast(0),
                    onSelect = { idx -> onSelectAccentPreset(accentOptions[idx]) },
                    labelOf = { it.label },
                )
            }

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
                CouiSwitch(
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
                CouiSwitch(
                    checked = settings.groupByDate,
                    onCheckedChange = onToggleGroupByDate,
                )
            }

            if (hasPasscode) {
                CouiGlassPillButton(
                    onClick = onClearPasscode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(CouiRowHeights.Medium),
                    shape = CouiShapes.Pill,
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
