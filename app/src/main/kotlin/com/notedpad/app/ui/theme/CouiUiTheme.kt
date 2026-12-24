package com.notedpad.app.ui.theme

import android.content.Context
import android.database.ContentObserver
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.notedpad.app.data.local.AccentPreset
import com.notedpad.app.data.model.HighlightColor
import kotlin.math.min

/**
 * Continuous G2/superellipse squircle geometry matching COUI 17 `COUIRoundCorner`
 * (`|x|^weight + |y|^weight = r^weight`).
 */
@Immutable
data class CouiSquircleShape(
    val cornerRadius: Dp,
    val weight: Float = 2.5f,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return Outline.Rectangle(androidx.compose.ui.geometry.Rect.Zero)
        val rPx = with(density) { cornerRadius.toPx() }.coerceAtMost(min(w, h) * 0.5f)
        if (rPx <= 0.5f) {
            return Outline.Rectangle(androidx.compose.ui.geometry.Rect(0f, 0f, w, h))
        }
        // Higher smoothing weight extends the straight edge tangents further into the corner curve.
        val smoothness = when {
            weight >= 2.8f -> 1.24f
            weight >= 2.3f -> 1.16f
            else -> 1.0f
        }
        val extend = min(rPx * smoothness, min(w, h) * 0.5f)
        val handle = extend * 0.5522848f * (1f + (smoothness - 1f) * 0.45f)
        val innerHandle = (extend - handle).coerceAtLeast(0f)

        val path = Path().apply {
            moveTo(extend, 0f)
            lineTo(w - extend, 0f)
            cubicTo(w - innerHandle, 0f, w, innerHandle, w, extend)
            lineTo(w, h - extend)
            cubicTo(w, h - innerHandle, w - innerHandle, h, w - extend, h)
            lineTo(extend, h)
            cubicTo(innerHandle, h, 0f, h - innerHandle, 0f, h - extend)
            lineTo(0f, extend)
            cubicTo(0f, innerHandle, innerHandle, 0f, extend, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}

object CouiShapes {
    val Pill: Shape = CircleShape
    val Card: Shape = CouiSquircleShape(24.dp, weight = 2.5f)       // COUI Normal.XL
    val CardLarge: Shape = CouiSquircleShape(28.dp, weight = 3.0f)  // COUI Large.XL
    val Control: Shape = CouiSquircleShape(17.dp, weight = 3.0f)    // COUI Large.M
    val Chip: Shape = RoundedCornerShape(percent = 50)              // COUI Soft Capsule
    val Toast: Shape = CouiSquircleShape(24.dp, weight = 2.5f)
    val Sheet: Shape = CouiSquircleShape(28.dp, weight = 3.0f)
    val Menu: Shape = CouiSquircleShape(24.dp, weight = 2.5f)
    val Dialog: Shape = CouiSquircleShape(28.dp, weight = 3.0f)
}

object CouiRowHeights {
    val Small: Dp = 32.dp
    val Medium: Dp = 40.dp
    val Large: Dp = 48.dp
}

/** Unified ColorOS 17 (`suqi8/coui`) + `ktiays/UiUi` semantic palette. */
@Immutable
data class CouiColors(
    val isDark: Boolean,
    val background: Color,
    val groupedBackground: Color,
    val groupedCard: Color,
    val groupedCardElevated: Color,
    val surfaceTop: Color,
    val bar: Color,
    val editorPaper: Color,
    val labelPrimary: Color,
    val labelSecondary: Color,
    val labelTertiary: Color,
    val separator: Color,
    val divider: Color,
    val container4: Color,
    val container8: Color,
    val container12: Color,
    val secondaryButton: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryText: Color,
    val secondaryHalftone: Color,
    val destructiveRed: Color,
    val successGreen: Color,
    val pinOrange: Color,
    val moveViolet: Color,
    val mint: Color,
    val cyan: Color,
    val purple: Color,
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
        HighlightColor.YELLOW -> if (isDark) Color(0xFFE5A100) else Color(0xFFFFB200)
        HighlightColor.PURPLE -> if (isDark) Color(0xFFAC33FF) else Color(0xFFA723FF)
        HighlightColor.PINK -> if (isDark) Color(0xFFFF375F) else Color(0xFFFF2D55)
        HighlightColor.ORANGE -> pinOrange
        HighlightColor.MINT -> mint
        HighlightColor.BLUE -> primary
    }

    companion object {
        fun light(primaryColor: Color = Color(0xFF0080FF)): CouiColors = CouiColors(
            isDark = false,
            background = Color(0xFFF0F1F2),
            groupedBackground = Color(0xFFF0F1F2),
            groupedCard = Color(0xFFFFFFFF),
            groupedCardElevated = Color(0xFFFFFFFF),
            surfaceTop = Color(0xFFFFFFFF),
            bar = Color(0xFFFAFAFA),
            editorPaper = Color(0xFFFFFFFF),
            labelPrimary = Color(0xE6000000),
            labelSecondary = Color(0x8A000000),
            labelTertiary = Color(0x42000000),
            separator = Color(0x1F000000),
            divider = Color(0x1F000000),
            container4 = Color(0x0A000000),
            container8 = Color(0x14000000),
            container12 = Color(0x1F000000),
            secondaryButton = Color(0xFFEBEBEB),
            primary = primaryColor,
            onPrimary = Color.White,
            primaryText = primaryColor,
            secondaryHalftone = primaryColor.copy(alpha = 0.15f),
            destructiveRed = Color(0xFFEB3B2F),
            successGreen = Color(0xFF00BD13),
            pinOrange = Color(0xFFFF7700),
            moveViolet = Color(0xFF5A47FF),
            mint = Color(0xFF00CC88),
            cyan = Color(0xFF1DBACC),
            purple = Color(0xFFA723FF),
            highlightYellow = Color(0x52FFB200),
            highlightPurple = Color(0x40A723FF),
            highlightPink = Color(0x40FF2D55),
            highlightOrange = Color(0x48FF7700),
            highlightMint = Color(0x4800CC88),
            highlightBlue = primaryColor.copy(alpha = 0.24f),
            galleryCardBorder = Color(0x14000000),
        )

        fun dark(
            primaryColor: Color = Color(0xFF1A8CFF),
            primaryPopupText: Color = Color(0xFF5C9DFF),
        ): CouiColors = CouiColors(
            isDark = true,
            background = Color(0xFF000000),
            groupedBackground = Color(0xFF000000),
            groupedCard = Color(0xFF18191D),
            groupedCardElevated = Color(0xFF1E1E1E),
            surfaceTop = Color(0xFF333333),
            bar = Color(0xFF1E1E1E),
            editorPaper = Color(0xFF000000),
            labelPrimary = Color(0xE6FFFFFF),
            labelSecondary = Color(0x8AFFFFFF),
            labelTertiary = Color(0x4DFFFFFF),
            separator = Color(0x33FFFFFF),
            divider = Color(0x33FFFFFF),
            container4 = Color(0x1AFFFFFF),
            container8 = Color(0x1AFFFFFF),
            container12 = Color(0x33FFFFFF),
            secondaryButton = Color(0xFF353535),
            primary = primaryColor,
            onPrimary = Color.White,
            primaryText = primaryPopupText,
            secondaryHalftone = primaryColor.copy(alpha = 0.25f),
            destructiveRed = Color(0xFFEB493D),
            successGreen = Color(0xFF24B232),
            pinOrange = Color(0xFFF08222),
            moveViolet = Color(0xFF7161FF),
            mint = Color(0xFF1AB883),
            cyan = Color(0xFF25A9B8),
            purple = Color(0xFFAC33FF),
            highlightYellow = Color(0x4AE5A100),
            highlightPurple = Color(0x4AAC33FF),
            highlightPink = Color(0x4AFF375F),
            highlightOrange = Color(0x4AF08222),
            highlightMint = Color(0x4A1AB883),
            highlightBlue = primaryColor.copy(alpha = 0.28f),
            galleryCardBorder = Color(0x1FFFFFFF),
        )

        fun forPreset(context: Context, isDark: Boolean, preset: AccentPreset): CouiColors {
            return when (preset) {
                AccentPreset.BLUE -> if (isDark) dark() else light()
                AccentPreset.VIOLET -> if (isDark) {
                    dark(Color(0xFF7161FF), Color(0xFF8D80FF))
                } else {
                    light(Color(0xFF5A47FF))
                }
                AccentPreset.MINT -> if (isDark) {
                    dark(Color(0xFF1AB883), Color(0xFF39D19E))
                } else {
                    light(Color(0xFF00CC88))
                }
                AccentPreset.MONET -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        val resId = if (isDark) {
                            android.R.color.system_accent1_300
                        } else {
                            android.R.color.system_accent1_600
                        }
                        val resolved = runCatching { Color(ContextCompat.getColor(context, resId)) }
                            .getOrNull()
                        if (resolved != null) {
                            return if (isDark) dark(resolved, resolved) else light(resolved)
                        }
                    }
                    if (isDark) dark() else light()
                }
            }
        }
    }
}

