package com.example.ui.theme

import android.content.Context
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode(val title: String, val subtitle: String) {
    SYSTEM("System Default", "Follows your device system display setting"),
    LIGHT("Light Mode", "Crisp, bright high-contrast visual style"),
    DARK("Dark Mode", "Dimmed, eye-friendly palette for low-light")
}

enum class AccentColorPreset(
    val id: String,
    val displayName: String,
    val primaryLight: Color,
    val onPrimaryLight: Color,
    val primaryContainerLight: Color,
    val onPrimaryContainerLight: Color,
    val primaryDark: Color,
    val onPrimaryDark: Color,
    val primaryContainerDark: Color,
    val onPrimaryContainerDark: Color,
    val previewColor: Color
) {
    EMERALD(
        id = "emerald",
        displayName = "Emerald Teal",
        primaryLight = Color(0xFF0F766E),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainerLight = Color(0xFFCCFBF1),
        onPrimaryContainerLight = Color(0xFF115E59),
        primaryDark = Color(0xFF2DD4BF),
        onPrimaryDark = Color(0xFF042F2E),
        primaryContainerDark = Color(0xFF115E59),
        onPrimaryContainerDark = Color(0xFFCCFBF1),
        previewColor = Color(0xFF0F766E)
    ),
    INDIGO(
        id = "indigo",
        displayName = "Electric Indigo",
        primaryLight = Color(0xFF4338CA),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainerLight = Color(0xFFE0E7FF),
        onPrimaryContainerLight = Color(0xFF312E81),
        primaryDark = Color(0xFF818CF8),
        onPrimaryDark = Color(0xFF1E1B4B),
        primaryContainerDark = Color(0xFF312E81),
        onPrimaryContainerDark = Color(0xFFE0E7FF),
        previewColor = Color(0xFF4F46E5)
    ),
    OCEAN(
        id = "ocean",
        displayName = "Ocean Blue",
        primaryLight = Color(0xFF0284C7),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainerLight = Color(0xFFE0F2FE),
        onPrimaryContainerLight = Color(0xFF0369A1),
        primaryDark = Color(0xFF38BDF8),
        onPrimaryDark = Color(0xFF082F49),
        primaryContainerDark = Color(0xFF0369A1),
        onPrimaryContainerDark = Color(0xFFE0F2FE),
        previewColor = Color(0xFF0284C7)
    ),
    VIOLET(
        id = "violet",
        displayName = "Royal Violet",
        primaryLight = Color(0xFF7C3AED),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainerLight = Color(0xFFEDE9FE),
        onPrimaryContainerLight = Color(0xFF4C1D95),
        primaryDark = Color(0xFFA78BFA),
        onPrimaryDark = Color(0xFF2E1065),
        primaryContainerDark = Color(0xFF4C1D95),
        onPrimaryContainerDark = Color(0xFFEDE9FE),
        previewColor = Color(0xFF7C3AED)
    ),
    ROSE(
        id = "rose",
        displayName = "Crimson Rose",
        primaryLight = Color(0xFFE11D48),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainerLight = Color(0xFFFFE4E6),
        onPrimaryContainerLight = Color(0xFF881337),
        primaryDark = Color(0xFFFB7185),
        onPrimaryDark = Color(0xFF4C0519),
        primaryContainerDark = Color(0xFF881337),
        onPrimaryContainerDark = Color(0xFFFFE4E6),
        previewColor = Color(0xFFE11D48)
    ),
    AMBER(
        id = "amber",
        displayName = "Sunset Amber",
        primaryLight = Color(0xFFD97706),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainerLight = Color(0xFFFEF3C7),
        onPrimaryContainerLight = Color(0xFF78350F),
        primaryDark = Color(0xFFFBBF24),
        onPrimaryDark = Color(0xFF451A03),
        primaryContainerDark = Color(0xFF78350F),
        onPrimaryContainerDark = Color(0xFFFEF3C7),
        previewColor = Color(0xFFD97706)
    )
}

class ThemePreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences("app_theme_preferences", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(loadThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _accentColor = MutableStateFlow(loadAccentPreset())
    val accentColor: StateFlow<AccentColorPreset> = _accentColor.asStateFlow()

    private fun loadThemeMode(): ThemeMode {
        val saved = prefs.getString("key_theme_mode", ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
        return try {
            ThemeMode.valueOf(saved)
        } catch (_: Exception) {
            ThemeMode.SYSTEM
        }
    }

    private fun loadAccentPreset(): AccentColorPreset {
        val saved = prefs.getString("key_accent_color", AccentColorPreset.EMERALD.name) ?: AccentColorPreset.EMERALD.name
        return try {
            AccentColorPreset.valueOf(saved)
        } catch (_: Exception) {
            AccentColorPreset.EMERALD
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString("key_theme_mode", mode.name).apply()
    }

    fun setAccentColor(accent: AccentColorPreset) {
        _accentColor.value = accent
        prefs.edit().putString("key_accent_color", accent.name).apply()
    }
}
