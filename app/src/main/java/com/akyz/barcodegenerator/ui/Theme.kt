package com.akyz.barcodegenerator.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val AkyzNavy = Color(0xFF0B1533)
val AkyzBlue = Color(0xFF1F5BEA)
val AkyzBackground = Color(0xFFF5F7FC)

private val colors = lightColorScheme(
    primary = AkyzBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE6FF),
    onPrimaryContainer = AkyzNavy,
    secondary = AkyzNavy,
    background = AkyzBackground,
    onBackground = AkyzNavy,
    surface = Color.White,
    onSurface = AkyzNavy,
    surfaceVariant = Color(0xFFE9EDF7),
    onSurfaceVariant = Color(0xFF4A5472),
    outline = Color(0xFF8A93AD),
)

/** Tema siempre claro: los códigos necesitan fondo blanco para escanearse. */
@Composable
fun AkyzTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, content = content)
}
