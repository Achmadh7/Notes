package com.notedpad.app.ui.theme

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.notedpad.app.data.model.HighlightColor

@Immutable
data class NotesColors(
    val isDark: Boolean,
    val groupedBackground: Color,
    val groupedCard: Color,
    val groupedCardElevated: Color,
    val editorPaper: Color,
    val labelPrimary: Color,
    val labelSecondary: Color,
    val labelTertiary: Color,
    val separator: Color,
    val accentGold: Color,
    val destructiveRed: Color,
    val pinOrange: Color,
    val moveIndigo: Color,
    val highlightYellow: Color,
    val highlightPurple: Color,
    val highlightPink: Color,
    val highlightOrange: Color,
    val highlightMint: Color,
    val highlightBlue: Color,
    val galleryCardBorder: Color,
) {
    fun highlightBg(color: HighlightColor): Color = when (color) {
        HighlightColor.YELLOW -> highlightYellow
        HighlightColor.PURPLE -> highlightPurple
        HighlightColor.PINK -> highlightPink
        HighlightColor.ORANGE -> highlightOrange
        HighlightColor.MINT -> highlightMint
        HighlightColor.BLUE -> highlightBlue
    }

    fun highlightDot(color: HighlightColor): Color = when (color) {
        HighlightColor.YELLOW -> Color(0xFFFFD60A)
        HighlightColor.PURPLE -> Color(0xFFAF52DE)
        HighlightColor.PINK -> Color(0xFFFF2D55)
        HighlightColor.ORANGE -> Color(0xFFFF9500)
        HighlightColor.MINT -> Color(0xFF00C7BE)
        HighlightColor.BLUE -> Color(0xFF007AFF)
    }

    companion object {
        fun light() = NotesColors(
            isDark = false,
            groupedBackground = Color(0xFFF2F2F7),
            groupedCard = Color(0xFFFFFFFF),
            groupedCardElevated = Color(0xFFF9F9FB),
            editorPaper = Color(0xFFFFFFFF),
            labelPrimary = Color(0xFF000000),
            labelSecondary = Color(0x993C3C43),
            labelTertiary = Color(0x4D3C3C43),
            separator = Color(0x363C3C43),
            accentGold = Color(0xFFE0A500),
            destructiveRed = Color(0xFFFF3B30),
            pinOrange = Color(0xFFFF9500),
            moveIndigo = Color(0xFF5856D6),
            highlightYellow = Color(0x66FFE066),
            highlightPurple = Color(0x4DAF52DE),
            highlightPink = Color(0x4DFF2D55),
            highlightOrange = Color(0x52FF9500),
            highlightMint = Color(0x5200C7BE),
            highlightBlue = Color(0x4D007AFF),
            galleryCardBorder = Color(0x18000000),
        )

        fun dark() = NotesColors(
            isDark = true,
            groupedBackground = Color(0xFF000000),
            groupedCard = Color(0xFF1C1C1E),
            groupedCardElevated = Color(0xFF2C2C2E),
            editorPaper = Color(0xFF000000),
            labelPrimary = Color(0xFFFFFFFF),
            labelSecondary = Color(0x99EBEBF5),
            labelTertiary = Color(0x4DEBEBF5),
            separator = Color(0x52545458),
            accentGold = Color(0xFFFFD60A),
            destructiveRed = Color(0xFFFF453A),
            pinOrange = Color(0xFFFF9F0A),
            moveIndigo = Color(0xFF5E5CE6),
            highlightYellow = Color(0x55FFD60A),
            highlightPurple = Color(0x55BF5AF2),
            highlightPink = Color(0x55FF375F),
            highlightOrange = Color(0x55FF9F0A),
            highlightMint = Color(0x5563E6E2),
            highlightBlue = Color(0x550A84FF),
            galleryCardBorder = Color(0x26FFFFFF),
        )
    }
}

@Immutable
data class NotesTypography(
    val largeTitle: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 41.sp,
        letterSpacing = (-0.4).sp,
    ),
    val title1: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.2).sp,
    ),
    val title2: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    val headline: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.2).sp,
    ),
    val body: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp,
    ),
    val callout: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 21.sp,
    ),
    val subheadline: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = "tnum",
    ),
    val footnote: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = "tnum",
    ),
    val caption: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum",
    ),
    val monospaced: TextStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
)

val LocalNotesColors = staticCompositionLocalOf { NotesColors.light() }
val LocalNotesTypography = staticCompositionLocalOf { NotesTypography() }
val LocalNotesReducedMotion = staticCompositionLocalOf { false }

object NotesTheme {
    val colors: NotesColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNotesColors.current

    val typography: NotesTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalNotesTypography.current

    val reducedMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalNotesReducedMotion.current
}

@Composable
fun NotedpadTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    var reducedMotion by remember(context) {
        mutableStateOf(
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f,
        )
    }

    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reducedMotion = Settings.Global.getFloat(
                    resolver,
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f,
                ) == 0f
            }
        }
        val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        resolver.registerContentObserver(uri, false, observer)
        onDispose {
            resolver.unregisterContentObserver(observer)
        }
    }

    val colors = if (darkTheme) NotesColors.dark() else NotesColors.light()
    val typography = NotesTypography()

    CompositionLocalProvider(
        LocalNotesColors provides colors,
        LocalNotesTypography provides typography,
        LocalNotesReducedMotion provides reducedMotion,
        content = content,
    )
}
