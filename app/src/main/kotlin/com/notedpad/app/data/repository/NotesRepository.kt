package com.notedpad.app.data.repository

import com.notedpad.app.data.local.NoteStorage
import com.notedpad.app.data.local.SqliteNotesStorage
import com.notedpad.app.data.model.BlockStyle
import com.notedpad.app.data.model.Folder
import com.notedpad.app.data.model.FolderWithCount
import com.notedpad.app.data.model.Note
import com.notedpad.app.data.model.NoteBlock
import com.notedpad.app.data.model.SmartFolderMatcher
import com.notedpad.app.data.model.SmartFolderRule
import com.notedpad.app.data.model.SystemFolderType
import com.notedpad.app.data.model.TagWithCount
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.UUID

class NotesRepository(
    private val storage: NoteStorage,
    private val clock: () -> Long = { System.currentTimeMillis() },
    ioDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _folders = MutableStateFlow<List<Folder>>(emptyList())
    val folders: StateFlow<List<Folder>> = _folders.asStateFlow()

    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    val foldersWithCounts: StateFlow<List<FolderWithCount>> =
        combine(_folders, _notes) { folderList, noteList ->
            val activeNotes = noteList.filter { it.deletedAt == null }
            val deletedNotes = noteList.filter { it.deletedAt != null }
            folderList.map { folder ->
                val count = when {
                    folder.smartRule != null -> activeNotes.count {
                        SmartFolderMatcher.matches(it, folder.smartRule, emptySet())
                    }
                    folder.systemType == SystemFolderType.ALL_NOTES -> activeNotes.size
                    folder.systemType == SystemFolderType.RECENTLY_DELETED -> deletedNotes.size
                    else -> activeNotes.count { it.folderId == folder.id }
                }
                FolderWithCount(folder = folder, noteCount = count)
            }
        }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    val allTags: StateFlow<List<TagWithCount>> =
        _notes.map { noteList ->
            val counts = linkedMapOf<String, Int>()
            noteList.asSequence()
                .filter { it.deletedAt == null && !it.isLocked }
                .forEach { note ->
                    note.extractTags().forEach { tag ->
                        counts[tag] = (counts[tag] ?: 0) + 1
                    }
                }
            counts.entries
                .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
                .map { TagWithCount(tag = it.key, noteCount = it.value) }
        }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    init {
        if (ioDispatcher == Dispatchers.Main.immediate) {
            refreshAndPurgeExpired()
        } else {
            scope.launch(ioDispatcher) {
                refreshAndPurgeExpired()
            }
        }
    }

    fun refreshAndPurgeExpired() {
        val now = clock()
        val loadedFolders = storage.loadFolders()
        val loadedNotes = storage.loadNotes()
        val expiredIds = loadedNotes
            .filter { it.deletedAt != null && (now - it.deletedAt) >= THIRTY_DAYS_MS }
            .map { it.id }

        if (expiredIds.isNotEmpty()) {
            storage.deleteNotes(expiredIds)
        }
        _folders.value = loadedFolders
        _notes.value = loadedNotes.filterNot { it.id in expiredIds }
    }

    fun createFolder(name: String, parentId: String? = null): Folder? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        val resolvedParent = parentId?.takeIf { pid ->
            _folders.value.any { it.id == pid && !it.isSystem && !it.isSmart }
        }
        val customMaxOrder = _folders.value
            .filter { it.systemType != SystemFolderType.RECENTLY_DELETED }
            .maxOfOrNull { it.sortOrder } ?: 1
        val folder = Folder(
            id = "folder_${UUID.randomUUID()}",
            name = trimmed,
            isSystem = false,
            sortOrder = customMaxOrder + 1,
            createdAt = clock(),
            parentId = resolvedParent,
        )
        storage.upsertFolder(folder)
        _folders.value = storage.loadFolders()
        return folder
    }

    fun createSmartFolder(name: String, rule: SmartFolderRule): Folder? {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || rule.isEmpty()) return null
        val customMaxOrder = _folders.value
            .filter { it.systemType != SystemFolderType.RECENTLY_DELETED }
            .maxOfOrNull { it.sortOrder } ?: 1
        val folder = Folder(
            id = "smart_${UUID.randomUUID()}",
            name = trimmed,
            isSystem = false,
            sortOrder = customMaxOrder + 1,
            createdAt = clock(),
            smartRule = rule,
        )
        storage.upsertFolder(folder)
        _folders.value = storage.loadFolders()
        return folder
    }

    fun renameFolder(folderId: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        val existing = _folders.value.firstOrNull { it.id == folderId } ?: return
        if (existing.isSystem) return
        val updated = existing.copy(name = trimmed)
        storage.upsertFolder(updated)
        _folders.value = storage.loadFolders()
    }

    fun deleteFolder(folderId: String) {
        val existing = _folders.value.firstOrNull { it.id == folderId } ?: return
        if (existing.isSystem) return
        if (existing.isSmart) {
            storage.deleteFolder(folderId)
            _folders.value = storage.loadFolders()
            return
        }
        val now = clock()
        storage.deleteFolderAndTrashNotes(folderId, now)
        _folders.value = storage.loadFolders()
        _notes.value = storage.loadNotes()
    }

    fun createNoteWithBlocks(folderId: String = "", blocks: List<NoteBlock>): Note {
        val resolvedFolderId = resolveWritableFolderId(folderId)
        val now = clock()
        val note = Note(
            id = "note_${UUID.randomUUID()}",
            folderId = resolvedFolderId,
            blocks = blocks.ifEmpty {
                listOf(
                    NoteBlock.TextBlock(style = BlockStyle.TITLE, text = ""),
                    NoteBlock.TextBlock(style = BlockStyle.BODY, text = ""),
                )
            },
            isPinned = false,
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
        )
        storage.upsertNote(note)
        _notes.value = storage.loadNotes()
        return note
    }

    fun createNote(folderId: String): Note = createNoteWithBlocks(folderId = folderId, blocks = emptyList())

    fun saveNote(note: Note) {
        if (note.isEffectivelyEmpty() && note.deletedAt == null) {
            storage.deleteNote(note.id)
        } else {
            val updated = note.copy(updatedAt = clock())
            storage.upsertNote(updated)
        }
        _notes.value = storage.loadNotes()
    }

    fun togglePin(noteId: String) {
        val note = _notes.value.firstOrNull { it.id == noteId } ?: return
        if (note.deletedAt != null) return
        storage.upsertNote(note.copy(isPinned = !note.isPinned))
        _notes.value = storage.loadNotes()
    }

    fun setNoteLocked(noteId: String, locked: Boolean) {
        val note = _notes.value.firstOrNull { it.id == noteId } ?: return
        if (note.deletedAt != null) return
        storage.upsertNote(note.copy(isLocked = locked))
        _notes.value = storage.loadNotes()
    }

    fun moveNote(noteId: String, targetFolderId: String) {
        val note = _notes.value.firstOrNull { it.id == noteId } ?: return
        val resolvedFolder = resolveWritableFolderId(targetFolderId)
        storage.upsertNote(
            note.copy(
                folderId = resolvedFolder,
                deletedAt = null,
                updatedAt = clock(),
            ),
        )
        _notes.value = storage.loadNotes()
    }

    fun duplicateNote(noteId: String): Note? {
        val source = _notes.value.firstOrNull { it.id == noteId } ?: return null
        val now = clock()
        val copy = source.copy(
            id = "note_${UUID.randomUUID()}",
            isPinned = false,
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            blocks = source.blocks.map { block ->
                when (block) {
                    is NoteBlock.TextBlock -> block.copy(id = UUID.randomUUID().toString())
                    is NoteBlock.ChecklistBlock -> block.copy(id = UUID.randomUUID().toString())
                    is NoteBlock.TableBlock -> block.copy(id = UUID.randomUUID().toString())
                    is NoteBlock.ImageBlock -> block.copy(id = UUID.randomUUID().toString())
                    is NoteBlock.SketchBlock -> block.copy(id = UUID.randomUUID().toString())
                    is NoteBlock.AudioBlock -> block.copy(id = UUID.randomUUID().toString())
                }
            },
        )
        storage.upsertNote(copy)
        _notes.value = storage.loadNotes()
        return copy
    }

    fun softDeleteNote(noteId: String) {
        val note = _notes.value.firstOrNull { it.id == noteId } ?: return
        val now = clock()
        storage.upsertNote(note.copy(deletedAt = now, isPinned = false, updatedAt = now))
        _notes.value = storage.loadNotes()
    }

    fun restoreNote(noteId: String) {
        val note = _notes.value.firstOrNull { it.id == noteId } ?: return
        val folderExists = _folders.value.any {
            it.id == note.folderId && !it.isSmart && it.systemType != SystemFolderType.RECENTLY_DELETED
        }
        val targetFolder = if (folderExists) note.folderId else SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID
        storage.upsertNote(note.copy(folderId = targetFolder, deletedAt = null, updatedAt = clock()))
        _notes.value = storage.loadNotes()
    }

    fun deleteNotePermanently(noteId: String) {
        storage.deleteNote(noteId)
        _notes.value = storage.loadNotes()
    }

    fun emptyTrash() {
        val trashedIds = _notes.value.filter { it.deletedAt != null }.map { it.id }
        storage.deleteNotes(trashedIds)
        _notes.value = storage.loadNotes()
    }

    fun toggleChecklistItem(noteId: String, blockId: String) {
        val note = _notes.value.firstOrNull { it.id == noteId } ?: return
        val updatedBlocks = note.blocks.map { block ->
            if (block is NoteBlock.ChecklistBlock && block.id == blockId) {
                block.copy(isChecked = !block.isChecked)
            } else {
                block
            }
        }
        storage.upsertNote(note.copy(blocks = updatedBlocks, updatedAt = clock()))
        _notes.value = storage.loadNotes()
    }

    fun getNote(noteId: String): Note? = _notes.value.firstOrNull { it.id == noteId }

    fun getFolder(folderId: String): Folder? = _folders.value.firstOrNull { it.id == folderId }

    fun notesForFolder(folderId: String, unlockedNoteIds: Set<String> = emptySet()): List<Note> {
        val folder = getFolder(folderId)
        val smartRule = folder?.smartRule
        if (smartRule != null) {
            return notesForSmartFolder(smartRule, unlockedNoteIds)
        }
        return when (folder?.systemType) {
            SystemFolderType.ALL_NOTES -> _notes.value.filter { it.deletedAt == null }
            SystemFolderType.RECENTLY_DELETED -> _notes.value.filter { it.deletedAt != null }
            else -> _notes.value.filter { it.deletedAt == null && it.folderId == folderId }
        }
    }

    fun notesForSmartFolder(rule: SmartFolderRule, unlockedNoteIds: Set<String> = emptySet()): List<Note> =
        _notes.value.filter { SmartFolderMatcher.matches(it, rule, unlockedNoteIds) }

    fun notesForTags(tags: Set<String>, unlockedNoteIds: Set<String> = emptySet()): List<Note> {
        val normalized = tags.map { it.lowercase() }.toSet()
        if (normalized.isEmpty()) return _notes.value.filter { it.deletedAt == null }
        return _notes.value.filter { note ->
            note.deletedAt == null &&
                (!note.isLocked || note.id in unlockedNoteIds) &&
                normalized.all { it in note.extractTags() }
        }
    }

    fun findNotesForLinkQuery(query: String, excludeNoteId: String): List<Note> {
        val q = query.trim().lowercase()
        return _notes.value.asSequence()
            .filter { it.deletedAt == null && it.id != excludeNoteId }
            .filter { q.isEmpty() || it.displayTitle().lowercase().contains(q) }
            .sortedByDescending { it.updatedAt }
            .take(6)
            .toList()
    }

    fun searchNotes(
        query: String,
        filter: SearchFilter = SearchFilter.ALL,
        unlockedNoteIds: Set<String> = emptySet(),
    ): List<Note> {
        val active = _notes.value.filter { it.deletedAt == null }
        val q = query.trim().lowercase()
        return active.filter { note ->
            val unlocked = !note.isLocked || note.id in unlockedNoteIds
            val matchesFilter = when (filter) {
                SearchFilter.ALL -> true
                SearchFilter.PINNED -> note.isPinned
                SearchFilter.CHECKLISTS -> unlocked && note.hasChecklist()
            }
            val haystack = if (unlocked) note.searchableText() else note.displayTitle()
            val matchesQuery = q.isEmpty() || haystack.lowercase().contains(q)
            matchesFilter && matchesQuery
        }.sortedByDescending { it.updatedAt }
    }

    private fun resolveWritableFolderId(requestedFolderId: String): String {
        val folder = _folders.value.firstOrNull { it.id == requestedFolderId }
        return if (folder == null ||
            folder.isSmart ||
            folder.systemType == SystemFolderType.ALL_NOTES ||
            folder.systemType == SystemFolderType.RECENTLY_DELETED
        ) {
            _folders.value.firstOrNull { it.id == SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID }?.id
                ?: _folders.value.firstOrNull { !it.isSystem && !it.isSmart }?.id
                ?: SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID
        } else {
            folder.id
        }
    }

    companion object {
        const val THIRTY_DAYS_MS = 30L * 24L * 60L * 60L * 1000L
    }
}

enum class SearchFilter(val label: String) {
    ALL("All"),
    PINNED("Pinned"),
    CHECKLISTS("Checklists"),
}
