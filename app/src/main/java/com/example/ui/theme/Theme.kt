package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

@Composable
fun MyApplicationTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentPreset: AccentColorPreset = AccentColorPreset.EMERALD,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accentPreset.primaryDark,
            onPrimary = accentPreset.onPrimaryDark,
            primaryContainer = accentPreset.primaryContainerDark,
            onPrimaryContainer = accentPreset.onPrimaryContainerDark,
            secondary = CyanSecondaryDark,
            onSecondary = CyanOnSecondaryDark,
            secondaryContainer = CyanSecondaryContainerDark,
            onSecondaryContainer = CyanOnSecondaryContainerDark,
            tertiary = AmberTertiaryDark,
            onTertiary = AmberOnTertiaryDark,
            tertiaryContainer = AmberTertiaryContainerDark,
            onTertiaryContainer = AmberOnTertiaryContainerDark,
            background = BackgroundDark,
            onBackground = OnBackgroundDark,
            surface = SurfaceDark,
            onSurface = OnSurfaceDark,
            surfaceVariant = SurfaceVariantDark,
            onSurfaceVariant = OnSurfaceVariantDark,
            outline = OutlineDark
        )
    } else {
        lightColorScheme(
            primary = accentPreset.primaryLight,
            onPrimary = accentPreset.onPrimaryLight,
            primaryContainer = accentPreset.primaryContainerLight,
            onPrimaryContainer = accentPreset.onPrimaryContainerLight,
            secondary = CyanSecondaryLight,
            onSecondary = CyanOnSecondaryLight,
            secondaryContainer = CyanSecondaryContainerLight,
            onSecondaryContainer = CyanOnSecondaryContainerLight,
            tertiary = AmberTertiaryLight,
            onTertiary = AmberOnTertiaryLight,
            tertiaryContainer = AmberTertiaryContainerLight,
            onTertiaryContainer = AmberOnTertiaryContainerLight,
            background = BackgroundLight,
            onBackground = OnBackgroundLight,
            surface = SurfaceLight,
            onSurface = OnSurfaceLight,
            surfaceVariant = SurfaceVariantLight,
            onSurfaceVariant = OnSurfaceVariantLight,
            outline = OutlineLight
        )
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

