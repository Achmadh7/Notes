package com.notedpad.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.Calendar
import java.util.UUID

enum class SystemFolderType {
    ALL_NOTES,
    QUICK_NOTES,
    RECENTLY_DELETED,
}

@Serializable
data class SmartFolderRule(
    val tags: Set<String> = emptySet(),
    val onlyPinned: Boolean = false,
    val onlyLocked: Boolean = false,
    val onlyWithChecklists: Boolean = false,
    val onlyWithAttachments: Boolean = false,
) {
    fun isEmpty(): Boolean =
        tags.isEmpty() && !onlyPinned && !onlyLocked && !onlyWithChecklists && !onlyWithAttachments
}

@Serializable
data class Folder(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val isSystem: Boolean = false,
    val systemType: SystemFolderType? = null,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val parentId: String? = null,
    val smartRule: SmartFolderRule? = null,
) {
    val isSmart: Boolean get() = smartRule != null
}

data class FolderWithCount(
    val folder: Folder,
    val noteCount: Int,
)

data class TagWithCount(
    val tag: String,
    val noteCount: Int,
)

@Serializable
enum class BlockStyle {
    TITLE,
    HEADING,
    SUBHEADING,
    BODY,
    MONOSPACED,
    BULLET,
    DASHED,
    NUMBERED,
    QUOTE,
}

@Serializable
enum class SpanType {
    BOLD,
    ITALIC,
    UNDERLINE,
    STRIKETHROUGH,
    HIGHLIGHT,
}

@Serializable
enum class HighlightColor(val label: String) {
    YELLOW("Yellow"),
    PURPLE("Purple"),
    PINK("Pink"),
    ORANGE("Orange"),
    MINT("Mint"),
    BLUE("Blue"),
}

@Serializable
data class InlineSpan(
    val start: Int,
    val end: Int,
    val type: SpanType,
    val highlightColor: HighlightColor = HighlightColor.YELLOW,
)

@Serializable
data class SketchPoint(
    val x: Float,
    val y: Float,
)

@Serializable
data class SketchStroke(
    val points: List<SketchPoint>,
    val colorArgb: Long,
    val strokeWidth: Float = 4f,
    val isHighlighter: Boolean = false,
)

@Serializable
sealed interface NoteBlock {
    val id: String
    val text: String

    @Serializable
    @SerialName("text")
    data class TextBlock(
        override val id: String = UUID.randomUUID().toString(),
        val style: BlockStyle = BlockStyle.BODY,
        override val text: String = "",
        val spans: List<InlineSpan> = emptyList(),
        val isCollapsed: Boolean = false,
        val indentLevel: Int = 0,
    ) : NoteBlock

    @Serializable
    @SerialName("checklist")
    data class ChecklistBlock(
        override val id: String = UUID.randomUUID().toString(),
        override val text: String = "",
        val isChecked: Boolean = false,
        val indentLevel: Int = 0,
    ) : NoteBlock

    @Serializable
    @SerialName("table")
    data class TableBlock(
        override val id: String = UUID.randomUUID().toString(),
        val rows: List<List<String>> = listOf(listOf("", ""), listOf("", "")),
    ) : NoteBlock {
        override val text: String
            get() = rows.joinToString("\n") { row -> row.joinToString(" ") }
    }

    @Serializable
    @SerialName("image")
    data class ImageBlock(
        override val id: String = UUID.randomUUID().toString(),
        val filePath: String,
        val caption: String = "",
        val ocrText: String = "",
    ) : NoteBlock {
        override val text: String
            get() = listOf(caption, ocrText).filter { it.isNotBlank() }.joinToString(" ")
    }

    @Serializable
    @SerialName("sketch")
    data class SketchBlock(
        override val id: String = UUID.randomUUID().toString(),
        val strokes: List<SketchStroke> = emptyList(),
        val canvasHeightDp: Float = 240f,
    ) : NoteBlock {
        override val text: String get() = ""
    }

    @Serializable
    @SerialName("audio")
    data class AudioBlock(
        override val id: String = UUID.randomUUID().toString(),
        val filePath: String,
        val durationMs: Long = 0L,
        val label: String = "Voice Memo",
        val transcript: String = "",
    ) : NoteBlock {
        override val text: String get() = if (transcript.isBlank()) label else "$label $transcript"
    }
}

enum class PaperStyle(val label: String) {
    BLANK("Blank"),
    RULED("Lines"),
    GRID("Grid"),
}

