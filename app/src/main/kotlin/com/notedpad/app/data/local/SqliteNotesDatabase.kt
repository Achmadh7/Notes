package com.notedpad.app.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.notedpad.app.data.model.BlockStyle
import com.notedpad.app.data.model.Folder
import com.notedpad.app.data.model.InlineSpan
import com.notedpad.app.data.model.Note
import com.notedpad.app.data.model.NoteBlock
import com.notedpad.app.data.model.PaperStyle
import com.notedpad.app.data.model.SmartFolderRule
import com.notedpad.app.data.model.SpanType
import com.notedpad.app.data.model.SystemFolderType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

interface NoteStorage {
    fun loadFolders(): List<Folder>
    fun loadNotes(): List<Note>
    fun upsertFolder(folder: Folder)
    fun deleteFolder(folderId: String)
    fun deleteFolderAndTrashNotes(folderId: String, nowMillis: Long)
    fun upsertNote(note: Note)
    fun deleteNote(noteId: String)
    fun deleteNotes(noteIds: List<String>)
}

class InMemoryNoteStorage(
    initialFolders: List<Folder> = emptyList(),
    initialNotes: List<Note> = emptyList(),
) : NoteStorage {
    private val folders = initialFolders.associateBy { it.id }.toMutableMap()
    private val notes = initialNotes.associateBy { it.id }.toMutableMap()

    override fun loadFolders(): List<Folder> = folders.values.sortedBy { it.sortOrder }
    override fun loadNotes(): List<Note> = notes.values.sortedByDescending { it.updatedAt }
    override fun upsertFolder(folder: Folder) {
        folders[folder.id] = folder
    }

    override fun deleteFolder(folderId: String) {
        folders.remove(folderId)
    }

    override fun deleteFolderAndTrashNotes(folderId: String, nowMillis: Long) {
        val targetFolderIds = collectDescendantFolderIds(folderId, folders.values)
        notes.values
            .filter { it.folderId in targetFolderIds && it.deletedAt == null }
            .forEach { note ->
                notes[note.id] = note.copy(deletedAt = nowMillis, isPinned = false, updatedAt = nowMillis)
            }
        targetFolderIds.forEach { folders.remove(it) }
    }

    override fun upsertNote(note: Note) {
        notes[note.id] = note
    }

    override fun deleteNote(noteId: String) {
        notes.remove(noteId)
    }

    override fun deleteNotes(noteIds: List<String>) {
        noteIds.forEach { notes.remove(it) }
    }
}

internal fun collectDescendantFolderIds(rootId: String, allFolders: Collection<Folder>): Set<String> {
    val result = linkedSetOf(rootId)
    var added = true
    while (added) {
        added = false
        for (f in allFolders) {
            if (f.parentId != null && f.parentId in result && result.add(f.id)) {
                added = true
            }
        }
    }
    return result
}

