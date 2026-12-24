package com.notedpad.app.ui.editor

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.notedpad.app.data.model.BlockStyle
import com.notedpad.app.data.model.Note
import com.notedpad.app.data.model.NoteBlock
import com.notedpad.app.data.model.NoteLinkParser
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import kotlin.math.min

object NoteExporter {
    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN_X = 48f
    private const val MARGIN_Y = 52f
    private const val CONTENT_W = (PAGE_W - 2 * MARGIN_X).toInt()

    fun createPdfFile(context: Context, note: Note): File? = runCatching {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val cutoff = System.currentTimeMillis() - 60L * 60L * 1000L
        dir.listFiles()?.forEach { old ->
            if (old.isFile && old.lastModified() < cutoff) old.delete()
        }
        val safeTitle = note.displayTitle()
            .replace(Regex("""[^a-zA-Z0-9_\- ]"""), "")
            .trim()
            .ifEmpty { "note" }
            .take(40)
            .replace(' ', '_')
        val file = File(dir, "${safeTitle}_${System.currentTimeMillis()}.pdf")
        val doc = buildPdfDocument(note)
        try {
            FileOutputStream(file).use { out -> doc.writeTo(out) }
        } finally {
            doc.close()
        }
        file
    }.getOrNull()

    fun sharePdf(context: Context, note: Note): Boolean {
        val file = createPdfFile(context, note) ?: return false
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_SUBJECT, note.displayTitle())
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share PDF"))
        return true
    }

    fun printNote(context: Context, note: Note): Boolean {
        val manager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return false
        val jobName = note.displayTitle().ifBlank { "Notedpad Note" }
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?,
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback,
            ) {
                val file = createPdfFile(context, note)
                if (file == null || cancellationSignal?.isCanceled == true) {
                    callback.onWriteFailed("Failed to generate PDF")
                    return
                }
                runCatching {
                    FileInputStream(file).use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                }.onFailure {
                    callback.onWriteFailed(it.message)
                }
            }
        }
        manager.print(jobName, adapter, null)
        return true
    }

    private fun buildPdfDocument(note: Note): PdfDocument {
        val doc = PdfDocument()
        var pageIndex = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageIndex).create())
        var canvas = page.canvas
        var y = MARGIN_Y

        fun nextPage() {
            doc.finishPage(page)
            pageIndex++
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageIndex).create())
            canvas = page.canvas
            y = MARGIN_Y
        }

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > PAGE_H - MARGIN_Y) {
                nextPage()
            }
        }

        val quoteBarPaint = Paint().apply {
            color = Color.rgb(212, 162, 10)
            strokeWidth = 3f
        }
        val boxStrokePaint = Paint().apply {
            color = Color.rgb(190, 190, 195)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        var numberedOrdinal = 1
        note.blocks.forEach { block ->
            when (block) {
                is NoteBlock.TextBlock -> {
                    if (block.style != BlockStyle.NUMBERED) numberedOrdinal = 1
                    val indentPx = (block.indentLevel * 18f).coerceAtMost(96f)
                    val display = NoteLinkParser.displayText(block.text)
                    val prefix = when (block.style) {
                        BlockStyle.BULLET -> "•  "
                        BlockStyle.DASHED -> "–  "
                        BlockStyle.NUMBERED -> "${numberedOrdinal++}.  "
                        else -> ""
                    }
                    val textSize = when (block.style) {
                        BlockStyle.TITLE -> 22f
                        BlockStyle.HEADING -> 17f
                        BlockStyle.SUBHEADING -> 14.5f
                        BlockStyle.MONOSPACED -> 11f
                        else -> 12.5f
                    }
                    val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        this.textSize = textSize
                        color = if (block.style == BlockStyle.QUOTE) Color.DKGRAY else Color.BLACK
                        typeface = when (block.style) {
                            BlockStyle.TITLE, BlockStyle.HEADING, BlockStyle.SUBHEADING ->
                                Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                            BlockStyle.MONOSPACED -> Typeface.MONOSPACE
                            BlockStyle.QUOTE -> Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                            else -> Typeface.DEFAULT
                        }
                    }
                    val quoteInset = if (block.style == BlockStyle.QUOTE) 12f else 0f
                    val availW = (CONTENT_W - indentPx - quoteInset).toInt().coerceAtLeast(120)
                    val layout = StaticLayout.Builder
                        .obtain(prefix + display, 0, (prefix + display).length, tp, availW)
                        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                        .build()
                    val h = layout.height.toFloat().coerceAtLeast(textSize + 4f)
                    ensureSpace(h + 8f)
                    if (block.style == BlockStyle.QUOTE) {
                        canvas.drawLine(MARGIN_X + indentPx + 2f, y + 2f, MARGIN_X + indentPx + 2f, y + h, quoteBarPaint)
                    }
                    drawStaticLayout(canvas, layout, MARGIN_X + indentPx + quoteInset, y)
                    y += h + if (block.style == BlockStyle.TITLE) 10f else 6f
                }

                is NoteBlock.ChecklistBlock -> {
                    numberedOrdinal = 1
                    val indentPx = (block.indentLevel * 18f).coerceAtMost(96f)
                    val mark = if (block.isChecked) "[x]  " else "[ ]  "
                    val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        textSize = 12.5f
                        color = if (block.isChecked) Color.GRAY else Color.BLACK
                    }
                    val full = mark + NoteLinkParser.displayText(block.text)
                    val availW = (CONTENT_W - indentPx).toInt().coerceAtLeast(120)
                    val layout = StaticLayout.Builder.obtain(full, 0, full.length, tp, availW).build()
                    val h = layout.height.toFloat()
                    ensureSpace(h + 6f)
                    drawStaticLayout(canvas, layout, MARGIN_X + indentPx, y)
                    y += h + 6f
                }

                is NoteBlock.TableBlock -> {
                    numberedOrdinal = 1
                    val cols = block.rows.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1
                    val colW = CONTENT_W.toFloat() / cols
                    val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        textSize = 11f
                        color = Color.BLACK
                    }
                    block.rows.forEach { row ->
                        val rowH = 24f
                        ensureSpace(rowH)
                        for (c in 0 until cols) {
                            val left = MARGIN_X + c * colW
                            canvas.drawRect(left, y, left + colW, y + rowH, boxStrokePaint)
                            val cell = row.getOrElse(c) { "" }
                            if (cell.isNotEmpty()) {
                                canvas.drawText(cell.take(28), left + 6f, y + 16f, tp)
                            }
                        }
                        y += rowH
                    }
                    y += 8f
                }

                is NoteBlock.ImageBlock -> {
                    numberedOrdinal = 1
                    val bmp = loadScaledBitmap(block.filePath, CONTENT_W, 280)
                    if (bmp != null) {
                        ensureSpace(bmp.height.toFloat() + 20f)
                        canvas.drawBitmap(
                            bmp,
                            Rect(0, 0, bmp.width, bmp.height),
                            Rect(
                                MARGIN_X.toInt(),
                                y.toInt(),
                                MARGIN_X.toInt() + bmp.width,
                                y.toInt() + bmp.height,
                            ),
                            null,
                        )
                        y += bmp.height + 6f
                        bmp.recycle()
                    }
                    if (block.caption.isNotBlank()) {
                        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                            textSize = 10.5f
                            color = Color.GRAY
                        }
                        ensureSpace(16f)
                        canvas.drawText(block.caption, MARGIN_X, y + 12f, tp)
                        y += 18f
                    }
                }

                is NoteBlock.SketchBlock -> {
                    numberedOrdinal = 1
                    if (block.strokes.isNotEmpty()) {
                        val boxH = 120f
                        ensureSpace(boxH + 8f)
                        canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_W, y + boxH, boxStrokePaint)
                        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            style = Paint.Style.STROKE
                            strokeCap = Paint.Cap.ROUND
                            strokeJoin = Paint.Join.ROUND
                        }
                        block.strokes.forEach { st ->
                            if (st.points.size >= 2) {
                                strokePaint.color = st.colorArgb.toInt()
                                strokePaint.strokeWidth = (st.strokeWidth * 0.6f).coerceAtLeast(1.5f)
                                for (i in 1 until st.points.size) {
                                    val p0 = st.points[i - 1]
                                    val p1 = st.points[i]
                                    canvas.drawLine(
                                        MARGIN_X + p0.x * CONTENT_W,
                                        y + p0.y * boxH,
                                        MARGIN_X + p1.x * CONTENT_W,
                                        y + p1.y * boxH,
                                        strokePaint,
                                    )
                                }
                            }
                        }
                        y += boxH + 8f
                    }
                }

                is NoteBlock.AudioBlock -> {
                    numberedOrdinal = 1
                    val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        textSize = 11.5f
                        color = Color.DKGRAY
                    }
                    val line = "[Audio] ${block.label.ifBlank { "Voice Memo" }} (${NoteAudioStorage.formatDuration(block.durationMs)})"
                    ensureSpace(20f)
                    canvas.drawText(line, MARGIN_X, y + 13f, tp)
                    y += 18f
                    if (block.transcript.isNotBlank()) {
                        val layout = StaticLayout.Builder.obtain(block.transcript, 0, block.transcript.length, tp, CONTENT_W).build()
                        ensureSpace(layout.height.toFloat() + 6f)
                        drawStaticLayout(canvas, layout, MARGIN_X, y)
                        y += layout.height + 6f
                    }
                }
            }
        }
        doc.finishPage(page)
        return doc
    }

    private fun drawStaticLayout(canvas: Canvas, layout: StaticLayout, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun loadScaledBitmap(path: String, maxW: Int, maxH: Int): Bitmap? = runCatching {
        val raw = BitmapFactory.decodeFile(path) ?: return null
        val scale = min(maxW.toFloat() / raw.width.coerceAtLeast(1), maxH.toFloat() / raw.height.coerceAtLeast(1)).coerceAtMost(1f)
        if (scale >= 0.99f) return raw
        val scaled = Bitmap.createScaledBitmap(
            raw,
            (raw.width * scale).toInt().coerceAtLeast(1),
            (raw.height * scale).toInt().coerceAtLeast(1),
            true,
        )
        raw.recycle()
        scaled
    }.getOrNull()
}
