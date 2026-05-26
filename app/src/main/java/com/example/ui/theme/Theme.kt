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
  primary = PrimaryOrange,
  onPrimary = TextPrimary,
  secondary = CardBackgroundSecondary,
  onSecondary = TextPrimary,
  tertiary = BorderOrange,
  onTertiary = TextPrimary,
  background = DarkBackground,
  onBackground = TextPrimary,
  surface = CardBackground,
  onSurface = TextPrimary,
  outline = PrimaryOrange,
  error = ErrorRed,
  onError = TextPrimary
)

private val LightColorScheme = DarkColorScheme // Forced dark theme as required by user's design parameters

@Composable
fun MohCodeTheme(
  darkTheme: Boolean = true, // Force dark theme
  dynamicColor: Boolean = false, // Disable dynamic color to maintain consistent brand identity
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
