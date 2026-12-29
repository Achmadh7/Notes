package com.notedpad.app.ui.editor

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.notedpad.app.data.model.NoteBlock
import com.notedpad.app.data.model.SketchPoint
import com.notedpad.app.data.model.SketchStroke
import com.notedpad.app.ui.components.UiUiButtonGroup
import com.notedpad.app.ui.components.UiUiButtonGroupItem
import com.notedpad.app.ui.components.UiUiButtonGroupSeparator
import com.notedpad.app.ui.theme.UiUiMotion
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.notedpad.app.ui.components.UiUiDialogContainer
import com.notedpad.app.ui.components.UiUiButton
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.notedpad.app.ui.components.UiUiPlainPanel
import com.notedpad.app.ui.components.UiUiSlider
import com.notedpad.app.ui.theme.UiUiMetrics
import com.notedpad.app.ui.components.UiUiSegmentedControl
import com.notedpad.app.ui.theme.UiUiShapes
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.notedpad.app.ui.components.LocalAppToastController
import com.notedpad.app.ui.components.LocalUiUiBackdrop
import com.notedpad.app.ui.components.UiUiGlassStyle
import com.notedpad.app.ui.components.uiUiGlassSurface
import com.notedpad.app.ui.theme.NotesIcons
import com.notedpad.app.ui.theme.UiUiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

enum class ScanEnhanceMode(val label: String) {
    DOCUMENT("Document"),
    HIGH_CONTRAST("B&W"),
    ORIGINAL("Original"),
}

/** Copies picked photos into private app storage with downsampling to bound memory. */
object NoteMediaStorage {
    private const val MEDIA_DIR = "note_media"
    private const val MAX_DIMENSION = 1440

    suspend fun copyImageToInternalStorage(
        context: Context,
        uri: Uri,
        enhanceMode: ScanEnhanceMode = ScanEnhanceMode.ORIGINAL,
        rotationDeg: Int = 0,
    ): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val mediaDir = File(context.filesDir, MEDIA_DIR).apply { mkdirs() }
                val decoded = loadPreviewBitmap(context, uri, MAX_DIMENSION) ?: return@runCatching null
                val processed = transformScanBitmap(decoded, enhanceMode, rotationDeg)
                if (processed !== decoded) decoded.recycle()

                val destFile = File(mediaDir, "${UUID.randomUUID()}.jpg")
                FileOutputStream(destFile).use { out ->
                    processed.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                processed.recycle()
                destFile.absolutePath
            }.getOrNull()
        }

    suspend fun renderScanPreviewBitmap(
        context: Context,
        uri: Uri,
        enhanceMode: ScanEnhanceMode,
        rotationDeg: Int,
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val decoded = loadPreviewBitmap(context, uri, 960) ?: return@runCatching null
            val processed = transformScanBitmap(decoded, enhanceMode, rotationDeg)
            if (processed !== decoded) decoded.recycle()
            processed.asImageBitmap()
        }.getOrNull()
    }

    private fun loadPreviewBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input, null, boundsOpts)
        }
        val sampleSize = computeSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, maxDim)
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input, null, decodeOpts)
        }
    }

    private fun transformScanBitmap(src: Bitmap, mode: ScanEnhanceMode, rotationDeg: Int): Bitmap {
        val rotNorm = ((rotationDeg % 360) + 360) % 360
        val rotated = if (rotNorm != 0) {
            val m = Matrix().apply { postRotate(rotNorm.toFloat()) }
            Bitmap.createBitmap(src, 0, 0, src.width, src.height, m, true)
        } else {
            src
        }
        val enhanced = when (mode) {
            ScanEnhanceMode.ORIGINAL -> rotated
            ScanEnhanceMode.DOCUMENT -> applyColorMatrix(rotated, contrast = 1.28f, saturation = 0.28f, brightness = 12f)
            ScanEnhanceMode.HIGH_CONTRAST -> applyColorMatrix(rotated, contrast = 1.55f, saturation = 0f, brightness = 18f)
        }
        if (rotated !== src && enhanced !== rotated) rotated.recycle()
        return enhanced
    }

    fun createCameraScanUri(context: Context): Uri {
        val dir = File(context.cacheDir, "camera_scans").apply { mkdirs() }
        pruneOldFiles(dir)
        val file = File(dir, "scan_${UUID.randomUUID()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun deleteCameraScanFile(context: Context, uri: Uri?) {
        val name = uri?.lastPathSegment ?: return
        val file = File(File(context.cacheDir, "camera_scans"), name)
        if (file.exists()) {
            file.delete()
        }
    }

    private fun pruneOldFiles(dir: File, maxAgeMs: Long = 24L * 60L * 60L * 1000L) {
        val cutoff = System.currentTimeMillis() - maxAgeMs
        dir.listFiles()?.forEach { f ->
            if (f.isFile && f.lastModified() < cutoff) f.delete()
        }
    }

    private fun applyColorMatrix(
        src: Bitmap,
        contrast: Float,
        saturation: Float,
        brightness: Float,
    ): Bitmap {
        val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(out)
        val offset = (-0.5f * contrast + 0.5f) * 255f + brightness
        val matrix = ColorMatrix().apply {
            setSaturation(saturation)
            postConcat(
                ColorMatrix(
                    floatArrayOf(
                        contrast, 0f, 0f, 0f, offset,
                        0f, contrast, 0f, 0f, offset,
                        0f, 0f, contrast, 0f, offset,
                        0f, 0f, 0f, 1f, 0f,
                    ),
                ),
            )
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(matrix)
        }
        canvas.drawBitmap(src, 0f, 0f, paint)
        return out
    }

    suspend fun loadDownsampledBitmap(filePath: String, maxDim: Int = MAX_DIMENSION): ImageBitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                val file = File(filePath)
                if (!file.exists()) return@runCatching null
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(filePath, boundsOpts)
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = computeSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, maxDim)
                }
                BitmapFactory.decodeFile(filePath, decodeOpts)?.asImageBitmap()
            }.getOrNull()
        }

    private fun computeSampleSize(width: Int, height: Int, maxDim: Int): Int {
        if (width <= 0 || height <= 0) return 1
        var sample = 1
        val longest = max(width, height)
        while (longest / sample > maxDim) {
            sample *= 2
        }
        return sample
    }
}