@Serializable
data class Note(
    val id: String = UUID.randomUUID().toString(),
    val folderId: String,
    val blocks: List<NoteBlock> = listOf(
        NoteBlock.TextBlock(style = BlockStyle.TITLE, text = ""),
        NoteBlock.TextBlock(style = BlockStyle.BODY, text = ""),
    ),
    val isPinned: Boolean = false,
    val isLocked: Boolean = false,
    val paperStyle: PaperStyle = PaperStyle.BLANK,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
    val deletedAt: Long? = null,
) {
    fun isEffectivelyEmpty(): Boolean = blocks.all { block ->
        when (block) {
            is NoteBlock.TextBlock -> block.text.isBlank()
            is NoteBlock.ChecklistBlock -> block.text.isBlank()
            is NoteBlock.TableBlock -> false
            is NoteBlock.ImageBlock -> false
            is NoteBlock.SketchBlock -> block.strokes.isEmpty()
            is NoteBlock.AudioBlock -> false
        }
    }

    fun displayTitle(): String {
        val firstNonBlank = blocks.firstOrNull {
            (it is NoteBlock.TextBlock || it is NoteBlock.ChecklistBlock) && it.text.isNotBlank()
        }?.text?.trim()
        if (!firstNonBlank.isNullOrEmpty()) return NoteLinkParser.displayText(firstNonBlank)
        return when {
            blocks.any { it is NoteBlock.ImageBlock } -> "Photo Note"
            blocks.any { it is NoteBlock.AudioBlock } -> "Voice Memo"
            blocks.any { it is NoteBlock.SketchBlock && it.strokes.isNotEmpty() } -> "Sketch Note"
            blocks.any { it is NoteBlock.TableBlock } -> "Table Note"
            else -> "New Note"
        }
    }

    fun visibleSnippet(isUnlocked: Boolean): String {
        return if (isLocked && !isUnlocked) "Locked" else previewSnippet()
    }

    fun previewSnippet(): String {
        val firstNonBlankIndex = blocks.indexOfFirst {
            (it is NoteBlock.TextBlock || it is NoteBlock.ChecklistBlock) && it.text.isNotBlank()
        }
        val tail = if (firstNonBlankIndex == -1) blocks else blocks.drop(firstNonBlankIndex + 1)
        val rest = tail.mapNotNull { block ->
            when (block) {
                is NoteBlock.ChecklistBlock -> block.text.trim().takeIf { it.isNotEmpty() }?.let {
                    if (block.isChecked) "☑ $it" else "☐ $it"
                }
                is NoteBlock.TextBlock -> block.text.trim().takeIf { it.isNotEmpty() }?.let {
                    NoteLinkParser.displayText(it)
                }
                is NoteBlock.TableBlock -> "Table (${block.rows.size}×${block.rows.firstOrNull()?.size ?: 0})"
                is NoteBlock.ImageBlock -> block.caption.ifBlank { "Photo" }
                is NoteBlock.SketchBlock -> if (block.strokes.isNotEmpty()) "Sketch" else null
                is NoteBlock.AudioBlock -> block.label.ifBlank { "Voice Memo" }
            }
        }.joinToString(" ")
        return rest.ifBlank { "No additional text" }
    }

    fun searchableText(): String = blocks.joinToString("\n") { it.text }

    fun hasChecklist(): Boolean = blocks.any { it is NoteBlock.ChecklistBlock }

    fun hasAttachment(): Boolean = blocks.any {
        it is NoteBlock.ImageBlock || it is NoteBlock.SketchBlock || it is NoteBlock.TableBlock || it is NoteBlock.AudioBlock
    }

    fun extractTags(): Set<String> {
        val tags = linkedSetOf<String>()
        blocks.forEach { block ->
            if (block is NoteBlock.TextBlock || block is NoteBlock.ChecklistBlock || block is NoteBlock.TableBlock) {
                TAG_REGEX.findAll(block.text).forEach { match ->
                    val tag = match.groupValues[1].lowercase()
                    if (tag.isNotEmpty()) tags += tag
                }
            }
        }
        return tags
    }

    fun wordCount(): Int {
        var words = 0
        blocks.forEach { block ->
            val clean = NoteLinkParser.displayText(block.text).trim()
            if (clean.isNotEmpty()) {
                words += clean.split(WHITESPACE_REGEX).count { it.isNotBlank() }
            }
        }
        return words
    }

    fun charCount(): Int = blocks.sumOf { NoteLinkParser.displayText(it.text).length }

    /**
     * Returns indices of blocks visible when respecting collapsed HEADING and SUBHEADING sections.
     * A collapsed HEADING hides everything until the next TITLE or HEADING.
     * A collapsed SUBHEADING hides everything until the next TITLE, HEADING, or SUBHEADING.
     */
    fun visibleBlockIndices(): Set<Int> {
        val visible = linkedSetOf<Int>()
        var collapsedLevel = 0 // 0 = open, 1 = HEADING collapsed, 2 = SUBHEADING collapsed
        blocks.forEachIndexed { idx, block ->
            val headingLevel = headingLevelOf(block)
            if (collapsedLevel > 0 && headingLevel in 1..collapsedLevel) {
                collapsedLevel = 0
            }
            if (collapsedLevel == 0) {
                visible += idx
                if (block is NoteBlock.TextBlock && block.isCollapsed && headingLevel in 1..2) {
                    collapsedLevel = headingLevel
                }
            }
        }
        return visible
    }

    fun collapsedChildCount(headingIndex: Int): Int {
        val block = blocks.getOrNull(headingIndex) as? NoteBlock.TextBlock ?: return 0
        val level = headingLevelOf(block)
        if (!block.isCollapsed || level !in 1..2) return 0
        var hidden = 0
        for (i in (headingIndex + 1) until blocks.size) {
            val nextLevel = headingLevelOf(blocks[i])
            if (nextLevel in 1..level) break
            hidden++
        }
        return hidden
    }

    private fun headingLevelOf(block: NoteBlock): Int {
        if (block !is NoteBlock.TextBlock) return 0
        return when (block.style) {
            BlockStyle.TITLE -> 1
            BlockStyle.HEADING -> 1
            BlockStyle.SUBHEADING -> 2
            else -> 0
        }
    }

    /**
     * Groups contiguous checklist runs so unchecked items stay on top and checked items move below.
     */
    fun hasCheckedItems(): Boolean = blocks.any { it is NoteBlock.ChecklistBlock && it.isChecked }

    fun withSortedChecklist(): Note {
        val result = mutableListOf<NoteBlock>()
        var i = 0
        while (i < blocks.size) {
            val block = blocks[i]
            if (block is NoteBlock.ChecklistBlock) {
                val run = mutableListOf<NoteBlock.ChecklistBlock>()
                while (i < blocks.size && blocks[i] is NoteBlock.ChecklistBlock) {
                    run += blocks[i] as NoteBlock.ChecklistBlock
                    i++
                }
                result += run.filterNot { it.isChecked }
                result += run.filter { it.isChecked }
            } else {
                result += block
                i++
            }
        }
        return copy(blocks = result)
    }

    fun withAllUnchecked(): Note = copy(
        blocks = blocks.map { b ->
            if (b is NoteBlock.ChecklistBlock && b.isChecked) b.copy(isChecked = false) else b
        },
    )

    fun withoutCheckedItems(): Note {
        val remaining = blocks.filterNot { it is NoteBlock.ChecklistBlock && it.isChecked }
        return if (remaining.isEmpty()) {
            copy(blocks = listOf(NoteBlock.TextBlock(style = BlockStyle.TITLE, text = "")))
        } else {
            copy(blocks = remaining)
        }
    }

    fun toMarkdown(): String {
        val sb = StringBuilder()
        var numberIndex = 1
        blocks.forEach { block ->
            when (block) {
                is NoteBlock.ChecklistBlock -> {
                    numberIndex = 1
                    val indent = "  ".repeat(block.indentLevel.coerceIn(0, MAX_INDENT))
                    val mark = if (block.isChecked) "x" else " "
                    sb.appendLine("$indent- [$mark] ${block.text}")
                }
                is NoteBlock.TextBlock -> {
                    val text = NoteLinkParser.displayText(block.text)
                    val indent = "  ".repeat(block.indentLevel.coerceIn(0, MAX_INDENT))
                    when (block.style) {
                        BlockStyle.TITLE -> {
                            numberIndex = 1
                            if (text.isNotBlank()) sb.appendLine("# $text")
                        }
                        BlockStyle.HEADING -> {
                            numberIndex = 1
                            sb.appendLine("## $text")
                        }
                        BlockStyle.SUBHEADING -> {
                            numberIndex = 1
                            sb.appendLine("### $text")
                        }
                        BlockStyle.BODY -> {
                            numberIndex = 1
                            sb.appendLine("$indent$text")
                        }
                        BlockStyle.MONOSPACED -> {
                            numberIndex = 1
                            sb.appendLine("`$text`")
                        }
                        BlockStyle.BULLET -> {
                            numberIndex = 1
                            sb.appendLine("$indent- $text")
                        }
                        BlockStyle.DASHED -> {
                            numberIndex = 1
                            sb.appendLine("$indent- $text")
                        }
                        BlockStyle.NUMBERED -> {
                            sb.appendLine("$indent${numberIndex++}. $text")
                        }
                        BlockStyle.QUOTE -> {
                            numberIndex = 1
                            sb.appendLine("$indent> $text")
                        }
                    }
                }
                is NoteBlock.TableBlock -> {
                    numberIndex = 1
                    if (block.rows.isNotEmpty()) {
                        val cols = block.rows.maxOf { it.size }.coerceAtLeast(1)
                        block.rows.forEachIndexed { rIdx, row ->
                            val padded = List(cols) { c -> row.getOrElse(c) { "" }.replace("|", "\\|") }
                            sb.appendLine("| ${padded.joinToString(" | ")} |")
                            if (rIdx == 0) {
                                sb.appendLine("| ${List(cols) { "---" }.joinToString(" | ")} |")
                            }
                        }
                    }
                }
                is NoteBlock.ImageBlock -> {
                    numberIndex = 1
                    sb.appendLine("![${block.caption.ifBlank { "Photo" }}](${block.filePath})")
                }
                is NoteBlock.SketchBlock -> {
                    numberIndex = 1
                    if (block.strokes.isNotEmpty()) sb.appendLine("_[Sketch]_")
                }
                is NoteBlock.AudioBlock -> {
                    numberIndex = 1
                    sb.appendLine("_[${block.label.ifBlank { "Voice Memo" }}]_")
                }
            }
        }
        return sb.toString().trimEnd()
    }

    companion object {
        const val MAX_INDENT = 4
        val TAG_REGEX = Regex("""(?:^|\s)#([a-zA-Z0-9_\u00C0-\u024F]+)""")
        private val WHITESPACE_REGEX = Regex("""\s+""")
    }
}

