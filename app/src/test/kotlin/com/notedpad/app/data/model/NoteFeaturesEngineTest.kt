package com.notedpad.app.data.model

import com.notedpad.app.data.local.InMemoryNoteStorage
import com.notedpad.app.data.local.SqliteNotesStorage
import com.notedpad.app.data.repository.NotesRepository
import com.notedpad.app.ui.editor.NoteEditorEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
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
class NoteFeaturesEngineTest {

    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `math notes evaluates arithmetic expressions with precedence and rejects unsafe input`() {
        assertEquals("135000", MathNotesEvaluator.evaluateTrailingEquals("Budget 45000 * 3 =")?.formattedResult)
        assertEquals("5", MathNotesEvaluator.evaluateTrailingEquals("(12 + 8) / 4 =")?.formattedResult)
        assertEquals("11", MathNotesEvaluator.evaluateTrailingEquals("3 + 2 ^ 3 =")?.formattedResult)
        assertEquals("2.5", MathNotesEvaluator.evaluateTrailingEquals("5 / 2 =")?.formattedResult)
        assertNull(MathNotesEvaluator.evaluateTrailingEquals("10 / 0 ="))
        assertNull(MathNotesEvaluator.evaluateTrailingEquals("just text ="))
        assertNull(MathNotesEvaluator.evaluateTrailingEquals("42 ="))
    }

    @Test
    fun `note link parser detects trigger, replaces token, and formats display text`() {
        assertEquals("", NoteLinkParser.detectTriggerQuery("See >>"))
        assertEquals("road", NoteLinkParser.detectTriggerQuery("See >>road"))
        assertNull(NoteLinkParser.detectTriggerQuery("See >>done already"))

        val linked = NoteLinkParser.replaceTrailingTrigger("Check >>road", "note-99", "Q3 Roadmap")
        assertEquals("Check [[note-99|Q3 Roadmap]]", linked)

        val extracted = NoteLinkParser.extractLinks(linked)
        assertEquals(1, extracted.size)
        assertEquals("note-99", extracted[0].noteId)
        assertEquals("Q3 Roadmap", extracted[0].title)
        assertEquals("Check Q3 Roadmap", NoteLinkParser.displayText(linked))
    }

    @Test
    fun `collapsible headings and subheadings hide correct child ranges`() {
        val note = Note(
            folderId = "f",
            blocks = listOf(
                NoteBlock.TextBlock(id = "t", style = BlockStyle.TITLE, text = "Doc"),
                NoteBlock.TextBlock(id = "h1", style = BlockStyle.HEADING, text = "Section 1", isCollapsed = true),
                NoteBlock.TextBlock(id = "s1", style = BlockStyle.SUBHEADING, text = "Sub 1"),
                NoteBlock.TextBlock(id = "b1", style = BlockStyle.BODY, text = "Hidden body"),
                NoteBlock.TextBlock(id = "h2", style = BlockStyle.HEADING, text = "Section 2", isCollapsed = false),
                NoteBlock.TextBlock(id = "s2", style = BlockStyle.SUBHEADING, text = "Sub 2", isCollapsed = true),
                NoteBlock.TextBlock(id = "b2", style = BlockStyle.BODY, text = "Hidden under sub"),
                NoteBlock.TextBlock(id = "s3", style = BlockStyle.SUBHEADING, text = "Sub 3"),
            ),
        )

        assertEquals(setOf(0, 1, 4, 5, 7), note.visibleBlockIndices())
        assertEquals(2, note.collapsedChildCount(1))
        assertEquals(1, note.collapsedChildCount(5))
    }

    @Test
    fun `tags, word count, char count, and table markdown export work accurately`() {
        val note = Note(
            folderId = "f",
            blocks = listOf(
                NoteBlock.TextBlock(style = BlockStyle.TITLE, text = "Launch #Work #iOS"),
                NoteBlock.TextBlock(style = BlockStyle.BODY, text = "Link [[n1|Spec]] #work"),
                NoteBlock.TableBlock(
                    rows = listOf(
                        listOf("Item", "Cost"),
                        listOf("Coffee", "45k"),
                    ),
                ),
            ),
        )

        assertEquals(setOf("work", "ios"), note.extractTags())
        assertTrue(note.wordCount() >= 8)
        assertTrue(note.charCount() > 20)

        val md = note.toMarkdown()
        assertTrue(md.contains("| Item | Cost |"))
        assertTrue(md.contains("| --- | --- |"))
        assertTrue(md.contains("| Coffee | 45k |"))
    }

    @Test
    fun `smart folder matcher respects tags, checklists, attachments, and locked privacy`() {
        val taggedNote = Note(
            id = "n1",
            folderId = "f",
            isPinned = true,
            blocks = listOf(
                NoteBlock.TextBlock(text = "Sprint #work #urgent"),
                NoteBlock.ChecklistBlock(text = "Ship"),
            ),
        )
        val lockedTaggedNote = taggedNote.copy(id = "n2", isLocked = true)

        val rule = SmartFolderRule(tags = setOf("work"), onlyWithChecklists = true)
        assertTrue(SmartFolderMatcher.matches(taggedNote, rule, unlockedNoteIds = emptySet()))
        // Locked note should not match tag/content rules while locked
        assertFalse(SmartFolderMatcher.matches(lockedTaggedNote, rule, unlockedNoteIds = emptySet()))
        assertTrue(SmartFolderMatcher.matches(lockedTaggedNote, rule, unlockedNoteIds = setOf("n2")))
    }

