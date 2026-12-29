package com.notedpad.app.ui.editor

import com.notedpad.app.data.model.BlockStyle
import com.notedpad.app.data.model.Note
import com.notedpad.app.data.model.NoteBlock
import com.notedpad.app.data.model.PaperStyle
import com.notedpad.app.data.model.SpanType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteEditorEngineTest {

    @Test
    fun `pressing enter on title splits into body block`() {
        val titleBlock = NoteBlock.TextBlock(id = "b1", style = BlockStyle.TITLE, text = "Hello")
        val engine = NoteEditorEngine(Note(folderId = "f", blocks = listOf(titleBlock)))

        val newId = engine.updateBlockText("b1", "Hello\nWorld")
        assertEquals(2, engine.currentNote.blocks.size)
        val first = engine.currentNote.blocks[0] as NoteBlock.TextBlock
        val second = engine.currentNote.blocks[1] as NoteBlock.TextBlock
        assertEquals("Hello", first.text)
        assertEquals(BlockStyle.TITLE, first.style)
        assertEquals("World", second.text)
        assertEquals(BlockStyle.BODY, second.style)
        assertEquals(second.id, newId)
    }

    @Test
    fun `checklist enter creates next item and empty enter exits to body`() {
        val item = NoteBlock.ChecklistBlock(id = "c1", text = "First")
        val engine = NoteEditorEngine(Note(folderId = "f", blocks = listOf(item)))

        val secondId = engine.updateBlockText("c1", "First\n")!!
        assertEquals(2, engine.currentNote.blocks.size)
        assertTrue(engine.currentNote.blocks[1] is NoteBlock.ChecklistBlock)

        // Pressing enter on the empty second checklist item converts it back to Body
        engine.updateBlockText(secondId, "\n")
        assertEquals(2, engine.currentNote.blocks.size)
        val exited = engine.currentNote.blocks[1] as NoteBlock.TextBlock
        assertEquals(BlockStyle.BODY, exited.style)
    }

    @Test
    fun `undo and redo restore block mutations`() {
        val b1 = NoteBlock.TextBlock(id = "b1", style = BlockStyle.BODY, text = "Alpha")
        val engine = NoteEditorEngine(Note(folderId = "f", blocks = listOf(b1)))

        engine.updateBlockText("b1", "Alpha Beta")
        engine.toggleInlineSpan("b1", SpanType.BOLD)
        assertTrue(engine.canUndo)

        assertTrue(engine.undo())
        assertTrue((engine.currentNote.blocks[0] as NoteBlock.TextBlock).spans.isEmpty())

        assertTrue(engine.undo())
        assertEquals("Alpha", engine.currentNote.blocks[0].text)
        assertFalse(engine.canUndo)

        assertTrue(engine.redo())
        assertEquals("Alpha Beta", engine.currentNote.blocks[0].text)
    }

    @Test
    fun `paper style updates and checked items sort to bottom of checklist run`() {
        val note = Note(
            folderId = "f",
            blocks = listOf(
                NoteBlock.TextBlock(id = "t1", style = BlockStyle.TITLE, text = "Errands"),
                NoteBlock.ChecklistBlock(id = "c1", text = "Milk", isChecked = true),
                NoteBlock.ChecklistBlock(id = "c2", text = "Bread", isChecked = false),
                NoteBlock.ChecklistBlock(id = "c3", text = "Eggs", isChecked = false),
            ),
        )
        val engine = NoteEditorEngine(note)
        engine.setPaperStyle(PaperStyle.GRID)
        assertEquals(PaperStyle.GRID, engine.currentNote.paperStyle)

        engine.sortCheckedItemsToBottom()
        val orderedIds = engine.currentNote.blocks.map { it.id }
        assertEquals(listOf("t1", "c2", "c3", "c1"), orderedIds)
    }

    @Test
    fun `table converts to text blocks and back with undo support`() {
        val note = Note(
            folderId = "f",
            blocks = listOf(
                NoteBlock.TextBlock(id = "t1", style = BlockStyle.TITLE, text = "Budget"),
                NoteBlock.TableBlock(
                    id = "tb1",
                    rows = listOf(
                        listOf("Item", "Cost"),
                        listOf("Coffee", "25k"),
                    ),
                ),
            ),
        )
        val engine = NoteEditorEngine(note)

        val firstTextId = engine.convertTableToText("tb1")
        assertEquals(3, engine.currentNote.blocks.size)
        assertEquals("Item | Cost", engine.currentNote.blocks[1].text)
        assertEquals("Coffee | 25k", engine.currentNote.blocks[2].text)

        val tableId = engine.convertTextBlockToTable(firstTextId!!)
        val converted = engine.currentNote.blocks[1] as NoteBlock.TableBlock
        assertEquals(tableId, converted.id)
        assertEquals(listOf("Item", "Cost"), converted.rows.first())

        assertTrue(engine.undo())
        assertEquals("Item | Cost", engine.currentNote.blocks[1].text)
    }

    @Test
    fun `audio block updates metadata and markdown export`() {
        val note = Note(
            folderId = "f",
            blocks = listOf(
                NoteBlock.TextBlock(id = "t1", style = BlockStyle.TITLE, text = ""),
                NoteBlock.AudioBlock(id = "a1", filePath = "/tmp/memo.m4a", durationMs = 65_000L),
            ),
        )
        assertFalse(note.isEffectivelyEmpty())
        assertTrue(note.hasAttachment())
        assertEquals("Voice Memo", note.displayTitle())
        assertEquals("_[Voice Memo]_", note.toMarkdown())
        assertEquals("1:05", NoteAudioStorage.formatDuration(65_000L))
    }

    @Test
    fun `sketch line snap straightens flat strokes and keeps curves`() {
        val straightish = listOf(
            com.notedpad.app.data.model.SketchPoint(0.1f, 0.2f),
            com.notedpad.app.data.model.SketchPoint(0.3f, 0.205f),
            com.notedpad.app.data.model.SketchPoint(0.5f, 0.198f),
            com.notedpad.app.data.model.SketchPoint(0.7f, 0.2f),
        )
        val snapped = snapToLineIfStraight(straightish)
        assertEquals(2, snapped.size)
        assertEquals(0.1f, snapped.first().x)
        assertEquals(0.7f, snapped.last().x)

        val curved = listOf(
            com.notedpad.app.data.model.SketchPoint(0.1f, 0.2f),
            com.notedpad.app.data.model.SketchPoint(0.3f, 0.5f),
            com.notedpad.app.data.model.SketchPoint(0.5f, 0.2f),
            com.notedpad.app.data.model.SketchPoint(0.7f, 0.5f),
        )
        assertEquals(4, snapToLineIfStraight(curved).size)
    }

    @Test
    fun `dashed and quote styles continue on enter and exit cleanly on empty enter`() {
        val dashed = NoteBlock.TextBlock(id = "d1", style = BlockStyle.DASHED, text = "Item 1")
        val quote = NoteBlock.TextBlock(id = "q1", style = BlockStyle.QUOTE, text = "Line 1")
        val engine = NoteEditorEngine(Note(folderId = "f", blocks = listOf(dashed, quote)))

        val d2Id = engine.updateBlockText("d1", "Item 1\n")!!
        val d2 = engine.currentNote.blocks.first { it.id == d2Id } as NoteBlock.TextBlock
        assertEquals(BlockStyle.DASHED, d2.style)

        engine.updateBlockText(d2Id, "\n")
        val exitedDashed = engine.currentNote.blocks.first { it.id == d2Id } as NoteBlock.TextBlock
        assertEquals(BlockStyle.BODY, exitedDashed.style)

        val q2Id = engine.updateBlockText("q1", "Line 1\n")!!
        val q2 = engine.currentNote.blocks.first { it.id == q2Id } as NoteBlock.TextBlock
        assertEquals(BlockStyle.QUOTE, q2.style)

        engine.updateBlockText(q2Id, "\n")
        val exitedQuote = engine.currentNote.blocks.first { it.id == q2Id } as NoteBlock.TextBlock
        assertEquals(BlockStyle.BODY, exitedQuote.style)
    }

    @Test
    fun `indentBlock clamps levels 0 to 4 and find replace supports single and bulk undo`() {
        val body = NoteBlock.TextBlock(id = "b1", style = BlockStyle.DASHED, text = "foo bar foo")
        val check1 = NoteBlock.ChecklistBlock(id = "c1", text = "Task 1", isChecked = true)
        val check2 = NoteBlock.ChecklistBlock(id = "c2", text = "Task 2", isChecked = false)
        val engine = NoteEditorEngine(Note(folderId = "f", blocks = listOf(body, check1, check2)))

        repeat(6) { engine.indentBlock("b1", +1) }
        assertEquals(Note.MAX_INDENT, (engine.currentNote.blocks[0] as NoteBlock.TextBlock).indentLevel)
        assertTrue(engine.indentBlock("c1", +1))
        assertEquals(1, (engine.currentNote.blocks[1] as NoteBlock.ChecklistBlock).indentLevel)
        repeat(6) { engine.indentBlock("b1", -1) }
        assertEquals(0, (engine.currentNote.blocks[0] as NoteBlock.TextBlock).indentLevel)

        assertTrue(engine.replaceMatch(FindMatch("b1", 0, 3), "baz"))
        assertEquals("baz bar foo", engine.currentNote.blocks[0].text)
        assertEquals(1, engine.replaceAllMatches("foo", "qux"))
        assertEquals("baz bar qux", engine.currentNote.blocks[0].text)
        assertTrue(engine.undo())
        assertEquals("baz bar foo", engine.currentNote.blocks[0].text)

        engine.uncheckAllChecklists()
        assertFalse(engine.currentNote.hasCheckedItems())
        engine.toggleChecklist("c1")
        engine.deleteCheckedItems()
        assertEquals(listOf("b1", "c2"), engine.currentNote.blocks.map { it.id })
    }

    @Test
    fun `insertImage and updateImageOcrText support undo and searchable text`() {
        val title = NoteBlock.TextBlock(id = "t1", style = BlockStyle.TITLE, text = "Scan")
        val engine = NoteEditorEngine(Note(folderId = "f", blocks = listOf(title)))

        val imgId = engine.insertImage("t1", "/tmp/scan.jpg", ocrText = "Contract 2026")
        val inserted = engine.currentNote.blocks.first { it.id == imgId } as NoteBlock.ImageBlock
        assertEquals("Contract 2026", inserted.ocrText)
        assertTrue(engine.currentNote.searchableText().contains("Contract 2026"))

        engine.updateImageOcrText(imgId, "Signed Contract 2026")
        assertTrue(engine.currentNote.searchableText().contains("Signed Contract 2026"))

        assertTrue(engine.undo())
        assertEquals("Contract 2026", (engine.currentNote.blocks.first { it.id == imgId } as NoteBlock.ImageBlock).ocrText)
    }
}
