package com.notedpad.app.ui.folders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.notedpad.app.data.local.AppPreferences
import com.notedpad.app.data.local.AppSettings
import com.notedpad.app.data.local.AppThemeMode
import com.notedpad.app.data.model.BlockStyle
import com.notedpad.app.data.model.Folder
import com.notedpad.app.data.model.BlockStyle
import com.notedpad.app.data.model.FolderWithCount
import com.notedpad.app.data.model.Note
import com.notedpad.app.data.model.NoteSortOrder
import com.notedpad.app.data.model.PaperStyle
import com.notedpad.app.data.model.SmartFolderRule
import com.notedpad.app.data.model.SystemFolderType
import com.notedpad.app.data.model.TagWithCount
import com.notedpad.app.data.repository.AttachmentEntry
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

data class FolderTreeRow(
    val item: FolderWithCount,
    val depth: Int,
    val hasChildren: Boolean,
    val isExpanded: Boolean,
)

data class FoldersUiState(
    val primaryFolders: List<FolderWithCount> = emptyList(),
    val folderTreeRows: List<FolderTreeRow> = emptyList(),
    val parentCandidates: List<Folder> = emptyList(),
    val deletedFolder: FolderWithCount? = null,
    val tags: List<TagWithCount> = emptyList(),
    val isEditing: Boolean = false,
    val isSearchActive: Boolean = false,
    val searchQuery: String = "",
    val searchFilter: SearchFilter = SearchFilter.ALL,
    val searchResults: List<Note> = emptyList(),
    val folderNameMap: Map<String, String> = emptyMap(),
    val unlockedNoteIds: Set<String> = emptySet(),
    val isSelecting: Boolean = false,
    val selectedFolderIds: Set<String> = emptySet(),
    val recentNotes: List<Note> = emptyList(),
    val attachmentsCount: Int = 0,
    val settings: AppSettings = AppSettings(),
    val hasPasscode: Boolean = false,
    val biometricEnabled: Boolean = false,
)

private data class FoldersExtras(
    val filter: SearchFilter,
    val unlocked: Set<String>,
    val collapsed: Set<String>,
    val selecting: Boolean,
    val selected: Set<String>,
    val settings: AppSettings,
    val hasPasscode: Boolean = false,
    val biometricEnabled: Boolean = false,
)

