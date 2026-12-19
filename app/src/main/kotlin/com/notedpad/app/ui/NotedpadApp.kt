package com.notedpad.app.ui

import android.net.Uri
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.notedpad.app.data.model.BlockStyle
import com.notedpad.app.data.model.NoteBlock
import com.notedpad.app.data.model.SystemFolderType
import com.notedpad.app.ui.editor.NoteMediaStorage
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavBackStackEntry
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.notedpad.app.data.repository.NotesRepository
import com.notedpad.app.data.security.NoteLockManager
import com.notedpad.app.ui.components.IosAppLaunchContainer
import com.notedpad.app.ui.components.IosMotion
import com.notedpad.app.ui.components.IosOverlayController
import com.notedpad.app.ui.components.IosToastHost
import com.notedpad.app.ui.components.LocalAppAnimatedVisibility
import com.notedpad.app.ui.components.LocalAppOverlayHost
import com.notedpad.app.ui.components.LocalAppSharedTransition
import com.notedpad.app.ui.components.LocalAppToastController
import com.notedpad.app.ui.components.ProvideGlassTiltLight
import com.notedpad.app.ui.components.rememberIosToastController
import com.notedpad.app.ui.editor.NoteEditorScreen
import com.notedpad.app.ui.editor.NoteEditorViewModel
import com.notedpad.app.ui.folders.FoldersScreen
import com.notedpad.app.ui.folders.FoldersViewModel
import com.notedpad.app.ui.notes.NotesListScreen
import com.notedpad.app.ui.notes.NotesListViewModel
import com.notedpad.app.ui.theme.NotesTheme

private object Routes {
    const val FOLDERS = "folders"
    const val NOTES_LIST = "notes/{folderId}"
    const val TAG_NOTES = "tags/{tag}"
    const val EDITOR = "editor/{noteId}"

    fun notesList(folderId: String) = "notes/$folderId"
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
    launchAction: AppLaunchAction? = null,
    onLaunchActionConsumed: () -> Unit = {},
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val reducedMotion = NotesTheme.reducedMotion
    LaunchedEffect(launchAction) {
        val action = launchAction ?: return@LaunchedEffect
        when (action) {
            AppLaunchAction.NewNote -> {
                val created = repository.createNote("")
                navController.navigate(Routes.editor(created.id))
            }
            AppLaunchAction.OpenSearch -> {
                val allId = repository.folders.value
                    .firstOrNull { it.systemType == SystemFolderType.ALL_NOTES }?.id
                if (allId != null) {
                    navController.navigate(Routes.notesList(allId))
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
                val created = repository.createNoteWithBlocks(blocks = blocks)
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
                    )
                    navController.navigate(Routes.editor(created.id))
                }
            }
        }
        onLaunchActionConsumed()
    }
    val enterFade = tween<Float>(durationMillis = if (reducedMotion) 100 else 180, easing = IosMotion.EaseOut)
    val exitFade = tween<Float>(durationMillis = if (reducedMotion) 80 else 220, easing = IosMotion.EaseOut)
    val pushSlide = IosMotion.standardSpring<IntOffset>(reducedMotion)
    val pushDim = tween<Float>(durationMillis = 320, easing = IosMotion.EaseOut)
    val overlayController = remember { IosOverlayController() }
    val toastController = rememberIosToastController()
    val colors = NotesTheme.colors
    val rootBg = colors.groupedBackground
    val rootBackdrop = rememberLayerBackdrop {
        drawRect(rootBg)
        drawContent()
    }

    ProvideGlassTiltLight(reducedMotion = reducedMotion) {
    CompositionLocalProvider(
        LocalAppOverlayHost provides overlayController,
        LocalAppToastController provides toastController,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(rootBackdrop),
            ) {
            IosAppLaunchContainer(reducedMotion = reducedMotion) {
                SharedTransitionLayout {
                    CompositionLocalProvider(LocalAppSharedTransition provides this@SharedTransitionLayout) {
                // iOS-style push between list screens: the new page slides in from the trailing edge
                // over the old one, which drifts a quarter left and dims. Hops into or out of the editor
                // keep the plain fade because the note card already morphs into the page there.
                NavHost(
            navController = navController,
            startDestination = Routes.FOLDERS,
            enterTransition = {
                if (reducedMotion || touchesEditor()) {
                    fadeIn(enterFade)
                } else {
                    slideInHorizontally(pushSlide) { it } + fadeIn(enterFade)
                }
            },
            exitTransition = {
                if (reducedMotion || touchesEditor()) {
                    fadeOut(exitFade, targetAlpha = 0f)
                } else {
                    slideOutHorizontally(pushSlide) { -it / 4 } + fadeOut(pushDim, targetAlpha = 0.5f)
                }
            },
            popEnterTransition = {
                if (reducedMotion || touchesEditor()) {
                    fadeIn(enterFade)
                } else {
                    slideInHorizontally(pushSlide) { -it / 4 } + fadeIn(pushDim, initialAlpha = 0.5f)
                }
            },
            popExitTransition = {
                if (reducedMotion || touchesEditor()) {
                    fadeOut(exitFade, targetAlpha = 0f)
                } else {
                    slideOutHorizontally(pushSlide) { it }
                }
            },
        ) {
            composable(Routes.FOLDERS) {
                val vm: FoldersViewModel = viewModel(
                    factory = FoldersViewModel.Factory(repository, lockManager),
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
                arguments = listOf(navArgument("folderId") { type = NavType.StringType }),
            ) { backStackEntry ->
                val folderId = backStackEntry.arguments?.getString("folderId").orEmpty()
                val vm: NotesListViewModel = viewModel(
                    key = "notes_vm_$folderId",
                    factory = NotesListViewModel.Factory(folderId, repository, lockManager),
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
                route = Routes.EDITOR,
                arguments = listOf(navArgument("noteId") { type = NavType.StringType }),
            ) { backStackEntry ->
                val noteId = backStackEntry.arguments?.getString("noteId").orEmpty()
                val vm: NoteEditorViewModel = viewModel(
                    key = "editor_vm_$noteId",
                    factory = NoteEditorViewModel.Factory(noteId, repository, lockManager),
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
                )
                }
            }
        }
                    }
                }
            }
            overlayController.RenderAll()
            }
            IosToastHost(
                controller = toastController,
                fromTop = true,
                backdrop = rootBackdrop,
                accentColor = colors.accentGold,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 8.dp, start = 16.dp, end = 16.dp),
            )
        }
    }
    }
}

/** True when either side of a navigation transition is the note editor. */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.touchesEditor(): Boolean =
    initialState.destination.route == Routes.EDITOR || targetState.destination.route == Routes.EDITOR
