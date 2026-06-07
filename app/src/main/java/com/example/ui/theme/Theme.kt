package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = SlateAccent, // D0BCFF (Sleek light lavender)
    secondary = SlateIndigo, // 381E72 (Sleek deep purple)
    tertiary = SlateTextSecondary, // CCC2DC (Sleek slate-violet)
    background = SlateBackground, // 1C1B1F
    surface = SlateSurface, // 26252A
    onPrimary = SlateIndigo, // Dark on light lavender
    onSecondary = SlateTextPrimary,
    onTertiary = SlateBackground,
    onBackground = SlateTextPrimary,
    onSurface = SlateTextPrimary
)

private val LightColorScheme = lightColorScheme(
    primary = LightAccent,
    secondary = SlateIndigo,
    tertiary = SlateGreen,
    background = LightBackground,
    surface = LightSurface,
    onPrimary = LightSurface,
    onSecondary = LightTextPrimary,
    onTertiary = LightTextPrimary,
    onBackground = LightTextPrimary,
    onSurface = LightTextPrimary
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep it premium and custom, allow disabling dynamic color to preserve Slate identity
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
