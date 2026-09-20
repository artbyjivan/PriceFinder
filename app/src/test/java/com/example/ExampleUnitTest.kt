package com.example

import com.example.ui.theme.AccentColorPreset
import com.example.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun verify_theme_modes() {
        val modes = ThemeMode.entries
        assertEquals(3, modes.size)
        assertTrue(modes.contains(ThemeMode.SYSTEM))
        assertTrue(modes.contains(ThemeMode.LIGHT))
        assertTrue(modes.contains(ThemeMode.DARK))
    }

    @Test
    fun verify_accent_color_presets() {
        val accents = AccentColorPreset.entries
        assertEquals(6, accents.size)
        accents.forEach { preset ->
            assertNotNull(preset.id)
            assertNotNull(preset.displayName)
            assertNotNull(preset.primaryLight)
            assertNotNull(preset.primaryDark)
            assertNotNull(preset.previewColor)
        }
    }
}
