package com.notedpad.app.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.notedpad.app.data.local.AppPreferences
import com.notedpad.app.data.model.BlockStyle
import com.notedpad.app.data.model.Folder
import com.notedpad.app.data.model.Note
import com.notedpad.app.data.model.NoteBucketer
import com.notedpad.app.data.model.NoteSection
import com.notedpad.app.data.model.NoteSortOrder
import com.notedpad.app.data.model.NotesViewMode
import com.notedpad.app.data.model.PaperStyle
import com.notedpad.app.data.model.SystemFolderType
import com.notedpad.app.data.model.TagWithCount
import com.notedpad.app.data.repository.NotesRepository
import com.notedpad.app.data.repository.SearchFilter
import com.notedpad.app.data.security.NoteLockManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class NotesListUiState(
    val folder: Folder? = null,
    val folderIdKey: String = "",
    val initialTagKey: String = "",
    val headerTitle: String = "Notes",
    val isTagMode: Boolean = false,
    val selectedTags: Set<String> = emptySet(),
    val availableTags: List<TagWithCount> = emptyList(),
    val isTrash: Boolean = false,
    val isAllNotes: Boolean = false,
    val totalCount: Int = 0,
    val sections: List<NoteSection> = emptyList(),
    val viewMode: NotesViewMode = NotesViewMode.LIST,
    val sortOrder: NoteSortOrder = NoteSortOrder.DATE_EDITED,
    val groupByDate: Boolean = true,
    val isSearchActive: Boolean = false,
    val searchQuery: String = "",
    val searchFilter: SearchFilter = SearchFilter.ALL,
    val isSelecting: Boolean = false,
    val selectedNoteIds: Set<String> = emptySet(),
    val availableMoveTargets: List<Folder> = emptyList(),
    val folderNameMap: Map<String, String> = emptyMap(),
    val unlockedNoteIds: Set<String> = emptySet(),
    val hasPasscode: Boolean = false,
    val biometricEnabled: Boolean = false,
)