    @Test
    fun `editor engine supports highlight colors, math accept, note links, tables, and sketches`() {
        val b1 = NoteBlock.TextBlock(id = "b1", style = BlockStyle.BODY, text = "Total 20 + 5 =")
        val engine = NoteEditorEngine(Note(folderId = "f", blocks = listOf(b1)))

        engine.toggleInlineSpan("b1", SpanType.HIGHLIGHT, HighlightColor.MINT)
        val mintSpan = (engine.currentNote.blocks[0] as NoteBlock.TextBlock).spans.single()
        assertEquals(HighlightColor.MINT, mintSpan.highlightColor)

        // Switching to a different highlight color replaces cleanly instead of removing
        engine.toggleInlineSpan("b1", SpanType.HIGHLIGHT, HighlightColor.PURPLE)
        val purpleSpan = (engine.currentNote.blocks[0] as NoteBlock.TextBlock).spans.single()
        assertEquals(HighlightColor.PURPLE, purpleSpan.highlightColor)

        // Accepting math appends result
        engine.acceptMathSuggestion("b1", "25")
        assertEquals("Total 20 + 5 = 25", engine.currentNote.blocks[0].text)

        // Insert table, edit cell, add/remove rows and cols
        val tableId = engine.insertTable("b1")
        engine.updateTableCell(tableId, 0, 0, "Task")
        engine.addTableRow(tableId)
        engine.addTableColumn(tableId)
        val table = engine.currentNote.blocks.first { it.id == tableId } as NoteBlock.TableBlock
        assertEquals(3, table.rows.size)
        assertEquals(3, table.rows[0].size)
        assertEquals("Task", table.rows[0][0])

        // Insert sketch and verify non-empty
        val stroke = SketchStroke(listOf(SketchPoint(0.1f, 0.1f), SketchPoint(0.8f, 0.8f)), 0xFFD6A015L)
        val sketchId = engine.insertSketch(tableId, listOf(stroke))
        assertTrue(engine.currentNote.hasAttachment())
        engine.deleteBlock(sketchId)
        assertFalse(engine.currentNote.blocks.any { it.id == sketchId })
    }

    @Test
    fun `repository supports nested subfolders cascade delete, smart folders, and multi-tag filtering`() {
        val baseFolders = listOf(
            Folder(id = SqliteNotesStorage.SYSTEM_ALL_NOTES_ID, name = "All Notes", isSystem = true, systemType = SystemFolderType.ALL_NOTES, sortOrder = 0),
            Folder(id = SqliteNotesStorage.DEFAULT_NOTES_FOLDER_ID, name = "Notes", isSystem = false, sortOrder = 1),
            Folder(id = SqliteNotesStorage.SYSTEM_RECENTLY_DELETED_ID, name = "Recently Deleted", isSystem = true, systemType = SystemFolderType.RECENTLY_DELETED, sortOrder = 999),
        )
        val repo = NotesRepository(InMemoryNoteStorage(initialFolders = baseFolders))

        val parent = repo.createFolder("Projects")!!
        val child = repo.createFolder("Mobile", parentId = parent.id)!!
        assertEquals(parent.id, child.parentId)

        val note = repo.createNote(child.id)
        repo.saveNote(
            note.copy(
                blocks = listOf(NoteBlock.TextBlock(style = BlockStyle.TITLE, text = "Beta #mobile #ios")),
            ),
        )

        val smart = repo.createSmartFolder("iOS Smart", SmartFolderRule(tags = setOf("ios")))
        assertNotNull(smart)
        assertEquals(1, repo.notesForSmartFolder(smart!!.smartRule!!, emptySet()).size)
        assertEquals(1, repo.notesForTags(setOf("mobile", "ios"), emptySet()).size)
        assertEquals(0, repo.notesForTags(setOf("mobile", "missing"), emptySet()).size)

        // Deleting parent cascades to child subfolder and moves its note to Recently Deleted
        repo.deleteFolder(parent.id)
        assertNull(repo.getFolder(parent.id))
        assertNull(repo.getFolder(child.id))
        val trashed = repo.notesForFolder(SqliteNotesStorage.SYSTEM_RECENTLY_DELETED_ID)
        assertEquals(1, trashed.size)
    }

    @Test
    fun `web link parser extracts normalized urls and handles plain text`() {
        val text = "Docs: https://developer.android.com/jetpack and example.com/notes."
        val urls = WebLinkParser.extractUrls(text)
        assertEquals(2, urls.size)
        assertEquals("https://developer.android.com/jetpack", urls[0].url)
        assertEquals("developer.android.com", urls[0].host)
        assertEquals("https://example.com/notes", urls[1].url)
        assertEquals("example.com", urls[1].host)
        assertTrue(WebLinkParser.extractUrls("plain sentence v2.0 without url").isEmpty())
    }

    @Test
    fun `note bucketer places unpinned notes into TimeBucket ALL when groupByDate is false`() {
        val now = 1_700_000_000_000L
        val pinned = Note(id = "p", folderId = "f", isPinned = true, updatedAt = now - 90_000_000_000L)
        val old = Note(id = "o", folderId = "f", isPinned = false, updatedAt = now - 90_000_000_000L)
        val recent = Note(id = "r", folderId = "f", isPinned = false, updatedAt = now)

        val flat = NoteBucketer.groupNotes(
            notes = listOf(old, recent, pinned),
            nowMillis = now,
            groupPinnedSeparately = true,
            groupByDate = false,
        )
        assertEquals(listOf(TimeBucket.PINNED, TimeBucket.ALL), flat.map { it.bucket })
        assertEquals(listOf("r", "o"), flat[1].notes.map { it.id })
    }
}
