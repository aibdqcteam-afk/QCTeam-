package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = CrispRedDark,
    secondary = SoftRoseDark,
    tertiary = AmberWarning,
    background = CharcoalBg,
    surface = CharcoalSurface,
    onPrimary = CharcoalBg,
    onSecondary = CharcoalBg,
    onTertiary = CharcoalBg,
    onBackground = CharcoalSurfaceElevated,
    onSurface = CharcoalSurfaceElevated
)

private val LightColorScheme = lightColorScheme(
    primary = CrimsonPrimary,
    secondary = CrimsonSecondary,
    tertiary = AmberWarning,
    background = MedicalBg,
    surface = MedicalSurface,
    onPrimary = MedicalSurface,
    onSecondary = MedicalSurface,
    onTertiary = MedicalSurface,
    onBackground = LifeRedSoft,
    onSurface = LifeRedSoft
)

@Composable
fun LifeDropTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// Keep MyApplicationTheme for backward compatibility if any preview references it
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set false to respect LifeDrop medical theme branding
    content: @Composable () -> Unit
) {
    LifeDropTheme(darkTheme = darkTheme, content = content)
}
