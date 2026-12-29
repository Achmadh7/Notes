package com.notedpad.app.data.repository

import com.notedpad.app.data.local.InMemoryNoteStorage
import com.notedpad.app.data.local.SqliteNotesStorage
import com.notedpad.app.data.model.BlockStyle
import com.notedpad.app.data.model.Folder
import com.notedpad.app.data.model.Note
import com.notedpad.app.data.model.NoteBlock
import com.notedpad.app.data.model.NoteBucketer
import com.notedpad.app.data.model.SystemFolderType
import com.notedpad.app.data.model.TimeBucket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotesRepositoryTest {

    private var now = 1_765_000_000_000L
    private val dayMs = 86_400_000L

    private fun baseFolders(): List<Folder> = listOf(
        Folder(id = SqliteNotesStorage.SYSTEM_ALL_NOTES_ID, name = "All Notes", isSystem = true, systemType = SystemFolderType.ALL_NOTES, sortOrder = 0),
        Folder(id = SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID, name = "Notes", isSystem = false, sortOrder = 1),
        Folder(id = SqliteNotesStorage.SYSTEM_RECENTLY_DELETED_ID, name = "Recently Deleted", isSystem = true, systemType = SystemFolderType.RECENTLY_DELETED, sortOrder = 999),
    )

    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `create rename and delete custom folder moves notes to trash`() {
        val storage = InMemoryNoteStorage(initialFolders = baseFolders())
        val repo = NotesRepository(storage, clock = { now })

        val work = repo.createFolder("Work")
        assertNotNull(work)
        val note = repo.createNote(work!!.id)
        repo.saveNote(
            note.copy(
                blocks = listOf(NoteBlock.TextBlock(style = BlockStyle.TITLE, text = "Roadmap")),
            ),
        )

        repo.renameFolder(work.id, "Projects")
        assertEquals("Projects", repo.getFolder(work.id)?.name)

        repo.deleteFolder(work.id)
        assertNull(repo.getFolder(work.id))
        val trashed = repo.notesForFolder(SqliteNotesStorage.SYSTEM_RECENTLY_DELETED_ID)
        assertEquals(1, trashed.size)
        assertEquals("Roadmap", trashed.first().displayTitle())
    }

    @Test
    fun `expired trash notes older than 30 days are purged on refresh`() {
        val expiredNote = Note(
            id = "expired",
            folderId = SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID,
            blocks = listOf(NoteBlock.TextBlock(text = "Old")),
            deletedAt = now - 31L * dayMs,
        )
        val recentNote = Note(
            id = "recent",
            folderId = SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID,
            blocks = listOf(NoteBlock.TextBlock(text = "Recent")),
            deletedAt = now - 2L * dayMs,
        )
        val storage = InMemoryNoteStorage(
            initialFolders = baseFolders(),
            initialNotes = listOf(expiredNote, recentNote),
        )
        val repo = NotesRepository(storage, clock = { now })

        assertNull(repo.getNote("expired"))
        assertNotNull(repo.getNote("recent"))
    }

    @Test
    fun `search filters by query, pinned, and checklists`() {
        val n1 = Note(
            id = "n1",
            folderId = SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID,
            isPinned = true,
            blocks = listOf(NoteBlock.TextBlock(text = "Quarterly OKRs")),
            updatedAt = now,
        )
        val n2 = Note(
            id = "n2",
            folderId = SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID,
            isPinned = false,
            blocks = listOf(
                NoteBlock.TextBlock(text = "Groceries"),
                NoteBlock.ChecklistBlock(text = "Milk", isChecked = false),
            ),
            updatedAt = now - 1000L,
        )
        val repo = NotesRepository(
            InMemoryNoteStorage(baseFolders(), listOf(n1, n2)),
            clock = { now },
        )

        assertEquals(listOf("n1"), repo.searchNotes("okr", SearchFilter.ALL).map { it.id })
        assertEquals(listOf("n1"), repo.searchNotes("", SearchFilter.PINNED).map { it.id })
        assertEquals(listOf("n2"), repo.searchNotes("", SearchFilter.CHECKLISTS).map { it.id })
    }

    @Test
    fun `chronological bucketer separates pinned today 7 days 30 days and earlier`() {
        val startOfDay = now - (now % dayMs)
        val pinned = Note(id = "p", folderId = "f", isPinned = true, updatedAt = startOfDay - 40 * dayMs)
        val today = Note(id = "t", folderId = "f", isPinned = false, updatedAt = startOfDay + 3600_000L)
        val week = Note(id = "w", folderId = "f", isPinned = false, updatedAt = startOfDay - 3 * dayMs)
        val month = Note(id = "m", folderId = "f", isPinned = false, updatedAt = startOfDay - 15 * dayMs)
        val old = Note(id = "o", folderId = "f", isPinned = false, updatedAt = startOfDay - 45 * dayMs)

        val sections = NoteBucketer.groupNotes(listOf(old, month, week, today, pinned), nowMillis = now)
        assertEquals(
            listOf(
                TimeBucket.PINNED,
                TimeBucket.TODAY,
                TimeBucket.PREVIOUS_7_DAYS,
                TimeBucket.PREVIOUS_30_DAYS,
                TimeBucket.EARLIER,
            ),
            sections.map { it.bucket },
        )
    }

    @Test
    fun `markdown export renders headings and checklists cleanly`() {
        val note = Note(
            folderId = "f",
            blocks = listOf(
                NoteBlock.TextBlock(style = BlockStyle.TITLE, text = "Trip"),
                NoteBlock.ChecklistBlock(text = "Passport", isChecked = true),
                NoteBlock.ChecklistBlock(text = "Charger", isChecked = false),
            ),
        )
        val md = note.toMarkdown()
        assertTrue(md.contains("# Trip"))
        assertTrue(md.contains("- [x] Passport"))
        assertTrue(md.contains("- [ ] Charger"))
        assertFalse(md.endsWith("\n"))
    }

    @Test
    fun `permanent delete only removes unreferenced media files`() {
        val deletedPaths = mutableListOf<String>()
        val orig = Note(
            id = "orig",
            folderId = SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID,
            blocks = listOf(
                NoteBlock.ImageBlock(filePath = "/app/note_media/shared.jpg"),
                NoteBlock.AudioBlock(filePath = "/app/note_media/only_orig.m4a", durationMs = 2000L),
            ),
            updatedAt = now,
        )
        val repo = NotesRepository(
            storage = InMemoryNoteStorage(baseFolders(), listOf(orig)),
            clock = { now },
            deleteMediaFile = { deletedPaths += it },
        )

        val copy = repo.duplicateNote(orig.id)!!
        repo.saveNote(copy.copy(blocks = listOf(copy.blocks.first())))
        repo.deleteNotePermanently(orig.id)

        assertFalse("/app/note_media/shared.jpg" in deletedPaths)
        assertTrue("/app/note_media/only_orig.m4a" in deletedPaths)

        repo.deleteNotePermanently(copy.id)
        assertTrue("/app/note_media/shared.jpg" in deletedPaths)
    }

    @Test
    fun `awaitLoaded waits for async initial load before routing`() = runTest {
        val ioDispatcher = StandardTestDispatcher(testScheduler)
        val savedNote = Note(
            id = "widget_note",
            folderId = SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID,
            blocks = listOf(NoteBlock.TextBlock(style = BlockStyle.TITLE, text = "Saved")),
        )
        val repo = NotesRepository(
            storage = InMemoryNoteStorage(baseFolders(), listOf(savedNote)),
            clock = { now },
            ioDispatcher = ioDispatcher,
        )

        assertNull(repo.getNote("widget_note"))
        advanceUntilIdle()
        repo.awaitLoaded()
        assertNotNull(repo.getNote("widget_note"))
    }

    @Test
    fun `moveFolderOrder swaps siblings and collectAttachments respects lock state`() {
        var tick = now
        val repo = NotesRepository(InMemoryNoteStorage(baseFolders()), clock = { ++tick })
        val work = repo.createFolder("Work")!!
        val study = repo.createFolder("Study")!!
        val before = repo.folders.value.filter { !it.isSystem && it.parentId == null }.map { it.id }
        assertTrue(before.indexOf(work.id) < before.indexOf(study.id))

        repo.moveFolderOrder(study.id, -1)
        val after = repo.folders.value.filter { !it.isSystem && it.parentId == null }.map { it.id }
        assertTrue(after.indexOf(study.id) < after.indexOf(work.id))

        val n1 = repo.createNoteWithBlocks(
            folderId = work.id,
            blocks = listOf(
                NoteBlock.TextBlock(style = BlockStyle.TITLE, text = "Public"),
                NoteBlock.ImageBlock(filePath = "/tmp/a.jpg"),
            ),
        )
        val n2 = repo.createNoteWithBlocks(
            folderId = study.id,
            blocks = listOf(
                NoteBlock.TextBlock(style = BlockStyle.TITLE, text = "Secret"),
                NoteBlock.AudioBlock(filePath = "/tmp/b.m4a", durationMs = 3000L),
            ),
        )
        repo.saveNote(n2.copy(isLocked = true))

        assertEquals(listOf(n2.id, n1.id), repo.recentNotes(limit = 3).map { it.id })
        assertEquals(1, repo.collectAttachments(unlockedNoteIds = emptySet()).size)
        assertEquals(2, repo.collectAttachments(unlockedNoteIds = setOf(n2.id)).size)
    }

    @Test
    fun `createNote respects new note startStyle`() {
        val repo = NotesRepository(InMemoryNoteStorage(baseFolders()), clock = { now })

        val headingNote = repo.createNote(SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID, startStyle = BlockStyle.HEADING)
        assertEquals(
            listOf(BlockStyle.HEADING, BlockStyle.BODY),
            headingNote.blocks.map { (it as NoteBlock.TextBlock).style },
        )

        val bodyNote = repo.createNote(SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID, startStyle = BlockStyle.BODY)
        assertEquals(
            listOf(BlockStyle.BODY),
            bodyNote.blocks.map { (it as NoteBlock.TextBlock).style },
        )
    }

    @Test
    fun `searchNotes indexes image ocrText and hides it when locked`() {
        val repo = NotesRepository(InMemoryNoteStorage(baseFolders()), clock = { now })
        val scanned = repo.createNoteWithBlocks(
            folderId = SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID,
            blocks = listOf(
                NoteBlock.TextBlock(style = BlockStyle.TITLE, text = "Receipt"),
                NoteBlock.ImageBlock(
                    filePath = "/tmp/receipt.jpg",
                    caption = "Lunch",
                    ocrText = "Invoice #9421 Total 75000",
                ),
            ),
        )

        assertEquals(listOf(scanned.id), repo.searchNotes("9421").map { it.id })
        assertEquals(listOf(scanned.id), repo.searchNotes("lunch").map { it.id })

        repo.saveNote(scanned.copy(isLocked = true))
        assertTrue(repo.searchNotes("9421", unlockedNoteIds = emptySet()).isEmpty())
        assertEquals(listOf(scanned.id), repo.searchNotes("9421", unlockedNoteIds = setOf(scanned.id)).map { it.id })
    }
}
