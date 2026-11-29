package com.coswipe.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Paleta de colores oscura de CoSwipe, con tonos morados como color principal. */
private val Dark = darkColorScheme(
    primary = Color(0xFFC1A5FF), onPrimary = Color(0xFF28114D),
    primaryContainer = Color(0xFF4C268A), onPrimaryContainer = Color(0xFFF1E7FF),
    secondary = Color(0xFFBAA8EE), secondaryContainer = Color(0xFF302546),
    onSecondaryContainer = Color(0xFFF0E6FF),
    background = Color(0xFF0D0E12), surface = Color(0xFF0D0E12), surfaceVariant = Color(0xFF292630),
    onBackground = Color(0xFFF7F7FA), onSurface = Color(0xFFF7F7FA), onSurfaceVariant = Color(0xFFD2CEDB),
    error = Color(0xFFFFB4AB), outline = Color(0xFF827B90))

/**
 * Tema visual de la app. Aplica la paleta oscura [Dark] de Material 3 a todo su contenido.
 *
 * @param content Contenido al que se aplica el tema (normalmente, toda la app).
 */
@Composable fun CoSwipeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Dark, content = content)
}
