package org.pontedesinais.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/**
 * One light theme. The app runs on facility tablets in daylight, and the fixed answer
 * colours must look the same every time, so we do not offer a dark variant that could
 * change how green/red/gray read.
 */
private val LightColors = lightColorScheme(
    primary = BrandTeal,
    onPrimary = OnAnswer,
    secondary = BrandSand,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Paper,
    onSurfaceVariant = InkSoft
)

@Composable
fun PonteDeSinaisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        content = content
    )
}
