package com.notedpad.app

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import com.notedpad.app.data.local.SqliteNotesStorage
import com.notedpad.app.data.repository.NotesRepository
import com.notedpad.app.data.security.NoteLockManager
import com.notedpad.app.data.security.SharedPreferencesPasscodeStore
import com.notedpad.app.ui.NotedpadApp
import com.notedpad.app.ui.theme.NotedpadTheme
import kotlinx.coroutines.Dispatchers

class MainActivity : ComponentActivity() {

    private lateinit var lockManager: NoteLockManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { splashView ->
                splashView.remove()
            }
        }

        val storage = SqliteNotesStorage(applicationContext)
        val repository = NotesRepository(storage, ioDispatcher = Dispatchers.IO)
        lockManager = NoteLockManager(SharedPreferencesPasscodeStore(applicationContext))

        setContent {
            val isDark = isSystemInDarkTheme()
            DisposableEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isDark },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isDark },
                )
                onDispose {}
            }

            val repo = remember { repository }
            val lockMgr = remember { lockManager }
            NotedpadTheme(darkTheme = isDark) {
                NotedpadApp(repository = repo, lockManager = lockMgr)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (::lockManager.isInitialized) {
            lockManager.lockAllSessions()
        }
    }
}