class FoldersViewModel(
    private val repository: NotesRepository,
    private val lockManager: NoteLockManager,
    private val appPreferences: AppPreferences? = null,
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val isEditing = MutableStateFlow(false)
    private val isSearchActive = MutableStateFlow(false)
    private val searchQuery = MutableStateFlow("")
    private val searchFilter = MutableStateFlow(SearchFilter.ALL)
    private val collapsedFolderIds = MutableStateFlow<Set<String>>(emptySet())
    private val isSelecting = MutableStateFlow(false)
    private val selectedFolderIds = MutableStateFlow<Set<String>>(emptySet())
    private val fallbackSettings = MutableStateFlow(AppSettings())

    val uiState: StateFlow<FoldersUiState> = combine(
        repository.foldersWithCounts,
        repository.allTags,
        isEditing,
        isSearchActive,
        searchQuery,
    ) { folders, tags, editing, searchOpen, query ->
        val filter = searchFilter.value
        val deleted = folders.firstOrNull { it.folder.systemType == SystemFolderType.RECENTLY_DELETED }
        val primary = folders.filter { it.folder.systemType != SystemFolderType.RECENTLY_DELETED }
        val unlocked = lockManager.unlockedNoteIds.value
        val results = if (searchOpen) repository.searchNotes(query, filter, unlocked) else emptyList()
        FoldersUiState(
            primaryFolders = primary,
            parentCandidates = primary.map { it.folder }.filter { !it.isSystem && !it.isSmart },
            deletedFolder = deleted,
            tags = tags,
            isEditing = editing,
            isSearchActive = searchOpen,
            searchQuery = query,
            searchFilter = filter,
            searchResults = results,
            folderNameMap = folders.associate { it.folder.id to it.folder.name },
            unlockedNoteIds = unlocked,
            recentNotes = repository.recentNotes(3),
            attachmentsCount = repository.collectAttachments(unlocked).size,
            hasPasscode = lockManager.hasPasscode.value,
            biometricEnabled = lockManager.biometricEnabled.value,
        )
    }.combine(
        combine(
            searchFilter,
            lockManager.unlockedNoteIds,
            collapsedFolderIds,
            isSelecting,
            selectedFolderIds,
        ) { f, u, c, s, ids ->
            FoldersExtras(f, u, c, s, ids, AppSettings())
        }.combine(appPreferences?.settings ?: fallbackSettings) { ex, prefs ->
            ex.copy(settings = prefs)
        }.combine(
            combine(lockManager.hasPasscode, lockManager.biometricEnabled) { has, bio -> has to bio },
        ) { ex, (has, bio) ->
            ex.copy(hasPasscode = has, biometricEnabled = bio)
        },
    ) { state, extras ->
        val results = if (state.isSearchActive) {
            repository.searchNotes(state.searchQuery, extras.filter, extras.unlocked)
        } else {
            emptyList()
        }
        val treeRows = buildFolderTreeRows(state.primaryFolders, extras.collapsed)
        // Drop ids of folders that no longer exist (deleted elsewhere).
        val existingIds = state.primaryFolders.map { it.folder.id }.toSet()
        state.copy(
            folderTreeRows = treeRows,
            searchFilter = extras.filter,
            searchResults = results,
            unlockedNoteIds = extras.unlocked,
            isSelecting = extras.selecting,
            selectedFolderIds = extras.selected intersect existingIds,
            recentNotes = repository.recentNotes(3),
            attachmentsCount = repository.collectAttachments(extras.unlocked).size,
            settings = extras.settings,
            hasPasscode = extras.hasPasscode,
            biometricEnabled = extras.biometricEnabled,
        )
    }.stateIn(vmScope, SharingStarted.WhileSubscribed(5_000), FoldersUiState())

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }

    fun toggleEditMode() {
        isEditing.value = !isEditing.value
        if (isEditing.value) setSelectionMode(false)
    }

    /** Multi-select for user folders (system folders such as All Notes cannot be selected). */
    fun setSelectionMode(enabled: Boolean) {
        isSelecting.value = enabled
        if (enabled) isEditing.value = false else selectedFolderIds.value = emptySet()
    }

    fun toggleFolderSelection(folderId: String) {
        val folder = repository.folders.value.firstOrNull { it.id == folderId } ?: return
        if (folder.isSystem) return
        val current = selectedFolderIds.value.toMutableSet()
        if (!current.add(folderId)) current.remove(folderId)
        selectedFolderIds.value = current
    }

    /** Deletes every selected folder; their notes go to Recently Deleted. Returns how many. */
    fun deleteSelectedFolders(): Int {
        val ids = selectedFolderIds.value.toList()
        ids.forEach { repository.deleteFolder(it) }
        setSelectionMode(false)
        return ids.size
    }

    fun toggleFolderExpanded(folderId: String) {
        val current = collapsedFolderIds.value.toMutableSet()
        if (!current.add(folderId)) current.remove(folderId)
        collapsedFolderIds.value = current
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

    fun createFolder(name: String, parentId: String? = null): Folder? =
        repository.createFolder(name, parentId)

    fun createSmartFolder(name: String, rule: SmartFolderRule): Folder? =
        repository.createSmartFolder(name, rule)

    fun renameFolder(folderId: String, newName: String) {
        repository.renameFolder(folderId, newName)
    }

    fun deleteFolder(folderId: String) {
        repository.deleteFolder(folderId)
    }

    fun moveFolderOrder(folderId: String, delta: Int) {
        repository.moveFolderOrder(folderId, delta)
    }

    fun collectAttachments(): List<AttachmentEntry> =
        repository.collectAttachments(lockManager.unlockedNoteIds.value)

    fun setDefaultSortOrder(order: NoteSortOrder) {
        appPreferences?.setDefaultSortOrder(order)
    }

    fun setDefaultPaperStyle(style: PaperStyle) {
        appPreferences?.setDefaultPaperStyle(style)
    }

    fun setNewNoteStartStyle(style: BlockStyle) {
        appPreferences?.setNewNoteStartStyle(style)
    }

    fun setAutoSortChecklist(enabled: Boolean) {
        appPreferences?.setAutoSortChecklist(enabled)
    }

    fun setGroupByDate(enabled: Boolean) {
        appPreferences?.setGroupByDate(enabled)
    }

    fun setThemeMode(mode: AppThemeMode) {
        appPreferences?.setThemeMode(mode)
    }

    fun setUseLightEditorPaper(enabled: Boolean) {
        appPreferences?.setUseLightEditorPaper(enabled)
    }

    fun verifyPasscode(pin: String): Boolean = lockManager.verifyPasscode(pin)

    fun lockoutRemainingSeconds(): Int = lockManager.lockoutRemainingSeconds()

    fun setupPasscode(pin: String, enableBiometric: Boolean) {
        lockManager.setPasscode(pin, enableBiometric)
    }

    fun setBiometricEnabled(enabled: Boolean) {
        lockManager.setBiometricEnabled(enabled)
    }

    fun clearPasscode() {
        lockManager.clearPasscode()
    }

    fun createQuickNote(targetFolderId: String? = null): Note {
        val folderId = targetFolderId ?: repository.folders.value
            .firstOrNull {
                !it.isSmart &&
                    it.systemType != SystemFolderType.ALL_NOTES &&
                    it.systemType != SystemFolderType.RECENTLY_DELETED
            }
            ?.id.orEmpty()
        return repository.createNote(
            folderId = folderId,
            paperStyle = appPreferences?.settings?.value?.defaultPaperStyle ?: PaperStyle.BLANK,
            startStyle = appPreferences?.settings?.value?.newNoteStartStyle ?: BlockStyle.TITLE,
        )
    }

    private fun buildFolderTreeRows(
        primary: List<FolderWithCount>,
        collapsed: Set<String>,
    ): List<FolderTreeRow> {
        val byId = primary.associateBy { it.folder.id }
        val childrenMap = primary.groupBy { row ->
            val pid = row.folder.parentId
            if (pid != null && pid in byId) pid else null
        }
        val rows = mutableListOf<FolderTreeRow>()
        val visited = mutableSetOf<String>()

        fun visit(parentId: String?, depth: Int) {
            val kids = childrenMap[parentId].orEmpty()
            for (item in kids) {
                if (!visited.add(item.folder.id)) continue
                val subKids = childrenMap[item.folder.id].orEmpty()
                val isExpanded = item.folder.id !in collapsed
                rows += FolderTreeRow(
                    item = item,
                    depth = depth.coerceAtMost(3),
                    hasChildren = subKids.isNotEmpty(),
                    isExpanded = isExpanded,
                )
                if (subKids.isNotEmpty() && isExpanded) {
                    visit(item.folder.id, depth + 1)
                }
            }
        }
        visit(null, 0)
        return rows
    }

    class Factory(
        private val repository: NotesRepository,
        private val lockManager: NoteLockManager,
        private val appPreferences: AppPreferences? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            FoldersViewModel(repository, lockManager, appPreferences) as T
    }
}
