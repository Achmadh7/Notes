package com.notedpad.app.data.model

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.round

data class MathSuggestion(
    val expression: String,
    val formattedResult: String,
)

/** Recursive-descent arithmetic evaluator for trailing `<expression>=` snippets. */
object MathNotesEvaluator {
    private val TRAILING_EXPR_REGEX = Regex("""([0-9(][0-9.,\s+\-*/^%()]*)=\s*$""")
    private val OPERATOR_REGEX = Regex("""[+\-*/^%]""")

    fun evaluateTrailingEquals(text: String): MathSuggestion? {
        val trimmed = text.trimEnd()
        if (!trimmed.endsWith("=")) return null
        val match = TRAILING_EXPR_REGEX.find(trimmed) ?: return null
        val rawExpr = match.groupValues[1].trim()
        if (!OPERATOR_REGEX.containsMatchIn(rawExpr)) return null

        val value = evaluateExpression(rawExpr) ?: return null
        if (!value.isFinite()) return null
        return MathSuggestion(
            expression = rawExpr,
            formattedResult = formatNumber(value),
        )
    }

    fun evaluateExpression(expression: String): Double? {
        val normalized = expression.replace(",", "").replace(" ", "")
        if (normalized.isEmpty()) return null
        return try {
            val parser = Parser(normalized)
            val result = parser.parseExpression()
            if (parser.pos != normalized.length || !result.isFinite()) null else result
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private fun formatNumber(value: Double): String {
        if (abs(value) < 1e-12) return "0"
        val roundedInt = round(value)
        if (abs(value - roundedInt) < 1e-9 && abs(roundedInt) < 1e15) {
            return roundedInt.toLong().toString()
        }
        val scaled = round(value * 1_000_000.0) / 1_000_000.0
        val raw = scaled.toString()
        return if (raw.contains('.') && !raw.contains('E', ignoreCase = true)) {
            raw.trimEnd('0').trimEnd('.')
        } else {
            raw
        }
    }

    private class Parser(private val src: String) {
        var pos: Int = 0

        fun parseExpression(): Double {
            var left = parseTerm()
            while (pos < src.length) {
                when (src[pos]) {
                    '+' -> {
                        pos++
                        left += parseTerm()
                    }
                    '-' -> {
                        pos++
                        left -= parseTerm()
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parsePower()
            while (pos < src.length) {
                when (src[pos]) {
                    '*' -> {
                        pos++
                        left *= parsePower()
                    }
                    '/' -> {
                        pos++
                        val right = parsePower()
                        if (abs(right) < 1e-15) throw IllegalArgumentException("Division by zero")
                        left /= right
                    }
                    '%' -> {
                        pos++
                        val right = parsePower()
                        if (abs(right) < 1e-15) throw IllegalArgumentException("Modulo by zero")
                        left %= right
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parsePower(): Double {
            val base = parseUnary()
            if (pos < src.length && src[pos] == '^') {
                pos++
                val exp = parsePower()
                return base.pow(exp)
            }
            return base
        }

        private fun parseUnary(): Double {
            if (pos < src.length && src[pos] == '+') {
                pos++
                return parseUnary()
            }
            if (pos < src.length && src[pos] == '-') {
                pos++
                return -parseUnary()
            }
            return parsePrimary()
        }

        private fun parsePrimary(): Double {
            if (pos >= src.length) throw IllegalArgumentException("Unexpected end")
            if (src[pos] == '(') {
                pos++
                val value = parseExpression()
                if (pos >= src.length || src[pos] != ')') throw IllegalArgumentException("Missing ')'")
                pos++
                return value
            }
            val start = pos
            var hasDot = false
            while (pos < src.length && (src[pos].isDigit() || (src[pos] == '.' && !hasDot))) {
                if (src[pos] == '.') hasDot = true
                pos++
            }
            if (start == pos) throw IllegalArgumentException("Expected number")
            return src.substring(start, pos).toDoubleOrNull()
                ?: throw IllegalArgumentException("Invalid number")
        }
    }
}

data class NoteLinkRef(
    val noteId: String,
    val title: String,
    val startIndex: Int,
    val endIndex: Int,
)

/**
 * Parses `[[noteId|Title]]` inter-note links and detects trailing `>>query` link triggers.
 */
object NoteLinkParser {
    private val LINK_REGEX = Regex("""\[\[([^|\]]+)\|([^\]]+)]]""")
    private val TRIGGER_REGEX = Regex("""(?:^|\s)>>([^\s>\[\]]*)$""")

    fun extractLinks(text: String): List<NoteLinkRef> =
        LINK_REGEX.findAll(text).map { m ->
            NoteLinkRef(
                noteId = m.groupValues[1],
                title = m.groupValues[2],
                startIndex = m.range.first,
                endIndex = m.range.last + 1,
            )
        }.toList()

    fun displayText(text: String): String =
        LINK_REGEX.replace(text) { m -> m.groupValues[2] }

    /** Returns the filter query after `>>` if the text ends with a link trigger, else null. */
    fun detectTriggerQuery(text: String): String? {
        val match = TRIGGER_REGEX.find(text) ?: return null
        return match.groupValues[1]
    }

    fun replaceTrailingTrigger(text: String, noteId: String, title: String): String {
        val safeTitle = title.replace("|", " ").replace("]", "").trim().ifEmpty { "Note" }
        val token = "[[$noteId|$safeTitle]]"
        val match = TRIGGER_REGEX.find(text) ?: return "$text $token".trim()
        val triggerStart = text.lastIndexOf(">>", match.range.last)
        if (triggerStart == -1) return "$text $token".trim()
        return text.substring(0, triggerStart) + token
    }
}

object SmartFolderMatcher {
    fun matches(note: Note, rule: SmartFolderRule, unlockedNoteIds: Set<String>): Boolean {
        if (note.deletedAt != null) return false
        val isUnlocked = !note.isLocked || note.id in unlockedNoteIds
        if (rule.onlyPinned && !note.isPinned) return false
        if (rule.onlyLocked && !note.isLocked) return false
        if (rule.onlyWithChecklists && (!isUnlocked || !note.hasChecklist())) return false
        if (rule.onlyWithAttachments && (!isUnlocked || !note.hasAttachment())) return false
        if (rule.tags.isNotEmpty()) {
            if (!isUnlocked) return false
            val noteTags = note.extractTags()
            if (!rule.tags.all { it.lowercase() in noteTags }) return false
        }
        return true
    }
}

data class WebUrlRef(
    val url: String,
    val host: String,
    val startIndex: Int,
    val endIndex: Int,
)

object WebLinkParser {
    private val URL_REGEX = Regex(
        """(?<![a-zA-Z0-9.@])((?:https?://|www\.)[^\s\)\]\>"']+|[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.(?:com|org|net|io|dev|app|id|edu|gov|co|ai|me|sh)(?:/[^\s\)\]\>"']*)?)""",
        RegexOption.IGNORE_CASE,
    )

    fun extractUrls(text: String): List<WebUrlRef> {
        if (!text.contains('.')) return emptyList()
        return URL_REGEX.findAll(text).mapNotNull { match ->
            val raw = match.groupValues[1].trimEnd('.', ',', ';', ':', '!', '?')
            if (raw.length < 4) return@mapNotNull null
            val normalized = if (raw.startsWith("http://", ignoreCase = true) || raw.startsWith("https://", ignoreCase = true)) {
                raw
            } else {
                "https://$raw"
            }
            val host = normalized.substringAfter("://").substringBefore('/').substringBefore('?').ifBlank { normalized }
            WebUrlRef(
                url = normalized,
                host = host,
                startIndex = match.range.first,
                endIndex = match.range.first + raw.length,
            )
        }.toList()
    }
}
