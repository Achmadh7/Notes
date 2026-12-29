package com.notedpad.app.ui

import android.net.Uri
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.notedpad.app.data.local.AppPreferences
import com.notedpad.app.data.local.AppSettings
import com.notedpad.app.data.model.BlockStyle
import com.notedpad.app.data.model.NoteBlock
import com.notedpad.app.data.model.PaperStyle
import com.notedpad.app.data.model.SystemFolderType
import com.notedpad.app.ui.editor.NoteMediaStorage
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.unit.IntOffset
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.notedpad.app.data.repository.NotesRepository
import com.notedpad.app.data.security.NoteLockManager
import com.notedpad.app.ui.components.UiUiOverlayController
import com.notedpad.app.ui.components.UiUiToastHost
import com.notedpad.app.ui.components.LocalAppAnimatedVisibility
import com.notedpad.app.ui.components.LocalAppOverlayHost
import com.notedpad.app.ui.components.LocalAppSharedTransition
import com.notedpad.app.ui.components.LocalAppToastController
import com.notedpad.app.ui.components.rememberUiUiToastController
import com.notedpad.app.ui.editor.NoteEditorScreen
import com.notedpad.app.ui.editor.NoteEditorViewModel
import com.notedpad.app.ui.folders.FoldersScreen
import com.notedpad.app.ui.folders.FoldersViewModel
import com.notedpad.app.ui.notes.NotesListScreen
import com.notedpad.app.ui.notes.NotesListViewModel
import com.notedpad.app.ui.theme.UiUiMotion
import com.notedpad.app.ui.theme.UiUiTheme

private object Routes {
    const val FOLDERS = "folders"
    const val NOTES_LIST = "notes/{folderId}?openSearch={openSearch}"
    const val TAG_NOTES = "tags/{tag}"
    const val EDITOR = "editor/{noteId}"

    fun notesList(folderId: String, openSearch: Boolean = false) =
        "notes/$folderId?openSearch=$openSearch"
    fun tagNotes(tag: String) = "tags/$tag"
    fun editor(noteId: String) = "editor/$noteId"
}

