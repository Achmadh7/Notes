package com.notedpad.app.data.local

import android.content.Context
import com.notedpad.app.data.model.NoteSortOrder
import com.notedpad.app.data.model.PaperStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AccentPreset(val label: String) {
    BLUE("COUI Blue"),
    VIOLET("Violet"),
    MINT("Mint"),
    MONET("Wallpaper"),
}

data class AppSettings(
    val defaultSortOrder: NoteSortOrder = NoteSortOrder.DATE_EDITED,
    val defaultPaperStyle: PaperStyle = PaperStyle.BLANK,
    val autoSortChecklist: Boolean = false,
    val groupByDate: Boolean = true,
    val accentPreset: AccentPreset = AccentPreset.BLUE,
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
        val accent = prefs.getString(KEY_ACCENT, null)
            ?.let { runCatching { AccentPreset.valueOf(it) }.getOrNull() }
            ?: AccentPreset.BLUE
        return AppSettings(
            defaultSortOrder = sort,
            defaultPaperStyle = paper,
            autoSortChecklist = prefs.getBoolean(KEY_AUTO_SORT_CHECKLIST, false),
            groupByDate = prefs.getBoolean(KEY_GROUP_BY_DATE, true),
            accentPreset = accent,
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

    fun setAutoSortChecklist(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_SORT_CHECKLIST, enabled).apply()
        _settings.value = _settings.value.copy(autoSortChecklist = enabled)
    }

    fun setGroupByDate(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_GROUP_BY_DATE, enabled).apply()
        _settings.value = _settings.value.copy(groupByDate = enabled)
    }

    fun setAccentPreset(preset: AccentPreset) {
        prefs.edit().putString(KEY_ACCENT, preset.name).apply()
        _settings.value = _settings.value.copy(accentPreset = preset)
    }

    companion object {
        private const val PREFS_NAME = "notedpad_settings"
        private const val KEY_SORT = "default_sort_order"
        private const val KEY_PAPER = "default_paper_style"
        private const val KEY_AUTO_SORT_CHECKLIST = "auto_sort_checklist"
        private const val KEY_GROUP_BY_DATE = "group_by_date"
        private const val KEY_ACCENT = "accent_preset"
    }
}