private const val COUI_FONT_METRICS_HEIGHT = 1.1719f

private val couiLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Proportional,
    trim = LineHeightStyle.Trim.None,
)

private fun couiStep(
    fontSize: Float,
    multiplier: Float,
    weight: FontWeight = FontWeight.Normal,
    letterSpacing: Float = 0f,
    fontFeatureSettings: String? = null,
): TextStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = weight,
    fontSize = fontSize.sp,
    lineHeight = (multiplier * COUI_FONT_METRICS_HEIGHT).em,
    letterSpacing = letterSpacing.sp,
    lineHeightStyle = couiLineHeightStyle,
    fontFeatureSettings = fontFeatureSettings,
)

/** Typography matching COUI 17 `TextStyles.kt`. */
@Immutable
data class CouiTypography(
    val displayS: TextStyle = couiStep(32f, 1.2322f, FontWeight.SemiBold, letterSpacing = -0.35f),
    val displayXS: TextStyle = couiStep(24f, 1.2f, FontWeight.SemiBold, letterSpacing = -0.2f),
    val headlineL: TextStyle = couiStep(28f, 1.2245f, FontWeight.Medium, letterSpacing = -0.25f),
    val headlineM: TextStyle = couiStep(20f, 1.1831f, FontWeight.Medium),
    val headlineS: TextStyle = couiStep(18f, 1.1429f, FontWeight(550)),
    val headlineXS: TextStyle = couiStep(16f, 1.158f, FontWeight.Medium),
    val bodyXL: TextStyle = couiStep(16f, 1.158f),
    val bodyL: TextStyle = couiStep(15f, 1.1321f),
    val bodyM: TextStyle = couiStep(14f, 1.2245f, fontFeatureSettings = "tnum"),
    val bodyS: TextStyle = couiStep(13f, 1.1739f, fontFeatureSettings = "tnum"),
    val bodyXS: TextStyle = couiStep(12f, 1.143f, fontFeatureSettings = "tnum"),
    val buttonM: TextStyle = couiStep(14f, 1.2245f, FontWeight.Medium),
    val tag: TextStyle = couiStep(10f, 1.2f, FontWeight.Medium, fontFeatureSettings = "tnum"),
    val monospaced: TextStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
        fontSize = 14.5.sp,
        lineHeight = 21.sp,
    ),
) {
    val largeTitle: TextStyle get() = displayS
    val title1: TextStyle get() = headlineL
    val title2: TextStyle get() = displayXS
    val headline: TextStyle get() = headlineXS
    val body: TextStyle get() = bodyXL
    val callout: TextStyle get() = bodyL
    val subheadline: TextStyle get() = bodyM
    val footnote: TextStyle get() = bodyS
    val caption: TextStyle get() = bodyXS
}

val LocalCouiColors = staticCompositionLocalOf { CouiColors.light() }
val LocalCouiTypography = staticCompositionLocalOf { CouiTypography() }
val LocalReducedMotion = staticCompositionLocalOf { false }

object AppTheme {
    val colors: CouiColors
        @Composable
        @ReadOnlyComposable
        get() = LocalCouiColors.current

    val typography: CouiTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalCouiTypography.current

    val reducedMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalReducedMotion.current
}

@Composable
fun CouiUiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentPreset: AccentPreset = AccentPreset.BLUE,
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

    val colors = remember(context, darkTheme, accentPreset) {
        CouiColors.forPreset(context, darkTheme, accentPreset)
    }
    val typography = remember { CouiTypography() }

    CompositionLocalProvider(
        LocalCouiColors provides colors,
        LocalCouiTypography provides typography,
        LocalReducedMotion provides reducedMotion,
        content = content,
    )
}
