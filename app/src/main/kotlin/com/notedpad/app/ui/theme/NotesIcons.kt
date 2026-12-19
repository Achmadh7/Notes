package com.notedpad.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Hand-crafted SF Symbols–inspired vector icons built from scratch so every glyph
 * matches Apple Notes proportions and stroke weights without external icon libraries.
 */
object NotesIcons {

    val Folder: ImageVector by lazy {
        vector("Folder") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 7f)
                curveTo(3f, 5.6f, 4.1f, 4.5f, 5.5f, 4.5f)
                horizontalLineTo(9.2f)
                lineTo(11.3f, 6.8f)
                horizontalLineTo(18.5f)
                curveTo(19.9f, 6.8f, 21f, 7.9f, 21f, 9.3f)
                verticalLineTo(17.2f)
                curveTo(21f, 18.6f, 19.9f, 19.7f, 18.5f, 19.7f)
                horizontalLineTo(5.5f)
                curveTo(4.1f, 19.7f, 3f, 18.6f, 3f, 17.2f)
                close()
            }
        }
    }

    val FolderPlus: ImageVector by lazy {
        vector("FolderPlus") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 7f)
                curveTo(3f, 5.6f, 4.1f, 4.5f, 5.5f, 4.5f)
                horizontalLineTo(9.2f)
                lineTo(11.3f, 6.8f)
                horizontalLineTo(18.5f)
                curveTo(19.9f, 6.8f, 21f, 7.9f, 21f, 9.3f)
                verticalLineTo(17.2f)
                curveTo(21f, 18.6f, 19.9f, 19.7f, 18.5f, 19.7f)
                horizontalLineTo(5.5f)
                curveTo(4.1f, 19.7f, 3f, 18.6f, 3f, 17.2f)
                close()
                moveTo(12f, 10.5f)
                verticalLineTo(16f)
                moveTo(9.25f, 13.25f)
                horizontalLineTo(14.75f)
            }
        }
    }

    val SquareAndPencil: ImageVector by lazy {
        vector("SquareAndPencil") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(11.5f, 4.5f)
                horizontalLineTo(6.2f)
                curveTo(4.6f, 4.5f, 3.5f, 5.6f, 3.5f, 7.2f)
                verticalLineTo(17.8f)
                curveTo(3.5f, 19.4f, 4.6f, 20.5f, 6.2f, 20.5f)
                horizontalLineTo(16.8f)
                curveTo(18.4f, 20.5f, 19.5f, 19.4f, 19.5f, 17.8f)
                verticalLineTo(12.5f)
                moveTo(18.2f, 3.8f)
                curveTo(19.0f, 3.0f, 20.2f, 3.0f, 21.0f, 3.8f)
                curveTo(21.8f, 4.6f, 21.8f, 5.8f, 21.0f, 6.6f)
                lineTo(12.2f, 15.4f)
                lineTo(8.8f, 16.2f)
                lineTo(9.6f, 12.8f)
                close()
            }
        }
    }

    val ChevronLeft: ImageVector by lazy {
        vector("ChevronLeft") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(15f, 5.5f)
                lineTo(8.5f, 12f)
                lineTo(15f, 18.5f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        vector("ChevronRight") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9.5f, 6f)
                lineTo(15.5f, 12f)
                lineTo(9.5f, 18f)
            }
        }
    }

    val MagnifyingGlass: ImageVector by lazy {
        vector("MagnifyingGlass") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16.2f, 16.2f)
                lineTo(20.2f, 20.2f)
                moveTo(10.8f, 4.2f)
                arcTo(6.6f, 6.6f, 0f, true, true, 10.79f, 4.2f)
            }
        }
    }

    val XmarkCircleFill: ImageVector by lazy {
        vector("XmarkCircleFill") {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, true, true, 11.99f, 3f)
                close()
                moveTo(9.2f, 8.2f)
                lineTo(8.2f, 9.2f)
                lineTo(11f, 12f)
                lineTo(8.2f, 14.8f)
                lineTo(9.2f, 15.8f)
                lineTo(12f, 13f)
                lineTo(14.8f, 15.8f)
                lineTo(15.8f, 14.8f)
                lineTo(13f, 12f)
                lineTo(15.8f, 9.2f)
                lineTo(14.8f, 8.2f)
                lineTo(12f, 11f)
                close()
            }
        }
    }

    val EllipsisCircle: ImageVector by lazy {
        vector("EllipsisCircle") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
            ) {
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, true, true, 11.99f, 3f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(7.5f, 12f)
                arcTo(1.25f, 1.25f, 0f, true, true, 7.49f, 12f)
                moveTo(12f, 12f)
                arcTo(1.25f, 1.25f, 0f, true, true, 11.99f, 12f)
                moveTo(16.5f, 12f)
                arcTo(1.25f, 1.25f, 0f, true, true, 16.49f, 12f)
            }
        }
    }

    val Pin: ImageVector by lazy {
        vector("Pin") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(14.5f, 4.5f)
                lineTo(19.5f, 9.5f)
                lineTo(16.8f, 11.2f)
                lineTo(15.8f, 15.2f)
                lineTo(8.8f, 8.2f)
                lineTo(12.8f, 7.2f)
                close()
                moveTo(12.3f, 11.7f)
                lineTo(4.5f, 19.5f)
            }
        }
    }

    val Trash: ImageVector by lazy {
        vector("Trash") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4.5f, 6.5f)
                horizontalLineTo(19.5f)
                moveTo(9.2f, 6.5f)
                verticalLineTo(4.5f)
                horizontalLineTo(14.8f)
                verticalLineTo(6.5f)
                moveTo(6.5f, 6.5f)
                lineTo(7.4f, 18.5f)
                curveTo(7.5f, 19.5f, 8.3f, 20.2f, 9.3f, 20.2f)
                horizontalLineTo(14.7f)
                curveTo(15.7f, 20.2f, 16.5f, 19.5f, 16.6f, 18.5f)
                lineTo(17.5f, 6.5f)
                moveTo(10.2f, 10.2f)
                verticalLineTo(16.5f)
                moveTo(13.8f, 10.2f)
                verticalLineTo(16.5f)
            }
        }
    }

    val TrashRestore: ImageVector by lazy {
        vector("TrashRestore") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4.5f, 6.5f)
                horizontalLineTo(19.5f)
                moveTo(9.2f, 6.5f)
                verticalLineTo(4.5f)
                horizontalLineTo(14.8f)
                verticalLineTo(6.5f)
                moveTo(6.5f, 6.5f)
                lineTo(7.4f, 18.5f)
                curveTo(7.5f, 19.5f, 8.3f, 20.2f, 9.3f, 20.2f)
                horizontalLineTo(14.7f)
                curveTo(15.7f, 20.2f, 16.5f, 19.5f, 16.6f, 18.5f)
                lineTo(17.5f, 6.5f)
                moveTo(12f, 16.5f)
                verticalLineTo(10.5f)
                moveTo(9.6f, 12.8f)
                lineTo(12f, 10.2f)
                lineTo(14.4f, 12.8f)
            }
        }
    }

    val Checklist: ImageVector by lazy {
        vector("Checklist") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4.2f, 7.8f)
                lineTo(6.0f, 9.5f)
                lineTo(9.2f, 6.0f)
                moveTo(12f, 8f)
                horizontalLineTo(20f)
                moveTo(4.5f, 16f)
                arcTo(2.2f, 2.2f, 0f, true, true, 8.9f, 16f)
                arcTo(2.2f, 2.2f, 0f, true, true, 4.5f, 16f)
                moveTo(12f, 16f)
                horizontalLineTo(20f)
            }
        }
    }

    val BulletList: ImageVector by lazy {
        vector("BulletList") {
            path(fill = SolidColor(Color.Black)) {
                listOf(6.5f, 12f, 17.5f).forEach { y ->
                    moveTo(4.1f, y)
                    arcTo(1.25f, 1.25f, 0f, true, true, 6.6f, y)
                    arcTo(1.25f, 1.25f, 0f, true, true, 4.1f, y)
                    close()
                }
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(10f, 6.5f)
                horizontalLineTo(20f)
                moveTo(10f, 12f)
                horizontalLineTo(20f)
                moveTo(10f, 17.5f)
                horizontalLineTo(20f)
            }
        }
    }
    val NumberedList: ImageVector by lazy {
        vector("NumberedList") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.45f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // "1"
                moveTo(4.2f, 5.4f)
                lineTo(5.6f, 4.5f)
                verticalLineTo(9.5f)
                moveTo(4.4f, 9.5f)
                horizontalLineTo(6.8f)
                // "2"
                moveTo(4.2f, 14.6f)
                curveTo(4.4f, 13.6f, 5.2f, 13.2f, 5.9f, 13.3f)
                curveTo(6.7f, 13.4f, 7.2f, 14f, 7f, 14.8f)
                curveTo(6.7f, 15.9f, 4.4f, 17.2f, 4.2f, 18.6f)
                horizontalLineTo(7.1f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(10.5f, 7f)
                horizontalLineTo(20f)
                moveTo(10.5f, 16f)
                horizontalLineTo(20f)
            }
        }
    }
    val Highlighter: ImageVector by lazy {
        vector("Highlighter") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Chisel-tip marker body, tilted 45 degrees.
                moveTo(14.6f, 4.2f)
                lineTo(19.8f, 9.4f)
                lineTo(12.4f, 16.8f)
                horizontalLineTo(8.6f)
                lineTo(7.2f, 15.4f)
                verticalLineTo(11.6f)
                close()
                // Tip and the stroke it leaves.
                moveTo(7.9f, 16.1f)
                lineTo(5.2f, 18.8f)
                horizontalLineTo(9.8f)
                moveTo(12.6f, 19.8f)
                horizontalLineTo(19.5f)
            }
        }
    }
    val FormatAa: ImageVector by lazy {
        vector("FormatAa") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3.5f, 18f)
                lineTo(8.2f, 5.5f)
                lineTo(12.9f, 18f)
                moveTo(5.2f, 14f)
                horizontalLineTo(11.2f)
                moveTo(19.8f, 12.2f)
                verticalLineTo(18f)
                moveTo(19.8f, 15f)
                arcTo(2.6f, 2.6f, 0f, true, true, 14.6f, 15f)
                arcTo(2.6f, 2.6f, 0f, true, true, 19.8f, 15f)
            }
        }
    }

    val Undo: ImageVector by lazy {
        vector("Undo") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8f, 6f)
                lineTo(4f, 10f)
                lineTo(8f, 14f)
                moveTo(4.5f, 10f)
                horizontalLineTo(14.5f)
                curveTo(17.8f, 10f, 20f, 12.2f, 20f, 15.2f)
                curveTo(20f, 17.8f, 18f, 19.5f, 15.2f, 19.5f)
                horizontalLineTo(11.5f)
            }
        }
    }

    val Redo: ImageVector by lazy {
        vector("Redo") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16f, 6f)
                lineTo(20f, 10f)
                lineTo(16f, 14f)
                moveTo(19.5f, 10f)
                horizontalLineTo(9.5f)
                curveTo(6.2f, 10f, 4f, 12.2f, 4f, 15.2f)
                curveTo(4f, 17.8f, 6f, 19.5f, 8.8f, 19.5f)
                horizontalLineTo(12.5f)
            }
        }
    }

    val Share: ImageVector by lazy {
        vector("Share") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 14.5f)
                verticalLineTo(3.5f)
                moveTo(8.2f, 7.2f)
                lineTo(12f, 3.5f)
                lineTo(15.8f, 7.2f)
                moveTo(8f, 9.5f)
                horizontalLineTo(6.2f)
                curveTo(4.8f, 9.5f, 3.8f, 10.5f, 3.8f, 11.9f)
                verticalLineTo(18.2f)
                curveTo(3.8f, 19.6f, 4.8f, 20.6f, 6.2f, 20.6f)
                horizontalLineTo(17.8f)
                curveTo(19.2f, 20.6f, 20.2f, 19.6f, 20.2f, 18.2f)
                verticalLineTo(11.9f)
                curveTo(20.2f, 10.5f, 19.2f, 9.5f, 17.8f, 9.5f)
                horizontalLineTo(16f)
            }
        }
    }

    val GridView: ImageVector by lazy {
        vector("GridView") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 4f)
                horizontalLineTo(10f)
                verticalLineTo(10f)
                horizontalLineTo(4f)
                close()
                moveTo(14f, 4f)
                horizontalLineTo(20f)
                verticalLineTo(10f)
                horizontalLineTo(14f)
                close()
                moveTo(4f, 14f)
                horizontalLineTo(10f)
                verticalLineTo(20f)
                horizontalLineTo(4f)
                close()
                moveTo(14f, 14f)
                horizontalLineTo(20f)
                verticalLineTo(20f)
                horizontalLineTo(14f)
                close()
            }
        }
    }

    val ListView: ImageVector by lazy {
        vector("ListView") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(4f, 7f)
                horizontalLineTo(5.5f)
                moveTo(9f, 7f)
                horizontalLineTo(20f)
                moveTo(4f, 12f)
                horizontalLineTo(5.5f)
                moveTo(9f, 12f)
                horizontalLineTo(20f)
                moveTo(4f, 17f)
                horizontalLineTo(5.5f)
                moveTo(9f, 17f)
                horizontalLineTo(20f)
            }
        }
    }

    val Checkmark: ImageVector by lazy {
        vector("Checkmark") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5.2f, 12.6f)
                lineTo(9.8f, 17.2f)
                lineTo(18.8f, 7.2f)
            }
        }
    }

    val Duplicate: ImageVector by lazy {
        vector("Duplicate") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8f, 8f)
                horizontalLineTo(18.5f)
                curveTo(19.5f, 8f, 20.2f, 8.7f, 20.2f, 9.7f)
                verticalLineTo(19.3f)
                curveTo(20.2f, 20.3f, 19.5f, 21f, 18.5f, 21f)
                horizontalLineTo(9.5f)
                curveTo(8.5f, 21f, 7.8f, 20.3f, 7.8f, 19.3f)
                close()
                moveTo(16f, 8f)
                verticalLineTo(5.2f)
                curveTo(16f, 4.2f, 15.3f, 3.5f, 14.3f, 3.5f)
                horizontalLineTo(5.3f)
                curveTo(4.3f, 3.5f, 3.6f, 4.2f, 3.6f, 5.2f)
                verticalLineTo(14.8f)
                curveTo(3.6f, 15.8f, 4.3f, 16.5f, 5.3f, 16.5f)
                horizontalLineTo(7.8f)
            }
        }
    }

    val SortArrows: ImageVector by lazy {
        vector("SortArrows") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8f, 5f)
                verticalLineTo(19f)
                moveTo(5f, 8f)
                lineTo(8f, 5f)
                lineTo(11f, 8f)
                moveTo(16f, 19f)
                verticalLineTo(5f)
                moveTo(13f, 16f)
                lineTo(16f, 19f)
                lineTo(19f, 16f)
            }
        }
    }

    val KeyboardHide: ImageVector by lazy {
        vector("KeyboardHide") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3.5f, 6.5f)
                horizontalLineTo(20.5f)
                verticalLineTo(14.5f)
                horizontalLineTo(3.5f)
                close()
                moveTo(7f, 10f)
                horizontalLineTo(8.2f)
                moveTo(11.4f, 10f)
                horizontalLineTo(12.6f)
                moveTo(15.8f, 10f)
                horizontalLineTo(17f)
                moveTo(9f, 17.5f)
                lineTo(12f, 20.5f)
                lineTo(15f, 17.5f)
            }
        }
    }

    val LockClosed: ImageVector by lazy {
        vector("LockClosed") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6.5f, 10.5f)
                horizontalLineTo(17.5f)
                curveTo(18.6f, 10.5f, 19.5f, 11.4f, 19.5f, 12.5f)
                verticalLineTo(18.8f)
                curveTo(19.5f, 19.9f, 18.6f, 20.8f, 17.5f, 20.8f)
                horizontalLineTo(6.5f)
                curveTo(5.4f, 20.8f, 4.5f, 19.9f, 4.5f, 18.8f)
                verticalLineTo(12.5f)
                curveTo(4.5f, 11.4f, 5.4f, 10.5f, 6.5f, 10.5f)
                close()
                moveTo(8.2f, 10.5f)
                verticalLineTo(7.4f)
                curveTo(8.2f, 5.1f, 9.9f, 3.5f, 12f, 3.5f)
                curveTo(14.1f, 3.5f, 15.8f, 5.1f, 15.8f, 7.4f)
                verticalLineTo(10.5f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 15.2f)
                arcTo(1.3f, 1.3f, 0f, true, true, 11.99f, 15.2f)
            }
        }
    }

    val LockOpen: ImageVector by lazy {
        vector("LockOpen") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6.5f, 10.5f)
                horizontalLineTo(17.5f)
                curveTo(18.6f, 10.5f, 19.5f, 11.4f, 19.5f, 12.5f)
                verticalLineTo(18.8f)
                curveTo(19.5f, 19.9f, 18.6f, 20.8f, 17.5f, 20.8f)
                horizontalLineTo(6.5f)
                curveTo(5.4f, 20.8f, 4.5f, 19.9f, 4.5f, 18.8f)
                verticalLineTo(12.5f)
                curveTo(4.5f, 11.4f, 5.4f, 10.5f, 6.5f, 10.5f)
                close()
                moveTo(8.2f, 10.5f)
                verticalLineTo(7.2f)
                curveTo(8.2f, 4.9f, 9.9f, 3.3f, 12f, 3.3f)
                curveTo(13.8f, 3.3f, 15.3f, 4.5f, 15.7f, 6.2f)
            }
        }
    }

    val FaceIdFingerprint: ImageVector by lazy {
        vector("FaceIdFingerprint") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 8.2f)
                verticalLineTo(5.8f)
                curveTo(4f, 4.8f, 4.8f, 4f, 5.8f, 4f)
                horizontalLineTo(8.2f)
                moveTo(15.8f, 4f)
                horizontalLineTo(18.2f)
                curveTo(19.2f, 4f, 20f, 4.8f, 20f, 5.8f)
                verticalLineTo(8.2f)
                moveTo(20f, 15.8f)
                verticalLineTo(18.2f)
                curveTo(20f, 19.2f, 19.2f, 20f, 18.2f, 20f)
                horizontalLineTo(15.8f)
                moveTo(8.2f, 20f)
                horizontalLineTo(5.8f)
                curveTo(4.8f, 20f, 4f, 19.2f, 4f, 18.2f)
                verticalLineTo(15.8f)
                moveTo(9f, 9f)
                verticalLineTo(10.5f)
                moveTo(15f, 9f)
                verticalLineTo(10.5f)
                moveTo(12f, 9f)
                verticalLineTo(12.6f)
                horizontalLineTo(11f)
                moveTo(8.8f, 15.2f)
                curveTo(9.8f, 16.4f, 14.2f, 16.4f, 15.2f, 15.2f)
            }
        }
    }

    val Backspace: ImageVector by lazy {
        vector("Backspace") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8.5f, 5.5f)
                horizontalLineTo(19f)
                curveTo(20.1f, 5.5f, 21f, 6.4f, 21f, 7.5f)
                verticalLineTo(16.5f)
                curveTo(21f, 17.6f, 20.1f, 18.5f, 19f, 18.5f)
                horizontalLineTo(8.5f)
                lineTo(3f, 12f)
                close()
                moveTo(12f, 9.5f)
                lineTo(16.5f, 14.5f)
                moveTo(16.5f, 9.5f)
                lineTo(12f, 14.5f)
            }
        }
    }

    val SmartFolder: ImageVector by lazy {
        vector("SmartFolder") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 7f)
                curveTo(3f, 5.6f, 4.1f, 4.5f, 5.5f, 4.5f)
                horizontalLineTo(9.2f)
                lineTo(11.3f, 6.8f)
                horizontalLineTo(18.5f)
                curveTo(19.9f, 6.8f, 21f, 7.9f, 21f, 9.3f)
                verticalLineTo(17.2f)
                curveTo(21f, 18.6f, 19.9f, 19.7f, 18.5f, 19.7f)
                horizontalLineTo(5.5f)
                curveTo(4.1f, 19.7f, 3f, 18.6f, 3f, 17.2f)
                close()
                moveTo(12f, 10.6f)
                arcTo(2.4f, 2.4f, 0f, true, true, 11.99f, 10.6f)
                moveTo(12f, 9.4f)
                verticalLineTo(10.1f)
                moveTo(12f, 15.9f)
                verticalLineTo(16.6f)
                moveTo(8.8f, 13f)
                horizontalLineTo(9.5f)
                moveTo(14.5f, 13f)
                horizontalLineTo(15.2f)
            }
        }
    }

    val Tag: ImageVector by lazy {
        vector("Tag") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(10f, 4.5f)
                lineTo(7.8f, 19.5f)
                moveTo(16.2f, 4.5f)
                lineTo(14f, 19.5f)
                moveTo(4.5f, 9.5f)
                horizontalLineTo(19.5f)
                moveTo(3.8f, 14.5f)
                horizontalLineTo(18.8f)
            }
        }
    }

    val Table: ImageVector by lazy {
        vector("Table") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5.2f, 4.5f)
                horizontalLineTo(18.8f)
                curveTo(19.7f, 4.5f, 20.5f, 5.3f, 20.5f, 6.2f)
                verticalLineTo(17.8f)
                curveTo(20.5f, 18.7f, 19.7f, 19.5f, 18.8f, 19.5f)
                horizontalLineTo(5.2f)
                curveTo(4.3f, 19.5f, 3.5f, 18.7f, 3.5f, 17.8f)
                verticalLineTo(6.2f)
                curveTo(3.5f, 5.3f, 4.3f, 4.5f, 5.2f, 4.5f)
                close()
                moveTo(3.5f, 9.5f)
                horizontalLineTo(20.5f)
                moveTo(3.5f, 14.5f)
                horizontalLineTo(20.5f)
                moveTo(12f, 4.5f)
                verticalLineTo(19.5f)
            }
        }
    }

    val Photo: ImageVector by lazy {
        vector("Photo") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5.2f, 5f)
                horizontalLineTo(18.8f)
                curveTo(19.7f, 5f, 20.5f, 5.8f, 20.5f, 6.7f)
                verticalLineTo(17.3f)
                curveTo(20.5f, 18.2f, 19.7f, 19f, 18.8f, 19f)
                horizontalLineTo(5.2f)
                curveTo(4.3f, 19f, 3.5f, 18.2f, 3.5f, 17.3f)
                verticalLineTo(6.7f)
                curveTo(3.5f, 5.8f, 4.3f, 5f, 5.2f, 5f)
                close()
                moveTo(4f, 16.5f)
                lineTo(9.2f, 11.4f)
                lineTo(13.2f, 15.2f)
                lineTo(16f, 12.6f)
                lineTo(20f, 16.5f)
                moveTo(9f, 8.8f)
                arcTo(1.1f, 1.1f, 0f, true, true, 8.99f, 8.8f)
            }
        }
    }

    val SketchPen: ImageVector by lazy {
        vector("SketchPen") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16.8f, 3.8f)
                lineTo(20.2f, 7.2f)
                lineTo(8.5f, 18.9f)
                lineTo(4f, 20f)
                lineTo(5.1f, 15.5f)
                close()
                moveTo(14.3f, 6.3f)
                lineTo(17.7f, 9.7f)
            }
        }
    }

    val Link: ImageVector by lazy {
        vector("Link") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(10.2f, 13.8f)
                lineTo(13.8f, 10.2f)
                moveTo(8.5f, 11.2f)
                lineTo(6.4f, 13.3f)
                curveTo(5.1f, 14.6f, 5.1f, 16.7f, 6.4f, 18f)
                curveTo(7.7f, 19.3f, 9.8f, 19.3f, 11.1f, 18f)
                lineTo(13.2f, 15.9f)
                moveTo(15.5f, 12.8f)
                lineTo(17.6f, 10.7f)
                curveTo(18.9f, 9.4f, 18.9f, 7.3f, 17.6f, 6f)
                curveTo(16.3f, 4.7f, 14.2f, 4.7f, 12.9f, 6f)
                lineTo(10.8f, 8.1f)
            }
        }
    }

    val ChevronUp: ImageVector by lazy {
        vector("ChevronUp") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6f, 15f)
                lineTo(12f, 9f)
                lineTo(18f, 15f)
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        vector("ChevronDown") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6f, 9f)
                lineTo(12f, 15f)
                lineTo(18f, 9f)
            }
        }
    }

    val Close: ImageVector by lazy {
        vector("Close") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6.5f, 6.5f)
                lineTo(17.5f, 17.5f)
                moveTo(17.5f, 6.5f)
                lineTo(6.5f, 17.5f)
            }
        }
    }

    val Mic: ImageVector by lazy {
        vector("Mic") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9f, 6f)
                curveTo(9f, 4.34f, 10.34f, 3f, 12f, 3f)
                curveTo(13.66f, 3f, 15f, 4.34f, 15f, 6f)
                lineTo(15f, 12f)
                curveTo(15f, 13.66f, 13.66f, 15f, 12f, 15f)
                curveTo(10.34f, 15f, 9f, 13.66f, 9f, 12f)
                close()
                moveTo(5.5f, 11.5f)
                curveTo(5.5f, 15.09f, 8.41f, 18f, 12f, 18f)
                curveTo(15.59f, 18f, 18.5f, 15.09f, 18.5f, 11.5f)
                moveTo(12f, 18f)
                lineTo(12f, 21f)
                moveTo(9f, 21f)
                lineTo(15f, 21f)
            }
        }
    }

    val Camera: ImageVector by lazy {
        vector("Camera") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 8f)
                lineTo(7.2f, 8f)
                lineTo(8.8f, 5.5f)
                lineTo(15.2f, 5.5f)
                lineTo(16.8f, 8f)
                lineTo(20f, 8f)
                curveTo(21.1f, 8f, 22f, 8.9f, 22f, 10f)
                lineTo(22f, 18f)
                curveTo(22f, 19.1f, 21.1f, 20f, 20f, 20f)
                lineTo(4f, 20f)
                curveTo(2.9f, 20f, 2f, 19.1f, 2f, 18f)
                lineTo(2f, 10f)
                curveTo(2f, 8.9f, 2.9f, 8f, 4f, 8f)
                close()
                moveTo(12f, 10.5f)
                curveTo(13.93f, 10.5f, 15.5f, 12.07f, 15.5f, 14f)
                curveTo(15.5f, 15.93f, 13.93f, 17.5f, 12f, 17.5f)
                curveTo(10.07f, 17.5f, 8.5f, 15.93f, 8.5f, 14f)
                curveTo(8.5f, 12.07f, 10.07f, 10.5f, 12f, 10.5f)
                close()
            }
        }
    }

    val Play: ImageVector by lazy {
        vector("Play") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7f, 5f)
                lineTo(19f, 12f)
                lineTo(7f, 19f)
                close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        vector("Pause") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.5f, 5f)
                lineTo(10.2f, 5f)
                lineTo(10.2f, 19f)
                lineTo(6.5f, 19f)
                close()
                moveTo(13.8f, 5f)
                lineTo(17.5f, 5f)
                lineTo(17.5f, 19f)
                lineTo(13.8f, 19f)
                close()
            }
        }
    }

    val Search: ImageVector
        get() = MagnifyingGlass

    private fun vector(
        name: String,
        builder: ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(builder).build()
}
