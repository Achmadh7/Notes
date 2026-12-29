package com.notedpad.app.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.notedpad.app.data.local.AppPreferences
import com.notedpad.app.data.model.BlockStyle
import com.notedpad.app.data.model.Folder
import com.notedpad.app.data.model.HighlightColor
import com.notedpad.app.data.model.InlineSpan
import com.notedpad.app.data.model.Note
import com.notedpad.app.data.model.NoteBlock
import com.notedpad.app.data.model.NoteLinkParser
import com.notedpad.app.data.model.PaperStyle
import com.notedpad.app.data.model.SketchStroke
import com.notedpad.app.data.model.SpanType
import com.notedpad.app.data.model.SystemFolderType
import com.notedpad.app.data.repository.NotesRepository
import com.notedpad.app.data.security.NoteLockManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FindMatch(
    val blockId: String,
    val start: Int,
    val end: Int,
)

data class NoteEditorUiState(
    val note: Note? = null,
    val folderName: String = "Notes",
    val isTrash: Boolean = false,
    val focusedBlockId: String? = null,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val showCreatedDate: Boolean = false,
    val availableMoveTargets: List<Folder> = emptyList(),
    val isUnlocked: Boolean = true,
    val hasPasscode: Boolean = false,
    val biometricEnabled: Boolean = false,
    val isFindActive: Boolean = false,
    val findQuery: String = "",
    val findMatches: List<FindMatch> = emptyList(),
    val activeMatchIndex: Int = 0,
) {
    val activeFindMatch: FindMatch?
        get() = findMatches.getOrNull(activeMatchIndex)
}

/** Pure, unit-testable block editor state engine with a 50-step undo/redo stack. */
class NoteEditorEngine(initialNote: Note) {
    private val undoStack = ArrayDeque<List<NoteBlock>>()
    private val redoStack = ArrayDeque<List<NoteBlock>>()

    var currentNote: Note = ensureNonEmptyBlocks(initialNote)
        private set

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    private fun ensureNonEmptyBlocks(note: Note): Note {
        return if (note.blocks.isEmpty()) {
            note.copy(
                blocks = listOf(
                    NoteBlock.TextBlock(style = BlockStyle.TITLE, text = ""),
                ),
            )
        } else {
            note
        }
    }

    private fun pushUndoSnapshot() {
        if (undoStack.size >= MAX_HISTORY) {
            undoStack.removeFirst()
        }
        undoStack.addLast(currentNote.blocks)
        redoStack.clear()
    }

    fun updateBlockText(blockId: String, newText: String, recordHistory: Boolean = true): String? {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return null

        val currentBlock = currentNote.blocks[index]
        if (currentBlock !is NoteBlock.TextBlock && currentBlock !is NoteBlock.ChecklistBlock) {
            return null
        }

        if (newText.contains('\n')) {
            return handleNewlineSplit(index, newText)
        }

        if (currentBlock.text == newText) return null

        if (recordHistory) {
            pushUndoSnapshot()
        }

        val updatedBlock = when (currentBlock) {
            is NoteBlock.TextBlock -> currentBlock.copy(
                text = newText,
                spans = currentBlock.spans.mapNotNull { span ->
                    val clampedStart = span.start.coerceIn(0, newText.length)
                    val clampedEnd = span.end.coerceIn(0, newText.length)
                    if (clampedEnd > clampedStart) span.copy(start = clampedStart, end = clampedEnd) else null
                },
            )
            is NoteBlock.ChecklistBlock -> currentBlock.copy(text = newText)
            else -> currentBlock
        }
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = updatedBlock
        currentNote = currentNote.copy(blocks = mutable)
        return null
    }

    private fun handleNewlineSplit(index: Int, rawTextWithNewline: String): String {
        pushUndoSnapshot()
        val nlIndex = rawTextWithNewline.indexOf('\n')
        val before = rawTextWithNewline.substring(0, nlIndex)
        val after = rawTextWithNewline.substring(nlIndex + 1).replace("\n", " ")

        val current = currentNote.blocks[index]
        val mutable = currentNote.blocks.toMutableList()

        // Pressing Enter on an empty checklist/bullet/numbered exits list into Body
        if (before.isEmpty() && after.isEmpty() && isListBlock(current)) {
            mutable[index] = NoteBlock.TextBlock(id = current.id, style = BlockStyle.BODY, text = "")
            currentNote = currentNote.copy(blocks = mutable)
            return current.id
        }

        mutable[index] = when (current) {
            is NoteBlock.TextBlock -> current.copy(text = before)
            is NoteBlock.ChecklistBlock -> current.copy(text = before)
            else -> current
        }

        val nextBlock: NoteBlock = when (current) {
            is NoteBlock.ChecklistBlock -> NoteBlock.ChecklistBlock(
                text = after,
                isChecked = false,
                indentLevel = current.indentLevel,
            )
            is NoteBlock.TextBlock -> when (current.style) {
                BlockStyle.BULLET -> NoteBlock.TextBlock(
                    style = BlockStyle.BULLET,
                    text = after,
                    indentLevel = current.indentLevel,
                )
                BlockStyle.DASHED -> NoteBlock.TextBlock(
                    style = BlockStyle.DASHED,
                    text = after,
                    indentLevel = current.indentLevel,
                )
                BlockStyle.NUMBERED -> NoteBlock.TextBlock(
                    style = BlockStyle.NUMBERED,
                    text = after,
                    indentLevel = current.indentLevel,
                )
                BlockStyle.QUOTE -> NoteBlock.TextBlock(
                    style = BlockStyle.QUOTE,
                    text = after,
                    indentLevel = current.indentLevel,
                )
                else -> NoteBlock.TextBlock(style = BlockStyle.BODY, text = after)
            }
            else -> NoteBlock.TextBlock(style = BlockStyle.BODY, text = after)
        }
        mutable.add(index + 1, nextBlock)
        currentNote = currentNote.copy(blocks = mutable)
        return nextBlock.id
    }

