package com.notedpad.app.ui.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.notedpad.app.MainActivity
import com.notedpad.app.R
import com.notedpad.app.data.local.SqliteNotesStorage
import java.util.concurrent.Executors

/**
 * Lightweight native home-screen widget displaying pinned & recent notes
 * with one-tap New Note compose and direct deep-links into MainActivity.
 */
class NotedpadWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        widgetExecutor.execute {
            try {
                val notes = runCatching {
                    val storage = SqliteNotesStorage(appContext)
                    storage.loadNotes()
                        .filter { it.deletedAt == null }
                        .sortedWith(compareByDescending<com.notedpad.app.data.model.Note> { it.isPinned }.thenByDescending { it.updatedAt })
                        .take(4)
                }.getOrDefault(emptyList())

                val rowIds = intArrayOf(
                    R.id.widget_note_0,
                    R.id.widget_note_1,
                    R.id.widget_note_2,
                    R.id.widget_note_3,
                )

                val piFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

                for (widgetId in appWidgetIds) {
                    val views = RemoteViews(appContext.packageName, R.layout.widget_notedpad)

                    val launchIntent = Intent(appContext, MainActivity::class.java)
                    views.setOnClickPendingIntent(
                        R.id.widget_title,
                        PendingIntent.getActivity(appContext, 100 + widgetId, launchIntent, piFlags),
                    )

                    val newNoteIntent = Intent(appContext, MainActivity::class.java).apply {
                        action = ACTION_NEW_NOTE
                    }
                    views.setOnClickPendingIntent(
                        R.id.widget_new_note,
                        PendingIntent.getActivity(appContext, 200 + widgetId, newNoteIntent, piFlags),
                    )

                    if (notes.isEmpty()) {
                        views.setViewVisibility(R.id.widget_empty, View.VISIBLE)
                        rowIds.forEach { views.setViewVisibility(it, View.GONE) }
                    } else {
                        views.setViewVisibility(R.id.widget_empty, View.GONE)
                        rowIds.forEachIndexed { idx, viewId ->
                            val note = notes.getOrNull(idx)
                            if (note == null) {
                                views.setViewVisibility(viewId, View.GONE)
                            } else {
                                val prefix = if (note.isPinned) "● " else ""
                                val label = if (note.isLocked) "${prefix}Locked Note" else "$prefix${note.displayTitle()}"
                                views.setTextViewText(viewId, label)
                                views.setViewVisibility(viewId, View.VISIBLE)
                                val openIntent = Intent(appContext, MainActivity::class.java).apply {
                                    action = ACTION_OPEN_NOTE
                                    putExtra(EXTRA_NOTE_ID, note.id)
                                }
                                views.setOnClickPendingIntent(
                                    viewId,
                                    PendingIntent.getActivity(appContext, 300 + widgetId * 10 + idx, openIntent, piFlags),
                                )
                            }
                        }
                    }

                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private val widgetExecutor = Executors.newSingleThreadExecutor()
        const val ACTION_NEW_NOTE = "com.notedpad.app.action.NEW_NOTE"
        const val ACTION_SEARCH = "com.notedpad.app.action.SEARCH"
        const val ACTION_OPEN_NOTE = "com.notedpad.app.action.OPEN_NOTE"
        const val EXTRA_NOTE_ID = "extra_note_id"

        fun notifyUpdated(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, NotedpadWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return
            val intent = Intent(context, NotedpadWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            context.sendBroadcast(intent)
        }
    }
}
