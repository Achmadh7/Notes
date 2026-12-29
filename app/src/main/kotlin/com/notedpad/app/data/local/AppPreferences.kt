package com.notedpad.app.data.local

import android.content.Context
import com.notedpad.app.data.model.BlockStyle
import com.notedpad.app.data.model.NoteSortOrder
import com.notedpad.app.data.model.PaperStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    fun resolveDarkTheme(systemDark: Boolean): Boolean = when (this) {
        SYSTEM -> systemDark
        LIGHT -> false
        DARK -> true
    }
}

val NEW_NOTE_START_STYLES: List<BlockStyle> = listOf(
    BlockStyle.TITLE,
    BlockStyle.HEADING,
    BlockStyle.SUBHEADING,
    BlockStyle.BODY,
)

fun BlockStyle.startStyleLabel(): String = when (this) {
    BlockStyle.TITLE -> "Title"
    BlockStyle.HEADING -> "Heading"
    BlockStyle.SUBHEADING -> "Subheading"
    else -> "Body"
}

data class AppSettings(
    val defaultSortOrder: NoteSortOrder = NoteSortOrder.DATE_EDITED,
    val defaultPaperStyle: PaperStyle = PaperStyle.BLANK,
    val newNoteStartStyle: BlockStyle = BlockStyle.TITLE,
    val autoSortChecklist: Boolean = false,
    val groupByDate: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val useLightEditorPaper: Boolean = false,
)

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun readSettings(): AppSettings {
        val sort = prefs.getString(KEY_SORT, null)
            ?.let { runCatching { NoteSortOrder.valueOf(it) }.getOrNull() }
            ?: NoteSortOrder.DATE_EDITED
        val paper = prefs.getString(KEY_PAPER, null)
            ?.let { runCatching { PaperStyle.valueOf(it) }.getOrNull() }
            ?: PaperStyle.BLANK
        val startStyle = prefs.getString(KEY_NEW_NOTE_START_STYLE, null)
            ?.let { runCatching { BlockStyle.valueOf(it) }.getOrNull() }
            ?.takeIf { it in NEW_NOTE_START_STYLES }
            ?: BlockStyle.TITLE
        val themeMode = prefs.getString(KEY_THEME_MODE, null)
            ?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
            ?: AppThemeMode.SYSTEM
        return AppSettings(
            defaultSortOrder = sort,
            defaultPaperStyle = paper,
            newNoteStartStyle = startStyle,
            autoSortChecklist = prefs.getBoolean(KEY_AUTO_SORT_CHECKLIST, false),
            groupByDate = prefs.getBoolean(KEY_GROUP_BY_DATE, true),
            themeMode = themeMode,
            useLightEditorPaper = prefs.getBoolean(KEY_LIGHT_EDITOR_PAPER, false),
        )
    }

    fun setDefaultSortOrder(order: NoteSortOrder) {
        prefs.edit().putString(KEY_SORT, order.name).apply()
        _settings.value = _settings.value.copy(defaultSortOrder = order)
    }

    fun setDefaultPaperStyle(style: PaperStyle) {
        prefs.edit().putString(KEY_PAPER, style.name).apply()
        _settings.value = _settings.value.copy(defaultPaperStyle = style)
    }

    fun setNewNoteStartStyle(style: BlockStyle) {
        val safe = if (style in NEW_NOTE_START_STYLES) style else BlockStyle.TITLE
        prefs.edit().putString(KEY_NEW_NOTE_START_STYLE, safe.name).apply()
        _settings.value = _settings.value.copy(newNoteStartStyle = safe)
    }

    fun setAutoSortChecklist(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_SORT_CHECKLIST, enabled).apply()
        _settings.value = _settings.value.copy(autoSortChecklist = enabled)
    }

    fun setGroupByDate(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_GROUP_BY_DATE, enabled).apply()
        _settings.value = _settings.value.copy(groupByDate = enabled)
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    fun setUseLightEditorPaper(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LIGHT_EDITOR_PAPER, enabled).apply()
        _settings.value = _settings.value.copy(useLightEditorPaper = enabled)
    }

    companion object {
        private const val PREFS_NAME = "notedpad_settings"
        private const val KEY_SORT = "default_sort_order"
        private const val KEY_PAPER = "default_paper_style"
        private const val KEY_NEW_NOTE_START_STYLE = "new_note_start_style"
        private const val KEY_AUTO_SORT_CHECKLIST = "auto_sort_checklist"
        private const val KEY_GROUP_BY_DATE = "group_by_date"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_LIGHT_EDITOR_PAPER = "light_editor_paper"
    }
}