sealed interface AppLaunchAction {
    data object NewNote : AppLaunchAction
    data object OpenSearch : AppLaunchAction
    data class OpenNote(val noteId: String) : AppLaunchAction
    data class ShareText(val text: String) : AppLaunchAction
    data class ShareImage(val uri: Uri) : AppLaunchAction
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun NotedpadApp(
    repository: NotesRepository,
    lockManager: NoteLockManager,
    appPreferences: AppPreferences? = null,
    launchAction: AppLaunchAction? = null,
    onLaunchActionConsumed: () -> Unit = {},
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val reducedMotion = UiUiTheme.reducedMotion
    LaunchedEffect(launchAction) {
        val action = launchAction ?: return@LaunchedEffect
        repository.awaitLoaded()
        when (action) {
            AppLaunchAction.NewNote -> {
                val created = repository.createNote(
                    folderId = "",
                    paperStyle = appPreferences?.settings?.value?.defaultPaperStyle ?: PaperStyle.BLANK,
                    startStyle = appPreferences?.settings?.value?.newNoteStartStyle ?: BlockStyle.TITLE,
                )
                navController.navigate(Routes.editor(created.id))
            }
            AppLaunchAction.OpenSearch -> {
                val allId = repository.folders.value
                    .firstOrNull { it.systemType == SystemFolderType.ALL_NOTES }?.id
                if (allId != null) {
                    navController.navigate(Routes.notesList(allId, openSearch = true))
                }
            }
            is AppLaunchAction.OpenNote -> {
                if (repository.getNote(action.noteId) != null) {
                    navController.navigate(Routes.editor(action.noteId))
                }
            }
            is AppLaunchAction.ShareText -> {
                val lines = action.text.lines()
                val title = lines.firstOrNull().orEmpty().take(120)
                val body = lines.drop(1).joinToString("\n").trim()
                val blocks = buildList {
                    add(NoteBlock.TextBlock(style = BlockStyle.TITLE, text = title))
                    if (body.isNotEmpty()) {
                        add(NoteBlock.TextBlock(style = BlockStyle.BODY, text = body))
                    } else {
                        add(NoteBlock.TextBlock(style = BlockStyle.BODY, text = ""))
                    }
                }
                val created = repository.createNoteWithBlocks(
                    blocks = blocks,
                    paperStyle = appPreferences?.settings?.value?.defaultPaperStyle ?: PaperStyle.BLANK,
                )
                navController.navigate(Routes.editor(created.id))
            }
            is AppLaunchAction.ShareImage -> {
                val savedPath = NoteMediaStorage.copyImageToInternalStorage(context, action.uri)
                if (savedPath != null) {
                    val created = repository.createNoteWithBlocks(
                        blocks = listOf(
                            NoteBlock.TextBlock(style = BlockStyle.TITLE, text = ""),
                            NoteBlock.ImageBlock(filePath = savedPath),
                            NoteBlock.TextBlock(style = BlockStyle.BODY, text = ""),
                        ),
                        paperStyle = appPreferences?.settings?.value?.defaultPaperStyle ?: PaperStyle.BLANK,
                    )
                    navController.navigate(Routes.editor(created.id))
                }
            }
        }
        onLaunchActionConsumed()
    }
    val enterFade = tween<Float>(durationMillis = if (reducedMotion) 100 else 180, easing = UiUiMotion.EaseOut)
    val exitFade = tween<Float>(durationMillis = if (reducedMotion) 80 else 150, easing = UiUiMotion.EaseOut)
    val pushSlide = if (reducedMotion) tween<IntOffset>(durationMillis = 120) else UiUiMotion.fromResponse(response = 0.30f, dampingRatio = 1.0f)
    val pushDim = tween<Float>(durationMillis = 250, easing = UiUiMotion.EaseOut)
    val overlayController = remember { UiUiOverlayController() }
    val toastController = rememberUiUiToastController()
    val colors = UiUiTheme.colors
    val settingsFlow = remember(appPreferences) { appPreferences?.settings ?: MutableStateFlow(AppSettings()) }
    val appSettings by settingsFlow.collectAsStateWithLifecycle()
    val rootBg = colors.groupedBackground
    val rootBackdrop = rememberLayerBackdrop {
        drawRect(rootBg)
        drawContent()
    }

    CompositionLocalProvider(
        LocalAppOverlayHost provides overlayController,
        LocalAppToastController provides toastController,
    ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (toastController.current != null) {
                                Modifier.layerBackdrop(rootBackdrop)
                            } else {
                                Modifier
                            },
                        ),
                ) {
                SharedTransitionLayout {
                    CompositionLocalProvider(LocalAppSharedTransition provides this@SharedTransitionLayout) {
                // Horizontal push/pop slide transition across Folders, NotesList, and NoteEditor:
                // incoming page slides in from trailing edge; previous page drifts -25% left and dims.
                NavHost(
            navController = navController,
            startDestination = Routes.FOLDERS,
            enterTransition = {
                if (reducedMotion) {
                    fadeIn(enterFade)
                } else {
                    slideInHorizontally(pushSlide) { it } + fadeIn(enterFade)
                }
            },
            exitTransition = {
                if (reducedMotion) {
                    fadeOut(exitFade, targetAlpha = 0f)
                } else {
                    slideOutHorizontally(pushSlide) { -it / 4 } + fadeOut(pushDim, targetAlpha = 0.5f)
                }
            },
            popEnterTransition = {
                if (reducedMotion) {
                    fadeIn(enterFade)
                } else {
                    slideInHorizontally(pushSlide) { -it / 4 } + fadeIn(pushDim, initialAlpha = 0.5f)
                }
            },
            popExitTransition = {
                if (reducedMotion) {
                    fadeOut(exitFade, targetAlpha = 0f)
                } else {
                    slideOutHorizontally(pushSlide) { it }
                }
            },
        ) {
            composable(Routes.FOLDERS) {
                val vm: FoldersViewModel = viewModel(
                    factory = FoldersViewModel.Factory(repository, lockManager, appPreferences),
                )
                CompositionLocalProvider(LocalAppAnimatedVisibility provides this@composable) {
                FoldersScreen(
                    viewModel = vm,
                    onOpenFolder = { folderId ->
                        navController.navigate(Routes.notesList(folderId))
                    },
                    onOpenNote = { noteId ->
                        navController.navigate(Routes.editor(noteId))
                    },
                    onOpenTag = { tag ->
                        navController.navigate(Routes.tagNotes(tag))
                    },
                )
                }
            }

            composable(
                route = Routes.TAG_NOTES,
                arguments = listOf(navArgument("tag") { type = NavType.StringType }),
            ) { backStackEntry ->
                val tag = backStackEntry.arguments?.getString("tag").orEmpty()
                val vm: NotesListViewModel = viewModel(
                    key = "tag_vm_$tag",
                    factory = NotesListViewModel.Factory(
                        folderId = "",
                        repository = repository,
                        lockManager = lockManager,
                        initialTag = tag,
                        appPreferences = appPreferences,
                    ),
                )
                CompositionLocalProvider(LocalAppAnimatedVisibility provides this@composable) {
                NotesListScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onOpenNote = { noteId ->
                        navController.navigate(Routes.editor(noteId))
                    },
                )
                }
            }

            composable(
                route = Routes.NOTES_LIST,
                arguments = listOf(
                    navArgument("folderId") { type = NavType.StringType },
                    navArgument("openSearch") {
                        type = NavType.BoolType
                        defaultValue = false
                    },
                ),
            ) { backStackEntry ->
                val folderId = backStackEntry.arguments?.getString("folderId").orEmpty()
                val openSearch = backStackEntry.arguments?.getBoolean("openSearch") ?: false
                val vm: NotesListViewModel = viewModel(
                    key = "notes_vm_$folderId",
                    factory = NotesListViewModel.Factory(folderId, repository, lockManager, appPreferences = appPreferences),
                )
                CompositionLocalProvider(LocalAppAnimatedVisibility provides this@composable) {
                NotesListScreen(
                    viewModel = vm,
                    initialOpenSearch = openSearch,
                    onBack = { navController.popBackStack() },
                    onOpenNote = { noteId ->
                        navController.navigate(Routes.editor(noteId))
                    },
                )
                }
            }

            composable(
                route = Routes.EDITOR,
                arguments = listOf(navArgument("noteId") { type = NavType.StringType }),
            ) { backStackEntry ->
                val noteId = backStackEntry.arguments?.getString("noteId").orEmpty()
                val vm: NoteEditorViewModel = viewModel(
                    key = "editor_vm_$noteId",
                    factory = NoteEditorViewModel.Factory(noteId, repository, lockManager, appPreferences),
                )
                CompositionLocalProvider(LocalAppAnimatedVisibility provides this@composable) {
                NoteEditorScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onOpenNote = { targetNoteId ->
                        if (targetNoteId != noteId) {
                            navController.navigate(Routes.editor(targetNoteId))
                        }
                    },
                    onShowInFolder = { destFolderId ->
                        navController.navigate(Routes.notesList(destFolderId))
                    },
                    forceLightPaper = colors.isDark && appSettings.useLightEditorPaper,
                )
                }
            }
        }
                    }
                }
            overlayController.RenderAll()
            }
            UiUiToastHost(
                controller = toastController,
                fromTop = true,
                accentColor = colors.primary,
                backdrop = rootBackdrop,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 8.dp, start = 16.dp, end = 16.dp),
            )
        }
    }
}
