package com.notedpad.app.data.repository

import com.notedpad.app.data.local.NoteStorage
import com.notedpad.app.data.local.SqliteNotesStorage
import com.notedpad.app.data.local.collectDescendantFolderIds
import com.notedpad.app.data.model.BlockStyle
import com.notedpad.app.data.model.Folder
import com.notedpad.app.data.model.FolderWithCount
import com.notedpad.app.data.model.Note
import com.notedpad.app.data.model.NoteBlock
import com.notedpad.app.data.model.PaperStyle
import com.notedpad.app.data.model.SmartFolderMatcher
import com.notedpad.app.data.model.SmartFolderRule
import com.notedpad.app.data.model.SystemFolderType
import com.notedpad.app.data.model.TagWithCount
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

class NotesRepository(
    private val storage: NoteStorage,
    private val clock: () -> Long = { System.currentTimeMillis() },
    ioDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    private val mediaDirectory: File? = null,
    private val deleteMediaFile: (String) -> Unit = { path -> runCatching { File(path).delete() } },
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val isImmediate = ioDispatcher == Dispatchers.Main.immediate
    @OptIn(ExperimentalCoroutinesApi::class)
    private val writeDispatcher: CoroutineDispatcher =
        if (isImmediate) ioDispatcher else ioDispatcher.limitedParallelism(1)
    private val initialLoadComplete = CompletableDeferred<Unit>()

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
        if (isImmediate) {
            try {
                refreshAndPurgeExpired()
            } finally {
                initialLoadComplete.complete(Unit)
            }
        } else {
            scope.launch(writeDispatcher) {
                try {
                    refreshAndPurgeExpired()
                } finally {
                    initialLoadComplete.complete(Unit)
                }
            }
        }
    }

    suspend fun awaitLoaded() {
        initialLoadComplete.await()
    }

    fun refreshAndPurgeExpired() {
        val now = clock()
        val loadedFolders = sortFolders(storage.loadFolders())
        val loadedNotes = sortNotes(storage.loadNotes())
        val expiredNotes = loadedNotes
            .filter { it.deletedAt != null && (now - it.deletedAt) >= THIRTY_DAYS_MS }
        val expiredIds = expiredNotes.map { it.id }.toSet()

        if (expiredIds.isNotEmpty()) {
            storage.deleteNotes(expiredIds.toList())
        }
        val remainingNotes = loadedNotes.filterNot { it.id in expiredIds }
        val candidatePaths = buildSet {
            addAll(collectMediaPaths(expiredNotes))
            mediaDirectory?.takeIf { it.isDirectory }?.listFiles()?.forEach { file ->
                if (file.isFile) add(file.absolutePath)
            }
        }
        purgeUnreferencedPaths(candidatePaths, remainingNotes)
        _folders.value = loadedFolders
        _notes.value = remainingNotes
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
        _folders.value = upsertSortedFolder(_folders.value, folder)
        persist { storage.upsertFolder(folder) }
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
        _folders.value = upsertSortedFolder(_folders.value, folder)
        persist { storage.upsertFolder(folder) }
        return folder
    }

    fun renameFolder(folderId: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        val existing = _folders.value.firstOrNull { it.id == folderId } ?: return
        if (existing.isSystem) return
        val updated = existing.copy(name = trimmed)
        _folders.value = upsertSortedFolder(_folders.value, updated)
        persist { storage.upsertFolder(updated) }
    }

    fun moveFolderOrder(folderId: String, delta: Int) {
        if (delta == 0) return
        val target = _folders.value.firstOrNull { it.id == folderId } ?: return
        if (target.isSystem) return
        val siblings = _folders.value
            .filter { !it.isSystem && it.parentId == target.parentId }
            .sortedWith(compareBy<Folder>({ it.sortOrder }, { it.createdAt }))
        val index = siblings.indexOfFirst { it.id == folderId }
        val swapIndex = index + if (delta < 0) -1 else 1
        if (index == -1 || swapIndex !in siblings.indices) return

        val reordered = siblings.toMutableList().apply {
            val moved = removeAt(index)
            add(swapIndex, moved)
        }
        val minOrder = siblings.minOf { it.sortOrder }
        val updatedById = reordered.mapIndexed { idx, f -> f.copy(sortOrder = minOrder + idx) }
            .associateBy { it.id }
        _folders.value = sortFolders(_folders.value.map { updatedById[it.id] ?: it })
        persist { updatedById.values.forEach { storage.upsertFolder(it) } }
    }

    fun deleteFolder(folderId: String) {
        val existing = _folders.value.firstOrNull { it.id == folderId } ?: return
        if (existing.isSystem) return
        if (existing.isSmart) {
            _folders.value = _folders.value.filterNot { it.id == folderId }
            persist { storage.deleteFolder(folderId) }
            return
        }
        val now = clock()
        val targetIds = collectDescendantFolderIds(folderId, _folders.value)
        _folders.value = _folders.value.filterNot { it.id in targetIds }
        _notes.value = sortNotes(
            _notes.value.map { note ->
                if (note.folderId in targetIds && note.deletedAt == null) {
                    note.copy(deletedAt = now, isPinned = false, updatedAt = now)
                } else {
                    note
                }
            },
        )
        persist { storage.deleteFolderAndTrashNotes(folderId, now) }
    }

    fun createNoteWithBlocks(
        folderId: String = "",
        blocks: List<NoteBlock>,
        paperStyle: PaperStyle = PaperStyle.BLANK,
        startStyle: BlockStyle = BlockStyle.TITLE,
    ): Note {
        val resolvedFolderId = resolveWritableFolderId(folderId)
        val now = clock()
        val note = Note(
            id = "note_${UUID.randomUUID()}",
            folderId = resolvedFolderId,
            blocks = blocks.ifEmpty {
                if (startStyle == BlockStyle.BODY) {
                    listOf(NoteBlock.TextBlock(style = BlockStyle.BODY, text = ""))
                } else {
                    listOf(
                        NoteBlock.TextBlock(style = startStyle, text = ""),
                        NoteBlock.TextBlock(style = BlockStyle.BODY, text = ""),
                    )
                }
            },
            isPinned = false,
            paperStyle = paperStyle,
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
        )
        _notes.value = upsertSortedNote(_notes.value, note)
        persist { storage.upsertNote(note) }
        return note
    }

    fun createNote(
        folderId: String,
        paperStyle: PaperStyle = PaperStyle.BLANK,
        startStyle: BlockStyle = BlockStyle.TITLE,
    ): Note =
        createNoteWithBlocks(
            folderId = folderId,
            blocks = emptyList(),
            paperStyle = paperStyle,
            startStyle = startStyle,
        )

    fun saveNote(note: Note) {
        if (note.isEffectivelyEmpty() && note.deletedAt == null) {
            _notes.value = _notes.value.filterNot { it.id == note.id }
            persist { storage.deleteNote(note.id) }
        } else {
            val updated = note.copy(updatedAt = clock())
            _notes.value = upsertSortedNote(_notes.value, updated)
            persist { storage.upsertNote(updated) }
        }
    }

    fun togglePin(noteId: String) {
        val note = _notes.value.firstOrNull { it.id == noteId } ?: return
        if (note.deletedAt != null) return
        val updated = note.copy(isPinned = !note.isPinned)
        _notes.value = upsertSortedNote(_notes.value, updated)
        persist { storage.upsertNote(updated) }
    }

    fun setNoteLocked(noteId: String, locked: Boolean) {
        val note = _notes.value.firstOrNull { it.id == noteId } ?: return
        if (note.deletedAt != null) return
        val updated = note.copy(isLocked = locked)
        _notes.value = upsertSortedNote(_notes.value, updated)
        persist { storage.upsertNote(updated) }
    }

    fun moveNote(noteId: String, targetFolderId: String) {
        val note = _notes.value.firstOrNull { it.id == noteId } ?: return
        val resolvedFolder = resolveWritableFolderId(targetFolderId)
        val updated = note.copy(
            folderId = resolvedFolder,
            deletedAt = null,
            updatedAt = clock(),
        )
        _notes.value = upsertSortedNote(_notes.value, updated)
        persist { storage.upsertNote(updated) }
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
                    is NoteBlock.ImageBlock -> block.copy(
                        id = UUID.randomUUID().toString(),
                        filePath = copyMediaFileIfPresent(block.filePath),
                    )
                    is NoteBlock.SketchBlock -> block.copy(id = UUID.randomUUID().toString())
                    is NoteBlock.AudioBlock -> block.copy(
                        id = UUID.randomUUID().toString(),
                        filePath = copyMediaFileIfPresent(block.filePath),
                    )
                }
            },
        )
        _notes.value = upsertSortedNote(_notes.value, copy)
        persist { storage.upsertNote(copy) }
        return copy
    }

    fun softDeleteNote(noteId: String) {
        val note = _notes.value.firstOrNull { it.id == noteId } ?: return
        val now = clock()
        val updated = note.copy(deletedAt = now, isPinned = false, updatedAt = now)
        _notes.value = upsertSortedNote(_notes.value, updated)
        persist { storage.upsertNote(updated) }
    }

    fun restoreNote(noteId: String) {
        val note = _notes.value.firstOrNull { it.id == noteId } ?: return
        val folderExists = _folders.value.any {
            it.id == note.folderId && !it.isSmart && it.systemType != SystemFolderType.RECENTLY_DELETED
        }
        val targetFolder = if (folderExists) note.folderId else SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID
        val updated = note.copy(folderId = targetFolder, deletedAt = null, updatedAt = clock())
        _notes.value = upsertSortedNote(_notes.value, updated)
        persist { storage.upsertNote(updated) }
    }

    fun deleteNotePermanently(noteId: String) {
        val removed = _notes.value.filter { it.id == noteId }
        val remaining = _notes.value.filterNot { it.id == noteId }
        val candidatePaths = collectMediaPaths(removed)
        _notes.value = remaining
        persist {
            storage.deleteNote(noteId)
            purgeUnreferencedPaths(candidatePaths, remaining)
        }
    }

    fun emptyTrash() {
        val trashedNotes = _notes.value.filter { it.deletedAt != null }
        val trashedIds = trashedNotes.map { it.id }
        val remaining = _notes.value.filter { it.deletedAt == null }
        val candidatePaths = collectMediaPaths(trashedNotes)
        _notes.value = remaining
        persist {
            storage.deleteNotes(trashedIds)
            purgeUnreferencedPaths(candidatePaths, remaining)
        }
    }

    private fun persist(block: () -> Unit) {
        if (isImmediate) {
            block()
        } else {
            scope.launch(writeDispatcher) { block() }
        }
    }

    private fun sortFolders(folders: List<Folder>): List<Folder> =
        folders.sortedWith(compareBy<Folder>({ it.sortOrder }, { it.createdAt }))

    private fun sortNotes(notes: List<Note>): List<Note> =
        notes.sortedByDescending { it.updatedAt }

    private fun upsertSortedFolder(list: List<Folder>, folder: Folder): List<Folder> =
        sortFolders(list.filterNot { it.id == folder.id } + folder)

    private fun upsertSortedNote(list: List<Note>, note: Note): List<Note> =
        sortNotes(list.filterNot { it.id == note.id } + note)

    private fun copyMediaFileIfPresent(path: String): String {
        if (path.isBlank()) return path
        val src = File(path)
        if (!src.isFile) return path
        val ext = src.extension.takeIf { it.isNotBlank() }?.let { ".$it" }.orEmpty()
        val dest = File(src.parentFile ?: return path, "dup_${UUID.randomUUID()}$ext")
        return runCatching {
            src.copyTo(dest, overwrite = false)
            dest.absolutePath
        }.getOrDefault(path)
    }

    private fun collectMediaPaths(notes: List<Note>): Set<String> = buildSet {
        for (note in notes) {
            for (block in note.blocks) {
                when (block) {
                    is NoteBlock.ImageBlock -> if (block.filePath.isNotBlank()) add(block.filePath)
                    is NoteBlock.AudioBlock -> if (block.filePath.isNotBlank()) add(block.filePath)
                    else -> Unit
                }
            }
        }
    }

    private fun purgeUnreferencedPaths(candidatePaths: Set<String>, remainingNotes: List<Note>) {
        if (candidatePaths.isEmpty()) return
        val referenced = collectMediaPaths(remainingNotes)
        for (path in candidatePaths) {
            if (path !in referenced) {
                deleteMediaFile(path)
            }
        }
    }

    fun getNote(noteId: String): Note? = _notes.value.firstOrNull { it.id == noteId }

    fun getFolder(folderId: String): Folder? = _folders.value.firstOrNull { it.id == folderId }

    fun recentNotes(limit: Int = 3): List<Note> =
        _notes.value.asSequence()
            .filter { it.deletedAt == null }
            .sortedByDescending { it.updatedAt }
            .take(limit)
            .toList()

    fun collectAttachments(unlockedNoteIds: Set<String> = emptySet()): List<AttachmentEntry> {
        val entries = mutableListOf<AttachmentEntry>()
        _notes.value.asSequence()
            .filter { it.deletedAt == null && (!it.isLocked || it.id in unlockedNoteIds) }
            .sortedByDescending { it.updatedAt }
            .forEach { note ->
                val title = note.displayTitle()
                note.blocks.forEach { block ->
                    when (block) {
                        is NoteBlock.ImageBlock -> entries += AttachmentEntry(
                            id = block.id,
                            noteId = note.id,
                            noteTitle = title,
                            kind = AttachmentKind.PHOTO,
                            updatedAt = note.updatedAt,
                            imagePath = block.filePath,
                            caption = block.caption,
                        )
                        is NoteBlock.SketchBlock -> if (block.strokes.isNotEmpty()) {
                            entries += AttachmentEntry(
                                id = block.id,
                                noteId = note.id,
                                noteTitle = title,
                                kind = AttachmentKind.SKETCH,
                                updatedAt = note.updatedAt,
                                sketchBlock = block,
                            )
                        }
                        is NoteBlock.AudioBlock -> entries += AttachmentEntry(
                            id = block.id,
                            noteId = note.id,
                            noteTitle = title,
                            kind = AttachmentKind.AUDIO,
                            updatedAt = note.updatedAt,
                            audioPath = block.filePath,
                            durationMs = block.durationMs,
                            caption = block.label,
                        )
                        else -> Unit
                    }
                }
            }
        return entries
    }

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

enum class AttachmentKind(val label: String) {
    ALL("All"),
    PHOTO("Photos"),
    SKETCH("Sketches"),
    AUDIO("Audio"),
}

data class AttachmentEntry(
    val id: String,
    val noteId: String,
    val noteTitle: String,
    val kind: AttachmentKind,
    val updatedAt: Long,
    val imagePath: String? = null,
    val sketchBlock: NoteBlock.SketchBlock? = null,
    val audioPath: String? = null,
    val durationMs: Long = 0L,
    val caption: String = "",
)
