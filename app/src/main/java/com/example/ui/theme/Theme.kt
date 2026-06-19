package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = GreenGramTertiary,
    secondary = GreenGramSecondary,
    tertiary = GreenGramPrimary,
    background = GreenGramDarkBg,
    surface = Color(0xFF1E221B),
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFFE2E4DE),
    onSurface = Color(0xFFE2E4DE)
)

private val LightColorScheme = lightColorScheme(
    primary = GreenGramPrimary,
    secondary = GreenGramSecondary,
    tertiary = GreenGramTertiary,
    background = GreenGramLightBg,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = Color(0xFF191C17),
    onSurface = Color(0xFF191C17)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
