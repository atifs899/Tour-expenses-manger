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

private val DarkColorScheme =
  darkColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0x336366F1),
    onPrimaryContainer = TextWhite,
    secondary = PurpleSecondary,
    onSecondary = Color.White,
    tertiary = EmeraldCash,
    background = FrostedBackground,
    onBackground = TextWhite,
    surface = Color(0x1F1E293B),
    onSurface = TextWhite,
    surfaceVariant = Color(0x26FFFFFF),
    onSurfaceVariant = TextMuted,
    outline = Color(0x33FFFFFF),
    error = CrimsonExpense,
    onError = Color.White
  )

private val LightColorScheme = DarkColorScheme // Default to Frosted Glass aesthetic

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  // Disable dynamic color to maintain Frosted Glass design system
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  MaterialTheme(colorScheme = DarkColorScheme, typography = Typography, content = content)
}
