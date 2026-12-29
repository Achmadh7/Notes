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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import com.kyant.shapes.RoundedRectangularShape
import com.notedpad.app.data.model.HighlightColor

/** Continuous G2 rounded geometry compatible with `lens` SDF shaders. */
object UiUiShapes {
    val Pill: RoundedRectangularShape = Capsule()
    val Card: RoundedRectangularShape = RoundedRectangle(22.dp)
    val Control: RoundedRectangularShape = RoundedRectangle(14.dp)
    val Chip: RoundedRectangularShape = Capsule()
    val Toast: RoundedRectangularShape = RoundedRectangle(22.dp)
    val Sheet: RoundedRectangularShape = RoundedRectangle(26.dp)
    val Menu: RoundedRectangularShape = RoundedRectangle(26.dp)
    val Dialog: RoundedRectangularShape = RoundedRectangle(26.dp)
}

object UiUiMetrics {
    val RowSmall: Dp = 32.dp
    val RowMedium: Dp = 40.dp
    val RowLarge: Dp = 48.dp
    val SwitchWidth: Dp = 63.dp
    val SwitchHeight: Dp = 28.dp
    val SwitchKnobRestingWidth: Dp = 37.dp
    val SwitchKnobRestingHeight: Dp = 24.dp
    val SwitchKnobPressedWidth: Dp = 52.dp
    val SwitchKnobPressedHeight: Dp = 34.dp
}

/**
 * Semantic color table mapped from `ktiays/UiUi` (`Source/Colors/Internal/SystemColors.cpp`),
 * preserving Notedpad's gold primary accents (`#E0A500` light, `#FFD60A` dark).
 * Dark mode uses a lifted charcoal-graphite ramp instead of pure `#000000` so translucent
 * Liquid Glass surfaces remain legible and restful on the eyes.
 */
@Immutable
data class UiUiColors(
    val isDark: Boolean,
    val groupedBackground: Color,
    val groupedCard: Color,
    val groupedCardElevated: Color,
    val editorPaper: Color,
    val labelPrimary: Color,
    val labelSecondary: Color,
    val labelTertiary: Color,
    val separator: Color,
    val primary: Color,
    val onPrimary: Color,
    val accentGold: Color,
    val destructiveRed: Color,
    val successGreen: Color,
    val pinOrange: Color,
    val moveIndigo: Color,
    val mint: Color,
    val systemFill: Color,
    val secondaryFill: Color,
    val tertiaryFill: Color,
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
        HighlightColor.PURPLE -> Color(0xFFCB30E0)
        HighlightColor.PINK -> Color(0xFFFF2D55)
        HighlightColor.ORANGE -> Color(0xFFFF8D28)
        HighlightColor.MINT -> Color(0xFF00C8B3)
        HighlightColor.BLUE -> Color(0xFF0088FF)
    }

    companion object {
        fun light(): UiUiColors = UiUiColors(
            isDark = false,
            groupedBackground = Color(0xFFF2F2F7),
            groupedCard = Color(0xFFFFFFFF),
            groupedCardElevated = Color(0xFFF9F9FB),
            editorPaper = Color(0xFFFFFFFF),
            labelPrimary = Color(0xFF000000),
            labelSecondary = Color(0x993C3C43),
            labelTertiary = Color(0x4D3C3C43),
            separator = Color(0x4A3C3C43),
            primary = Color(0xFFE0A500),
            onPrimary = Color(0xFF000000),
            accentGold = Color(0xFFE0A500),
            destructiveRed = Color(0xFFFF383C),
            successGreen = Color(0xFF34C759),
            pinOrange = Color(0xFFFF8D28),
            moveIndigo = Color(0xFF6155F5),
            mint = Color(0xFF00C8B3),
            systemFill = Color(0x33787880),
            secondaryFill = Color(0x29787880),
            tertiaryFill = Color(0x1F767680),
            highlightYellow = Color(0x66FFE066),
            highlightPurple = Color(0x4DCB30E0),
            highlightPink = Color(0x4DFF2D55),
            highlightOrange = Color(0x52FF8D28),
            highlightMint = Color(0x5200C8B3),
            highlightBlue = Color(0x4D0088FF),
            galleryCardBorder = Color(0x18000000),
        )

        fun dark(): UiUiColors = UiUiColors(
            isDark = true,
            groupedBackground = Color(0xFF1A1C20),
            groupedCard = Color(0xFF25282F),
            groupedCardElevated = Color(0xFF30343D),
            editorPaper = Color(0xFF1C1E22),
            labelPrimary = Color(0xFFF5F5F7),
            labelSecondary = Color(0xADEBEBF5),
            labelTertiary = Color(0x66EBEBF5),
            separator = Color(0x73636874),
            primary = Color(0xFFFFD60A),
            onPrimary = Color(0xFF000000),
            accentGold = Color(0xFFFFD60A),
            destructiveRed = Color(0xFFFF7072),
            successGreen = Color(0xFF30D158),
            pinOrange = Color(0xFFFF9230),
            moveIndigo = Color(0xFF6D7CFF),
            mint = Color(0xFF00DAC3),
            systemFill = Color(0x528A8F99),
            secondaryFill = Color(0x428A8F99),
            tertiaryFill = Color(0x338A8F99),
            highlightYellow = Color(0x55FFD60A),
            highlightPurple = Color(0x55DB34F2),
            highlightPink = Color(0x55FF375F),
            highlightOrange = Color(0x55FF9230),
            highlightMint = Color(0x5500DAC3),
            highlightBlue = Color(0x550091FF),
            galleryCardBorder = Color(0x24FFFFFF),
        )
    }
}

@Immutable
data class UiUiTypography(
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

val LocalUiUiColors = staticCompositionLocalOf { UiUiColors.light() }
val LocalUiUiTypography = staticCompositionLocalOf { UiUiTypography() }
val LocalUiUiReducedMotion = staticCompositionLocalOf { false }

object UiUiTheme {
    val colors: UiUiColors
        @Composable
        @ReadOnlyComposable
        get() = LocalUiUiColors.current

    val typography: UiUiTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalUiUiTypography.current

    val reducedMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalUiUiReducedMotion.current
}

@Composable
fun NotedpadUiUiTheme(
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

    val colors = remember(darkTheme) {
        if (darkTheme) UiUiColors.dark() else UiUiColors.light()
    }
    val typography = remember { UiUiTypography() }

    CompositionLocalProvider(
        LocalUiUiColors provides colors,
        LocalUiUiTypography provides typography,
        LocalUiUiReducedMotion provides reducedMotion,
        content = content,
    )
}
