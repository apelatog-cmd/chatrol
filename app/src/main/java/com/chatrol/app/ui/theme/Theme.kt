package com.chatrol.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Fondo = Color(0xFF0A0A0C)
val Superficie = Color(0xFF16161A)
val Borde = Color(0xFF26262C)
val Texto = Color(0xFFF1F1F5)
val Apagado = Color(0xFF85858E)
val Acento = Color(0xFF8B93FF)

private val Esquema = darkColorScheme(
    background = Fondo,
    surface = Superficie,
    onBackground = Texto,
    onSurface = Texto,
    primary = Acento,
    onPrimary = Color(0xFF0A0A0C),
    outline = Borde,
    surfaceVariant = Superficie,
    onSurfaceVariant = Apagado
)

@Composable
fun ChatRolTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Esquema, content = content)
}
