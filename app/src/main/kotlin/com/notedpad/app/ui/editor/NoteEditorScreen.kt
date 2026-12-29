package com.notedpad.app.ui.editor

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.media.MediaRecorder
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.runtime.SideEffect
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notedpad.app.data.model.BlockStyle
import com.notedpad.app.data.model.HighlightColor
import com.notedpad.app.data.model.InlineSpan
import com.notedpad.app.data.model.MathNotesEvaluator
import com.notedpad.app.data.model.Note
import com.notedpad.app.data.model.NoteBlock
import com.notedpad.app.data.model.NoteLinkParser
import com.notedpad.app.data.model.PaperStyle
import com.notedpad.app.data.model.SpanType
import com.notedpad.app.data.model.WebLinkParser
import com.notedpad.app.ui.components.DateFormatting
import com.notedpad.app.ui.components.UiUiButtonGroup
import com.notedpad.app.ui.components.UiUiButtonGroupItem
import com.notedpad.app.ui.components.UiUiButtonGroupSeparator
import com.notedpad.app.ui.components.UiUiCheckbox
import com.notedpad.app.ui.components.UiUiCheckboxShape
import com.notedpad.app.ui.components.UiUiContextMenu
import com.notedpad.app.ui.components.UiUiHairlineDivider
import com.notedpad.app.ui.components.UiUiMenuRow
import com.notedpad.app.ui.theme.UiUiMotion
import com.notedpad.app.ui.components.UiUiButton
import com.notedpad.app.ui.theme.UiUiMetrics
import com.notedpad.app.ui.components.UiUiSegmentedControl
import com.notedpad.app.ui.theme.UiUiShapes
import com.notedpad.app.ui.components.UiUiTextField
import com.notedpad.app.ui.components.UiUiToastKind
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.notedpad.app.ui.components.LocalAppSharedTransition
import com.notedpad.app.ui.components.LocalAppToastController
import com.notedpad.app.ui.components.LocalUiUiBackdrop
import com.notedpad.app.ui.components.UiUiGlassStyle
import com.notedpad.app.ui.components.MoveFolderDialog
import com.notedpad.app.ui.components.appAboveSharedMorph
import com.notedpad.app.ui.components.appSharedBounds
import com.notedpad.app.ui.components.uiUiAmbientCanvas
import com.notedpad.app.ui.components.uiUiScrollEdgeEffect
import com.notedpad.app.ui.components.uiUiGlassSurface
import com.notedpad.app.ui.components.rememberUiUiToastController
import com.notedpad.app.ui.lock.BiometricUnlockHelper
import com.notedpad.app.ui.lock.PinDialog
import com.notedpad.app.ui.lock.PinPromptMode
import com.notedpad.app.ui.notes.shareMarkdown
import com.notedpad.app.ui.theme.LocalUiUiColors
import com.notedpad.app.ui.theme.UiUiColors
import com.notedpad.app.ui.theme.NotesIcons
import com.notedpad.app.ui.theme.UiUiTheme
import kotlinx.coroutines.launch

private sealed interface SketchMorphSession {
    val morphKey: String

    data class Edit(val block: NoteBlock.SketchBlock) : SketchMorphSession {
        override val morphKey: String = "sketch_morph_${block.id}"
    }

    data object CreateNew : SketchMorphSession {
        override val morphKey: String = "sketch_morph_new"
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun NoteEditorScreen(
    viewModel: NoteEditorViewModel,
    onBack: () -> Unit,
    onOpenNote: (noteId: String) -> Unit,
    onShowInFolder: (folderId: String) -> Unit = {},
    forceLightPaper: Boolean = false,
) {
    val currentColors = UiUiTheme.colors
    val activeColors = remember(forceLightPaper, currentColors) {
        if (forceLightPaper) UiUiColors.light() else currentColors
    }
    if (forceLightPaper) {
        val view = LocalView.current
        DisposableEffect(view) {
            val window = view.context.findActivity()?.window
            val controller = window?.let { WindowInsetsControllerCompat(it, view) }
            val prevStatus = controller?.isAppearanceLightStatusBars
            val prevNav = controller?.isAppearanceLightNavigationBars
            controller?.isAppearanceLightStatusBars = true
            controller?.isAppearanceLightNavigationBars = true
            onDispose {
                if (prevStatus != null) controller.isAppearanceLightStatusBars = prevStatus
                if (prevNav != null) controller.isAppearanceLightNavigationBars = prevNav
            }
        }
    }
    CompositionLocalProvider(LocalUiUiColors provides activeColors) {
        NoteEditorScreenContent(
            viewModel = viewModel,
            onBack = onBack,
            onOpenNote = onOpenNote,
            onShowInFolder = onShowInFolder,
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalSharedTransitionApi::class)
@Composable
private fun NoteEditorScreenContent(
    viewModel: NoteEditorViewModel,
    onBack: () -> Unit,
    onOpenNote: (noteId: String) -> Unit,
    onShowInFolder: (folderId: String) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val note = state.note
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()

    val toastController = LocalAppToastController.current ?: rememberUiUiToastController()
    val listState = rememberLazyListState()
    val focusRequesters = remember { mutableStateMapOf<String, FocusRequester>() }
    val findFocusRequester = remember { FocusRequester() }

    var isEditingText by remember { mutableStateOf(false) }
    var showFormatSheet by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showMoveDialog by remember { mutableStateOf(false) }
    var pinDialogMode by remember { mutableStateOf<PinPromptMode?>(null) }
    var sketchSession by remember { mutableStateOf<SketchMorphSession?>(null) }
    var pendingScanUri by remember { mutableStateOf<Uri?>(null) }
    var capturedScanUri by remember { mutableStateOf<Uri?>(null) }
    var isRecordingAudio by remember { mutableStateOf(false) }
    var activeRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var recordingFile by remember { mutableStateOf<File?>(null) }
    var recordingStartMs by remember { mutableLongStateOf(0L) }
    var recordingElapsedMs by remember { mutableLongStateOf(0L) }
    val recordingAmplitudes = remember { mutableStateListOf<Float>() }
    var liveTranscript by remember { mutableStateOf("") }
    var activeSpeechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }
    val biometricAvailable = remember(context) { BiometricUnlockHelper.isAvailable(context) }

    fun stopSpeechQuietly() {
        runCatching {
            activeSpeechRecognizer?.stopListening()
            activeSpeechRecognizer?.destroy()
        }
        activeSpeechRecognizer = null
    }

    DisposableEffect(Unit) {
        onDispose {
            stopSpeechQuietly()
            if (activeRecorder != null) {
                NoteAudioStorage.stopQuietly(activeRecorder)
                activeRecorder = null
                recordingFile?.delete()
                recordingFile = null
            }
        }
    }

    LaunchedEffect(isRecordingAudio, recordingStartMs) {
        while (isRecordingAudio) {
            recordingElapsedMs = (System.currentTimeMillis() - recordingStartMs).coerceAtLeast(0L)
            val amp = runCatching { activeRecorder?.maxAmplitude ?: 0 }.getOrDefault(0)
            val norm = (amp / 18_000f).coerceIn(0.12f, 1f)
            recordingAmplitudes.add(norm)
            if (recordingAmplitudes.size > 48) recordingAmplitudes.removeAt(0)
            delay(140L)
        }
    }

    fun startAudioRecording() {
        val file = NoteAudioStorage.createAudioFile(context)
        val recorder = NoteAudioStorage.startRecorder(context, file)
        if (recorder != null) {
            activeRecorder = recorder
            recordingFile = file
            recordingStartMs = System.currentTimeMillis()
            recordingElapsedMs = 0L
            recordingAmplitudes.clear()
            liveTranscript = ""
            isRecordingAudio = true
            if (runCatching { SpeechRecognizer.isRecognitionAvailable(context) }.getOrDefault(false)) {
                runCatching {
                    val sr = SpeechRecognizer.createSpeechRecognizer(context)
                    sr.setRecognitionListener(
                        object : RecognitionListener {
                            override fun onReadyForSpeech(params: Bundle?) = Unit
                            override fun onBeginningOfSpeech() = Unit
                            override fun onRmsChanged(rmsdB: Float) = Unit
                            override fun onBufferReceived(buffer: ByteArray?) = Unit
                            override fun onEndOfSpeech() = Unit
                            override fun onError(error: Int) = Unit
                            override fun onEvent(eventType: Int, params: Bundle?) = Unit
                            override fun onPartialResults(partialResults: Bundle?) {
                                val text = partialResults
                                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                    ?.firstOrNull()
                                if (!text.isNullOrBlank()) liveTranscript = text
                            }
                            override fun onResults(results: Bundle?) {
                                val text = results
                                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                    ?.firstOrNull()
                                if (!text.isNullOrBlank()) liveTranscript = text
                            }
                        },
                    )
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                    }
                    sr.startListening(intent)
                    activeSpeechRecognizer = sr
                }
            }
        } else {
            file.delete()
            toastController.show(title = "Mic unavailable")
        }
    }

    val recordAudioPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            startAudioRecording()
        } else {
            toastController.show(title = "Mic permission denied")
        }
    }