    fun removeEmptyBlockAndFocusPrevious(blockId: String): String? {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index <= 0) return null
        val target = currentNote.blocks[index]
        if (target !is NoteBlock.TextBlock && target !is NoteBlock.ChecklistBlock) return null
        if (target.text.isNotEmpty()) return null

        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        mutable.removeAt(index)
        currentNote = currentNote.copy(blocks = mutable)
        return mutable[index - 1].id
    }

    fun deleteBlock(blockId: String): String? {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return null
        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        mutable.removeAt(index)
        currentNote = ensureNonEmptyBlocks(currentNote.copy(blocks = mutable))
        val nextFocusIdx = (index - 1).coerceIn(0, currentNote.blocks.lastIndex)
        return currentNote.blocks[nextFocusIdx].id
    }

    fun toggleSectionCollapse(blockId: String) {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return
        val block = currentNote.blocks[index] as? NoteBlock.TextBlock ?: return
        if (block.style != BlockStyle.HEADING && block.style != BlockStyle.SUBHEADING) return
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = block.copy(isCollapsed = !block.isCollapsed)
        currentNote = currentNote.copy(blocks = mutable)
    }

    fun toggleChecklist(blockId: String) {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return
        val block = currentNote.blocks[index] as? NoteBlock.ChecklistBlock ?: return
        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = block.copy(isChecked = !block.isChecked)
        currentNote = currentNote.copy(blocks = mutable)
    }

    fun toggleBlockChecklist(blockId: String?): String {
        val index = resolveTargetIndex(blockId)
        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        val target = mutable[index]
        return when (target) {
            is NoteBlock.ChecklistBlock -> {
                val replacement = NoteBlock.TextBlock(
                    id = target.id,
                    style = BlockStyle.BODY,
                    text = target.text,
                )
                mutable[index] = replacement
                currentNote = currentNote.copy(blocks = mutable)
                replacement.id
            }
            is NoteBlock.TextBlock -> {
                val replacement = NoteBlock.ChecklistBlock(
                    id = target.id,
                    text = target.text,
                    isChecked = false,
                )
                mutable[index] = replacement
                currentNote = currentNote.copy(blocks = mutable)
                replacement.id
            }
            else -> {
                val inserted = NoteBlock.ChecklistBlock(text = "", isChecked = false)
                mutable.add(index + 1, inserted)
                currentNote = currentNote.copy(blocks = mutable)
                inserted.id
            }
        }
    }

    fun setBlockStyle(blockId: String?, style: BlockStyle) {
        val index = resolveTargetIndex(blockId)
        val target = currentNote.blocks[index]
        if (target !is NoteBlock.TextBlock && target !is NoteBlock.ChecklistBlock) return

        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = when (target) {
            is NoteBlock.TextBlock -> target.copy(
                style = style,
                isCollapsed = if (style == BlockStyle.HEADING || style == BlockStyle.SUBHEADING) target.isCollapsed else false,
            )
            is NoteBlock.ChecklistBlock -> NoteBlock.TextBlock(
                id = target.id,
                style = style,
                text = target.text,
            )
            else -> target
        }
        currentNote = currentNote.copy(blocks = mutable)
    }

    fun toggleInlineSpan(
        blockId: String?,
        spanType: SpanType,
        highlightColor: HighlightColor = HighlightColor.YELLOW,
    ) {
        val index = resolveTargetIndex(blockId)
        val block = currentNote.blocks[index] as? NoteBlock.TextBlock ?: return
        if (block.text.isEmpty()) return

        pushUndoSnapshot()
        val existingWhole = block.spans.firstOrNull {
            it.type == spanType && it.start == 0 && it.end >= block.text.length
        }
        val updatedSpans = if (existingWhole != null &&
            (spanType != SpanType.HIGHLIGHT || existingWhole.highlightColor == highlightColor)
        ) {
            block.spans.filterNot { it.type == spanType }
        } else {
            block.spans.filterNot { it.type == spanType } +
                InlineSpan(
                    start = 0,
                    end = block.text.length,
                    type = spanType,
                    highlightColor = highlightColor,
                )
        }
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = block.copy(spans = updatedSpans)
        currentNote = currentNote.copy(blocks = mutable)
    }

    fun acceptMathSuggestion(blockId: String, formattedResult: String) {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return
        val block = currentNote.blocks[index]
        val base = block.text.trimEnd()
        if (!base.endsWith("=")) return
        val updatedText = "$base $formattedResult"
        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = when (block) {
            is NoteBlock.TextBlock -> block.copy(text = updatedText)
            is NoteBlock.ChecklistBlock -> block.copy(text = updatedText)
            else -> return
        }
        currentNote = currentNote.copy(blocks = mutable)
    }

    fun insertNoteLink(blockId: String, targetNoteId: String, targetTitle: String) {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return
        val block = currentNote.blocks[index]
        val updatedText = NoteLinkParser.replaceTrailingTrigger(block.text, targetNoteId, targetTitle)
        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = when (block) {
            is NoteBlock.TextBlock -> block.copy(text = updatedText)
            is NoteBlock.ChecklistBlock -> block.copy(text = updatedText)
            else -> return
        }
        currentNote = currentNote.copy(blocks = mutable)
    }

    fun insertTable(afterBlockId: String?): String {
        val insertIndex = resolveInsertAfterIndex(afterBlockId)
        pushUndoSnapshot()
        val table = NoteBlock.TableBlock(
            rows = listOf(
                listOf("", ""),
                listOf("", ""),
            ),
        )
        val mutable = currentNote.blocks.toMutableList()
        mutable.add(insertIndex, table)
        if (insertIndex == mutable.lastIndex) {
            mutable.add(NoteBlock.TextBlock(style = BlockStyle.BODY, text = ""))
        }
        currentNote = currentNote.copy(blocks = mutable)
        return table.id
    }

    fun updateTableCell(blockId: String, rowIndex: Int, colIndex: Int, newText: String) {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return
        val table = currentNote.blocks[index] as? NoteBlock.TableBlock ?: return
        if (rowIndex !in table.rows.indices || colIndex !in table.rows[rowIndex].indices) return
        if (table.rows[rowIndex][colIndex] == newText) return
        pushUndoSnapshot()
        val updatedRows = table.rows.mapIndexed { r, row ->
            if (r == rowIndex) row.mapIndexed { c, cell -> if (c == colIndex) newText else cell } else row
        }
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = table.copy(rows = updatedRows)
        currentNote = currentNote.copy(blocks = mutable)
    }

    fun addTableRow(blockId: String) {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return
        val table = currentNote.blocks[index] as? NoteBlock.TableBlock ?: return
        val cols = table.rows.firstOrNull()?.size?.coerceAtLeast(1) ?: 2
        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = table.copy(rows = table.rows + listOf(List(cols) { "" }))
        currentNote = currentNote.copy(blocks = mutable)
    }

    fun removeTableRow(blockId: String) {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return
        val table = currentNote.blocks[index] as? NoteBlock.TableBlock ?: return
        if (table.rows.size <= 1) return
        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = table.copy(rows = table.rows.dropLast(1))
        currentNote = currentNote.copy(blocks = mutable)
    }

    fun addTableColumn(blockId: String) {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return
        val table = currentNote.blocks[index] as? NoteBlock.TableBlock ?: return
        val cols = table.rows.firstOrNull()?.size ?: 0
        if (cols >= MAX_TABLE_COLS) return
        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = table.copy(rows = table.rows.map { it + "" })
        currentNote = currentNote.copy(blocks = mutable)
    }

    fun removeTableColumn(blockId: String) {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return
        val table = currentNote.blocks[index] as? NoteBlock.TableBlock ?: return
        val cols = table.rows.firstOrNull()?.size ?: 0
        if (cols <= 1) return
        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = table.copy(rows = table.rows.map { it.dropLast(1) })
        currentNote = currentNote.copy(blocks = mutable)
    }

    /** Converts a TableBlock into plain TextBlocks joined with ` | ` (undoable). */
    fun convertTableToText(blockId: String): String? {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return null
        val table = currentNote.blocks[index] as? NoteBlock.TableBlock ?: return null
        pushUndoSnapshot()
        val lines = table.rows.map { row ->
            row.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" | ")
        }.filter { it.isNotEmpty() }
        val newBlocks = if (lines.isEmpty()) {
            listOf(NoteBlock.TextBlock(style = BlockStyle.BODY, text = ""))
        } else {
            lines.map { NoteBlock.TextBlock(style = BlockStyle.BODY, text = it) }
        }
        val mutable = currentNote.blocks.toMutableList()
        mutable.removeAt(index)
        mutable.addAll(index, newBlocks)
        currentNote = currentNote.copy(blocks = mutable)
        return newBlocks.first().id
    }

    /** Converts a `|` or tab-delimited TextBlock into a TableBlock (undoable). */
    fun convertTextBlockToTable(blockId: String): String? {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return null
        val textBlock = currentNote.blocks[index] as? NoteBlock.TextBlock ?: return null
        val raw = textBlock.text.trim()
        val sep = when {
            raw.contains('|') -> '|'
            raw.contains('\t') -> '\t'
            else -> return null
        }
        val cells = raw.split(sep).map { it.trim() }.take(MAX_TABLE_COLS)
        if (cells.size < 2) return null
        pushUndoSnapshot()
        val table = NoteBlock.TableBlock(
            rows = listOf(cells, List(cells.size) { "" }),
        )
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = table
        currentNote = currentNote.copy(blocks = mutable)
        return table.id
    }

    fun indentBlock(blockId: String?, delta: Int): Boolean {
        if (delta == 0) return false
        val index = resolveTargetIndex(blockId)
        val target = currentNote.blocks.getOrNull(index) ?: return false
        val updated = when (target) {
            is NoteBlock.TextBlock -> {
                if (target.style == BlockStyle.TITLE ||
                    target.style == BlockStyle.HEADING ||
                    target.style == BlockStyle.SUBHEADING ||
                    target.style == BlockStyle.MONOSPACED
                ) {
                    return false
                }
                val next = (target.indentLevel + delta).coerceIn(0, Note.MAX_INDENT)
                if (next == target.indentLevel) return false
                target.copy(indentLevel = next)
            }
            is NoteBlock.ChecklistBlock -> {
                val next = (target.indentLevel + delta).coerceIn(0, Note.MAX_INDENT)
                if (next == target.indentLevel) return false
                target.copy(indentLevel = next)
            }
            else -> return false
        }
        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = updated
        currentNote = currentNote.copy(blocks = mutable)
        return true
    }

    fun replaceMatch(match: FindMatch, replacement: String): Boolean {
        val index = currentNote.blocks.indexOfFirst { it.id == match.blockId }
        if (index == -1) return false
        val target = currentNote.blocks[index]
        val raw = target.text
        if (match.start < 0 || match.end > raw.length || match.start >= match.end) return false
        val nextText = raw.replaceRange(match.start, match.end, replacement)
        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = replaceBlockTextPreservingSpans(target, nextText)
        currentNote = currentNote.copy(blocks = mutable)
        return true
    }

    fun replaceAllMatches(query: String, replacement: String): Int {
        if (query.isBlank()) return 0
        val needle = query.lowercase()
        var count = 0
        val updatedBlocks = currentNote.blocks.map { block ->
            if (block !is NoteBlock.TextBlock && block !is NoteBlock.ChecklistBlock) return@map block
            val raw = block.text
            if (!raw.lowercase().contains(needle)) return@map block
            val sb = StringBuilder()
            var cursor = 0
            val lower = raw.lowercase()
            while (true) {
                val found = lower.indexOf(needle, startIndex = cursor)
                if (found == -1) {
                    sb.append(raw.substring(cursor))
                    break
                }
                sb.append(raw.substring(cursor, found))
                sb.append(replacement)
                cursor = found + needle.length
                count++
            }
            replaceBlockTextPreservingSpans(block, sb.toString())
        }
        if (count > 0) {
            pushUndoSnapshot()
            currentNote = currentNote.copy(blocks = updatedBlocks)
        }
        return count
    }

    private fun replaceBlockTextPreservingSpans(block: NoteBlock, nextText: String): NoteBlock =
        when (block) {
            is NoteBlock.TextBlock -> block.copy(
                text = nextText,
                spans = block.spans.mapNotNull { s ->
                    val st = s.start.coerceIn(0, nextText.length)
                    val en = s.end.coerceIn(0, nextText.length)
                    if (en > st) s.copy(start = st, end = en) else null
                },
            )
            is NoteBlock.ChecklistBlock -> block.copy(text = nextText)
            else -> block
        }

    fun insertAudio(
        afterBlockId: String?,
        filePath: String,
        durationMs: Long,
        label: String = "Voice Memo",
        transcript: String = "",
    ): String {
        val insertIndex = resolveInsertAfterIndex(afterBlockId)
        pushUndoSnapshot()
        val audioBlock = NoteBlock.AudioBlock(
            filePath = filePath,
            durationMs = durationMs,
            label = label,
            transcript = transcript,
        )
        val mutable = currentNote.blocks.toMutableList()
        mutable.add(insertIndex, audioBlock)
        if (insertIndex == mutable.lastIndex) {
            mutable.add(NoteBlock.TextBlock(style = BlockStyle.BODY, text = ""))
        }
        currentNote = currentNote.copy(blocks = mutable)
        return audioBlock.id
    }

    fun updateAudioTranscript(blockId: String, transcript: String) {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return
        val audio = currentNote.blocks[index] as? NoteBlock.AudioBlock ?: return
        if (audio.transcript == transcript) return
        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = audio.copy(transcript = transcript)
        currentNote = currentNote.copy(blocks = mutable)
    }

    fun insertImage(afterBlockId: String?, filePath: String, ocrText: String = ""): String {
        val insertIndex = resolveInsertAfterIndex(afterBlockId)
        pushUndoSnapshot()
        val imageBlock = NoteBlock.ImageBlock(filePath = filePath, ocrText = ocrText)
        val mutable = currentNote.blocks.toMutableList()
        mutable.add(insertIndex, imageBlock)
        if (insertIndex == mutable.lastIndex) {
            mutable.add(NoteBlock.TextBlock(style = BlockStyle.BODY, text = ""))
        }
        currentNote = currentNote.copy(blocks = mutable)
        return imageBlock.id
    }

    fun updateImageCaption(blockId: String, caption: String) {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return
        val img = currentNote.blocks[index] as? NoteBlock.ImageBlock ?: return
        if (img.caption == caption) return
        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = img.copy(caption = caption)
        currentNote = currentNote.copy(blocks = mutable)
    }

    fun updateImageOcrText(blockId: String, ocrText: String) {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return
        val img = currentNote.blocks[index] as? NoteBlock.ImageBlock ?: return
        if (img.ocrText == ocrText) return
        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = img.copy(ocrText = ocrText)
        currentNote = currentNote.copy(blocks = mutable)
    }

    fun insertSketch(afterBlockId: String?, strokes: List<SketchStroke>): String {
        val insertIndex = resolveInsertAfterIndex(afterBlockId)
        pushUndoSnapshot()
        val sketchBlock = NoteBlock.SketchBlock(strokes = strokes)
        val mutable = currentNote.blocks.toMutableList()
        mutable.add(insertIndex, sketchBlock)
        if (insertIndex == mutable.lastIndex) {
            mutable.add(NoteBlock.TextBlock(style = BlockStyle.BODY, text = ""))
        }
        currentNote = currentNote.copy(blocks = mutable)
        return sketchBlock.id
    }

    fun updateSketch(blockId: String, strokes: List<SketchStroke>) {
        val index = currentNote.blocks.indexOfFirst { it.id == blockId }
        if (index == -1) return
        val sketch = currentNote.blocks[index] as? NoteBlock.SketchBlock ?: return
        pushUndoSnapshot()
        val mutable = currentNote.blocks.toMutableList()
        mutable[index] = sketch.copy(strokes = strokes)
        currentNote = currentNote.copy(blocks = mutable)
    }

    fun undo(): Boolean {
        val prev = undoStack.removeLastOrNull() ?: return false
        redoStack.addLast(currentNote.blocks)
        currentNote = currentNote.copy(blocks = prev)
        return true
    }

    fun redo(): Boolean {
        val next = redoStack.removeLastOrNull() ?: return false
        undoStack.addLast(currentNote.blocks)
        currentNote = currentNote.copy(blocks = next)
        return true
    }

    fun setPaperStyle(style: PaperStyle) {
        if (currentNote.paperStyle == style) return
        currentNote = currentNote.copy(paperStyle = style)
    }

    fun sortCheckedItemsToBottom() {
        pushUndoSnapshot()
        currentNote = currentNote.withSortedChecklist()
    }

    fun uncheckAllChecklists() {
        if (!currentNote.hasCheckedItems()) return
        pushUndoSnapshot()
        currentNote = currentNote.withAllUnchecked()
    }

    fun deleteCheckedItems() {
        if (!currentNote.hasCheckedItems()) return
        pushUndoSnapshot()
        currentNote = ensureNonEmptyBlocks(currentNote.withoutCheckedItems())
    }

    fun syncExternalNoteMeta(latest: Note) {
        currentNote = currentNote.copy(
            folderId = latest.folderId,
            isPinned = latest.isPinned,
            isLocked = latest.isLocked,
            paperStyle = latest.paperStyle,
            deletedAt = latest.deletedAt,
        )
    }

    private fun resolveTargetIndex(blockId: String?): Int {
        val found = if (blockId != null) {
            currentNote.blocks.indexOfFirst { it.id == blockId }
        } else {
            currentNote.blocks.lastIndex
        }
        return if (found >= 0) found else currentNote.blocks.lastIndex.coerceAtLeast(0)
    }

    private fun resolveInsertAfterIndex(afterBlockId: String?): Int {
        if (afterBlockId == null) return currentNote.blocks.size
        val idx = currentNote.blocks.indexOfFirst { it.id == afterBlockId }
        return if (idx == -1) currentNote.blocks.size else (idx + 1).coerceAtMost(currentNote.blocks.size)
    }

    private fun isListBlock(block: NoteBlock): Boolean = when (block) {
        is NoteBlock.ChecklistBlock -> true
        is NoteBlock.TextBlock -> block.style == BlockStyle.BULLET ||
            block.style == BlockStyle.DASHED ||
            block.style == BlockStyle.NUMBERED ||
            block.style == BlockStyle.QUOTE
        is NoteBlock.TableBlock, is NoteBlock.ImageBlock, is NoteBlock.SketchBlock, is NoteBlock.AudioBlock -> false
    }

    companion object {
        private const val MAX_HISTORY = 50
        private const val MAX_TABLE_COLS = 5
    }
}