class SqliteNotesStorage(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION),
    NoteStorage {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE folders (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                is_system INTEGER NOT NULL,
                system_type TEXT,
                sort_order INTEGER NOT NULL,
                created_at INTEGER NOT NULL,
                parent_id TEXT,
                smart_filter_json TEXT
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE notes (
                id TEXT PRIMARY KEY,
                folder_id TEXT NOT NULL,
                blocks_json TEXT NOT NULL,
                is_pinned INTEGER NOT NULL,
                is_locked INTEGER NOT NULL DEFAULT 0,
                paper_style TEXT NOT NULL DEFAULT 'BLANK',
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                deleted_at INTEGER
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX idx_notes_folder ON notes(folder_id)")
        db.execSQL("CREATE INDEX idx_notes_deleted ON notes(deleted_at)")

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE notes ADD COLUMN is_locked INTEGER NOT NULL DEFAULT 0")
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE notes ADD COLUMN paper_style TEXT NOT NULL DEFAULT 'BLANK'")
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE folders ADD COLUMN parent_id TEXT")
            db.execSQL("ALTER TABLE folders ADD COLUMN smart_filter_json TEXT")
        }
    }

    override fun loadFolders(): List<Folder> {
        val result = mutableListOf<Folder>()
        readableDatabase.rawQuery(
            "SELECT id, name, is_system, system_type, sort_order, created_at, parent_id, smart_filter_json FROM folders ORDER BY sort_order ASC, created_at ASC",
            null,
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val sysName = cursor.getString(3)
                val parentId = if (cursor.isNull(6)) null else cursor.getString(6)
                val smartJson = if (cursor.isNull(7)) null else cursor.getString(7)
                val smartRule = smartJson?.let {
                    runCatching { json.decodeFromString<SmartFolderRule>(it) }.getOrNull()
                }
                result += Folder(
                    id = cursor.getString(0),
                    name = cursor.getString(1),
                    isSystem = cursor.getInt(2) == 1,
                    systemType = sysName?.let { runCatching { SystemFolderType.valueOf(it) }.getOrNull() },
                    sortOrder = cursor.getInt(4),
                    createdAt = cursor.getLong(5),
                    parentId = parentId,
                    smartRule = smartRule,
                )
            }
        }
        return result
    }

    override fun loadNotes(): List<Note> {
        val result = mutableListOf<Note>()
        readableDatabase.rawQuery(
            "SELECT id, folder_id, blocks_json, is_pinned, is_locked, paper_style, created_at, updated_at, deleted_at FROM notes ORDER BY updated_at DESC",
            null,
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val blocksJson = cursor.getString(2)
                val blocks = runCatching {
                    json.decodeFromString<List<NoteBlock>>(blocksJson)
                }.getOrDefault(emptyList())
                val paperStyle = cursor.getString(5)
                    ?.let { runCatching { PaperStyle.valueOf(it) }.getOrNull() }
                    ?: PaperStyle.BLANK
                val deletedAt = if (cursor.isNull(8)) null else cursor.getLong(8)
                result += Note(
                    id = cursor.getString(0),
                    folderId = cursor.getString(1),
                    blocks = blocks,
                    isPinned = cursor.getInt(3) == 1,
                    isLocked = cursor.getInt(4) == 1,
                    paperStyle = paperStyle,
                    createdAt = cursor.getLong(6),
                    updatedAt = cursor.getLong(7),
                    deletedAt = deletedAt,
                )
            }
        }
        return result
    }

    override fun upsertFolder(folder: Folder) {
        writableDatabase.insertWithOnConflict(
            "folders",
            null,
            folder.toContentValues(),
            SQLiteDatabase.CONFLICT_REPLACE,
        )
    }

    override fun deleteFolder(folderId: String) {
        writableDatabase.delete("folders", "id = ?", arrayOf(folderId))
    }

    override fun deleteFolderAndTrashNotes(folderId: String, nowMillis: Long) {
        val allFolders = loadFolders()
        val targetIds = collectDescendantFolderIds(folderId, allFolders)
        writableDatabase.beginTransaction()
        try {
            val values = ContentValues().apply {
                put("deleted_at", nowMillis)
                put("is_pinned", 0)
                put("updated_at", nowMillis)
            }
            for (id in targetIds) {
                writableDatabase.update(
                    "notes",
                    values,
                    "folder_id = ? AND deleted_at IS NULL",
                    arrayOf(id),
                )
                writableDatabase.delete("folders", "id = ?", arrayOf(id))
            }
            writableDatabase.setTransactionSuccessful()
        } finally {
            writableDatabase.endTransaction()
        }
    }

    override fun upsertNote(note: Note) {
        writableDatabase.insertWithOnConflict(
            "notes",
            null,
            note.toContentValues(),
            SQLiteDatabase.CONFLICT_REPLACE,
        )
    }

    override fun deleteNote(noteId: String) {
        writableDatabase.delete("notes", "id = ?", arrayOf(noteId))
    }

    override fun deleteNotes(noteIds: List<String>) {
        if (noteIds.isEmpty()) return
        writableDatabase.beginTransaction()
        try {
            for (id in noteIds) {
                writableDatabase.delete("notes", "id = ?", arrayOf(id))
            }
            writableDatabase.setTransactionSuccessful()
        } finally {
            writableDatabase.endTransaction()
        }
    }

    private fun Folder.toContentValues(): ContentValues = ContentValues().apply {
        put("id", id)
        put("name", name)
        put("is_system", if (isSystem) 1 else 0)
        put("system_type", systemType?.name)
        put("sort_order", sortOrder)
        put("created_at", createdAt)
        if (parentId == null) putNull("parent_id") else put("parent_id", parentId)
        if (smartRule == null) putNull("smart_filter_json") else put("smart_filter_json", json.encodeToString(smartRule))
    }

    private fun Note.toContentValues(): ContentValues = ContentValues().apply {
        put("id", id)
        put("folder_id", folderId)
        put("blocks_json", json.encodeToString(blocks))
        put("is_pinned", if (isPinned) 1 else 0)
        put("is_locked", if (isLocked) 1 else 0)
        put("paper_style", paperStyle.name)
        put("created_at", createdAt)
        put("updated_at", updatedAt)
        if (deletedAt == null) putNull("deleted_at") else put("deleted_at", deletedAt)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()
        val folders = listOf(
            Folder(
                id = SYSTEM_ALL_NOTES_ID,
                name = "All Notes",
                isSystem = true,
                systemType = SystemFolderType.ALL_NOTES,
                sortOrder = 0,
                createdAt = now,
            ),
            Folder(
                id = DEFAULT_NOTES_FOLDER_ID,
                name = "Notes",
                isSystem = false,
                systemType = null,
                sortOrder = 1,
                createdAt = now,
            ),
            Folder(
                id = SYSTEM_QUICK_NOTES_ID,
                name = "Quick Notes",
                isSystem = true,
                systemType = SystemFolderType.QUICK_NOTES,
                sortOrder = 2,
                createdAt = now,
            ),
            Folder(
                id = "folder_ideas",
                name = "Ideas",
                isSystem = false,
                systemType = null,
                sortOrder = 3,
                createdAt = now,
            ),
            Folder(
                id = SYSTEM_RECENTLY_DELETED_ID,
                name = "Recently Deleted",
                isSystem = true,
                systemType = SystemFolderType.RECENTLY_DELETED,
                sortOrder = 999,
                createdAt = now,
            ),
        )
        folders.forEach { folder ->
            db.insert("folders", null, folder.toContentValues())
        }

        val welcomeNote = Note(
            id = "seed_welcome",
            folderId = DEFAULT_NOTES_FOLDER_ID,
            isPinned = true,
            createdAt = now - 30 * 60_000L,
            updatedAt = now - 5 * 60_000L,
            blocks = listOf(
                NoteBlock.TextBlock(style = BlockStyle.TITLE, text = "Welcome to Notedpad"),
                NoteBlock.TextBlock(
                    style = BlockStyle.BODY,
                    text = "Built with Kotlin + Jetpack Compose with folders, tags, math notes, tables, sketches, and note links. #welcome #notes",
                    spans = listOf(InlineSpan(11, 35, SpanType.HIGHLIGHT)),
                ),
                NoteBlock.TextBlock(style = BlockStyle.HEADING, text = "Try these interactions"),
                NoteBlock.ChecklistBlock(text = "Search across notes from the bottom bar", isChecked = true),
                NoteBlock.ChecklistBlock(text = "Switch List / Gallery view from the top ··· menu", isChecked = false),
                NoteBlock.ChecklistBlock(text = "Tap Aa below to format Headings, Highlights, and Lists", isChecked = false),
            ),
        )

        val groceryNote = Note(
            id = "seed_groceries",
            folderId = DEFAULT_NOTES_FOLDER_ID,
            isPinned = false,
            createdAt = now - 3 * 86_400_000L,
            updatedAt = now - 2 * 86_400_000L,
            blocks = listOf(
                NoteBlock.TextBlock(style = BlockStyle.TITLE, text = "Weekend Checklist"),
                NoteBlock.TextBlock(style = BlockStyle.BODY, text = "Coffee run & kitchen restock #personal"),
                NoteBlock.ChecklistBlock(text = "Espresso beans", isChecked = true),
                NoteBlock.ChecklistBlock(text = "Sourdough bread", isChecked = false),
                NoteBlock.ChecklistBlock(text = "Sparkling water", isChecked = false),
            ),
        )

        val quickIdea = Note(
            id = "seed_quick",
            folderId = SYSTEM_QUICK_NOTES_ID,
            isPinned = false,
            createdAt = now - 10 * 86_400_000L,
            updatedAt = now - 10 * 86_400_000L,
            blocks = listOf(
                NoteBlock.TextBlock(style = BlockStyle.TITLE, text = "Quick Shader Note"),
                NoteBlock.TextBlock(
                    style = BlockStyle.BODY,
                    text = "Edge refraction bends pixels outward along the SDF normal while RGB dispersion adds subtle prism glow. #ideas",
                ),
                NoteBlock.TextBlock(
                    style = BlockStyle.MONOSPACED,
                    text = "uvR = sample + normal * dispersion",
                ),
            ),
        )

        listOf(welcomeNote, groceryNote, quickIdea).forEach { note ->
            db.insert("notes", null, note.toContentValues())
        }
    }

    companion object {
        private const val DB_NAME = "notedpad_notes.db"
        private const val DB_VERSION = 4

        const val SYSTEM_ALL_NOTES_ID = "sys_all_notes"
        const val DEFAULT_NOTES_FOLDER_ID = "folder_notes"
        const val SYSTEM_QUICK_NOTES_ID = "sys_quick_notes"
        const val SYSTEM_RECENTLY_DELETED_ID = "sys_recently_deleted"
    }
}