@Composable
fun InlineTableBlockView(
    block: NoteBlock.TableBlock,
    isFocused: Boolean,
    onFocus: () -> Unit,
    onCellChange: (row: Int, col: Int, text: String) -> Unit,
    onAddRow: () -> Unit,
    onRemoveRow: () -> Unit,
    onAddColumn: () -> Unit,
    onRemoveColumn: () -> Unit,
    onConvertToText: () -> Unit,
    onDeleteTable: () -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    val shape = RoundedCornerShape(12.dp)
    val borderColor = if (isFocused) colors.primary.copy(alpha = 0.72f) else colors.separator

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.groupedCard)
                .border(0.75.dp, borderColor, shape),
        ) {
            block.rows.forEachIndexed { rIdx, row ->
                if (rIdx > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.75.dp)
                            .background(colors.separator),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (rIdx == 0) {
                                if (colors.isDark) Color.White.copy(alpha = 0.04f)
                                else Color.Black.copy(alpha = 0.03f)
                            } else {
                                Color.Transparent
                            },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    row.forEachIndexed { cIdx, cellValue ->
                        if (cIdx > 0) {
                            Box(
                                modifier = Modifier
                                    .width(0.75.dp)
                                    .height(38.dp)
                                    .background(colors.separator),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                        ) {
                            BasicTextField(
                                value = cellValue,
                                onValueChange = { onCellChange(rIdx, cIdx, it) },
                                textStyle = typography.callout.copy(
                                    color = colors.labelPrimary,
                                    fontWeight = if (rIdx == 0) FontWeight.SemiBold else FontWeight.Normal,
                                ),
                                cursorBrush = SolidColor(colors.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { if (it.isFocused) onFocus() },
                                decorationBox = { inner ->
                                    if (cellValue.isEmpty() && rIdx == 0 && cIdx == 0) {
                                        BasicText(
                                            text = "Header",
                                            style = typography.callout.copy(color = colors.labelTertiary),
                                        )
                                    }
                                    inner()
                                },
                            )
                        }
                    }
                }
            }
        }

        if (isFocused) {
            val cols = block.rows.firstOrNull()?.size ?: 0
            UiUiButtonGroup(
                height = UiUiMetrics.RowMedium,
                horizontalPadding = 4.dp,
                contentDescription = "Table Tools",
            ) {
                TableGroupItem("+ Row", onClick = onAddRow)
                TableGroupItem("− Row", enabled = block.rows.size > 1, onClick = onRemoveRow)
                UiUiButtonGroupSeparator(height = 16.dp)
                TableGroupItem("+ Col", enabled = cols < 5, onClick = onAddColumn)
                TableGroupItem("− Col", enabled = cols > 1, onClick = onRemoveColumn)
                UiUiButtonGroupSeparator(height = 16.dp)
                TableGroupItem("Text", onClick = onConvertToText)
                UiUiButtonGroupSeparator(height = 16.dp)
                UiUiButtonGroupItem(
                    onClick = onDeleteTable,
                    modifier = Modifier.height(34.dp),
                ) {
                    Image(
                        imageVector = NotesIcons.Trash,
                        contentDescription = "Delete Table",
                        colorFilter = ColorFilter.tint(colors.destructiveRed),
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .size(15.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TableGroupItem(
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    UiUiButtonGroupItem(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.height(34.dp),
    ) {
        BasicText(
            text = label,
            style = typography.caption.copy(
                color = colors.labelPrimary,
                fontWeight = FontWeight.SemiBold,
            ),
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

/** On-device Latin OCR using bundled ML Kit model (works fully offline). */
object NoteTextRecognizer {
    suspend fun extractText(context: Context, filePath: String): String =
        withContext(Dispatchers.IO) {
            val file = File(filePath)
            if (!file.exists()) return@withContext ""
            val image = runCatching {
                InputImage.fromFilePath(context, Uri.fromFile(file))
            }.getOrNull() ?: return@withContext ""
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            suspendCancellableCoroutine { cont ->
                recognizer.process(image)
                    .addOnSuccessListener { result ->
                        if (cont.isActive) cont.resume(result.text.trim())
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume("")
                    }
                    .addOnCompleteListener {
                        recognizer.close()
                    }
            }
        }
}

@Composable
fun InlineImageBlockView(
    block: NoteBlock.ImageBlock,
    onFocus: () -> Unit,
    onCaptionChange: (String) -> Unit,
    onOcrTextChange: (String) -> Unit = {},
    onDelete: () -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val toastController = LocalAppToastController.current
    var isScanning by remember(block.id) { mutableStateOf(false) }
    var showOcrText by remember(block.id) { mutableStateOf(false) }
    val bitmap by produceState<ImageBitmap?>(initialValue = null, block.filePath) {
        value = NoteMediaStorage.loadDownsampledBitmap(block.filePath)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.groupedCard)
                .border(0.75.dp, colors.separator, RoundedCornerShape(14.dp)),
        ) {
            val loaded = bitmap
            if (loaded != null) {
                Image(
                    bitmap = loaded,
                    contentDescription = block.caption.ifBlank { "Attached Photo" },
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = "Loading photo…",
                        style = typography.footnote.copy(color = colors.labelSecondary),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(UiUiMetrics.RowSmall)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.62f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    imageVector = NotesIcons.Close,
                    contentDescription = "Remove Photo",
                    colorFilter = ColorFilter.tint(Color.White),
                    modifier = Modifier.size(14.dp),
                )
            }
        }

        BasicTextField(
            value = block.caption,
            onValueChange = onCaptionChange,
            textStyle = typography.footnote.copy(color = colors.labelSecondary),
            cursorBrush = SolidColor(colors.primary),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
                .onFocusChanged { if (it.isFocused) onFocus() },
            decorationBox = { inner ->
                if (block.caption.isEmpty()) {
                    BasicText(
                        text = "Add caption…",
                        style = typography.footnote.copy(color = colors.labelTertiary),
                    )
                }
                inner()
            },
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (block.ocrText.isBlank()) {
                BasicText(
                    text = if (isScanning) "Scanning text…" else "Scan text",
                    style = typography.caption.copy(
                        color = if (isScanning) colors.labelSecondary else colors.primary,
                        fontWeight = FontWeight.Medium,
                    ),
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .clip(UiUiShapes.Pill)
                        .clickable(enabled = !isScanning) {
                            isScanning = true
                            val appContext = context.applicationContext
                            scope.launch {
                                val extracted = NoteTextRecognizer.extractText(appContext, block.filePath)
                                isScanning = false
                                if (extracted.isNotBlank()) {
                                    onOcrTextChange(extracted)
                                    showOcrText = true
                                    toastController?.show(title = "Text extracted")
                                } else {
                                    toastController?.show(title = "No text found")
                                }
                            }
                        }
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                )
            } else {
                BasicText(
                    text = if (showOcrText) "Hide text" else "Scanned text",
                    style = typography.caption.copy(
                        color = colors.primary,
                        fontWeight = FontWeight.Medium,
                    ),
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .clip(UiUiShapes.Pill)
                        .clickable { showOcrText = !showOcrText }
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                )
                BasicText(
                    text = "Copy",
                    style = typography.caption.copy(
                        color = colors.labelSecondary,
                        fontWeight = FontWeight.Medium,
                    ),
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .clip(UiUiShapes.Pill)
                        .clickable {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Scanned text", block.ocrText))
                            toastController?.show(title = "Text copied")
                        }
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                )
            }
        }

        AnimatedVisibility(visible = showOcrText) {
            BasicTextField(
                value = block.ocrText,
                onValueChange = onOcrTextChange,
                textStyle = typography.footnote.copy(color = colors.labelSecondary),
                cursorBrush = SolidColor(colors.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (colors.isDark) Color.White.copy(alpha = 0.05f)
                        else Color.Black.copy(alpha = 0.04f),
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .onFocusChanged { if (it.isFocused) onFocus() },
                decorationBox = { inner ->
                    if (block.ocrText.isEmpty()) {
                        BasicText(
                            text = "Recognized text…",
                            style = typography.footnote.copy(color = colors.labelTertiary),
                        )
                    }
                    inner()
                },
            )
        }
    }
}

@Composable
fun InlineSketchBlockView(
    block: NoteBlock.SketchBlock,
    modifier: Modifier = Modifier,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    val shape = UiUiShapes.Control

    val sketchBg = if (colors.isDark) Color(0xFF161618) else Color(0xFFFCFBF8)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .height(block.canvasHeightDp.dp)
            .clip(shape)
            .background(sketchBg)
            .border(0.75.dp, colors.separator, shape)
            .clickable(onClick = onEdit),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(sketchBg),
        ) {
            drawSketchStrokes(block.strokes)
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
                .clip(UiUiShapes.Pill)
                .background(
                    if (colors.isDark) Color.White.copy(alpha = 0.14f)
                    else Color.Black.copy(alpha = 0.08f),
                )
                .border(
                    width = 0.5.dp,
                    color = colors.separator.copy(alpha = 0.45f),
                    shape = UiUiShapes.Pill,
                ),
        ) {
            BasicText(
                text = "Draw",
                style = typography.caption.copy(
                    color = colors.labelPrimary,
                    fontWeight = FontWeight.Medium,
                ),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }

        UiUiButton(
            onClick = onDelete,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(UiUiMetrics.RowSmall),
            shape = CircleShape,
            backdrop = null,
        ) {
            Image(
                imageVector = NotesIcons.Close,
                contentDescription = "Delete Sketch",
                colorFilter = ColorFilter.tint(colors.labelPrimary),
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

private enum class SketchTool(val label: String) {
    PEN("Pen"),
    HIGHLIGHTER("Marker"),
    ERASER("Eraser"),
}

@Composable
fun NoteSketchOverlay(
    initialStrokes: List<SketchStroke>,
    modifier: Modifier = Modifier,
    morphModifier: Modifier = Modifier,
    // Applied to the top bar and tool panel so they stay above the canvas while it morphs.
    chromeModifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    onSave: (List<SketchStroke>) -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography

    val strokes = remember(initialStrokes) { mutableStateListOf<SketchStroke>().apply { addAll(initialStrokes) } }
    val undoStack = remember { mutableStateListOf<List<SketchStroke>>() }
    val redoStack = remember { mutableStateListOf<List<SketchStroke>>() }
    var activePoints by remember { mutableStateOf<List<SketchPoint>>(emptyList()) }
    var selectedTool by remember { mutableStateOf(SketchTool.PEN) }
    var snapLines by remember { mutableStateOf(true) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var penWidth by remember { mutableFloatStateOf(4f) }
    var markerWidth by remember { mutableFloatStateOf(16f) }
    val activeStrokeWidth = if (selectedTool == SketchTool.HIGHLIGHTER) markerWidth else penWidth

    fun pushSketchSnapshot() {
        if (undoStack.size >= 30) undoStack.removeAt(0)
        undoStack.add(strokes.toList())
        redoStack.clear()
    }

    val palette = remember(colors.isDark) {
        listOf(
            if (colors.isDark) 0xFFFFFFFFL else 0xFF1C1C1EL,
            0xFFD6A015L,
            0xFF3478F6L,
            0xFFFF3B30L,
            0xFF34C759L,
            0xFFAF52DEL,
        )
    }
    var selectedColorArgb by remember { mutableStateOf(palette.first()) }
    // Custom color: hue 0..360 plus a shade 0..1 (0 = black, 0.5 = pure hue, 1 = white).
    var showColorPicker by remember { mutableStateOf(false) }
    var customSelected by remember { mutableStateOf(false) }
    var customHue by remember { mutableFloatStateOf(200f) }
    var customShade by remember { mutableFloatStateOf(0.5f) }
    val customArgb = sketchCustomColor(customHue, customShade)
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val overlayBg = if (colors.isDark) Color(0xFF121214) else Color(0xFFFCFBF8)
    val sketchBackdrop = rememberLayerBackdrop {
        drawRect(overlayBg)
        drawContent()
    }

    // No full-screen background here: the morphing canvas carries overlayBg so it does not cover the button morph.
    CompositionLocalProvider(LocalUiUiBackdrop provides sketchBackdrop) {
    Box(
        modifier = modifier.fillMaxSize(),
    ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .then(morphModifier)
                    .layerBackdrop(sketchBackdrop)
                    .background(overlayBg)
                    .graphicsLayer {
                        scaleX = zoomScale
                        scaleY = zoomScale
                        translationX = panX
                        translationY = panY
                    }
                    .onSizeChanged { if (it.width > 0 && it.height > 0) canvasSize = it }
                    .pointerInput(selectedTool, selectedColorArgb, activeStrokeWidth, snapLines, zoomScale, panX, panY) {
                        fun toNorm(offset: Offset): Pair<Float, Float> {
                            val w = canvasSize.width.coerceAtLeast(1).toFloat()
                            val h = canvasSize.height.coerceAtLeast(1).toFloat()
                            val cx = w / 2f
                            val cy = h / 2f
                            val ux = ((offset.x - cx - panX) / zoomScale) + cx
                            val uy = ((offset.y - cy - panY) / zoomScale) + cy
                            return (ux / w).coerceIn(0f, 1f) to (uy / h).coerceIn(0f, 1f)
                        }
                        awaitEachGesture {
                            val firstDown = awaitFirstDown(requireUnconsumed = false)
                            var isDrawing = false
                            var eraseSnapshotted = false
                            val downNorm = toNorm(firstDown.position)
                            while (true) {
                                val event = awaitPointerEvent()
                                val pressed = event.changes.filter { it.pressed }
                                if (pressed.isEmpty()) {
                                    if (isDrawing && selectedTool != SketchTool.ERASER && activePoints.isNotEmpty()) {
                                        pushSketchSnapshot()
                                        val finalPts = if (snapLines) snapToLineIfStraight(activePoints) else activePoints
                                        strokes.add(
                                            SketchStroke(
                                                points = finalPts,
                                                colorArgb = selectedColorArgb,
                                                strokeWidth = activeStrokeWidth,
                                                isHighlighter = selectedTool == SketchTool.HIGHLIGHTER,
                                            ),
                                        )
                                        activePoints = emptyList()
                                    }
                                    break
                                }
                                if (pressed.size >= 2) {
                                    if (isDrawing) {
                                        activePoints = emptyList()
                                        isDrawing = false
                                    }
                                    val zoom = event.calculateZoom()
                                    val pan = event.calculatePan()
                                    val nextZoom = (zoomScale * zoom).coerceIn(1f, 3f)
                                    zoomScale = nextZoom
                                    if (nextZoom <= 1.02f) {
                                        panX = 0f
                                        panY = 0f
                                    } else {
                                        val maxPanX = canvasSize.width * (nextZoom - 1f) * 0.5f
                                        val maxPanY = canvasSize.height * (nextZoom - 1f) * 0.5f
                                        panX = (panX + pan.x).coerceIn(-maxPanX, maxPanX)
                                        panY = (panY + pan.y).coerceIn(-maxPanY, maxPanY)
                                    }
                                    event.changes.forEach { it.consume() }
                                } else {
                                    val c = pressed.first()
                                    c.consume()
                                    val (nx, ny) = toNorm(c.position)
                                    if (!isDrawing) {
                                        isDrawing = true
                                        if (selectedTool == SketchTool.ERASER) {
                                            if (!eraseSnapshotted) {
                                                pushSketchSnapshot()
                                                eraseSnapshotted = true
                                            }
                                            eraseNear(strokes, downNorm.first, downNorm.second)
                                        } else {
                                            activePoints = listOf(SketchPoint(downNorm.first, downNorm.second))
                                        }
                                    }
                                    if (selectedTool == SketchTool.ERASER) {
                                        eraseNear(strokes, nx, ny)
                                    } else {
                                        activePoints = activePoints + SketchPoint(nx, ny)
                                    }
                                }
                            }
                        }
                    },
            ) {
                drawSketchStrokes(strokes)
                if (activePoints.isNotEmpty()) {
                    drawSketchStroke(
                        SketchStroke(
                            points = activePoints,
                            colorArgb = selectedColorArgb,
                            strokeWidth = activeStrokeWidth,
                            isHighlighter = selectedTool == SketchTool.HIGHLIGHTER,
                        ),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .then(chromeModifier)
                    .fillMaxWidth()
                    .padding(top = statusTop + 8.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UiUiButton(
                    onClick = onDismiss,
                    modifier = Modifier.height(UiUiMetrics.RowMedium),
                    shape = UiUiShapes.Pill,
                ) {
                    BasicText(
                        text = "Cancel",
                        style = typography.headline.copy(color = colors.labelPrimary),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val canUndo = undoStack.isNotEmpty()
                    val canRedo = redoStack.isNotEmpty()
                    UiUiButtonGroup(
                        height = UiUiMetrics.RowMedium,
                        contentDescription = "Sketch History Actions",
                    ) {
                        UiUiButtonGroupItem(
                            onClick = {
                                if (canUndo) {
                                    redoStack.add(strokes.toList())
                                    val prev = undoStack.removeAt(undoStack.lastIndex)
                                    strokes.clear()
                                    strokes.addAll(prev)
                                }
                            },
                            enabled = canUndo,
                            modifier = Modifier.size(width = 38.dp, height = 34.dp),
                            shape = CircleShape,
                        ) {
                            Image(
                                imageVector = NotesIcons.Undo,
                                contentDescription = "Undo Stroke",
                                colorFilter = ColorFilter.tint(
                                    if (canUndo) colors.primary else colors.labelPrimary,
                                ),
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        UiUiButtonGroupItem(
                            onClick = {
                                if (canRedo) {
                                    undoStack.add(strokes.toList())
                                    val next = redoStack.removeAt(redoStack.lastIndex)
                                    strokes.clear()
                                    strokes.addAll(next)
                                }
                            },
                            enabled = canRedo,
                            modifier = Modifier.size(width = 38.dp, height = 34.dp),
                            shape = CircleShape,
                        ) {
                            Image(
                                imageVector = NotesIcons.Redo,
                                contentDescription = "Redo Stroke",
                                colorFilter = ColorFilter.tint(
                                    if (canRedo) colors.primary else colors.labelPrimary,
                                ),
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        UiUiButtonGroupSeparator(height = 18.dp)
                        UiUiButtonGroupItem(
                            onClick = {
                                if (strokes.isNotEmpty()) {
                                    pushSketchSnapshot()
                                    strokes.clear()
                                }
                            },
                            enabled = strokes.isNotEmpty(),
                            modifier = Modifier.size(width = 38.dp, height = 34.dp),
                            shape = CircleShape,
                        ) {
                            Image(
                                imageVector = NotesIcons.Trash,
                                contentDescription = "Clear Sketch",
                                colorFilter = ColorFilter.tint(
                                    if (strokes.isNotEmpty()) colors.destructiveRed else colors.labelPrimary,
                                ),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    UiUiButton(
                        onClick = { onSave(strokes.toList()) },
                        modifier = Modifier.height(UiUiMetrics.RowMedium),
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

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .then(chromeModifier)
                    .padding(bottom = navBottom + 14.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth()
                    .uiUiGlassSurface(
                        style = UiUiGlassStyle.Regular,
                        shape = { UiUiShapes.Sheet },
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val tools = SketchTool.entries
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UiUiSegmentedControl(
                            items = tools,
                            selectedIndex = tools.indexOf(selectedTool),
                            onSelect = { selectedTool = tools[it] },
                            labelOf = { it.label },
                            modifier = Modifier.weight(1f),
                        )
                        UiUiButton(
                            onClick = {
                                if (zoomScale > 1.05f) {
                                    zoomScale = 1f
                                    panX = 0f
                                    panY = 0f
                                } else {
                                    snapLines = !snapLines
                                }
                            },
                            containerColor = if (snapLines || zoomScale > 1.05f) {
                                colors.primary.copy(alpha = if (colors.isDark) 0.22f else 0.16f)
                            } else {
                                null
                            },
                            modifier = Modifier.height(UiUiMetrics.RowMedium),
                            shape = UiUiShapes.Pill,
                        ) {
                            BasicText(
                                text = if (zoomScale > 1.05f) "${"%.1f".format(zoomScale)}×" else "Snap",
                                style = typography.caption.copy(
                                    color = if (snapLines || zoomScale > 1.05f) colors.primary else colors.labelSecondary,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                modifier = Modifier.padding(horizontal = 14.dp),
                            )
                        }
                    }

                    if (selectedTool != SketchTool.ERASER) {
                        UiUiSlider(
                            value = activeStrokeWidth,
                            onValueChange = { updated ->
                                if (selectedTool == SketchTool.HIGHLIGHTER) {
                                    markerWidth = updated
                                } else {
                                    penWidth = updated
                                }
                            },
                            valueRange = if (selectedTool == SketchTool.HIGHLIGHTER) 8f..28f else 2f..14f,
                            step = 1f,
                            label = if (selectedTool == SketchTool.HIGHLIGHTER) "Marker Width" else "Pen Size",
                            valueLabel = "${activeStrokeWidth.roundToInt()} pt",
                            activeColor = Color(selectedColorArgb),
                            labelColor = colors.labelPrimary,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        palette.forEach { argb ->
                            val selected = !customSelected && selectedColorArgb == argb &&
                                selectedTool != SketchTool.ERASER
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) colors.primary else colors.separator,
                                        shape = CircleShape,
                                    )
                                    .clickable {
                                        selectedColorArgb = argb
                                        customSelected = false
                                        showColorPicker = false
                                        if (selectedTool == SketchTool.ERASER) {
                                            selectedTool = SketchTool.PEN
                                        }
                                    },
                            )
                        }

                        // Rainbow ring = "more colors". Its center shows the current custom color.
                        val customRingSelected = customSelected && selectedTool != SketchTool.ERASER
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Brush.sweepGradient(SketchHueStops))
                                .border(
                                    width = if (customRingSelected) 2.5.dp else 0.dp,
                                    color = if (customRingSelected) colors.primary else Color.Transparent,
                                    shape = CircleShape,
                                )
                                .clickable {
                                    showColorPicker = !showColorPicker
                                    customSelected = true
                                    selectedColorArgb = customArgb
                                    if (selectedTool == SketchTool.ERASER) {
                                        selectedTool = SketchTool.PEN
                                    }
                                }
                                .semantics { contentDescription = "More Colors" },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(customArgb))
                                    .border(1.dp, overlayBg, CircleShape),
                            )
                        }
                    }

                    val reducedMotion = UiUiTheme.reducedMotion
                    AnimatedVisibility(
                        visible = showColorPicker && selectedTool != SketchTool.ERASER,
                        enter = fadeIn(UiUiMotion.fastFade(reducedMotion)) +
                            expandVertically(UiUiMotion.smooth(reducedMotion)),
                        exit = fadeOut(UiUiMotion.fastExit(reducedMotion)) +
                            shrinkVertically(UiUiMotion.fastExit(reducedMotion)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            SketchSpectrumBar(
                                brush = Brush.horizontalGradient(SketchHueStops),
                                fraction = customHue / 360f,
                                thumbColor = Color.hsv(customHue, 1f, 1f),
                                ringColor = overlayBg,
                                description = "Hue",
                                onFractionChange = { f ->
                                    customHue = (f * 360f).coerceIn(0f, 359.9f)
                                    customSelected = true
                                    selectedColorArgb = sketchCustomColor(customHue, customShade)
                                },
                            )
                            val pure = Color.hsv(customHue, 1f, 1f)
                            SketchSpectrumBar(
                                brush = Brush.horizontalGradient(listOf(Color.Black, pure, Color.White)),
                                fraction = customShade,
                                thumbColor = Color(customArgb),
                                ringColor = overlayBg,
                                description = "Shade",
                                onFractionChange = { f ->
                                    customShade = f
                                    customSelected = true
                                    selectedColorArgb = sketchCustomColor(customHue, customShade)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
    }

private val SketchHueStops = listOf(
    Color.hsv(0f, 1f, 1f),
    Color.hsv(60f, 1f, 1f),
    Color.hsv(120f, 1f, 1f),
    Color.hsv(180f, 1f, 1f),
    Color.hsv(240f, 1f, 1f),
    Color.hsv(300f, 1f, 1f),
    Color.hsv(359.9f, 1f, 1f),
)

/** Shade 0..0.5 blends black into the pure hue, 0.5..1 blends the pure hue into white. */
private fun sketchCustomColor(hue: Float, shade: Float): Long {
    val pure = Color.hsv(hue.coerceIn(0f, 359.9f), 1f, 1f)
    val s = shade.coerceIn(0f, 1f)
    val color = if (s <= 0.5f) lerp(Color.Black, pure, s * 2f) else lerp(pure, Color.White, (s - 0.5f) * 2f)
    return color.toArgb().toLong() and 0xFFFFFFFFL
}

/** Gradient track with a draggable thumb; reports the touched position as a 0..1 fraction. */
@Composable
private fun SketchSpectrumBar(
    brush: Brush,
    fraction: Float,
    thumbColor: Color,
    ringColor: Color,
    description: String,
    onFractionChange: (Float) -> Unit,
) {
    val latestOnChange by rememberUpdatedState(onFractionChange)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .semantics { contentDescription = description }
            .pointerInput(Unit) {
                fun report(x: Float) = latestOnChange((x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f))
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    report(down.position.x)
                    drag(down.id) { change ->
                        change.consume()
                        report(change.position.x)
                    }
                }
            },
    ) {
        val trackHeight = 10.dp.toPx()
        val thumbRadius = size.height / 2f - 1.dp.toPx()
        val inset = thumbRadius
        drawRoundRect(
            brush = brush,
            topLeft = Offset(inset, (size.height - trackHeight) / 2f),
            size = Size(size.width - inset * 2f, trackHeight),
            cornerRadius = CornerRadius(trackHeight / 2f),
        )
        val cx = inset + (size.width - inset * 2f) * fraction.coerceIn(0f, 1f)
        val center = Offset(cx, size.height / 2f)
        drawCircle(color = Color.White, radius = thumbRadius, center = center)
        drawCircle(color = thumbColor, radius = thumbRadius - 3.dp.toPx(), center = center)
        drawCircle(
            color = ringColor.copy(alpha = 0.35f),
            radius = thumbRadius,
            center = center,
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}

private fun eraseNear(strokes: MutableList<SketchStroke>, nx: Float, ny: Float) {
    val hitRadius = 0.045f
    strokes.removeAll { stroke ->
        stroke.points.any { pt -> hypot(pt.x - nx, pt.y - ny) <= hitRadius }
    }
}

/** Straightens a freehand stroke into a clean 2-point line when its points stay close to the chord. */
internal fun snapToLineIfStraight(
    points: List<SketchPoint>,
    maxDeviation: Float = 0.022f,
    minLength: Float = 0.08f,
): List<SketchPoint> {
    if (points.size < 4) return points
    val a = points.first()
    val b = points.last()
    val dx = b.x - a.x
    val dy = b.y - a.y
    val len = hypot(dx, dy)
    if (len < minLength) return points
    val maxDist = points.maxOf { p ->
        abs(dy * p.x - dx * p.y + b.x * a.y - b.y * a.x) / len
    }
    return if (maxDist <= maxDeviation) listOf(a, b) else points
}

/** Private storage & recorder helper for Voice Note `.m4a` memos. */
object NoteAudioStorage {
    private const val MEDIA_DIR = "note_media"

    fun createAudioFile(context: Context): File {
        val dir = File(context.filesDir, MEDIA_DIR).apply { mkdirs() }
        return File(dir, "audio_${UUID.randomUUID()}.m4a")
    }

    fun startRecorder(context: Context, outputFile: File): MediaRecorder? = runCatching {
        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        recorder.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioEncodingBitRate(96_000)
            setAudioSamplingRate(44_100)
            setOutputFile(outputFile.absolutePath)
            prepare()
            start()
        }
    }.getOrNull()

    fun stopQuietly(recorder: MediaRecorder?) {
        if (recorder == null) return
        try {
            recorder.stop()
        } catch (_: RuntimeException) {
            // Stop fails cleanly if recording was shorter than a frame.
        } finally {
            try {
                recorder.reset()
            } catch (_: RuntimeException) {
            }
            try {
                recorder.release()
            } catch (_: RuntimeException) {
            }
        }
    }

    fun formatDuration(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val mins = totalSec / 60L
        val secs = totalSec % 60L
        return String.format(Locale.US, "%d:%02d", mins, secs)
    }
}

@Composable
fun ScanPreviewDialog(
    context: Context,
    scanUri: Uri,
    onCancel: () -> Unit,
    onSave: (mode: ScanEnhanceMode, rotationDeg: Int) -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    var mode by remember(scanUri) { mutableStateOf(ScanEnhanceMode.DOCUMENT) }
    var rotationDeg by remember(scanUri) { mutableStateOf(0) }
    val previewBitmap by produceState<ImageBitmap?>(initialValue = null, scanUri, mode, rotationDeg) {
        value = NoteMediaStorage.renderScanPreviewBitmap(context, scanUri, mode, rotationDeg)
    }

    UiUiDialogContainer(
        horizontalPadding = 16.dp,
        scrimMaxAlpha = 0.60f,
        onDismiss = onCancel,
    ) { dismiss ->
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    text = "Scan Document",
                    style = typography.title2.copy(
                        color = colors.labelPrimary,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                UiUiButton(
                    onClick = { rotationDeg = (rotationDeg + 90) % 360 },
                    modifier = Modifier.height(44.dp),
                    shape = UiUiShapes.Pill,
                ) {
                    BasicText(
                        text = "Rotate 90°",
                        style = typography.caption.copy(
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center,
            ) {
                val bmp = previewBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = "Scanned document preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    BasicText(
                        text = "Processing scan…",
                        style = typography.footnote.copy(color = colors.labelSecondary),
                    )
                }
            }

            UiUiSegmentedControl(
                items = ScanEnhanceMode.entries,
                selectedIndex = ScanEnhanceMode.entries.indexOf(mode),
                onSelect = { idx -> mode = ScanEnhanceMode.entries[idx] },
                labelOf = { it.label },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                UiUiButton(
                    onClick = dismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = UiUiShapes.Pill,
                ) {
                    BasicText(
                        text = "Retake / Discard",
                        style = typography.callout.copy(color = colors.labelSecondary),
                    )
                }
                UiUiButton(
                    onClick = {
                        onSave(mode, rotationDeg)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = UiUiShapes.Pill,
                    containerColor = colors.primary,
                ) {
                    BasicText(
                        text = "Insert Scan",
                        style = typography.callout.copy(
                            color = colors.onPrimary,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
fun InlineAudioBlockView(
    block: NoteBlock.AudioBlock,
    onUpdateTranscript: (String) -> Unit = {},
    onDelete: () -> Unit,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    var isPlaying by remember(block.filePath) { mutableStateOf(false) }
    var progress by remember(block.filePath) { mutableFloatStateOf(0f) }
    var positionMs by remember(block.filePath) { mutableLongStateOf(0L) }
    var player by remember(block.filePath) { mutableStateOf<MediaPlayer?>(null) }
    var showTranscript by remember(block.id) { mutableStateOf(block.transcript.isNotBlank()) }

    DisposableEffect(block.filePath) {
        onDispose {
            runCatching {
                player?.stop()
                player?.release()
            }
            player = null
        }
    }

    LaunchedEffect(isPlaying, player) {
        while (isPlaying && player != null) {
            val mp = player ?: break
            val dur = mp.duration.takeIf { it > 0 } ?: block.durationMs.toInt().coerceAtLeast(1)
            val pos = runCatching { mp.currentPosition }.getOrDefault(0)
            positionMs = pos.toLong()
            progress = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
            delay(120L)
        }
    }

    UiUiPlainPanel(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = UiUiShapes.Card,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            UiUiButton(
                onClick = {
                    val current = player
                    if (isPlaying && current != null) {
                        runCatching { current.pause() }
                        isPlaying = false
                    } else if (current != null) {
                        runCatching { current.start() }
                        isPlaying = true
                    } else {
                        val file = File(block.filePath)
                        if (!file.exists()) return@UiUiButton
                        val created = runCatching {
                            MediaPlayer().apply {
                                setDataSource(file.absolutePath)
                                prepare()
                                setOnCompletionListener {
                                    isPlaying = false
                                    progress = 0f
                                    positionMs = 0L
                                }
                                start()
                            }
                        }.getOrNull()
                        if (created != null) {
                            player = created
                            isPlaying = true
                        }
                    }
                },
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
            ) {
                Image(
                    imageVector = if (isPlaying) NotesIcons.Pause else NotesIcons.Play,
                    contentDescription = if (isPlaying) "Pause Audio" else "Play Audio",
                    colorFilter = ColorFilter.tint(colors.primary),
                    modifier = Modifier.size(16.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText(
                        text = block.label.ifBlank { "Voice Memo" },
                        style = typography.callout.copy(
                            color = colors.labelPrimary,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BasicText(
                            text = if (showTranscript) "Hide text" else "Transcript",
                            style = typography.caption.copy(
                                color = colors.primary,
                                fontWeight = FontWeight.Medium,
                            ),
                            modifier = Modifier.clickable { showTranscript = !showTranscript },
                        )
                        BasicText(
                            text = NoteAudioStorage.formatDuration(
                                if (isPlaying || positionMs > 0L) positionMs else block.durationMs,
                            ),
                            style = typography.caption.copy(color = colors.labelSecondary),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(colors.separator),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.coerceIn(0f, 1f))
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                    )
                }
            }

            UiUiButton(
                onClick = {
                    runCatching {
                        player?.stop()
                        player?.release()
                    }
                    player = null
                    isPlaying = false
                    onDelete()
                },
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
            ) {
                Image(
                    imageVector = NotesIcons.Close,
                    contentDescription = "Delete Voice Memo",
                    colorFilter = ColorFilter.tint(colors.labelSecondary),
                    modifier = Modifier.size(13.dp),
                )
            }
        }
        AnimatedVisibility(visible = showTranscript) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
            ) {
                BasicTextField(
                    value = block.transcript,
                    onValueChange = onUpdateTranscript,
                    textStyle = typography.footnote.copy(color = colors.labelSecondary),
                    cursorBrush = SolidColor(colors.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (colors.isDark) Color.White.copy(alpha = 0.05f)
                            else Color.Black.copy(alpha = 0.04f),
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    decorationBox = { inner ->
                        if (block.transcript.isEmpty()) {
                            BasicText(
                                text = "Add transcript or voice note summary…",
                                style = typography.footnote.copy(color = colors.labelTertiary),
                            )
                        }
                        inner()
                    },
                )
            }
        }
        }
    }
}

@Composable
fun AudioRecordBar(
    elapsedMs: Long,
    amplitudes: List<Float> = emptyList(),
    liveTranscript: String = "",
    onCancel: () -> Unit,
    onStopAndSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = UiUiTheme.colors
    val typography = UiUiTheme.typography
    Box(
        modifier = modifier
            .fillMaxWidth()
            .uiUiGlassSurface(
                style = UiUiGlassStyle.Regular,
                shape = { UiUiShapes.Card },
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(colors.destructiveRed),
            )
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = "Recording · ${NoteAudioStorage.formatDuration(elapsedMs)}",
                    style = typography.callout.copy(
                        color = colors.labelPrimary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .height(16.dp),
                ) {
                    val bars = 24
                    val step = size.width / bars
                    val barW = (step * 0.55f).coerceAtLeast(2f)
                    val recent = amplitudes.takeLast(bars)
                    val startIdx = bars - recent.size
                    for (i in 0 until bars) {
                        val amp = if (i >= startIdx) recent[i - startIdx].coerceIn(0.12f, 1f) else 0.14f
                        val h = size.height * amp
                        val x = i * step + (step - barW) / 2f
                        val y = (size.height - h) / 2f
                        drawRoundRect(
                            color = if (i >= startIdx) colors.destructiveRed else colors.labelTertiary.copy(alpha = 0.35f),
                            topLeft = Offset(x, y),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                        )
                    }
                }
            }
            UiUiButton(
                onClick = onCancel,
                modifier = Modifier.height(34.dp),
                shape = UiUiShapes.Pill,
            ) {
                BasicText(
                    text = "Cancel",
                    style = typography.caption.copy(color = colors.labelSecondary),
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
            UiUiButton(
                onClick = onStopAndSave,
                modifier = Modifier.height(34.dp),
                shape = UiUiShapes.Pill,
                containerColor = colors.primary,
            ) {
                BasicText(
                    text = "Save",
                    style = typography.caption.copy(
                        color = colors.onPrimary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    modifier = Modifier.padding(horizontal = 14.dp),
                )
            }
        }
        if (liveTranscript.isNotBlank()) {
            BasicText(
                text = liveTranscript,
                style = typography.footnote.copy(color = colors.labelSecondary),
                maxLines = 2,
            )
        }
        }
    }
}

private fun DrawScope.drawSketchStrokes(strokes: List<SketchStroke>) {
    strokes.forEach { drawSketchStroke(it) }
}

private fun DrawScope.drawSketchStroke(stroke: SketchStroke) {
    if (stroke.points.isEmpty()) return
    val baseColor = Color(stroke.colorArgb)
    val drawColor = if (stroke.isHighlighter) baseColor.copy(alpha = 0.36f) else baseColor
    val widthPx = stroke.strokeWidth.dp.toPx()

    if (stroke.points.size == 1) {
        val pt = stroke.points.first()
        drawCircle(
            color = drawColor,
            radius = widthPx / 2f,
            center = Offset(pt.x * size.width, pt.y * size.height),
        )
        return
    }

    val path = Path()
    val first = stroke.points.first()
    path.moveTo(first.x * size.width, first.y * size.height)
    for (i in 1 until stroke.points.size) {
        val pt = stroke.points[i]
        path.lineTo(pt.x * size.width, pt.y * size.height)
    }
    drawPath(
        path = path,
        color = drawColor,
        style = Stroke(
            width = widthPx,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
    )
}