class NoteEditorViewModel(
    private val noteId: String,
    private val repository: NotesRepository,
    private val lockManager: NoteLockManager,
    private val appPreferences: AppPreferences? = null,
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var saveJob: Job? = null

    private val initialNote = repository.getNote(noteId)
    private val engine = initialNote?.let { NoteEditorEngine(it) }

    private val _uiState = MutableStateFlow(buildUiState())
    val uiState: StateFlow<NoteEditorUiState> = _uiState.asStateFlow()

    init {
        vmScope.launch {
            repository.notes.collect { notes ->
                val latest = notes.firstOrNull { it.id == noteId }
                if (latest != null && engine != null) {
                    engine.syncExternalNoteMeta(latest)
                    refreshUiState()
                }
            }
        }
        vmScope.launch {
            lockManager.unlockedNoteIds.collect {
                refreshUiState()
            }
        }
    }

    fun setFocusedBlock(blockId: String?) {
        _uiState.value = _uiState.value.copy(focusedBlockId = blockId)
    }

    fun onBlockTextChanged(blockId: String, newText: String) {
        val eng = engine ?: return
        val newFocusId = eng.updateBlockText(blockId, newText)
        refreshUiState(overrideFocusId = newFocusId)
        scheduleAutoSave()
    }

    fun onEmptyBackspace(blockId: String) {
        val eng = engine ?: return
        val prevFocus = eng.removeEmptyBlockAndFocusPrevious(blockId)
        if (prevFocus != null) {
            refreshUiState(overrideFocusId = prevFocus)
            scheduleAutoSave()
        }
    }

    fun deleteBlock(blockId: String) {
        val eng = engine ?: return
        val nextFocus = eng.deleteBlock(blockId)
        refreshUiState(overrideFocusId = nextFocus)
        flushSave()
    }

    fun toggleSectionCollapse(blockId: String) {
        val eng = engine ?: return
        eng.toggleSectionCollapse(blockId)
        refreshUiState()
        flushSave()
    }

    fun toggleChecklist(blockId: String) {
        val eng = engine ?: return
        eng.toggleChecklist(blockId)
        if (appPreferences?.settings?.value?.autoSortChecklist == true) {
            eng.sortCheckedItemsToBottom()
        }
        refreshUiState()
        flushSave()
    }

    fun indentCurrentBlock(delta: Int) {
        val eng = engine ?: return
        if (eng.indentBlock(_uiState.value.focusedBlockId, delta)) {
            refreshUiState()
            flushSave()
        }
    }

    fun toggleCurrentBlockChecklist() {
        val eng = engine ?: return
        val focusId = eng.toggleBlockChecklist(_uiState.value.focusedBlockId)
        refreshUiState(overrideFocusId = focusId)
        flushSave()
    }

    fun setCurrentBlockStyle(style: BlockStyle) {
        val eng = engine ?: return
        eng.setBlockStyle(_uiState.value.focusedBlockId, style)
        refreshUiState()
        flushSave()
    }

    fun toggleCurrentInlineSpan(
        spanType: SpanType,
        highlightColor: HighlightColor = HighlightColor.YELLOW,
    ) {
        val eng = engine ?: return
        eng.toggleInlineSpan(_uiState.value.focusedBlockId, spanType, highlightColor)
        refreshUiState()
        flushSave()
    }

    fun acceptMathSuggestion(blockId: String, formattedResult: String) {
        val eng = engine ?: return
        eng.acceptMathSuggestion(blockId, formattedResult)
        refreshUiState(overrideFocusId = blockId)
        flushSave()
    }

    fun insertNoteLink(blockId: String, targetNoteId: String, targetTitle: String) {
        val eng = engine ?: return
        eng.insertNoteLink(blockId, targetNoteId, targetTitle)
        refreshUiState(overrideFocusId = blockId)
        flushSave()
    }

    fun findLinkCandidates(query: String): List<Note> =
        repository.findNotesForLinkQuery(query, excludeNoteId = noteId)

    fun insertTable() {
        val eng = engine ?: return
        val tableId = eng.insertTable(_uiState.value.focusedBlockId)
        refreshUiState(overrideFocusId = tableId)
        flushSave()
    }

    fun updateTableCell(blockId: String, row: Int, col: Int, text: String) {
        val eng = engine ?: return
        eng.updateTableCell(blockId, row, col, text)
        refreshUiState()
        scheduleAutoSave()
    }

    fun addTableRow(blockId: String) {
        val eng = engine ?: return
        eng.addTableRow(blockId)
        refreshUiState()
        flushSave()
    }

    fun removeTableRow(blockId: String) {
        val eng = engine ?: return
        eng.removeTableRow(blockId)
        refreshUiState()
        flushSave()
    }

    fun addTableColumn(blockId: String) {
        val eng = engine ?: return
        eng.addTableColumn(blockId)
        refreshUiState()
        flushSave()
    }

    fun removeTableColumn(blockId: String) {
        val eng = engine ?: return
        eng.removeTableColumn(blockId)
        refreshUiState()
        flushSave()
    }

    fun convertTableToText(blockId: String) {
        val eng = engine ?: return
        val nextFocus = eng.convertTableToText(blockId)
        refreshUiState(overrideFocusId = nextFocus)
        flushSave()
    }

    fun convertTextBlockToTable(blockId: String) {
        val eng = engine ?: return
        val tableId = eng.convertTextBlockToTable(blockId)
        if (tableId != null) {
            refreshUiState(overrideFocusId = tableId)
            flushSave()
        }
    }

    fun insertAudio(
        filePath: String,
        durationMs: Long,
        label: String = "Voice Memo",
        transcript: String = "",
    ) {
        val eng = engine ?: return
        val audioId = eng.insertAudio(_uiState.value.focusedBlockId, filePath, durationMs, label, transcript)
        refreshUiState(overrideFocusId = audioId)
        flushSave()
    }

    fun updateAudioTranscript(blockId: String, transcript: String) {
        val eng = engine ?: return
        eng.updateAudioTranscript(blockId, transcript)
        refreshUiState()
        scheduleAutoSave()
    }

    fun insertImage(filePath: String, ocrText: String = "") {
        val eng = engine ?: return
        val imageId = eng.insertImage(_uiState.value.focusedBlockId, filePath, ocrText)
        refreshUiState(overrideFocusId = imageId)
        flushSave()
    }

    fun updateImageCaption(blockId: String, caption: String) {
        val eng = engine ?: return
        eng.updateImageCaption(blockId, caption)
        refreshUiState()
        scheduleAutoSave()
    }

    fun updateImageOcrText(blockId: String, ocrText: String) {
        val eng = engine ?: return
        eng.updateImageOcrText(blockId, ocrText)
        refreshUiState()
        scheduleAutoSave()
    }

    fun insertSketch(strokes: List<SketchStroke>) {
        if (strokes.isEmpty()) return
        val eng = engine ?: return
        val sketchId = eng.insertSketch(_uiState.value.focusedBlockId, strokes)
        refreshUiState(overrideFocusId = sketchId)
        flushSave()
    }

    fun updateSketch(blockId: String, strokes: List<SketchStroke>) {
        val eng = engine ?: return
        if (strokes.isEmpty()) {
            eng.deleteBlock(blockId)
        } else {
            eng.updateSketch(blockId, strokes)
        }
        refreshUiState()
        flushSave()
    }

    fun setFindActive(active: Boolean) {
        val current = _uiState.value
        val query = if (active) current.findQuery else ""
        val matches = if (active) computeFindMatches(engine?.currentNote, query) else emptyList()
        _uiState.value = current.copy(
            isFindActive = active,
            findQuery = query,
            findMatches = matches,
            activeMatchIndex = 0,
        )
    }

    fun updateFindQuery(query: String) {
        val matches = computeFindMatches(engine?.currentNote, query)
        _uiState.value = _uiState.value.copy(
            findQuery = query,
            findMatches = matches,
            activeMatchIndex = 0,
        )
    }

    fun nextFindMatch() {
        val current = _uiState.value
        if (current.findMatches.isEmpty()) return
        val next = (current.activeMatchIndex + 1) % current.findMatches.size
        _uiState.value = current.copy(activeMatchIndex = next)
    }

    fun prevFindMatch() {
        val current = _uiState.value
        if (current.findMatches.isEmpty()) return
        val prev = if (current.activeMatchIndex == 0) current.findMatches.lastIndex else current.activeMatchIndex - 1
        _uiState.value = current.copy(activeMatchIndex = prev)
    }

    fun replaceActiveMatch(replacement: String): Boolean {
        val eng = engine ?: return false
        val current = _uiState.value
        val active = current.activeFindMatch ?: current.findMatches.firstOrNull() ?: return false
        if (!eng.replaceMatch(active, replacement)) return false
        refreshUiState()
        flushSave()
        return true
    }

    fun replaceAllMatches(replacement: String): Int {
        val eng = engine ?: return 0
        val query = _uiState.value.findQuery
        val replaced = eng.replaceAllMatches(query, replacement)
        if (replaced > 0) {
            refreshUiState()
            flushSave()
        }
        return replaced
    }

    fun undo() {
        val eng = engine ?: return
        if (eng.undo()) {
            refreshUiState()
            flushSave()
        }
    }

    fun redo() {
        val eng = engine ?: return
        if (eng.redo()) {
            refreshUiState()
            flushSave()
        }
    }

    fun toggleTimestampMode() {
        _uiState.value = _uiState.value.copy(showCreatedDate = !_uiState.value.showCreatedDate)
    }

    fun togglePin() {
        flushSave()
        repository.togglePin(noteId)
    }

    fun moveToFolder(targetFolderId: String) {
        flushSave()
        repository.moveNote(noteId, targetFolderId)
    }

    fun duplicateNote(): Note? {
        flushSave()
        return repository.duplicateNote(noteId)
    }

    fun deleteNote() {
        saveJob?.cancel()
        repository.softDeleteNote(noteId)
    }

    fun restoreNote() {
        repository.restoreNote(noteId)
    }

    fun verifyPasscode(pin: String): Boolean = lockManager.verifyPasscode(pin)

    fun lockoutRemainingSeconds(): Int = lockManager.lockoutRemainingSeconds()

    fun setupPasscodeAndLock(pin: String, enableBiometric: Boolean) {
        lockManager.setPasscode(pin, enableBiometric)
        flushSave()
        repository.setNoteLocked(noteId, true)
        lockManager.lockNoteSession(noteId)
        refreshUiState()
    }

    fun setLocked(locked: Boolean) {
        flushSave()
        repository.setNoteLocked(noteId, locked)
        lockManager.lockNoteSession(noteId)
        refreshUiState()
    }

    fun markUnlocked() {
        lockManager.markUnlocked(noteId)
        refreshUiState()
    }

    fun setPaperStyle(style: PaperStyle) {
        val eng = engine ?: return
        eng.setPaperStyle(style)
        refreshUiState()
        flushSave()
    }

    fun sortCheckedItemsToBottom() {
        val eng = engine ?: return
        eng.sortCheckedItemsToBottom()
        refreshUiState()
        flushSave()
    }

    fun uncheckAllChecklists() {
        val eng = engine ?: return
        eng.uncheckAllChecklists()
        refreshUiState()
        flushSave()
    }

    fun deleteCheckedItems() {
        val eng = engine ?: return
        eng.deleteCheckedItems()
        refreshUiState()
        flushSave()
    }

    fun lockSessionNow() {
        flushSave()
        lockManager.lockNoteSession(noteId)
        refreshUiState()
    }

    fun flushSave() {
        saveJob?.cancel()
        val current = engine?.currentNote ?: return
        repository.saveNote(current)
    }

    private fun scheduleAutoSave() {
        saveJob?.cancel()
        saveJob = vmScope.launch {
            delay(250L)
            val current = engine?.currentNote ?: return@launch
            repository.saveNote(current)
        }
    }

    private fun refreshUiState(overrideFocusId: String? = null) {
        val prev = _uiState.value
        _uiState.value = buildUiState(
            focusedBlockId = overrideFocusId ?: prev.focusedBlockId,
            showCreatedDate = prev.showCreatedDate,
            isFindActive = prev.isFindActive,
            findQuery = prev.findQuery,
            activeMatchIndex = prev.activeMatchIndex,
        )
    }

    private fun buildUiState(
        focusedBlockId: String? = null,
        showCreatedDate: Boolean = false,
        isFindActive: Boolean = false,
        findQuery: String = "",
        activeMatchIndex: Int = 0,
    ): NoteEditorUiState {
        val note = engine?.currentNote
        val folders = repository.folders.value
        val folder = note?.let { n -> folders.firstOrNull { it.id == n.folderId } }
        val isUnlocked = note == null || !note.isLocked || lockManager.isNoteUnlocked(note.id)
        val matches = if (isFindActive) computeFindMatches(note, findQuery) else emptyList()
        val clampedMatchIdx = if (matches.isEmpty()) 0 else activeMatchIndex.coerceIn(0, matches.lastIndex)
        return NoteEditorUiState(
            note = note,
            folderName = folder?.name ?: "Notes",
            isTrash = note?.deletedAt != null,
            focusedBlockId = focusedBlockId ?: note?.blocks?.firstOrNull()?.id,
            canUndo = engine?.canUndo == true,
            canRedo = engine?.canRedo == true,
            showCreatedDate = showCreatedDate,
            availableMoveTargets = folders.filter {
                !it.isSmart &&
                    it.systemType != SystemFolderType.ALL_NOTES &&
                    it.systemType != SystemFolderType.RECENTLY_DELETED
            },
            isUnlocked = isUnlocked,
            hasPasscode = lockManager.hasPasscode.value,
            biometricEnabled = lockManager.biometricEnabled.value,
            isFindActive = isFindActive,
            findQuery = findQuery,
            findMatches = matches,
            activeMatchIndex = clampedMatchIdx,
        )
    }

    private fun computeFindMatches(note: Note?, query: String): List<FindMatch> {
        if (note == null || query.isBlank()) return emptyList()
        val needle = query.lowercase()
        val results = mutableListOf<FindMatch>()
        note.blocks.forEach { block ->
            if (block is NoteBlock.TextBlock || block is NoteBlock.ChecklistBlock) {
                val haystack = block.text.lowercase()
                var start = 0
                while (true) {
                    val found = haystack.indexOf(needle, startIndex = start)
                    if (found == -1) break
                    results += FindMatch(blockId = block.id, start = found, end = found + needle.length)
                    start = found + needle.length.coerceAtLeast(1)
                }
            }
        }
        return results
    }

    override fun onCleared() {
        flushSave()
        vmScope.cancel()
        super.onCleared()
    }

    class Factory(
        private val noteId: String,
        private val repository: NotesRepository,
        private val lockManager: NoteLockManager,
        private val appPreferences: AppPreferences? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            NoteEditorViewModel(noteId, repository, lockManager, appPreferences) as T
    }
}