enum class TimeBucket(val label: String) {
    PINNED("Pinned"),
    TODAY("Today"),
    PREVIOUS_7_DAYS("Previous 7 Days"),
    PREVIOUS_30_DAYS("Previous 30 Days"),
    EARLIER("Earlier"),
    ALL("Notes"),
}

enum class NotesViewMode {
    LIST,
    GALLERY,
}

enum class NoteSortOrder(val label: String) {
    DATE_EDITED("Date Edited"),
    DATE_CREATED("Date Created"),
    TITLE("Title"),
}

data class NoteSection(
    val bucket: TimeBucket,
    val notes: List<Note>,
)

object NoteBucketer {
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    fun groupNotes(
        notes: List<Note>,
        nowMillis: Long,
        sortOrder: NoteSortOrder = NoteSortOrder.DATE_EDITED,
        groupPinnedSeparately: Boolean = true,
        groupByDate: Boolean = true,
    ): List<NoteSection> {
        val sorted = when (sortOrder) {
            NoteSortOrder.DATE_EDITED -> notes.sortedByDescending { it.updatedAt }
            NoteSortOrder.DATE_CREATED -> notes.sortedByDescending { it.createdAt }
            NoteSortOrder.TITLE -> notes.sortedBy { it.displayTitle().lowercase() }
        }

        val grouped = linkedMapOf<TimeBucket, MutableList<Note>>()
        TimeBucket.entries.forEach { grouped[it] = mutableListOf() }

        val startOfToday = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val sevenDaysAgo = startOfToday - 7L * DAY_MS
        val thirtyDaysAgo = startOfToday - 30L * DAY_MS

        for (note in sorted) {
            val bucket = when {
                groupPinnedSeparately && note.isPinned -> TimeBucket.PINNED
                !groupByDate -> TimeBucket.ALL
                note.updatedAt >= startOfToday -> TimeBucket.TODAY
                note.updatedAt >= sevenDaysAgo -> TimeBucket.PREVIOUS_7_DAYS
                note.updatedAt >= thirtyDaysAgo -> TimeBucket.PREVIOUS_30_DAYS
                else -> TimeBucket.EARLIER
            }
            grouped.getValue(bucket).add(note)
        }

        return grouped
            .filterValues { it.isNotEmpty() }
            .map { (bucket, list) -> NoteSection(bucket = bucket, notes = list) }
    }
}
