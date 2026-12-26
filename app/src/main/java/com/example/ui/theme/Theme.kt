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
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = CyberCyan,
    onPrimary = CyberBlack,
    secondary = CyberBlue,
    onSecondary = CyberLightCyan,
    tertiary = NeonAmber,
    onTertiary = CyberBlack,
    background = CyberBlack,
    onBackground = CyberLightCyan,
    surface = CyberDark,
    onSurface = Color.White,
    surfaceVariant = CyberGray,
    onSurfaceVariant = CyberLightCyan,
    error = NeonRed,
    onError = Color.White
  )

private val LightColorScheme = DarkColorScheme // Always force futuristic dark mode for GT-AI signature branding

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force dark theme for electric car OS feeling
  dynamicColor: Boolean = false, // Disable dynamic colors so our neon cyan accent brand is preserved
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
