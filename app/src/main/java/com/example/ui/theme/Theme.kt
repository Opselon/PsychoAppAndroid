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
    primary = CoralDark,
    onPrimary = CosmicDarkBg,
    secondary = TealDark,
    onSecondary = CosmicDarkBg,
    tertiary = SageDark,
    onTertiary = CosmicDarkBg,
    background = CosmicDarkBg,
    onBackground = LightText,
    surface = CosmicDarkCard,
    onSurface = LightText,
    surfaceVariant = Color(0xFF37474F),
    onSurfaceVariant = LightText
  )

private val LightColorScheme =
  lightColorScheme(
    primary = CoralPrimary,
    onPrimary = Color.White,
    secondary = SoftTeal,
    onSecondary = Color.White,
    tertiary = SageGreen,
    onTertiary = Color.White,
    background = CreamBackground,
    onBackground = DarkText,
    surface = CardBackground,
    onSurface = DarkText,
    surfaceVariant = Color(0xFFF7ECE1),
    onSurfaceVariant = DarkText
  )


@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