    val scanCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val uri = pendingScanUri
        pendingScanUri = null
        if (success && uri != null) {
            capturedScanUri = uri
        } else {
            NoteMediaStorage.deleteCameraScanFile(context, uri)
        }
    }

    BackHandler(enabled = sketchSession != null) {
        sketchSession = null
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = NoteMediaStorage.copyImageToInternalStorage(context, uri)
                if (savedPath != null) {
                    viewModel.insertImage(savedPath)
                    toastController.show(title = "Photo attached")
                }
            }
        }
    }

    fun triggerUnlockPrompt() {
        focusManager.clearFocus()
        keyboardController?.hide()
        if (state.biometricEnabled && biometricAvailable) {
            BiometricUnlockHelper.authenticate(
                context = context,
                title = "Unlock Note",
                subtitle = note?.displayTitle() ?: "Locked Note",
                onSuccess = { viewModel.markUnlocked() },
                onFallbackToPasscode = { pinDialogMode = PinPromptMode.UNLOCK },
            )
        } else {
            pinDialogMode = PinPromptMode.UNLOCK
        }
    }

    fun triggerRemoveLockPrompt() {
        if (state.biometricEnabled && biometricAvailable) {
            BiometricUnlockHelper.authenticate(
                context = context,
                title = "Remove Lock",
                subtitle = "Confirm identity to remove lock",
                onSuccess = { viewModel.setLocked(false) },
                onFallbackToPasscode = { pinDialogMode = PinPromptMode.REMOVE_LOCK },
            )
        } else {
            pinDialogMode = PinPromptMode.REMOVE_LOCK
        }
    }

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    DisposableEffect(Unit) {
        onDispose { viewModel.flushSave() }
    }

    LaunchedEffect(state.focusedBlockId) {
        val targetId = state.focusedBlockId ?: return@LaunchedEffect
        focusRequesters[targetId]?.let { req ->
            runCatching { req.requestFocus() }
        }
    }

    LaunchedEffect(state.isFindActive) {
        if (state.isFindActive) {
            runCatching { findFocusRequester.requestFocus() }
        }
    }

    LaunchedEffect(state.activeFindMatch, note?.blocks) {
        val match = state.activeFindMatch ?: return@LaunchedEffect
        val currentNote = note ?: return@LaunchedEffect
        val visibleIndices = currentNote.visibleBlockIndices()
        val visibleIds = currentNote.blocks.mapIndexedNotNull { idx, b -> if (idx in visibleIndices) b.id else null }
        val itemIdx = visibleIds.indexOf(match.blockId)
        if (itemIdx >= 0) {
            listState.animateScrollToItem((itemIdx + 1).coerceAtLeast(0))
        }
    }

    if (note == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.editorPaper),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = "Note unavailable",
                style = typography.headline.copy(color = colors.labelSecondary),
            )
        }
        return
    }

    val visibleIndices = remember(note.blocks) { note.visibleBlockIndices() }
    val visibleEntries = remember(note.blocks, visibleIndices) {
        note.blocks.mapIndexedNotNull { index, block ->
            if (index in visibleIndices) index to block else null
        }
    }

    val screenBg = colors.editorPaper
    val screenBackdrop = rememberLayerBackdrop {
        drawRect(screenBg)
        drawContent()
    }

    CompositionLocalProvider(LocalUiUiBackdrop provides screenBackdrop) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg),
    ) {
        val sketchReducedMotion = UiUiTheme.reducedMotion
        SharedTransitionLayout {
            CompositionLocalProvider(LocalAppSharedTransition provides this@SharedTransitionLayout) {
        AnimatedContent(
            targetState = sketchSession,
            transitionSpec = {
                fadeIn(UiUiMotion.fastFade(sketchReducedMotion)) togetherWith
                    fadeOut(UiUiMotion.fastExit(sketchReducedMotion))
            },
            label = "SketchOverlayFade",
        ) { activeSketch ->
            val sketchVisScope: AnimatedVisibilityScope = this@AnimatedContent
            if (activeSketch != null) {
                val initialStrokes = (activeSketch as? SketchMorphSession.Edit)?.block?.strokes.orEmpty()
                NoteSketchOverlay(
                    initialStrokes = initialStrokes,
                    morphModifier = Modifier.appSharedBounds(
                        key = activeSketch.morphKey,
                        animatedVisibilityScope = sketchVisScope,
                    ),
                    chromeModifier = Modifier.appAboveSharedMorph(animatedVisibilityScope = sketchVisScope),
                    onDismiss = { sketchSession = null },
                    onSave = { updatedStrokes ->
                        when (activeSketch) {
                            is SketchMorphSession.Edit -> {
                                viewModel.updateSketch(activeSketch.block.id, updatedStrokes)
                            }
                            SketchMorphSession.CreateNew -> {
                                if (updatedStrokes.isNotEmpty()) {
                                    viewModel.insertSketch(updatedStrokes)
                                    toastController.show(title = "Sketch added")
                                }
                            }
                        }
                        sketchSession = null
                    },
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
        var showReplace by remember(state.isFindActive) { mutableStateOf(false) }
        var replaceQuery by remember(state.isFindActive) { mutableStateOf("") }
        // Content slides down with the Find bar instead of jumping by its height.
        val findTopInset by animateDpAsState(
            targetValue = when {
                state.isFindActive && showReplace -> 178.dp
                state.isFindActive -> 124.dp
                else -> 68.dp
            },
            animationSpec = UiUiMotion.smooth(UiUiTheme.reducedMotion),
            label = "EditorFindInset",
        )
        // One shared surface for both states, so unlocking cross-fades the content inside it
        // (lock screen settles back, the note rises in) instead of swapping the whole page.
        val lockSwapReducedMotion = UiUiTheme.reducedMotion
        CompositionLocalProvider(LocalUiUiBackdrop provides null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(screenBackdrop)
                .uiUiAmbientCanvas(
                    colors = colors,
                    baseColor = colors.editorPaper,
                ),
        ) {
        AnimatedContent(
            targetState = note.isLocked && !state.isUnlocked,
            transitionSpec = {
                if (lockSwapReducedMotion) {
                    fadeIn(UiUiMotion.fastFade(true)) togetherWith fadeOut(UiUiMotion.fastExit(true))
                } else {
                    (fadeIn(UiUiMotion.fastFade(false)) + scaleIn(UiUiMotion.smooth(false), initialScale = 0.96f)) togetherWith
                        (fadeOut(UiUiMotion.fastExit(false)) + scaleOut(UiUiMotion.fastExit(false), targetScale = 1.04f))
                }
            },
            label = "EditorLockSwap",
        ) { showLockScreen ->
        if (showLockScreen) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.editorPaper)
                    .padding(horizontal = 32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    imageVector = NotesIcons.LockClosed,
                    contentDescription = "Locked Note",
                    colorFilter = ColorFilter.tint(colors.primary),
                    modifier = Modifier.size(54.dp),
                )
                Spacer(modifier = Modifier.height(16.dp))
                BasicText(
                    text = note.displayTitle(),
                    style = typography.title2.copy(color = colors.labelPrimary),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                BasicText(
                    text = "This note is locked.",
                    style = typography.subheadline.copy(color = colors.labelSecondary),
                )
                Spacer(modifier = Modifier.height(24.dp))
                UiUiButton(
                    onClick = { triggerUnlockPrompt() },
                    modifier = Modifier.height(46.dp),
                    shape = RoundedCornerShape(50),
                    containerColor = colors.primary.copy(alpha = if (colors.isDark) 0.36f else 0.24f),
                ) {
                    BasicText(
                        text = "View Note",
                        style = typography.headline.copy(
                            color = if (colors.isDark) Color.White else Color.Black,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        modifier = Modifier.padding(horizontal = 28.dp),
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawPaperPattern(
                            paperStyle = note.paperStyle,
                            lineColor = colors.separator.copy(alpha = if (colors.isDark) 0.42f else 0.55f),
                        )
                    }
                    .imePadding(),
                contentPadding = PaddingValues(
                    top = statusPadding + findTopInset,
                    bottom = navBottomPadding + if (showFormatSheet) 292.dp else 132.dp,
                    start = 20.dp,
                    end = 20.dp,
                ),
            ) {
                item(key = "timestamp_header") {
                    val timestamp = if (state.showCreatedDate) note.createdAt else note.updatedAt
                    val prefix = if (state.showCreatedDate) "Created " else ""
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { viewModel.toggleTimestampMode() },
                            )
                            .padding(bottom = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(
                            text = "$prefix${DateFormatting.formatEditorTimestamp(timestamp)}",
                            style = typography.footnote.copy(color = colors.labelSecondary),
                        )
                    }
                }

                items(visibleEntries, key = { (_, block) -> block.id }) { (index, block) ->
                    val requester = focusRequesters.getOrPut(block.id) { FocusRequester() }
                    val isFocused = state.focusedBlockId == block.id
                    val numberOrdinal = if (block is NoteBlock.TextBlock && block.style == BlockStyle.NUMBERED) {
                        computeNumberedOrdinal(note.blocks, index)
                    } else {
                        1
                    }
                    val blockMatches = remember(state.findMatches, block.id) {
                        state.findMatches.filter { it.blockId == block.id }
                    }
                    val activeMatchForBlock = state.activeFindMatch?.takeIf { it.blockId == block.id }
                    val collapsedHiddenCount = remember(note.blocks, index) {
                        note.collapsedChildCount(index)
                    }

                    // animateItem: collapsing a section, or Enter/Backspace adding and removing
                    // blocks, slides the blocks below instead of jumping.
                    Box(modifier = Modifier.animateItem()) {
                    EditorBlockRow(
                        block = block,
                        isFirstBlock = index == 0,
                        isFocused = isFocused,
                        numberOrdinal = numberOrdinal,
                        collapsedHiddenCount = collapsedHiddenCount,
                        findMatches = blockMatches,
                        activeFindMatch = activeMatchForBlock,
                        focusRequester = requester,
                        onFocus = {
                            isEditingText = true
                            viewModel.setFocusedBlock(block.id)
                        },
                        onTextChange = { text -> viewModel.onBlockTextChanged(block.id, text) },
                        onEmptyBackspace = { viewModel.onEmptyBackspace(block.id) },
                        onToggleChecklist = { viewModel.toggleChecklist(block.id) },
                        onToggleCollapse = { viewModel.toggleSectionCollapse(block.id) },
                        onAcceptMath = { result -> viewModel.acceptMathSuggestion(block.id, result) },
                        onOpenLinkedNote = { targetId ->
                            viewModel.flushSave()
                            onOpenNote(targetId)
                        },
                        onTableCellChange = { r, c, value -> viewModel.updateTableCell(block.id, r, c, value) },
                        onAddTableRow = { viewModel.addTableRow(block.id) },
                        onRemoveTableRow = { viewModel.removeTableRow(block.id) },
                        onAddTableColumn = { viewModel.addTableColumn(block.id) },
                        onRemoveTableColumn = { viewModel.removeTableColumn(block.id) },
                        onConvertTableToText = { viewModel.convertTableToText(block.id) },
                        onImageCaptionChange = { caption -> viewModel.updateImageCaption(block.id, caption) },
                        onImageOcrTextChange = { text -> viewModel.updateImageOcrText(block.id, text) },
                        onAudioTranscriptChange = { tr -> viewModel.updateAudioTranscript(block.id, tr) },
                        onOpenWebUrl = { url ->
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        },
                        sketchModifier = Modifier.appSharedBounds(
                            key = "sketch_morph_${block.id}",
                            animatedVisibilityScope = sketchVisScope,
                        ),
                        onEditSketch = { sketch -> sketchSession = SketchMorphSession.Edit(sketch) },
                        onDeleteBlock = {
                            val label = when (block) {
                                is NoteBlock.TableBlock -> "Table deleted"
                                is NoteBlock.ImageBlock -> "Photo removed"
                                is NoteBlock.SketchBlock -> "Sketch deleted"
                                is NoteBlock.AudioBlock -> "Voice memo deleted"
                                else -> "Block removed"
                            }
                            viewModel.deleteBlock(block.id)
                            toastController.show(
                                title = label,
                                actionLabel = "Undo",
                                onAction = { viewModel.undo() },
                            )
                        },
                    )
                    }
                }
            }
        }
        }
        }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(statusPadding + 52.dp)
                .uiUiScrollEdgeEffect(
                    topHeight = statusPadding + 52.dp,
                    blurRadius = 12.dp,
                    edgeColor = colors.editorPaper,
                ),
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = statusPadding + 8.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            UiUiButton(
                onClick = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    viewModel.flushSave()
                    onBack()
                },
                // Shrinks (folder name ellipsizes) instead of pushing the right-hand buttons off screen.
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(end = 10.dp)
                    .height(UiUiMetrics.RowMedium),
                shape = UiUiShapes.Pill,
            ) {
                Row(
                    modifier = Modifier.padding(start = 10.dp, end = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        imageVector = NotesIcons.ChevronLeft,
                        contentDescription = "Back",
                        colorFilter = ColorFilter.tint(colors.primary),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    BasicText(
                        text = state.folderName,
                        style = typography.headline.copy(color = colors.primary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Liquid Glass Button row: gaps live inside AnimatedVisibility so siblings never jump on frame 1.
            Row(verticalAlignment = Alignment.CenterVertically) {
                val topReducedMotion = UiUiTheme.reducedMotion
                val topEnter = if (topReducedMotion) {
                    fadeIn(UiUiMotion.fastFade(true))
                } else {
                    expandHorizontally(tween(220, easing = UiUiMotion.EaseOut), expandFrom = Alignment.End) +
                        fadeIn(tween(180, easing = UiUiMotion.EaseOut)) +
                        scaleIn(tween(220, easing = UiUiMotion.EaseOut), initialScale = 0.92f)
                }
                val topExit = if (topReducedMotion) {
                    fadeOut(UiUiMotion.fastExit(true))
                } else {
                    shrinkHorizontally(tween(160, easing = UiUiMotion.EaseOut), shrinkTowards = Alignment.End) +
                        fadeOut(tween(140, easing = UiUiMotion.EaseOut)) +
                        scaleOut(tween(160, easing = UiUiMotion.EaseOut), targetScale = 0.92f)
                }
                AnimatedVisibility(
                    visible = note.isLocked && state.isUnlocked,
                    enter = topEnter,
                    exit = topExit,
                ) {
                    UiUiButton(
                        onClick = {
                            isEditingText = false
                            showFormatSheet = false
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            viewModel.lockSessionNow()
                        },
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .size(UiUiMetrics.RowMedium),
                        shape = CircleShape,
                    ) {
                        Image(
                            imageVector = NotesIcons.LockOpen,
                            contentDescription = "Lock Now",
                            colorFilter = ColorFilter.tint(colors.primary),
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }

                AnimatedVisibility(
                    visible = state.isUnlocked && (state.canUndo || state.canRedo),
                    enter = topEnter,
                    exit = topExit,
                ) {
                    UiUiButtonGroup(
                        height = UiUiMetrics.RowMedium,
                        horizontalPadding = 2.dp,
                        contentDescription = "History",
                        modifier = Modifier.padding(end = 10.dp),
                    ) {
                        UiUiButtonGroupItem(
                            onClick = { viewModel.undo() },
                            enabled = state.canUndo,
                            modifier = Modifier.height(UiUiMetrics.RowMedium),
                            shape = CircleShape,
                        ) {
                            Image(
                                imageVector = NotesIcons.Undo,
                                contentDescription = "Undo",
                                colorFilter = ColorFilter.tint(colors.labelPrimary),
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        UiUiButtonGroupSeparator()
                        UiUiButtonGroupItem(
                            onClick = { viewModel.redo() },
                            enabled = state.canRedo,
                            modifier = Modifier.height(UiUiMetrics.RowMedium),
                            shape = CircleShape,
                        ) {
                            Image(
                                imageVector = NotesIcons.Redo,
                                contentDescription = "Redo",
                                colorFilter = ColorFilter.tint(colors.labelPrimary),
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }

                if (state.isUnlocked) {
                    var moreMenuAnchor by remember { mutableStateOf<Rect?>(null) }
                    Box(modifier = Modifier.onGloballyPositioned { moreMenuAnchor = it.boundsInRoot() }) {
                        // Keep the trigger visible so GlassDropdownMenu visibly swells out of it on a neck.
                        UiUiButton(
                            onClick = { showMoreMenu = !showMoreMenu },
                            modifier = Modifier.size(UiUiMetrics.RowMedium),
                            shape = CircleShape,
                        ) {
                            Image(
                                imageVector = NotesIcons.EllipsisCircle,
                                contentDescription = "More Actions",
                                colorFilter = ColorFilter.tint(colors.primary),
                                modifier = Modifier.size(21.dp),
                            )
                        }

                        UiUiContextMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false },
                            anchorBounds = moreMenuAnchor,
                        ) {
                            UiUiMenuRow(
                                staggerIndex = 0,
                                onClick = {
                                    showMoreMenu = false
                                    viewModel.setFindActive(true)
                                },
                                trailing = {
                                    Image(
                                        imageVector = NotesIcons.Search,
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(colors.labelSecondary),
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                            ) {
                                BasicText(
                                    text = "Find in Note",
                                    style = typography.callout.copy(color = colors.labelPrimary),
                                )
                            }
                            UiUiHairlineDivider(startInset = 16.dp, endInset = 16.dp)
                            UiUiMenuRow(
                                staggerIndex = 1,
                                onClick = {
                                    viewModel.togglePin()
                                    showMoreMenu = false
                                },
                                trailing = {
                                    Image(
                                        imageVector = NotesIcons.Pin,
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(
                                            if (note.isPinned) colors.pinOrange else colors.labelSecondary,
                                        ),
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                            ) {
                                BasicText(
                                    text = if (note.isPinned) "Unpin Note" else "Pin Note",
                                    style = typography.callout.copy(color = colors.labelPrimary),
                                )
                            }
                            UiUiHairlineDivider(startInset = 14.dp, endInset = 14.dp)
                            BasicText(
                                text = "LINES & GRIDS",
                                style = typography.caption.copy(color = colors.labelSecondary),
                                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp),
                            )
                            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                                val styles = PaperStyle.entries
                                UiUiSegmentedControl(
                                    items = styles,
                                    selectedIndex = styles.indexOf(note.paperStyle),
                                    onSelect = { idx -> viewModel.setPaperStyle(styles[idx]) },
                                    labelOf = { it.label },
                                )
                            }
                            UiUiHairlineDivider(startInset = 14.dp, endInset = 14.dp)
                            if (note.hasChecklist()) {
                                UiUiMenuRow(
                                    staggerIndex = 2,
                                    onClick = {
                                        viewModel.sortCheckedItemsToBottom()
                                        showMoreMenu = false
                                    },
                                    trailing = {
                                        Image(
                                            imageVector = NotesIcons.SortArrows,
                                            contentDescription = null,
                                            colorFilter = ColorFilter.tint(colors.labelSecondary),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                ) {
                                    BasicText(
                                        text = "Sort Checked Items",
                                        style = typography.callout.copy(color = colors.labelPrimary),
                                    )
                                }
                                UiUiHairlineDivider(startInset = 16.dp, endInset = 16.dp)
                                if (note.hasCheckedItems()) {
                                    UiUiMenuRow(
                                        staggerIndex = 2,
                                        onClick = {
                                            viewModel.uncheckAllChecklists()
                                            showMoreMenu = false
                                        },
                                        trailing = {
                                            Image(
                                                imageVector = NotesIcons.Checklist,
                                                contentDescription = null,
                                                colorFilter = ColorFilter.tint(colors.labelSecondary),
                                                modifier = Modifier.size(18.dp),
                                            )
                                        },
                                    ) {
                                        BasicText(
                                            text = "Uncheck All",
                                            style = typography.callout.copy(color = colors.labelPrimary),
                                        )
                                    }
                                    UiUiHairlineDivider(startInset = 16.dp, endInset = 16.dp)
                                    UiUiMenuRow(
                                        staggerIndex = 2,
                                        onClick = {
                                            viewModel.deleteCheckedItems()
                                            showMoreMenu = false
                                        },
                                        trailing = {
                                            Image(
                                                imageVector = NotesIcons.Trash,
                                                contentDescription = null,
                                                colorFilter = ColorFilter.tint(colors.destructiveRed),
                                                modifier = Modifier.size(18.dp),
                                            )
                                        },
                                    ) {
                                        BasicText(
                                            text = "Delete Checked",
                                            style = typography.callout.copy(color = colors.destructiveRed),
                                        )
                                    }
                                    UiUiHairlineDivider(startInset = 16.dp, endInset = 16.dp)
                                }
                            }
                            UiUiMenuRow(
                                staggerIndex = 2,
                                onClick = {
                                    showMoreMenu = false
                                    recordAudioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                },
                                trailing = {
                                    Image(
                                        imageVector = NotesIcons.Mic,
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(colors.labelSecondary),
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                            ) {
                                BasicText(
                                    text = "Record Audio",
                                    style = typography.callout.copy(color = colors.labelPrimary),
                                )
                            }
                            UiUiHairlineDivider(startInset = 16.dp, endInset = 16.dp)
                            UiUiMenuRow(
                                staggerIndex = 2,
                                onClick = {
                                    showMoreMenu = false
                                    val uri = runCatching { NoteMediaStorage.createCameraScanUri(context) }.getOrNull()
                                    if (uri != null) {
                                        pendingScanUri = uri
                                        scanCameraLauncher.launch(uri)
                                    } else {
                                        toastController.show(title = "Camera unavailable")
                                    }
                                },
                                trailing = {
                                    Image(
                                        imageVector = NotesIcons.Camera,
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(colors.labelSecondary),
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                            ) {
                                BasicText(
                                    text = "Scan Document",
                                    style = typography.callout.copy(color = colors.labelPrimary),
                                )
                            }
                            val focusedTextForTable = note.blocks.firstOrNull { it.id == state.focusedBlockId } as? NoteBlock.TextBlock
                            if (focusedTextForTable != null && (focusedTextForTable.text.contains('|') || focusedTextForTable.text.contains('\t'))) {
                                UiUiHairlineDivider(startInset = 16.dp, endInset = 16.dp)
                                UiUiMenuRow(
                                    staggerIndex = 2,
                                    onClick = {
                                        showMoreMenu = false
                                        viewModel.convertTextBlockToTable(focusedTextForTable.id)
                                    },
                                    trailing = {
                                        Image(
                                            imageVector = NotesIcons.Table,
                                            contentDescription = null,
                                            colorFilter = ColorFilter.tint(colors.labelSecondary),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                ) {
                                    BasicText(
                                        text = "Convert to Table",
                                        style = typography.callout.copy(color = colors.labelPrimary),
                                    )
                                }
                            }
                            UiUiHairlineDivider(startInset = 16.dp, endInset = 16.dp)
                            UiUiMenuRow(
                                staggerIndex = 3,
                                onClick = {
                                    showMoreMenu = false
                                    if (note.isLocked) {
                                        triggerRemoveLockPrompt()
                                    } else if (!state.hasPasscode) {
                                        pinDialogMode = PinPromptMode.SETUP
                                    } else {
                                        viewModel.setLocked(true)
                                    }
                                },
                                trailing = {
                                    Image(
                                        imageVector = if (note.isLocked) NotesIcons.LockOpen else NotesIcons.LockClosed,
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(
                                            if (note.isLocked) colors.primary else colors.labelSecondary,
                                        ),
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                            ) {
                                BasicText(
                                    text = if (note.isLocked) "Remove Lock" else "Lock Note",
                                    style = typography.callout.copy(color = colors.labelPrimary),
                                )
                            }
                            UiUiHairlineDivider(startInset = 16.dp, endInset = 16.dp)
                            UiUiMenuRow(
                                staggerIndex = 4,
                                onClick = {
                                    showMoreMenu = false
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    viewModel.flushSave()
                                    onShowInFolder(note.folderId)
                                },
                                trailing = {
                                    Image(
                                        imageVector = NotesIcons.ChevronRight,
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(colors.primary),
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                            ) {
                                BasicText(
                                    text = "Show in Folder (${state.folderName})",
                                    style = typography.callout.copy(color = colors.labelPrimary),
                                )
                            }
                            UiUiHairlineDivider(startInset = 16.dp, endInset = 16.dp)
                            UiUiMenuRow(
                                staggerIndex = 4,
                                onClick = {
                                    showMoreMenu = false
                                    showMoveDialog = true
                                },
                                trailing = {
                                    Image(
                                        imageVector = NotesIcons.Folder,
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(colors.labelSecondary),
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                            ) {
                                BasicText(
                                    text = "Move to Folder",
                                    style = typography.callout.copy(color = colors.labelPrimary),
                                )
                            }
                            UiUiHairlineDivider(startInset = 16.dp, endInset = 16.dp)
                            UiUiMenuRow(
                                staggerIndex = 5,
                                onClick = {
                                    showMoreMenu = false
                                    val dup = viewModel.duplicateNote()
                                    if (dup != null) onOpenNote(dup.id)
                                },
                                trailing = {
                                    Image(
                                        imageVector = NotesIcons.Duplicate,
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(colors.labelPrimary),
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                            ) {
                                BasicText(
                                    text = "Duplicate",
                                    style = typography.callout.copy(color = colors.labelPrimary),
                                )
                            }
                            UiUiHairlineDivider(startInset = 16.dp, endInset = 16.dp)
                            UiUiMenuRow(
                                staggerIndex = 6,
                                onClick = {
                                    showMoreMenu = false
                                    shareMarkdown(context, note)
                                },
                                trailing = {
                                    Image(
                                        imageVector = NotesIcons.Share,
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(colors.labelPrimary),
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                            ) {
                                BasicText(
                                    text = "Share Markdown",
                                    style = typography.callout.copy(color = colors.labelPrimary),
                                )
                            }
                            UiUiHairlineDivider(startInset = 16.dp, endInset = 16.dp)
                            UiUiMenuRow(
                                staggerIndex = 6,
                                onClick = {
                                    showMoreMenu = false
                                    if (!NoteExporter.sharePdf(context, note)) {
                                        toastController.show(title = "PDF export failed")
                                    }
                                },
                                trailing = {
                                    Image(
                                        imageVector = NotesIcons.Share,
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(colors.primary),
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                            ) {
                                BasicText(
                                    text = "Export PDF",
                                    style = typography.callout.copy(color = colors.labelPrimary),
                                )
                            }
                            UiUiHairlineDivider(startInset = 16.dp, endInset = 16.dp)
                            UiUiMenuRow(
                                staggerIndex = 6,
                                onClick = {
                                    showMoreMenu = false
                                    if (!NoteExporter.printNote(context, note)) {
                                        toastController.show(title = "Print unavailable")
                                    }
                                },
                                trailing = {
                                    Image(
                                        imageVector = NotesIcons.ListView,
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(colors.labelSecondary),
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                            ) {
                                BasicText(
                                    text = "Print",
                                    style = typography.callout.copy(color = colors.labelPrimary),
                                )
                            }
                            UiUiHairlineDivider(startInset = 14.dp, endInset = 14.dp)
                            UiUiMenuRow(
                                staggerIndex = 7,
                                onClick = {
                                    showMoreMenu = false
                                    viewModel.deleteNote()
                                    toastController.show(
                                        title = "Deleted",
                                        kind = UiUiToastKind.Delete,
                                        actionLabel = "Undo",
                                        onAction = { viewModel.restoreNote() },
                                    )
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    onBack()
                                },
                                destructive = true,
                                trailing = {
                                    Image(
                                        imageVector = NotesIcons.Trash,
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(colors.destructiveRed),
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                            ) {
                                BasicText(
                                    text = "Delete Note",
                                    style = typography.callout.copy(color = colors.destructiveRed),
                                )
                            }
                            UiUiHairlineDivider(startInset = 16.dp, endInset = 16.dp)
                            val words = remember(note.blocks) { note.wordCount() }
                            val chars = remember(note.blocks) { note.charCount() }
                            val readMins = maxOf(1, (words + 199) / 200)
                            BasicText(
                                text = "$words words · $chars chars · $readMins min read",
                                style = typography.caption.copy(color = colors.labelSecondary),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            )
                        }
                    }
                }

                val editorReducedMotion = UiUiTheme.reducedMotion
                AnimatedVisibility(
                    visible = state.isUnlocked && (isEditingText || showFormatSheet),
                    enter = if (editorReducedMotion) {
                        fadeIn(UiUiMotion.fastFade(true))
                    } else {
                        expandHorizontally(tween(220, easing = UiUiMotion.EaseOut), expandFrom = Alignment.End) +
                            fadeIn(tween(180, easing = UiUiMotion.EaseOut)) +
                            scaleIn(tween(220, easing = UiUiMotion.EaseOut), initialScale = 0.92f)
                    },
                    exit = if (editorReducedMotion) {
                        fadeOut(UiUiMotion.fastExit(true))
                    } else {
                        shrinkHorizontally(tween(160, easing = UiUiMotion.EaseOut), shrinkTowards = Alignment.End) +
                            fadeOut(tween(140, easing = UiUiMotion.EaseOut)) +
                            scaleOut(tween(160, easing = UiUiMotion.EaseOut), targetScale = 0.92f)
                    },
                ) {
                    UiUiButton(
                        onClick = {
                            showFormatSheet = false
                            isEditingText = false
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            viewModel.flushSave()
                            toastController.show(
                                title = "Saved",
                                kind = UiUiToastKind.Success,
                                durationMs = 2200L,
                            )
                        },
                        modifier = Modifier
                            .padding(start = 10.dp)
                            .height(UiUiMetrics.RowMedium),
                        shape = UiUiShapes.Pill,
                    ) {
                        BasicText(
                            text = "Done",
                            style = typography.headline.copy(
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
            }
        }

        val findReducedMotion = UiUiTheme.reducedMotion
        AnimatedVisibility(
            visible = state.isUnlocked && state.isFindActive,
            enter = fadeIn(UiUiMotion.fastFade(findReducedMotion)) +
                slideInVertically(UiUiMotion.smooth(findReducedMotion)) { -it / 2 },
            exit = fadeOut(UiUiMotion.fastExit(findReducedMotion)) +
                slideOutVertically(UiUiMotion.fastExit(findReducedMotion)) { -it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = statusPadding + 60.dp, start = 16.dp, end = 16.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val matchCountLabel = if (state.findMatches.isEmpty()) {
                    "0/0"
                } else {
                    "${state.activeMatchIndex + 1}/${state.findMatches.size}"
                }

                UiUiTextField(
                    value = state.findQuery,
                    onValueChange = { viewModel.updateFindQuery(it) },
                    modifier = Modifier.weight(1f),
                    placeholder = "Find in note…",
                    accentColor = colors.primary,
                    focusRequester = findFocusRequester,
                    leading = {
                        Image(
                            imageVector = NotesIcons.Search,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.labelSecondary),
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    trailing = {
                        BasicText(
                            text = matchCountLabel,
                            style = typography.caption.copy(color = colors.labelSecondary),
                        )
                    },
                )

                UiUiButtonGroup(
                    height = UiUiMetrics.RowMedium,
                    contentDescription = "Find Navigation",
                ) {
                    UiUiButtonGroupItem(
                        onClick = { viewModel.prevFindMatch() },
                        enabled = state.findMatches.isNotEmpty(),
                        modifier = Modifier.size(UiUiMetrics.RowSmall),
                        shape = CircleShape,
                    ) {
                        Image(
                            imageVector = NotesIcons.ChevronUp,
                            contentDescription = "Previous Match",
                            colorFilter = ColorFilter.tint(
                                if (state.findMatches.isNotEmpty()) colors.primary else colors.labelTertiary,
                            ),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    UiUiButtonGroupSeparator()
                    UiUiButtonGroupItem(
                        onClick = { viewModel.nextFindMatch() },
                        enabled = state.findMatches.isNotEmpty(),
                        modifier = Modifier.size(UiUiMetrics.RowSmall),
                        shape = CircleShape,
                    ) {
                        Image(
                            imageVector = NotesIcons.ChevronDown,
                            contentDescription = "Next Match",
                            colorFilter = ColorFilter.tint(
                                if (state.findMatches.isNotEmpty()) colors.primary else colors.labelTertiary,
                            ),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                UiUiButton(
                    onClick = { showReplace = !showReplace },
                    modifier = Modifier.height(UiUiMetrics.RowMedium),
                    shape = UiUiShapes.Pill,
                    containerColor = if (showReplace) colors.primary.copy(alpha = 0.24f) else null,
                ) {
                    BasicText(
                        text = "Ab",
                        style = typography.caption.copy(
                            color = if (showReplace) colors.primary else colors.labelSecondary,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp),
                    )
                }

                UiUiButton(
                    onClick = { viewModel.setFindActive(false) },
                    modifier = Modifier.height(UiUiMetrics.RowMedium),
                    shape = UiUiShapes.Pill,
                ) {
                    BasicText(
                        text = "Done",
                        style = typography.callout.copy(
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }

            AnimatedVisibility(visible = showReplace) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    UiUiTextField(
                        value = replaceQuery,
                        onValueChange = { replaceQuery = it },
                        modifier = Modifier.weight(1f),
                        placeholder = "Replace with…",
                        accentColor = colors.primary,
                    )
                    UiUiButton(
                        onClick = { viewModel.replaceActiveMatch(replaceQuery) },
                        enabled = state.findMatches.isNotEmpty(),
                        modifier = Modifier.height(UiUiMetrics.RowMedium),
                        shape = UiUiShapes.Pill,
                    ) {
                        BasicText(
                            text = "Replace",
                            style = typography.caption.copy(
                                color = if (state.findMatches.isNotEmpty()) colors.primary else colors.labelTertiary,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp),
                        )
                    }
                    UiUiButton(
                        onClick = {
                            val count = viewModel.replaceAllMatches(replaceQuery)
                            if (count > 0) {
                                toastController.show(title = "Replaced $count")
                            }
                        },
                        enabled = state.findMatches.isNotEmpty(),
                        modifier = Modifier.height(UiUiMetrics.RowMedium),
                        shape = UiUiShapes.Pill,
                    ) {
                        BasicText(
                            text = "All",
                            style = typography.caption.copy(
                                color = if (state.findMatches.isNotEmpty()) colors.primary else colors.labelTertiary,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp),
                        )
                    }
                }
            }
            }
        }

        // Paper fade behind the open format sheet: the sheet is clear glass with no panel, so the
        // note text dissolves under it instead of showing through the bodies.
        val sheetScrimReducedMotion = UiUiTheme.reducedMotion
        AnimatedVisibility(
            visible = state.isUnlocked && showFormatSheet,
            enter = fadeIn(UiUiMotion.fastFade(sheetScrimReducedMotion)),
            exit = fadeOut(UiUiMotion.fastExit(sheetScrimReducedMotion)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.35f to colors.editorPaper.copy(alpha = 0.62f),
                                1f to colors.editorPaper.copy(alpha = 0.94f),
                            ),
                        ),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsBottomHeight(WindowInsets.navigationBars.union(WindowInsets.ime))
                        .background(colors.editorPaper.copy(alpha = 0.68f)),
                )
            }
        }

        AnimatedVisibility(
            visible = state.isUnlocked,
            enter = UiUiMotion.barSwap(UiUiTheme.reducedMotion).targetContentEnter,
            exit = UiUiMotion.barSwap(UiUiTheme.reducedMotion).initialContentExit,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(bottom = 10.dp, start = 16.dp, end = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val focusedBlock = note.blocks.firstOrNull { it.id == state.focusedBlockId }
                val linkQuery = remember(focusedBlock) {
                    when (focusedBlock) {
                        is NoteBlock.TextBlock -> NoteLinkParser.detectTriggerQuery(focusedBlock.text)
                        is NoteBlock.ChecklistBlock -> NoteLinkParser.detectTriggerQuery(focusedBlock.text)
                        else -> null
                    }
                }
                val linkCandidates = remember(linkQuery, note.id) {
                    if (linkQuery != null) viewModel.findLinkCandidates(linkQuery) else emptyList()
                }

                AnimatedVisibility(
                    visible = isRecordingAudio,
                    enter = fadeIn(UiUiMotion.fastFade(UiUiTheme.reducedMotion)) +
                        scaleIn(UiUiMotion.smooth(UiUiTheme.reducedMotion), initialScale = 0.94f),
                    exit = fadeOut(UiUiMotion.fastExit(UiUiTheme.reducedMotion)) +
                        scaleOut(UiUiMotion.fastExit(UiUiTheme.reducedMotion), targetScale = 0.95f),
                ) {
                    AudioRecordBar(
                        elapsedMs = recordingElapsedMs,
                        amplitudes = recordingAmplitudes.toList(),
                        liveTranscript = liveTranscript,
                        onCancel = {
                            stopSpeechQuietly()
                            NoteAudioStorage.stopQuietly(activeRecorder)
                            activeRecorder = null
                            recordingFile?.delete()
                            recordingFile = null
                            isRecordingAudio = false
                        },
                        onStopAndSave = {
                            val file = recordingFile
                            val dur = recordingElapsedMs.coerceAtLeast(1_000L)
                            val savedTranscript = liveTranscript.trim()
                            stopSpeechQuietly()
                            NoteAudioStorage.stopQuietly(activeRecorder)
                            activeRecorder = null
                            recordingFile = null
                            isRecordingAudio = false
                            if (file != null && file.exists()) {
                                viewModel.insertAudio(
                                    filePath = file.absolutePath,
                                    durationMs = dur,
                                    transcript = savedTranscript,
                                )
                                toastController.show(title = "Voice memo saved")
                            }
                        },
                    )
                }

                AnimatedVisibility(
                    visible = linkQuery != null && linkCandidates.isNotEmpty() && focusedBlock != null,
                    enter = fadeIn(UiUiMotion.fastFade(UiUiTheme.reducedMotion)) +
                        scaleIn(UiUiMotion.smooth(UiUiTheme.reducedMotion), initialScale = 0.92f),
                    exit = fadeOut(UiUiMotion.fastExit(UiUiTheme.reducedMotion)) +
                        scaleOut(UiUiMotion.fastExit(UiUiTheme.reducedMotion), targetScale = 0.95f),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .uiUiGlassSurface(
                                style = UiUiGlassStyle.Regular,
                                shape = { UiUiShapes.Card },
                            ),
                    ) {
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            BasicText(
                                text = "LINK TO NOTE",
                                style = typography.caption.copy(color = colors.labelSecondary),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                            )
                            linkCandidates.take(4).forEachIndexed { idx, candidate ->
                                if (idx > 0) UiUiHairlineDivider(startInset = 14.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val targetBlock = focusedBlock ?: return@clickable
                                            viewModel.insertNoteLink(
                                                blockId = targetBlock.id,
                                                targetNoteId = candidate.id,
                                                targetTitle = candidate.displayTitle(),
                                            )
                                        }
                                        .padding(horizontal = 14.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Image(
                                        imageVector = NotesIcons.Link,
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(colors.primary),
                                        modifier = Modifier.size(16.dp),
                                    )
                                    BasicText(
                                        text = candidate.displayTitle(),
                                        style = typography.callout.copy(color = colors.labelPrimary),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }

                // Expand container smoothly so the toolbar rises instead of jumping to full sheet height.
                val formatSheetReducedMotion = UiUiTheme.reducedMotion
                AnimatedVisibility(
                    visible = showFormatSheet,
                    enter = if (formatSheetReducedMotion) {
                        fadeIn(UiUiMotion.fastFade(true))
                    } else {
                        expandVertically(tween(240, easing = UiUiMotion.EaseOut), expandFrom = Alignment.Bottom)
                    },
                    exit = if (formatSheetReducedMotion) {
                        fadeOut(UiUiMotion.fastExit(true))
                    } else {
                        shrinkVertically(tween(180, easing = UiUiMotion.EaseOut), shrinkTowards = Alignment.Bottom)
                    },
                ) {
                    FormatAaSheet(
                        focusedBlock = focusedBlock,
                        onSelectStyle = { style -> viewModel.setCurrentBlockStyle(style) },
                        onToggleSpan = { span, hlColor -> viewModel.toggleCurrentInlineSpan(span, hlColor) },
                        onToggleChecklist = { viewModel.toggleCurrentBlockChecklist() },
                        onIndent = { delta -> viewModel.indentCurrentBlock(delta) },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                UiUiButtonGroup(
                    modifier = Modifier.weight(1f),
                    height = UiUiMetrics.RowLarge,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    horizontalPadding = 6.dp,
                    contentDescription = "Editor Tools",
                ) {
                    val toolbarReducedMotion = UiUiTheme.reducedMotion
                    UiUiButtonGroupItem(
                        onClick = { showFormatSheet = !showFormatSheet },
                        modifier = Modifier.height(36.dp),
                        shape = UiUiShapes.Pill,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Image(
                                imageVector = NotesIcons.FormatAa,
                                contentDescription = "Format",
                                colorFilter = ColorFilter.tint(
                                    if (showFormatSheet) colors.primary else colors.labelPrimary,
                                ),
                                modifier = Modifier.size(20.dp),
                            )
                            AnimatedVisibility(
                                visible = showFormatSheet,
                                enter = if (toolbarReducedMotion) {
                                    fadeIn(tween(90))
                                } else {
                                    expandHorizontally(tween(320, easing = UiUiMotion.EaseOut)) +
                                        fadeIn(tween(240, easing = UiUiMotion.EaseOut))
                                },
                                exit = if (toolbarReducedMotion) {
                                    fadeOut(tween(90))
                                } else {
                                    shrinkHorizontally(tween(260, easing = UiUiMotion.EaseOut)) +
                                        fadeOut(tween(180, easing = UiUiMotion.EaseOut))
                                },
                            ) {
                                BasicText(
                                    text = "Format",
                                    style = typography.footnote.copy(
                                        color = colors.primary,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    maxLines = 1,
                                    modifier = Modifier.padding(start = 5.dp),
                                )
                            }
                        }
                    }

                    UiUiButtonGroupSeparator(height = 20.dp)

                    UiUiButtonGroupItem(
                        onClick = { viewModel.toggleCurrentBlockChecklist() },
                        modifier = Modifier.size(width = 40.dp, height = 36.dp),
                        shape = UiUiShapes.Pill,
                    ) {
                        Image(
                            imageVector = NotesIcons.Checklist,
                            contentDescription = "Checklist",
                            colorFilter = ColorFilter.tint(colors.labelPrimary),
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    UiUiButtonGroupItem(
                        onClick = { viewModel.insertTable() },
                        modifier = Modifier.size(width = 40.dp, height = 36.dp),
                        shape = UiUiShapes.Pill,
                    ) {
                        Image(
                            imageVector = NotesIcons.Table,
                            contentDescription = "Insert Table",
                            colorFilter = ColorFilter.tint(colors.labelPrimary),
                            modifier = Modifier.size(19.dp),
                        )
                    }

                    UiUiButtonGroupItem(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        modifier = Modifier.size(width = 40.dp, height = 36.dp),
                        shape = UiUiShapes.Pill,
                    ) {
                        Image(
                            imageVector = NotesIcons.Photo,
                            contentDescription = "Add Photo",
                            colorFilter = ColorFilter.tint(colors.labelPrimary),
                            modifier = Modifier.size(19.dp),
                        )
                    }

                    UiUiButtonGroupItem(
                        onClick = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            sketchSession = SketchMorphSession.CreateNew
                        },
                        modifier = Modifier
                            .size(width = 40.dp, height = 36.dp)
                            .appSharedBounds(
                                key = SketchMorphSession.CreateNew.morphKey,
                                animatedVisibilityScope = sketchVisScope,
                            ),
                        shape = UiUiShapes.Pill,
                    ) {
                        Image(
                            imageVector = NotesIcons.SketchPen,
                            contentDescription = "Sketch",
                            colorFilter = ColorFilter.tint(colors.labelPrimary),
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }

                UiUiButton(
                    onClick = {
                        showFormatSheet = false
                        isEditingText = false
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    },
                    modifier = Modifier.size(UiUiMetrics.RowLarge),
                    shape = CircleShape,
                ) {
                    Image(
                        imageVector = NotesIcons.KeyboardHide,
                        contentDescription = "Hide Keyboard",
                        colorFilter = ColorFilter.tint(colors.labelSecondary),
                        modifier = Modifier.size(19.dp),
                    )
                }
                }
            }
        }
                }
            }
        }
        }
        }
    }

    if (showMoveDialog) {
        MoveFolderDialog(
            folders = state.availableMoveTargets,
            currentFolderId = note.folderId,
            onDismiss = { showMoveDialog = false },
            onSelectFolder = { dest ->
                viewModel.moveToFolder(dest.id)
            },
        )
    }

    val activePinMode = pinDialogMode
    if (activePinMode != null) {
        PinDialog(
            mode = activePinMode,
            biometricAvailable = biometricAvailable,
            biometricEnabled = state.biometricEnabled,
            onVerifyPin = viewModel::verifyPasscode,
            getLockoutSeconds = viewModel::lockoutRemainingSeconds,
            onSetupComplete = { pin, enableBio ->
                viewModel.setupPasscodeAndLock(pin, enableBio)
                pinDialogMode = null
            },
            onUnlockSuccess = {
                if (activePinMode == PinPromptMode.REMOVE_LOCK) {
                    viewModel.setLocked(false)
                } else {
                    viewModel.markUnlocked()
                }
                pinDialogMode = null
            },
            onRequestBiometric = {
                BiometricUnlockHelper.authenticate(
                    context = context,
                    title = if (activePinMode == PinPromptMode.REMOVE_LOCK) "Remove Lock" else "Unlock Note",
                    subtitle = note.displayTitle(),
                    onSuccess = {
                        if (activePinMode == PinPromptMode.REMOVE_LOCK) {
                            viewModel.setLocked(false)
                        } else {
                            viewModel.markUnlocked()
                        }
                        pinDialogMode = null
                    },
                    onFallbackToPasscode = {},
                )
            },
            onDismiss = { pinDialogMode = null },
        )
    }

    val scanPreviewUri = capturedScanUri
    if (scanPreviewUri != null) {
        ScanPreviewDialog(
            context = context,
            scanUri = scanPreviewUri,
            onCancel = {
                capturedScanUri = null
                NoteMediaStorage.deleteCameraScanFile(context, scanPreviewUri)
            },
            onSave = { mode, rotDeg ->
                val appContext = context.applicationContext
                capturedScanUri = null
                scope.launch {
                    val savedPath = NoteMediaStorage.copyImageToInternalStorage(
                        context = appContext,
                        uri = scanPreviewUri,
                        enhanceMode = mode,
                        rotationDeg = rotDeg,
                    )
                    NoteMediaStorage.deleteCameraScanFile(appContext, scanPreviewUri)
                    if (savedPath != null) {
                        val ocrText = NoteTextRecognizer.extractText(appContext, savedPath)
                        viewModel.insertImage(savedPath, ocrText = ocrText)
                        toastController.show(
                            title = if (ocrText.isNotBlank()) "Document scanned & text indexed" else "Document scanned",
                        )
                    }
                }
            },
        )
    }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditorBlockRow(
    block: NoteBlock,
    isFirstBlock: Boolean,
    isFocused: Boolean,
    numberOrdinal: Int,
    collapsedHiddenCount: Int,
    findMatches: List<FindMatch>,
    activeFindMatch: FindMatch?,
    focusRequester: FocusRequester,
    onFocus: () -> Unit,
    onTextChange: (String) -> Unit,
    onEmptyBackspace: () -> Unit,
    onToggleChecklist: () -> Unit,
    onToggleCollapse: () -> Unit,
    onAcceptMath: (String) -> Unit,
    onOpenLinkedNote: (String) -> Unit,
    onTableCellChange: (row: Int, col: Int, text: String) -> Unit,
    onAddTableRow: () -> Unit,
    onRemoveTableRow: () -> Unit,
    onAddTableColumn: () -> Unit,
    onRemoveTableColumn: () -> Unit,
    onConvertTableToText: () -> Unit,
    onImageCaptionChange: (String) -> Unit,
    onImageOcrTextChange: (String) -> Unit,
    onAudioTranscriptChange: (String) -> Unit,
    onOpenWebUrl: (String) -> Unit,
    sketchModifier: Modifier = Modifier,
    onEditSketch: (NoteBlock.SketchBlock) -> Unit,
    onDeleteBlock: () -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography

    when (block) {
        is NoteBlock.TableBlock -> {
            InlineTableBlockView(
                block = block,
                isFocused = isFocused,
                onFocus = onFocus,
                onCellChange = onTableCellChange,
                onAddRow = onAddTableRow,
                onRemoveRow = onRemoveTableRow,
                onAddColumn = onAddTableColumn,
                onRemoveColumn = onRemoveTableColumn,
                onConvertToText = onConvertTableToText,
                onDeleteTable = onDeleteBlock,
            )
        }

        is NoteBlock.ImageBlock -> {
            InlineImageBlockView(
                block = block,
                onFocus = onFocus,
                onCaptionChange = onImageCaptionChange,
                onOcrTextChange = onImageOcrTextChange,
                onDelete = onDeleteBlock,
            )
        }

        is NoteBlock.SketchBlock -> {
            InlineSketchBlockView(
                block = block,
                modifier = sketchModifier,
                onEdit = { onEditSketch(block) },
                onDelete = onDeleteBlock,
            )
        }

        is NoteBlock.AudioBlock -> {
            InlineAudioBlockView(
                block = block,
                onUpdateTranscript = onAudioTranscriptChange,
                onDelete = onDeleteBlock,
            )
        }

        is NoteBlock.ChecklistBlock -> {
            val checklistTextColor by animateColorAsState(
                targetValue = if (block.isChecked) colors.labelSecondary else colors.labelPrimary,
                animationSpec = UiUiMotion.fastColorFade(UiUiTheme.reducedMotion),
                label = "ChecklistTextColor",
            )
            val indentDp = (block.indentLevel.coerceIn(0, Note.MAX_INDENT) * 20).dp
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = indentDp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    UiUiCheckbox(
                        checked = block.isChecked,
                        onCheckedChange = { onToggleChecklist() },
                        shapeStyle = UiUiCheckboxShape.Circle,
                        size = 22.dp,
                        accentColor = colors.primary,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    BlockTextField(
                        text = block.text,
                        spans = emptyList(),
                        findMatches = findMatches,
                        activeFindMatch = activeFindMatch,
                        textStyle = typography.body.copy(
                            color = checklistTextColor,
                            textDecoration = if (block.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                        ),
                        placeholder = "To-do",
                        focusRequester = focusRequester,
                        onFocus = onFocus,
                        onTextChange = onTextChange,
                        onEmptyBackspace = onEmptyBackspace,
                        modifier = Modifier.weight(1f),
                    )
                }
                BlockSmartAttachments(
                    text = block.text,
                    isFocused = isFocused,
                    onAcceptMath = onAcceptMath,
                    onOpenLinkedNote = onOpenLinkedNote,
                    onOpenWebUrl = onOpenWebUrl,
                )
            }
        }

        is NoteBlock.TextBlock -> {
            val style = when (block.style) {
                BlockStyle.TITLE -> typography.title1.copy(color = colors.labelPrimary)
                BlockStyle.HEADING -> typography.title2.copy(color = colors.labelPrimary)
                BlockStyle.SUBHEADING -> typography.headline.copy(color = colors.labelPrimary)
                BlockStyle.MONOSPACED -> typography.monospaced.copy(color = colors.labelPrimary)
                BlockStyle.QUOTE -> typography.body.copy(
                    color = colors.labelSecondary,
                    fontStyle = FontStyle.Italic,
                )
                BlockStyle.BODY, BlockStyle.BULLET, BlockStyle.DASHED, BlockStyle.NUMBERED ->
                    typography.body.copy(color = colors.labelPrimary)
            }
            val topPad = when (block.style) {
                BlockStyle.TITLE -> 2.dp
                BlockStyle.HEADING -> 12.dp
                BlockStyle.SUBHEADING -> 8.dp
                BlockStyle.QUOTE -> 6.dp
                else -> 3.dp
            }
            val bottomPad = when (block.style) {
                BlockStyle.TITLE -> 8.dp
                BlockStyle.QUOTE -> 6.dp
                else -> 3.dp
            }
            val isCollapsibleHeading = block.style == BlockStyle.HEADING || block.style == BlockStyle.SUBHEADING
            val indentDp = (block.indentLevel.coerceIn(0, Note.MAX_INDENT) * 20).dp

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = indentDp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = topPad, bottom = bottomPad)
                        .then(
                            when (block.style) {
                                BlockStyle.MONOSPACED -> Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (colors.isDark) Color.White.copy(alpha = 0.06f)
                                        else Color.Black.copy(alpha = 0.04f),
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                BlockStyle.QUOTE -> Modifier
                                    .drawBehind {
                                        drawRect(
                                            color = colors.primary.copy(alpha = 0.72f),
                                            topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
                                            size = androidx.compose.ui.geometry.Size(3.dp.toPx(), size.height - 4.dp.toPx()),
                                        )
                                    }
                                    .padding(start = 14.dp, end = 6.dp)
                                else -> Modifier
                            },
                        ),
                    verticalAlignment = Alignment.Top,
                ) {
                    if (isCollapsibleHeading) {
                        val chevronRotation by animateFloatAsState(
                            targetValue = if (block.isCollapsed) 0f else 90f,
                            animationSpec = UiUiMotion.smooth(UiUiTheme.reducedMotion),
                            label = "HeadingCollapseRotation",
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = if (block.style == BlockStyle.HEADING) 4.dp else 2.dp, end = 6.dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onToggleCollapse),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                imageVector = NotesIcons.ChevronRight,
                                contentDescription = if (block.isCollapsed) "Expand Section" else "Collapse Section",
                                colorFilter = ColorFilter.tint(colors.primary),
                                modifier = Modifier
                                    .size(14.dp)
                                    .rotate(chevronRotation),
                            )
                        }
                    } else if (block.style == BlockStyle.BULLET) {
                        BasicText(
                            text = "•",
                            style = typography.body.copy(
                                color = colors.primary,
                                fontWeight = FontWeight.Bold,
                            ),
                            modifier = Modifier.padding(start = 4.dp, end = 10.dp),
                        )
                    } else if (block.style == BlockStyle.DASHED) {
                        BasicText(
                            text = "–",
                            style = typography.body.copy(
                                color = colors.primary,
                                fontWeight = FontWeight.Bold,
                            ),
                            modifier = Modifier.padding(start = 4.dp, end = 10.dp),
                        )
                    } else if (block.style == BlockStyle.NUMBERED) {
                        BasicText(
                            text = "$numberOrdinal.",
                            style = typography.body.copy(
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            modifier = Modifier.padding(start = 2.dp, end = 8.dp),
                        )
                    }

                    BlockTextField(
                        text = block.text,
                        spans = block.spans,
                        findMatches = findMatches,
                        activeFindMatch = activeFindMatch,
                        textStyle = style,
                        placeholder = if (isFirstBlock) "Title" else "",
                        focusRequester = focusRequester,
                        onFocus = onFocus,
                        onTextChange = onTextChange,
                        onEmptyBackspace = onEmptyBackspace,
                        modifier = Modifier.weight(1f),
                    )

                    AnimatedVisibility(
                        visible = isCollapsibleHeading && block.isCollapsed && collapsedHiddenCount > 0,
                        enter = UiUiMotion.popEnter(UiUiTheme.reducedMotion),
                        exit = UiUiMotion.popExit(UiUiTheme.reducedMotion),
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(start = 6.dp, top = 4.dp)
                                .clip(UiUiShapes.Pill)
                                .background(colors.primary.copy(alpha = 0.16f))
                                .clickable(onClick = onToggleCollapse)
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            BasicText(
                                text = "+$collapsedHiddenCount",
                                style = typography.caption.copy(
                                    color = colors.primary,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                        }
                    }
                }

                BlockSmartAttachments(
                    text = block.text,
                    isFocused = isFocused,
                    onAcceptMath = onAcceptMath,
                    onOpenLinkedNote = onOpenLinkedNote,
                    onOpenWebUrl = onOpenWebUrl,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BlockSmartAttachments(
    text: String,
    isFocused: Boolean,
    onAcceptMath: (String) -> Unit,
    onOpenLinkedNote: (String) -> Unit,
    onOpenWebUrl: (String) -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography

    val reducedMotion = UiUiTheme.reducedMotion
    val liveMathSuggestion = remember(text, isFocused) {
        if (isFocused) MathNotesEvaluator.evaluateTrailingEquals(text) else null
    }
    // Keep the last result so the pill can animate out after it stops applying.
    var lastMathSuggestion by remember { mutableStateOf(liveMathSuggestion) }
    SideEffect { if (liveMathSuggestion != null) lastMathSuggestion = liveMathSuggestion }
    val mathSuggestion = liveMathSuggestion ?: lastMathSuggestion
    androidx.compose.animation.AnimatedVisibility(
        visible = liveMathSuggestion != null,
        enter = UiUiMotion.revealEnter(reducedMotion),
        exit = UiUiMotion.revealExit(reducedMotion),
    ) {
      if (mathSuggestion != null) {
        UiUiButton(
            onClick = { onAcceptMath(mathSuggestion.formattedResult) },
            modifier = Modifier
                .padding(top = 6.dp, bottom = 6.dp)
                .height(UiUiMetrics.RowSmall),
            shape = UiUiShapes.Pill,
            containerColor = colors.primary.copy(alpha = if (colors.isDark) 0.34f else 0.24f),
        ) {
            BasicText(
                text = "= ${mathSuggestion.formattedResult}  ·  Tap to insert",
                style = typography.footnote.copy(
                    color = if (colors.isDark) Color.White else Color.Black,
                    fontWeight = FontWeight.SemiBold,
                ),
                modifier = Modifier.padding(horizontal = 14.dp),
            )
        }
      }
    }

    val links = remember(text) { NoteLinkParser.extractLinks(text) }
    val webUrls = remember(text) { WebLinkParser.extractUrls(text) }
    androidx.compose.animation.AnimatedVisibility(
        visible = links.isNotEmpty() || webUrls.isNotEmpty(),
        enter = UiUiMotion.revealEnter(reducedMotion),
        exit = UiUiMotion.revealExit(reducedMotion),
    ) {
        // Chips added or removed while the row stays visible resize it smoothly.
        FlowRow(
            modifier = Modifier
                .padding(top = 4.dp, bottom = 6.dp)
                .animateContentSize(UiUiMotion.smooth(reducedMotion)),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            links.forEach { link ->
                UiUiButton(
                    onClick = { onOpenLinkedNote(link.noteId) },
                    modifier = Modifier.height(UiUiMetrics.RowSmall),
                    shape = UiUiShapes.Pill,
                    containerColor = colors.primary.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Image(
                            imageVector = NotesIcons.Link,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.primary),
                            modifier = Modifier.size(13.dp),
                        )
                        BasicText(
                            text = link.title,
                            style = typography.footnote.copy(
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                }
            }
            webUrls.forEach { urlRef ->
                UiUiButton(
                    onClick = { onOpenWebUrl(urlRef.url) },
                    modifier = Modifier.height(UiUiMetrics.RowSmall),
                    shape = UiUiShapes.Pill,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Image(
                            imageVector = NotesIcons.Link,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.labelSecondary),
                            modifier = Modifier.size(13.dp),
                        )
                        BasicText(
                            text = urlRef.host,
                            style = typography.footnote.copy(
                                color = colors.labelPrimary,
                                fontWeight = FontWeight.Medium,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BlockTextField(
    text: String,
    spans: List<InlineSpan>,
    findMatches: List<FindMatch>,
    activeFindMatch: FindMatch?,
    textStyle: androidx.compose.ui.text.TextStyle,
    placeholder: String,
    focusRequester: FocusRequester,
    onFocus: () -> Unit,
    onTextChange: (String) -> Unit,
    onEmptyBackspace: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = UiUiTheme.colors
    var selection by remember(text.length) {
        mutableStateOf(TextRange(text.length))
    }

    val transformation = remember(spans, findMatches, activeFindMatch, colors) {
        InlineSpanTransformation(
            spans = spans,
            findMatches = findMatches,
            activeFindMatch = activeFindMatch,
            colors = colors,
        )
    }

    BasicTextField(
        value = TextFieldValue(text = text, selection = selection),
        onValueChange = { updated ->
            selection = updated.selection
            onTextChange(updated.text)
        },
        textStyle = textStyle,
        cursorBrush = SolidColor(colors.primary),
        visualTransformation = transformation,
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .onFocusChanged { focusState ->
                if (focusState.isFocused) onFocus()
            }
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown &&
                    keyEvent.key == Key.Backspace &&
                    text.isEmpty()
                ) {
                    onEmptyBackspace()
                    true
                } else {
                    false
                }
            },
        decorationBox = { inner ->
            if (text.isEmpty() && placeholder.isNotEmpty()) {
                BasicText(
                    text = placeholder,
                    style = textStyle.copy(color = colors.labelTertiary),
                )
            }
            inner()
        },
    )
}

private class InlineSpanTransformation(
    private val spans: List<InlineSpan>,
    private val findMatches: List<FindMatch>,
    private val activeFindMatch: FindMatch?,
    private val colors: UiUiColors,
) : VisualTransformation {
    override fun filter(text: androidx.compose.ui.text.AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty()) return TransformedText(text, OffsetMapping.Identity)

        val built = buildAnnotatedString {
            append(raw)

            spans.forEach { span ->
                val start = span.start.coerceIn(0, raw.length)
                val end = span.end.coerceIn(0, raw.length)
                if (end > start) {
                    val style = when (span.type) {
                        SpanType.BOLD -> SpanStyle(fontWeight = FontWeight.Bold)
                        SpanType.ITALIC -> SpanStyle(fontStyle = FontStyle.Italic)
                        SpanType.UNDERLINE -> SpanStyle(textDecoration = TextDecoration.Underline)
                        SpanType.STRIKETHROUGH -> SpanStyle(textDecoration = TextDecoration.LineThrough)
                        SpanType.HIGHLIGHT -> SpanStyle(background = colors.highlightBg(span.highlightColor))
                    }
                    addStyle(style, start, end)
                }
            }

            Note.TAG_REGEX.findAll(raw).forEach { match ->
                val hashIndex = raw.indexOf('#', startIndex = match.range.first)
                if (hashIndex >= 0 && match.range.last + 1 <= raw.length) {
                    addStyle(
                        SpanStyle(color = colors.primary, fontWeight = FontWeight.SemiBold),
                        hashIndex,
                        match.range.last + 1,
                    )
                }
            }

            NoteLinkParser.extractLinks(raw).forEach { link ->
                val start = link.startIndex.coerceIn(0, raw.length)
                val end = link.endIndex.coerceIn(0, raw.length)
                if (end > start) {
                    addStyle(
                        SpanStyle(
                            color = colors.primary,
                            textDecoration = TextDecoration.Underline,
                        ),
                        start,
                        end,
                    )
                }
            }

            WebLinkParser.extractUrls(raw).forEach { urlRef ->
                val start = urlRef.startIndex.coerceIn(0, raw.length)
                val end = urlRef.endIndex.coerceIn(0, raw.length)
                if (end > start) {
                    addStyle(
                        SpanStyle(
                            color = colors.primary,
                            textDecoration = TextDecoration.Underline,
                        ),
                        start,
                        end,
                    )
                }
            }

            findMatches.forEach { m ->
                val start = m.start.coerceIn(0, raw.length)
                val end = m.end.coerceIn(0, raw.length)
                if (end > start) {
                    val isActive = activeFindMatch != null &&
                        activeFindMatch.start == m.start &&
                        activeFindMatch.end == m.end
                    addStyle(
                        SpanStyle(
                            background = colors.primary.copy(alpha = if (isActive) 0.58f else 0.25f),
                        ),
                        start,
                        end,
                    )
                }
            }
        }
        return TransformedText(built, OffsetMapping.Identity)
    }
}

/** Floating clear-glass formatting rows that rise staggered from the toolbar. */
@Composable
private fun AnimatedVisibilityScope.FormatAaSheet(
    focusedBlock: NoteBlock?,
    onSelectStyle: (BlockStyle) -> Unit,
    onToggleSpan: (SpanType, HighlightColor) -> Unit,
    onToggleChecklist: () -> Unit,
    onIndent: (Int) -> Unit,
) {
    val colors = UiUiTheme.colors
    val reducedMotion = UiUiTheme.reducedMotion
    val activeStyle = (focusedBlock as? NoteBlock.TextBlock)?.style
    val blockSpans = (focusedBlock as? NoteBlock.TextBlock)?.spans.orEmpty()
    val activeSpans = blockSpans.map { it.type }.toSet()
    val activeHighlightColor = blockSpans.firstOrNull { it.type == SpanType.HIGHLIGHT }?.highlightColor
    val selectedTint = colors.primary.copy(alpha = if (colors.isDark) 0.26f else 0.18f)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Row 3 from the toolbar: paragraph style.
        UiUiButtonGroup(
            modifier = Modifier
                .fillMaxWidth()
                .then(formatSheetRiseModifier(order = 2, reducedMotion = reducedMotion)),
            height = 44.dp,
            horizontalPadding = 5.dp,
            contentDescription = "Paragraph Style",
        ) {
            ParagraphStyleTrack(
                activeStyle = activeStyle,
                selectedTint = selectedTint,
                onSelectStyle = onSelectStyle,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }

        // Row 2: inline styles | lists, two bodies 10 dp apart.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(formatSheetRiseModifier(order = 1, reducedMotion = reducedMotion)),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            UiUiButtonGroup(
                modifier = Modifier.weight(4f),
                height = UiUiMetrics.RowMedium,
                horizontalPadding = 4.dp,
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                contentDescription = "Text Style",
            ) {
                val inlineButtons = listOf(
                    Triple(SpanType.BOLD, "B", "Bold"),
                    Triple(SpanType.ITALIC, "I", "Italic"),
                    Triple(SpanType.UNDERLINE, "U", "Underline"),
                    Triple(SpanType.STRIKETHROUGH, "S", "Strikethrough"),
                )
                inlineButtons.forEach { (type, label, description) ->
                    val active = type in activeSpans
                    UiUiButtonGroupItem(
                        onClick = { onToggleSpan(type, activeHighlightColor ?: HighlightColor.YELLOW) },
                        selected = active,
                        selectedTint = selectedTint,
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                            .semantics { contentDescription = description },
                        shape = UiUiShapes.Pill,
                    ) {
                        BasicText(
                            text = label,
                            style = UiUiTheme.typography.headline.copy(
                                color = if (active) colors.primary else colors.labelPrimary,
                                fontWeight = if (type == SpanType.BOLD) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontStyle = if (type == SpanType.ITALIC) FontStyle.Italic else FontStyle.Normal,
                                textDecoration = when (type) {
                                    SpanType.UNDERLINE -> TextDecoration.Underline
                                    SpanType.STRIKETHROUGH -> TextDecoration.LineThrough
                                    else -> TextDecoration.None
                                },
                            ),
                        )
                    }
                }
            }

            UiUiButtonGroup(
                modifier = Modifier.weight(4.6f),
                height = UiUiMetrics.RowMedium,
                horizontalPadding = 4.dp,
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                contentDescription = "Lists",
            ) {
                val lists = listOf(
                    Triple(NotesIcons.Checklist, "Checklist", focusedBlock is NoteBlock.ChecklistBlock),
                    Triple(NotesIcons.BulletList, "Bulleted List", activeStyle == BlockStyle.BULLET),
                    Triple(NotesIcons.NumberedList, "Numbered List", activeStyle == BlockStyle.NUMBERED),
                )
                lists.forEachIndexed { idx, (icon, description, active) ->
                    if (idx > 0) UiUiButtonGroupSeparator()
                    UiUiButtonGroupItem(
                        onClick = {
                            when (idx) {
                                0 -> onToggleChecklist()
                                1 -> onSelectStyle(BlockStyle.BULLET)
                                else -> onSelectStyle(BlockStyle.NUMBERED)
                            }
                        },
                        selected = active,
                        selectedTint = selectedTint,
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp),
                        shape = UiUiShapes.Pill,
                    ) {
                        Image(
                            imageVector = icon,
                            contentDescription = description,
                            colorFilter = ColorFilter.tint(if (active) colors.primary else colors.labelPrimary),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                UiUiButtonGroupSeparator()
                val dashedActive = activeStyle == BlockStyle.DASHED
                UiUiButtonGroupItem(
                    onClick = { onSelectStyle(BlockStyle.DASHED) },
                    selected = dashedActive,
                    selectedTint = selectedTint,
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .semantics { contentDescription = "Dashed List" },
                    shape = UiUiShapes.Pill,
                ) {
                    BasicText(
                        text = "–",
                        style = UiUiTheme.typography.headline.copy(
                            color = if (dashedActive) colors.primary else colors.labelPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
                UiUiButtonGroupSeparator()
                UiUiButtonGroupItem(
                    onClick = { onIndent(-1) },
                    modifier = Modifier
                        .weight(0.9f)
                        .height(32.dp)
                        .semantics { contentDescription = "Decrease Indent" },
                    shape = UiUiShapes.Pill,
                ) {
                    BasicText(
                        text = "⇤",
                        style = UiUiTheme.typography.callout.copy(
                            color = colors.labelPrimary,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
                UiUiButtonGroupItem(
                    onClick = { onIndent(1) },
                    modifier = Modifier
                        .weight(0.9f)
                        .height(32.dp)
                        .semantics { contentDescription = "Increase Indent" },
                    shape = UiUiShapes.Pill,
                ) {
                    BasicText(
                        text = "⇥",
                        style = UiUiTheme.typography.callout.copy(
                            color = colors.labelPrimary,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
            }
        }

        // Row 1, nearest the toolbar: highlighter toggle stands apart, its colours share one body.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(formatSheetRiseModifier(order = 0, reducedMotion = reducedMotion)),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val highlightActive = SpanType.HIGHLIGHT in activeSpans
            val litColor = colors.highlightDot(activeHighlightColor ?: HighlightColor.YELLOW)
            UiUiButton(
                onClick = { onToggleSpan(SpanType.HIGHLIGHT, activeHighlightColor ?: HighlightColor.YELLOW) },
                modifier = Modifier.size(UiUiMetrics.RowMedium),
                shape = CircleShape,
                containerColor = if (highlightActive) litColor.copy(alpha = 0.30f) else null,
            ) {
                Image(
                    imageVector = NotesIcons.Highlighter,
                    contentDescription = "Highlight",
                    colorFilter = ColorFilter.tint(if (highlightActive) litColor else colors.labelPrimary),
                    modifier = Modifier.size(20.dp),
                )
            }

            UiUiButtonGroup(
                modifier = Modifier.weight(1f),
                height = UiUiMetrics.RowMedium,
                horizontalPadding = 8.dp,
                horizontalArrangement = Arrangement.SpaceAround,
                contentDescription = "Highlight Colors",
            ) {
                HighlightColor.entries.forEach { hlColor ->
                    val selected = activeHighlightColor == hlColor
                    UiUiButtonGroupItem(
                        onClick = { onToggleSpan(SpanType.HIGHLIGHT, hlColor) },
                        modifier = Modifier
                            .size(32.dp)
                            .semantics {
                                contentDescription = "Highlight " + hlColor.name.lowercase()
                            },
                        shape = CircleShape,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .border(
                                    width = if (selected) 2.dp else 0.dp,
                                    color = if (selected) colors.labelPrimary else Color.Transparent,
                                    shape = CircleShape,
                                )
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(colors.highlightDot(hlColor)),
                        )
                    }
                }
            }
        }
    }
}

/** One rise step: rows nearer the toolbar get a lower [order] and start first. Exit is shared. */
@Composable
private fun AnimatedVisibilityScope.formatSheetRiseModifier(order: Int, reducedMotion: Boolean): Modifier {
    if (reducedMotion) {
        return Modifier.animateEnterExit(
            enter = fadeIn(UiUiMotion.fastFade(true)),
            exit = fadeOut(UiUiMotion.fastExit(true)),
        )
    }
    val delay = order * 30
    return Modifier.animateEnterExit(
        enter = fadeIn(tween(durationMillis = 200, delayMillis = delay, easing = UiUiMotion.EaseOut)) +
            slideInVertically(tween(durationMillis = 340, delayMillis = delay, easing = UiUiMotion.EaseOut)) { it / 2 } +
            scaleIn(
                animationSpec = tween(durationMillis = 340, delayMillis = delay, easing = UiUiMotion.EaseOut),
                initialScale = 0.96f,
                transformOrigin = TransformOrigin(0.5f, 1f),
            ),
        exit = fadeOut(UiUiMotion.fastExit(false)) +
            slideOutVertically(UiUiMotion.fastExit(false)) { it / 3 },
    )
}

/** Paragraph style selector with a sliding active capsule. */
@Composable
private fun ParagraphStyleTrack(
    activeStyle: BlockStyle?,
    selectedTint: Color,
    onSelectStyle: (BlockStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    val density = LocalDensity.current
    val reducedMotion = UiUiTheme.reducedMotion
    val styles = listOf(
        BlockStyle.TITLE to "Title",
        BlockStyle.HEADING to "Heading",
        BlockStyle.SUBHEADING to "Sub",
        BlockStyle.BODY to "Body",
        BlockStyle.QUOTE to "Quote",
        BlockStyle.MONOSPACED to "Mono",
    )
    // x and width of each item, in px relative to this track.
    val itemBounds = remember { mutableStateMapOf<BlockStyle, Pair<Float, Float>>() }
    val capsuleX = remember { Animatable(0f) }
    val capsuleW = remember { Animatable(0f) }
    var capsulePlaced by remember { mutableStateOf(false) }
    val target = activeStyle?.let { itemBounds[it] }
    LaunchedEffect(target) {
        val (x, w) = target ?: return@LaunchedEffect
        if (!capsulePlaced || reducedMotion) {
            capsuleX.snapTo(x)
            capsuleW.snapTo(w)
            capsulePlaced = true
        } else {
            launch { capsuleX.animateTo(x, UiUiMotion.smooth(false)) }
            launch { capsuleW.animateTo(w, UiUiMotion.smooth(false)) }
        }
    }
    val capsuleAlpha by animateFloatAsState(
        targetValue = if (target != null) 1f else 0f,
        animationSpec = UiUiMotion.fastFade(reducedMotion),
        label = "ParagraphStyleCapsule",
    )

    Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
        if (capsulePlaced && capsuleAlpha > 0.01f && capsuleW.value > 1f) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(capsuleX.value.roundToInt(), 0) }
                    .width(with(density) { capsuleW.value.toDp() })
                    .height(34.dp)
                    .graphicsLayer { alpha = capsuleAlpha }
                    .uiUiGlassSurface(
                        shape = { UiUiShapes.Pill },
                        style = UiUiGlassStyle.LiquidLens,
                        accentColor = selectedTint,
                        surfaceTintAlpha = if (colors.isDark) 0.24f else 0.30f,
                    ),
            )
        }
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            styles.forEach { (style, label) ->
                val selected = activeStyle == style
                val baseStyle = when (style) {
                    BlockStyle.TITLE -> typography.headline.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    BlockStyle.HEADING -> typography.subheadline.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    BlockStyle.SUBHEADING -> typography.footnote.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    BlockStyle.MONOSPACED -> typography.monospaced.copy(fontSize = 13.sp)
                    BlockStyle.QUOTE -> typography.subheadline.copy(fontSize = 13.sp, fontStyle = FontStyle.Italic)
                    else -> typography.subheadline.copy(fontSize = 14.sp, fontWeight = FontWeight.Normal)
                }
                val restColor = if (style == BlockStyle.SUBHEADING) colors.labelSecondary else colors.labelPrimary
                UiUiButtonGroupItem(
                    onClick = { onSelectStyle(style) },
                    modifier = Modifier
                        .height(34.dp)
                        .onPlaced { coords ->
                            itemBounds[style] = coords.positionInParent().x to coords.size.width.toFloat()
                        },
                    shape = UiUiShapes.Pill,
                ) {
                    BasicText(
                        text = label,
                        style = baseStyle.copy(color = if (selected) colors.primary else restColor),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 9.dp),
                    )
                }
            }
        }
    }
}
private fun computeNumberedOrdinal(blocks: List<NoteBlock>, index: Int): Int {
    var count = 1
    for (i in (index - 1) downTo 0) {
        val prev = blocks[i]
        if (prev is NoteBlock.TextBlock && prev.style == BlockStyle.NUMBERED) {
            count++
        } else {
            break
        }
    }
    return count
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPaperPattern(
    paperStyle: PaperStyle,
    lineColor: Color,
) {
    if (paperStyle == PaperStyle.BLANK) return
    val stepPx = 28.dp.toPx()
    val strokePx = 0.75.dp.toPx()

    var y = stepPx
    while (y < size.height) {
        drawLine(
            color = lineColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = strokePx,
        )
        y += stepPx
    }

    if (paperStyle == PaperStyle.GRID) {
        var x = stepPx
        while (x < size.width) {
            drawLine(
                color = lineColor,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = strokePx,
            )
            x += stepPx
        }
    }
}
