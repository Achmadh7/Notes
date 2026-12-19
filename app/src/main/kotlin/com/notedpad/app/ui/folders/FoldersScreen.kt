package com.notedpad.app.ui.folders

import androidx.compose.animation.core.animateFloatAsState
import com.notedpad.app.ui.components.IosSelectionCircle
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
import com.notedpad.app.ui.components.IosConfirmDialog
import com.notedpad.app.ui.components.IosContextMenu
import com.notedpad.app.ui.components.IosDropdownMode
import com.notedpad.app.ui.components.IosMenuRow
import com.notedpad.app.ui.components.IosToastKind
import com.notedpad.app.ui.components.LocalAppToastController
import com.notedpad.app.ui.components.rememberIosToastController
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notedpad.app.data.model.Folder
import com.notedpad.app.data.model.FolderWithCount
import com.notedpad.app.data.model.Note
import com.notedpad.app.data.model.SmartFolderRule
import com.notedpad.app.data.model.TagWithCount
import com.notedpad.app.data.repository.SearchFilter
import com.notedpad.app.ui.components.DateFormatting
import com.notedpad.app.ui.components.IosCheckbox
import com.notedpad.app.ui.components.IosCheckboxShape
import com.notedpad.app.ui.components.IosCountBadge
import com.notedpad.app.ui.components.IosDialogContainer
import com.notedpad.app.ui.components.IosGroupedCard
import com.notedpad.app.ui.components.IosHairlineDivider
import com.notedpad.app.ui.components.IosMotion
import com.notedpad.app.ui.components.IosPillButton
import com.notedpad.app.ui.components.IosRowHeights
import com.notedpad.app.ui.components.IosSearchBottomBar
import com.notedpad.app.ui.components.IosSearchLayerOption
import com.notedpad.app.ui.components.IosSearchPillContent
import com.notedpad.app.ui.components.IosSegmentedTabs
import com.notedpad.app.ui.components.IosSelectDropdown
import com.notedpad.app.ui.components.IosSelectOption
import com.notedpad.app.ui.components.IosShapes
import com.notedpad.app.ui.components.IosSurfaceCard
import com.notedpad.app.ui.components.IosTextInput
import com.notedpad.app.ui.components.IosTextInputDialog
import com.notedpad.app.ui.components.LocalAppBackdrop
import com.notedpad.app.ui.components.ScrollEdgeFadeMask
import com.notedpad.app.ui.components.TactileKey
import com.notedpad.app.ui.components.glassSpecularBorder
import com.notedpad.app.ui.components.iosSharedBounds
import com.notedpad.app.ui.theme.NotesIcons
import com.notedpad.app.ui.theme.NotesTheme
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FoldersScreen(
    viewModel: FoldersViewModel,
    onOpenFolder: (folderId: String) -> Unit,
    onOpenNote: (noteId: String) -> Unit,
    onOpenTag: (tag: String) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = NotesTheme.colors
    val typography = NotesTheme.typography

    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 48
        }
    }

    var showCreateFolderDialog by remember { mutableStateOf(false) }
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
    val toastController = LocalAppToastController.current ?: rememberIosToastController()

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val reducedMotion = NotesTheme.reducedMotion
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
    val bgColor = colors.groupedBackground
    val screenBackdrop = rememberLayerBackdrop {
        drawRect(bgColor)
        drawContent()
    }

    CompositionLocalProvider(LocalAppBackdrop provides screenBackdrop) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.groupedBackground)
                .layerBackdrop(screenBackdrop),
        ) {
            CompositionLocalProvider(LocalAppBackdrop provides null) {
            AnimatedContent(
                targetState = state.isSearchActive,
                transitionSpec = {
                    val enterFade = IosMotion.fastFade(reducedMotion)
                    val exitFade = IosMotion.fastExit<Float>(reducedMotion)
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
                            IosGroupedCard(
                                modifier = Modifier
                                    .animateItem()
                                    .animateContentSize(IosMotion.standardSpring(reducedMotion)),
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
                                    )
                                    if (index < rows.lastIndex) {
                                        IosHairlineDivider(startInset = (52 + row.depth * 20).dp)
                                    }
                                }
                            }
                        }

                        state.deletedFolder?.let { deleted ->
                            item(key = "deleted_spacer") {
                                Spacer(modifier = Modifier.height(22.dp))
                            }
                            item(key = "deleted_card") {
                                IosGroupedCard(modifier = Modifier.animateItem()) {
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
                                IosGroupedCard(
                                    modifier = Modifier
                                        .animateItem()
                                        .animateContentSize(IosMotion.standardSpring(reducedMotion)),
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
                                IosGroupedCard(
                                    modifier = Modifier
                                        .animateItem()
                                        .animateContentSize(IosMotion.standardSpring(reducedMotion)),
                                ) {
                                    shownSearchResults.forEachIndexed { idx, note ->
                                        SearchResultRow(
                                            note = note,
                                            folderName = state.folderNameMap[note.folderId] ?: "Notes",
                                            isUnlocked = !note.isLocked || note.id in state.unlockedNoteIds,
                                            onClick = { onOpenNote(note.id) },
                                        )
                                        if (idx < shownSearchResults.lastIndex) {
                                            IosHairlineDivider(startInset = 16.dp)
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

        ScrollEdgeFadeMask(
            surfaceColor = colors.groupedBackground,
            height = statusPadding + 56.dp,
            fromTop = true,
            modifier = Modifier.align(Alignment.TopCenter),
        )
        ScrollEdgeFadeMask(
            surfaceColor = colors.groupedBackground,
            height = navBottomPadding + 84.dp,
            fromTop = false,
            modifier = Modifier.align(Alignment.BottomCenter),
        )

        val navSpring = IosMotion.standardSpring<Float>(reducedMotion)
        val navFade = tween<Float>(durationMillis = if (reducedMotion) 90 else 180)
        val slideSpring = IosMotion.standardSpring<androidx.compose.ui.unit.IntOffset>(reducedMotion)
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
                IosPillButton(
                    onClick = { showCreateFolderDialog = true },
                    modifier = Modifier.size(IosRowHeights.Medium),
                    shape = CircleShape,
                ) {
                    Image(
                        imageVector = NotesIcons.FolderPlus,
                        contentDescription = "New Folder",
                        colorFilter = ColorFilter.tint(colors.accentGold),
                        modifier = Modifier.size(20.dp),
                    )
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
                IosSurfaceCard(
                    modifier = Modifier.height(IosRowHeights.Medium),
                    shape = IosShapes.Pill,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(
                            text = "Folders",
                            style = typography.headline.copy(color = colors.labelPrimary),
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = !state.isSearchActive,
                enter = if (reducedMotion) fadeIn(navFade) else scaleIn(navSpring, initialScale = 0.88f) + fadeIn(navFade),
                exit = if (reducedMotion) fadeOut(navFade) else scaleOut(navSpring, targetScale = 0.88f) + fadeOut(navFade),
            ) {
                IosPillButton(
                    onClick = {
                        if (state.isSelecting) viewModel.setSelectionMode(false) else viewModel.toggleEditMode()
                    },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 72.dp)
                        .height(IosRowHeights.Medium),
                    shape = IosShapes.Pill,
                ) {
                    AnimatedContent(
                        targetState = state.isEditing || state.isSelecting,
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(IosMotion.fastFade(true)) togetherWith fadeOut(IosMotion.fastExit(true))
                            } else {
                                (fadeIn(tween(160, easing = IosMotion.EaseOut)) +
                                    scaleIn(tween(180, easing = IosMotion.EaseOut), initialScale = 0.94f)) togetherWith
                                    (fadeOut(tween(120, easing = IosMotion.EaseOut)) +
                                        scaleOut(tween(120, easing = IosMotion.EaseOut), targetScale = 0.94f))
                            }
                        },
                        contentAlignment = Alignment.Center,
                        label = "FoldersEditDone",
                    ) { done ->
                        BasicText(
                            text = if (done) "Done" else "Edit",
                            style = typography.headline.copy(
                                color = colors.accentGold,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
            }
        }

        val searchLayers = SearchFilter.entries.map { filter ->
            val icon = when (filter) {
                SearchFilter.ALL -> NotesIcons.ListView
                SearchFilter.PINNED -> NotesIcons.Pin
                SearchFilter.CHECKLISTS -> NotesIcons.Checklist
            }
            IosSearchLayerOption(
                key = filter.name,
                label = filter.label,
                icon = icon,
                selected = state.searchFilter == filter,
                onClick = { viewModel.setSearchFilter(filter) },
            )
        }

        val barReducedMotion = NotesTheme.reducedMotion
        AnimatedContent(
            targetState = state.isSelecting,
            transitionSpec = { IosMotion.barSwap(barReducedMotion) },
            modifier = Modifier.align(Alignment.BottomCenter),
            contentAlignment = Alignment.BottomCenter,
            label = "FoldersBottomBar",
        ) { selecting ->
        if (selecting) {
            // Selection bar replaces the search bar, same layout as the notes list.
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
                IosPillButton(
                    onClick = { pendingDeleteCount = count },
                    enabled = count > 0,
                    modifier = Modifier.height(IosRowHeights.Large),
                    shape = IosShapes.Pill,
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
        IosSearchBottomBar(
            isSearchActive = state.isSearchActive,
            isCompact = isScrolled,
            queryIsEmpty = state.searchQuery.isEmpty(),
            layers = searchLayers,
            onActionClick = {
                val created = viewModel.createQuickNote()
                onOpenNote(created.id)
            },
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(bottom = 4.dp),
            searchContent = {
                IosSearchPillContent(
                    query = state.searchQuery,
                    isActive = state.isSearchActive,
                    onQueryChange = viewModel::updateSearchQuery,
                    onActivate = { viewModel.setSearchActive(true) },
                    onCancel = dismissSearch,
                    placeholder = "Search",
                    activeLayerLabel = state.searchFilter.takeIf { it != SearchFilter.ALL }?.label,
                    onClearLayer = { viewModel.setSearchFilter(SearchFilter.ALL) },
                    showCancelText = false,
                )
            },
                actionIcon = {
                Image(
                    imageVector = NotesIcons.SquareAndPencil,
                    contentDescription = "New Note",
                    colorFilter = ColorFilter.tint(colors.accentGold),
                    modifier = Modifier.size(22.dp),
                )
            },
        )
        }
        }
    }

    // Hold a folder -> menu placed next to that row.
    contextMenuFolder?.let { target ->
        val anchor = folderBounds[target.id]
        IosContextMenu(
            expanded = contextMenuFolderOpen,
            onDismissRequest = { contextMenuFolderOpen = false },
            anchorBounds = anchor,
            mode = if (anchor != null) IosDropdownMode.Anchored else IosDropdownMode.Center,
            alignment = if (anchor != null) Alignment.TopStart else Alignment.Center,
        ) {
            IosMenuRow(
                staggerIndex = 0,
                onClick = {
                    contextMenuFolderOpen = false
                    onOpenFolder(target.id)
                },
                trailing = {
                    Image(
                        imageVector = NotesIcons.Folder,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.accentGold),
                        modifier = Modifier.size(18.dp),
                    )
                },
            ) {
                BasicText(text = "Open", style = typography.callout.copy(color = colors.labelPrimary))
            }
            if (!target.isSystem) {
                IosHairlineDivider(startInset = 0.dp)
                IosMenuRow(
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
                            colorFilter = ColorFilter.tint(colors.accentGold),
                            modifier = Modifier.size(18.dp),
                        )
                    },
                ) {
                    BasicText(text = "Select", style = typography.callout.copy(color = colors.labelPrimary))
                }
                IosHairlineDivider(startInset = 0.dp)
                IosMenuRow(
                    staggerIndex = 2,
                    onClick = {
                        contextMenuFolderOpen = false
                        renamingFolder = target
                    },
                    trailing = {
                        Image(
                            imageVector = NotesIcons.SquareAndPencil,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.accentGold),
                            modifier = Modifier.size(18.dp),
                        )
                    },
                ) {
                    BasicText(text = "Rename", style = typography.callout.copy(color = colors.labelPrimary))
                }
                IosHairlineDivider(startInset = 0.dp)
                IosMenuRow(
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
        IosConfirmDialog(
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
                        kind = IosToastKind.Delete,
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
        IosTextInputDialog(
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
    }
}

@Composable
private fun TagBrowserChip(
    item: TagWithCount,
    onClick: () -> Unit,
) {
    val colors = NotesTheme.colors
    val typography = NotesTheme.typography
    Row(
        modifier = Modifier
            .clip(IosShapes.Pill)
            .background(
                if (colors.isDark) Color(0xFF2C2C30).copy(alpha = 0.72f)
                else Color.Black.copy(alpha = 0.055f),
            )
            .then(
                if (colors.isDark) {
                    Modifier.glassSpecularBorder(IosShapes.Pill, width = 0.75.dp, peakAlpha = 0.24f, backAlpha = 0.14f, baseAlpha = 0.07f)
                } else {
                    Modifier.border(0.75.dp, colors.separator.copy(alpha = 0.35f), IosShapes.Pill)
                },
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        BasicText(
            text = "#${item.tag}",
            style = typography.subheadline.copy(
                color = colors.accentGold,
                fontWeight = FontWeight.Medium,
            ),
            maxLines = 1,
            softWrap = false,
        )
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
    val colors = NotesTheme.colors
    val typography = NotesTheme.typography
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

    // Liquid Glass Card: tinted glass, dark grey 0.62 on dark (white 0.85 on light), blur 3.
    IosDialogContainer(
        horizontalPadding = 16.dp,
        cardColor = if (colors.isDark) Color(0xFF2C2C30) else Color.White,
        cardTintAlpha = if (colors.isDark) 0.62f else 0.85f,
        cardBlurDp = 3.dp,
        onDismiss = onDismiss,
    ) { dismiss ->
        Column(
            modifier = Modifier
                .padding(18.dp)
                .animateContentSize(IosMotion.standardSpring(NotesTheme.reducedMotion)),
        ) {
            // Header: icon badge + title.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.accentGold.copy(alpha = if (colors.isDark) 0.16f else 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        imageVector = if (modeTab == 0) NotesIcons.Folder else NotesIcons.SmartFolder,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.accentGold),
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                BasicText(
                    text = if (modeTab == 0) "New Folder" else "New Smart Folder",
                    style = typography.headline.copy(
                        color = colors.labelPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            IosSegmentedTabs(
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
            IosTextInput(
                value = name,
                onValueChange = {
                    name = it
                    if (nameError != null) nameError = null
                },
                placeholder = if (modeTab == 0) "Folder Name" else "Smart Folder Name",
                accentColor = colors.accentGold,
                errorMessage = nameError,
                shakeTrigger = shakeTrigger,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                leading = {
                    Image(
                        imageVector = NotesIcons.SketchPen,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(
                            if (name.isNotEmpty()) colors.accentGold else colors.labelSecondary,
                        ),
                        modifier = Modifier.size(16.dp),
                    )
                },
            )

            Spacer(modifier = Modifier.height(14.dp))
            if (modeTab == 0) {
                if (parentCandidates.isNotEmpty()) {
                    val parentOptions = remember(parentCandidates) {
                        listOf(IosSelectOption<String?>(value = null, label = "Top Level")) +
                            parentCandidates.map { IosSelectOption<String?>(value = it.id, label = it.name) }
                    }
                    IosSelectDropdown(
                        options = parentOptions,
                        selectedValue = selectedParentId,
                        onSelect = { selectedParentId = it },
                        label = "LOCATION",
                        placeholder = "Top Level",
                        accentColor = colors.accentGold,
                        rowLabel = "Inside",
                        rowIcon = NotesIcons.Folder,
                        triggerHeight = 46.dp,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
            } else {
                SectionCaption("INCLUDE NOTES THAT ARE")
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
                    SectionCaption("AND TAGGED")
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
                IosPillButton(
                    onClick = dismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = IosShapes.Pill,
                ) {
                    BasicText(
                        text = "Cancel",
                        style = typography.headline.copy(
                            color = colors.labelPrimary,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
                // Primary action: gold glass. Stays tappable while incomplete so validation can explain why.
                IosPillButton(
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
                    shape = IosShapes.Pill,
                    containerColor = colors.accentGold.copy(alpha = 0.88f),
                ) {
                    BasicText(
                        text = "Create",
                        style = typography.headline.copy(
                            color = Color.Black,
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
    val colors = NotesTheme.colors
    BasicText(
        text = text,
        style = NotesTheme.typography.caption.copy(
            color = colors.labelSecondary,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.3.sp,
        ),
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
    )
}

/** Smart-folder rule as a large toggle tile: icon + label, gold with a tick when on. */
@Composable
private fun SmartRuleTile(
    label: String,
    icon: ImageVector,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onToggle: () -> Unit,
) {
    val colors = NotesTheme.colors
    val reducedMotion = NotesTheme.reducedMotion
    val shape = RoundedCornerShape(14.dp)
    val bg by animateColorAsState(
        targetValue = if (checked) {
            colors.accentGold.copy(alpha = if (colors.isDark) 0.18f else 0.20f)
        } else if (colors.isDark) {
            Color.White.copy(alpha = 0.07f)
        } else {
            Color.Black.copy(alpha = 0.05f)
        },
        animationSpec = IosMotion.fastColorFade(reducedMotion),
        label = "SmartRuleTileBg",
    )
    Row(
        modifier = modifier
            .height(46.dp)
            .clip(shape)
            .background(bg)
            .border(
                width = if (checked) 1.dp else 0.dp,
                color = if (checked) colors.accentGold.copy(alpha = 0.45f) else Color.Transparent,
                shape = shape,
            )
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            imageVector = icon,
            contentDescription = null,
            colorFilter = ColorFilter.tint(if (checked) colors.accentGold else colors.labelSecondary),
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        BasicText(
            text = label,
            style = NotesTheme.typography.subheadline.copy(color = colors.labelPrimary),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (checked) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(colors.accentGold),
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
}

@Composable
private fun FilterOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = NotesTheme.colors
    val typography = NotesTheme.typography
    Box(
        modifier = Modifier
            .clip(IosShapes.Pill)
            .background(
                if (selected) colors.accentGold.copy(alpha = if (colors.isDark) 0.30f else 0.22f)
                else if (colors.isDark) Color.White.copy(alpha = 0.08f)
                else Color.Black.copy(alpha = 0.05f),
            )
            .border(
                width = 0.75.dp,
                color = if (selected) colors.accentGold else colors.separator.copy(alpha = 0.35f),
                shape = IosShapes.Pill,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        BasicText(
            text = label,
            style = typography.footnote.copy(
                color = if (selected) colors.accentGold else colors.labelPrimary,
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
) {
    val colors = NotesTheme.colors
    val typography = NotesTheme.typography
    // System folders (All Notes, Notes, Recently Deleted) cannot be selected.
    val selectable = isSelecting && !item.folder.isSystem
    val reducedMotion = NotesTheme.reducedMotion
    val rowAlpha by animateFloatAsState(
        targetValue = if (isSelecting && !selectable) 0.45f else 1f,
        animationSpec = IosMotion.fastFade(reducedMotion),
        label = "FolderRowDim",
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 90f else 0f,
        animationSpec = IosMotion.standardSpring(reducedMotion),
        label = "FolderExpandChevron",
    )
    val icon = when {
        isTrash -> NotesIcons.Trash
        item.folder.isSmart -> NotesIcons.SmartFolder
        else -> NotesIcons.Folder
    }
    val iconTint = if (isTrash) colors.labelSecondary else colors.accentGold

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
            enter = IosMotion.slotEnter(reducedMotion),
            exit = IosMotion.slotExit(reducedMotion),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IosSelectionCircle(selected = isSelected, checkColor = Color.Black)
                Spacer(modifier = Modifier.width(12.dp))
            }
        }
        AnimatedVisibility(
            visible = isEditing && !isSelecting && !item.folder.isSystem,
            enter = IosMotion.slotEnter(reducedMotion),
            exit = IosMotion.slotExit(reducedMotion),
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
                modifier = Modifier.iosSharedBounds("folder_title_${item.folder.id}", remeasure = false),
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
                        fadeIn(IosMotion.fastFade(true)) togetherWith fadeOut(IosMotion.fastExit(true))
                    } else {
                        (fadeIn(tween(180, easing = IosMotion.EaseOut)) +
                            scaleIn(tween(200, easing = IosMotion.EaseOut), initialScale = 0.92f)) togetherWith
                            (fadeOut(tween(140, easing = IosMotion.EaseOut)) +
                                scaleOut(tween(140, easing = IosMotion.EaseOut), targetScale = 0.92f))
                    }
                },
                contentAlignment = Alignment.CenterEnd,
                label = "FolderRowTrailing",
            ) { mode ->
                when (mode) {
                    0 -> Row(verticalAlignment = Alignment.CenterVertically) {
                        IosCountBadge(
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
                                    colorFilter = ColorFilter.tint(colors.accentGold),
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
                    1 -> BasicText(
                        text = "Rename",
                        style = typography.footnote.copy(
                            color = colors.accentGold,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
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
    val colors = NotesTheme.colors
    val typography = NotesTheme.typography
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
                    colorFilter = ColorFilter.tint(colors.accentGold),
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