class NotesListViewModel(
    private val folderId: String,
    private val initialTag: String? = null,
    private val repository: NotesRepository,
    private val lockManager: NoteLockManager,
    private val appPreferences: AppPreferences? = null,
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val isTagMode = !initialTag.isNullOrBlank()
    private val selectedTags = MutableStateFlow(
        if (!initialTag.isNullOrBlank()) setOf(initialTag.lowercase()) else emptySet(),
    )
    private val viewMode = MutableStateFlow(NotesViewMode.LIST)
    private val sortOrder = MutableStateFlow(appPreferences?.settings?.value?.defaultSortOrder ?: NoteSortOrder.DATE_EDITED)
    private val groupByDate = MutableStateFlow(appPreferences?.settings?.value?.groupByDate ?: true)
    private val isSearchActive = MutableStateFlow(false)
    private val searchQuery = MutableStateFlow("")
    private val searchFilter = MutableStateFlow(SearchFilter.ALL)
    private val isSelecting = MutableStateFlow(false)
    private val selectedNoteIds = MutableStateFlow<Set<String>>(emptySet())

    val uiState: StateFlow<NotesListUiState> = combine(
        repository.folders,
        repository.notes,
        viewMode,
        sortOrder,
        isSearchActive,
    ) { folders, _, mode, sort, searchOpen ->
        val folder = if (isTagMode) null else folders.firstOrNull { it.id == folderId }
        val isTrash = folder?.systemType == SystemFolderType.RECENTLY_DELETED
        val isAll = isTagMode || folder?.isSmart == true || folder?.systemType == SystemFolderType.ALL_NOTES

        NotesListUiState(
            folder = folder,
            folderIdKey = folderId,
            initialTagKey = initialTag.orEmpty().lowercase(),
            headerTitle = if (isTagMode) "#${initialTag.orEmpty()}" else (folder?.name ?: "Notes"),
            isTagMode = isTagMode,
            isTrash = isTrash,
            isAllNotes = isAll,
            viewMode = mode,
            sortOrder = sort,
            isSearchActive = searchOpen,
            availableMoveTargets = folders.filter {
                !it.isSmart &&
                    it.systemType != SystemFolderType.ALL_NOTES &&
                    it.systemType != SystemFolderType.RECENTLY_DELETED
            },
            folderNameMap = folders.associate { it.id to it.name },
        )
    }.combine(
        combine(
            searchQuery,
            searchFilter,
            isSelecting,
            selectedNoteIds,
            combine(
                lockManager.unlockedNoteIds,
                lockManager.hasPasscode,
                lockManager.biometricEnabled,
                selectedTags,
                repository.allTags,
            ) { unlocked, hasPin, bio, tags, allTags ->
                LockAndTagSnapshot(unlocked, hasPin, bio, tags, allTags)
            },
        ) { q, f, sel, ids, extra ->
            FilterSelectionSnapshot(q, f, sel, ids, extra)
        },
    ) { base, snap ->
        val unlockedIds = snap.extra.unlockedIds
        val activeTags = snap.extra.selectedTags
        val rawNotes = if (isTagMode) {
            repository.notesForTags(activeTags, unlockedIds)
        } else {
            repository.notesForFolder(folderId, unlockedIds)
        }
        val q = snap.query.trim().lowercase()
        val filteredNotes = rawNotes.filter { note ->
            val isUnlocked = !note.isLocked || note.id in unlockedIds
            val matchesFilter = when (snap.filter) {
                SearchFilter.ALL -> true
                SearchFilter.PINNED -> note.isPinned
                SearchFilter.CHECKLISTS -> isUnlocked && note.hasChecklist()
            }
            val haystack = if (isUnlocked) note.searchableText() else note.displayTitle()
            val matchesQuery = !base.isSearchActive || q.isEmpty() || haystack.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
        val sections = NoteBucketer.groupNotes(
            notes = filteredNotes,
            nowMillis = System.currentTimeMillis(),
            sortOrder = base.sortOrder,
            groupPinnedSeparately = !base.isTrash,
            groupByDate = groupByDate.value,
        )
        val computedTitle = when {
            isTagMode && activeTags.size == 1 -> "#${activeTags.first()}"
            isTagMode && activeTags.isNotEmpty() -> "${activeTags.size} Tags"
            isTagMode -> "All Tags"
            else -> base.headerTitle
        }
        base.copy(
            headerTitle = computedTitle,
            groupByDate = groupByDate.value,
            selectedTags = activeTags,
            availableTags = snap.extra.availableTags,
            totalCount = rawNotes.size,
            sections = sections,
            searchQuery = snap.query,
            searchFilter = snap.filter,
            isSelecting = snap.isSelecting,
            selectedNoteIds = snap.selectedIds,
            unlockedNoteIds = unlockedIds,
            hasPasscode = snap.extra.hasPasscode,
            biometricEnabled = snap.extra.biometricEnabled,
        )
    }.stateIn(vmScope, SharingStarted.WhileSubscribed(5_000), NotesListUiState())

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }

    private data class LockAndTagSnapshot(
        val unlockedIds: Set<String>,
        val hasPasscode: Boolean,
        val biometricEnabled: Boolean,
        val selectedTags: Set<String>,
        val availableTags: List<TagWithCount>,
    )

    private data class FilterSelectionSnapshot(
        val query: String,
        val filter: SearchFilter,
        val isSelecting: Boolean,
        val selectedIds: Set<String>,
        val extra: LockAndTagSnapshot,
    )

    fun toggleTagFilter(tag: String) {
        val lower = tag.lowercase()
        val current = selectedTags.value.toMutableSet()
        if (!current.add(lower)) current.remove(lower)
        selectedTags.value = current
    }

    fun setViewMode(mode: NotesViewMode) {
        viewMode.value = mode
    }

    fun setSortOrder(order: NoteSortOrder) {
        sortOrder.value = order
    }

    fun toggleGroupByDate() {
        val next = !groupByDate.value
        groupByDate.value = next
        appPreferences?.setGroupByDate(next)
    }

    fun setSearchActive(active: Boolean) {
        isSearchActive.value = active
        if (!active) {
            searchQuery.value = ""
            searchFilter.value = SearchFilter.ALL
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setSearchFilter(filter: SearchFilter) {
        searchFilter.value = filter
    }

    fun setSelectionMode(enabled: Boolean) {
        isSelecting.value = enabled
        if (!enabled) selectedNoteIds.value = emptySet()
    }

    fun toggleNoteSelection(noteId: String) {
        val current = selectedNoteIds.value.toMutableSet()
        if (!current.add(noteId)) current.remove(noteId)
        selectedNoteIds.value = current
    }

    fun selectAllVisible() {
        val visibleIds = uiState.value.sections.flatMap { it.notes }.map { it.id }.toSet()
        selectedNoteIds.value = visibleIds
    }

    fun createNewNote(): Note = repository.createNote(
        folderId = folderId,
        paperStyle = appPreferences?.settings?.value?.defaultPaperStyle ?: PaperStyle.BLANK,
        startStyle = appPreferences?.settings?.value?.newNoteStartStyle ?: BlockStyle.TITLE,
    )

    fun togglePin(noteId: String) = repository.togglePin(noteId)

    fun duplicateNote(noteId: String) = repository.duplicateNote(noteId)

    fun moveNote(noteId: String, targetFolderId: String) = repository.moveNote(noteId, targetFolderId)

    fun softDeleteNote(noteId: String) = repository.softDeleteNote(noteId)

    fun restoreNote(noteId: String) = repository.restoreNote(noteId)

    fun deleteNotePermanently(noteId: String) = repository.deleteNotePermanently(noteId)

    fun emptyTrash() = repository.emptyTrash()

    fun deleteSelectedNotes() {
        val ids = selectedNoteIds.value.toList()
        if (uiState.value.isTrash) {
            ids.forEach { repository.deleteNotePermanently(it) }
        } else {
            ids.forEach { repository.softDeleteNote(it) }
        }
        setSelectionMode(false)
    }

    fun setNoteLocked(noteId: String, locked: Boolean) {
        repository.setNoteLocked(noteId, locked)
        if (!locked) {
            lockManager.lockNoteSession(noteId)
        }
    }

    fun verifyPasscode(pin: String): Boolean = lockManager.verifyPasscode(pin)

    fun lockoutRemainingSeconds(): Int = lockManager.lockoutRemainingSeconds()

    fun setupPasscodeAndLock(noteId: String, pin: String, enableBiometric: Boolean) {
        lockManager.setPasscode(pin, enableBiometric)
        repository.setNoteLocked(noteId, true)
    }

    fun markUnlocked(noteId: String) = lockManager.markUnlocked(noteId)

    fun moveSelectedNotes(targetFolderId: String) {
        selectedNoteIds.value.forEach { repository.moveNote(it, targetFolderId) }
        setSelectionMode(false)
    }

    class Factory(
        private val folderId: String,
        private val repository: NotesRepository,
        private val lockManager: NoteLockManager,
        private val initialTag: String? = null,
        private val appPreferences: AppPreferences? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            NotesListViewModel(folderId, initialTag, repository, lockManager, appPreferences) as T
    }
}
