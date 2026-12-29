package com.notedpad.app

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notedpad.app.data.local.AppPreferences
import com.notedpad.app.data.local.SqliteNotesStorage
import com.notedpad.app.data.repository.NotesRepository
import com.notedpad.app.data.security.NoteLockManager
import com.notedpad.app.data.security.SharedPreferencesPasscodeStore
import com.notedpad.app.ui.AppLaunchAction
import com.notedpad.app.ui.NotedpadApp
import com.notedpad.app.ui.theme.NotedpadUiUiTheme
import com.notedpad.app.ui.widget.NotedpadWidgetProvider
import kotlinx.coroutines.Dispatchers
import java.io.File

class MainActivity : ComponentActivity() {

    private lateinit var lockManager: NoteLockManager
    private var pendingLaunchAction by mutableStateOf<AppLaunchAction?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { splashView ->
                splashView.remove()
            }
        }

        pendingLaunchAction = extractLaunchAction(intent)

        val storage = SqliteNotesStorage(applicationContext)
        val repository = NotesRepository(
            storage = storage,
            ioDispatcher = Dispatchers.IO,
            mediaDirectory = File(applicationContext.filesDir, "note_media"),
        )
        lockManager = NoteLockManager(SharedPreferencesPasscodeStore(applicationContext))
        val appPreferences = AppPreferences(applicationContext)

        setContent {
            val repo = remember { repository }
            val lockMgr = remember { lockManager }
            val prefs = remember { appPreferences }
            val settings by prefs.settings.collectAsStateWithLifecycle()
            val isDark = settings.themeMode.resolveDarkTheme(isSystemInDarkTheme())
            DisposableEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isDark },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isDark },
                )
                onDispose {}
            }

            NotedpadUiUiTheme(darkTheme = isDark) {
                NotedpadApp(
                    repository = repo,
                    lockManager = lockMgr,
                    appPreferences = prefs,
                    launchAction = pendingLaunchAction,
                    onLaunchActionConsumed = { pendingLaunchAction = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractLaunchAction(intent)?.let { pendingLaunchAction = it }
    }

    override fun onStop() {
        super.onStop()
        if (::lockManager.isInitialized) {
            lockManager.lockAllSessions()
        }
        NotedpadWidgetProvider.notifyUpdated(applicationContext)
    }

    private fun extractLaunchAction(intent: Intent?): AppLaunchAction? {
        if (intent == null) return null
        return when (intent.action) {
            NotedpadWidgetProvider.ACTION_NEW_NOTE -> AppLaunchAction.NewNote
            NotedpadWidgetProvider.ACTION_SEARCH -> AppLaunchAction.OpenSearch
            NotedpadWidgetProvider.ACTION_OPEN_NOTE -> {
                intent.getStringExtra(NotedpadWidgetProvider.EXTRA_NOTE_ID)
                    ?.takeIf { it.isNotBlank() }
                    ?.let { AppLaunchAction.OpenNote(it) }
            }
            Intent.ACTION_SEND -> {
                val type = intent.type.orEmpty()
                when {
                    type.startsWith("text/") -> {
                        val shared = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty().trim()
                        if (shared.isNotEmpty()) AppLaunchAction.ShareText(shared) else null
                    }
                    type.startsWith("image/") -> {
                        val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                        } else {
                            @Suppress("DEPRECATION")
                            intent.getParcelableExtra(Intent.EXTRA_STREAM)
                        }
                        uri?.let { AppLaunchAction.ShareImage(it) }
                    }
                    else -> null
                }
            }
            else -> null
        }
    }
}
