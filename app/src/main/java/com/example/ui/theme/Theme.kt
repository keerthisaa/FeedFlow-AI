package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimaryAccent,
    secondary = DarkSecondaryAccent,
    tertiary = DarkSuccess,
    background = DarkBackground,
    surface = DarkCards,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = DarkPrimaryText,
    onSurface = DarkPrimaryText,
    primaryContainer = DarkCards,
    secondaryContainer = DarkBorders
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimaryAccent,
    secondary = LightSecondaryAccent,
    tertiary = LightSuccess,
    background = LightBackground,
    surface = LightCards,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = LightPrimaryText,
    onSurface = LightPrimaryText,
    primaryContainer = LightCards,
    secondaryContainer = LightBorders
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Soft Light Theme is the default experience
    dynamicColor: Boolean = false, // Use our professional custom theme tokens exclusively
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
