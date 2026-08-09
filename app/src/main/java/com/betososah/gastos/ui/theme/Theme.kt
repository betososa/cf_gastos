package com.betososah.gastos.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Green = Color(0xFF1E6F5C)
private val GreenDark = Color(0xFF14524A)
private val Amber = Color(0xFFE9C46A)

private val LightColors = lightColorScheme(
    primary = Green,
    secondary = GreenDark,
    tertiary = Amber
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF5FBFA6),
    secondary = Color(0xFF8FD3C3),
    tertiary = Amber
)

@Composable
fun GastosTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
