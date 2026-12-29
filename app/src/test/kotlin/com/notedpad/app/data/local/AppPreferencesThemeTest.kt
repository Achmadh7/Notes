package com.notedpad.app.data.local

import androidx.compose.ui.graphics.Color
import com.notedpad.app.ui.theme.UiUiColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppPreferencesThemeTest {

    @Test
    fun resolveDarkTheme_matchesEachMode() {
        assertTrue(AppThemeMode.SYSTEM.resolveDarkTheme(systemDark = true))
        assertFalse(AppThemeMode.SYSTEM.resolveDarkTheme(systemDark = false))

        assertFalse(AppThemeMode.LIGHT.resolveDarkTheme(systemDark = true))
        assertFalse(AppThemeMode.LIGHT.resolveDarkTheme(systemDark = false))

        assertTrue(AppThemeMode.DARK.resolveDarkTheme(systemDark = true))
        assertTrue(AppThemeMode.DARK.resolveDarkTheme(systemDark = false))
    }

    @Test
    fun darkPalette_usesBaseIosTokens() {
        val dark = UiUiColors.dark()
        assertTrue(dark.isDark)
        assertEquals(Color(0xFF000000), dark.groupedBackground)
        assertEquals(Color(0xFF000000), dark.editorPaper)
        assertEquals(Color(0xFF1C1C1E), dark.groupedCard)
        assertEquals(Color(0xFF2C2C2E), dark.groupedCardElevated)
    }

    @Test
    fun lightPalette_usesIosGroupedLightAndAccessiblePrimary() {
        val light = UiUiColors.light()
        assertFalse(light.isDark)
        assertEquals(Color(0xFFF2F2F7), light.groupedBackground)
        assertEquals(Color(0xFFFFFFFF), light.groupedCard)
        assertEquals(Color(0xFFFFFFFF), light.editorPaper)
        assertEquals(Color(0xFF8A6200), light.primary)
        assertEquals(Color(0xFFFFFFFF), light.onPrimary)
    }
}
