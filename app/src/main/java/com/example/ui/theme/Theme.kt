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

private val DarkColorScheme =
  darkColorScheme(
    primary = YellowPrimary,
    onPrimary = TextOnYellow,
    secondary = YellowPrimary,
    onSecondary = TextOnYellow,
    background = DarkBackground,
    onBackground = TextOnDark,
    surface = SurfaceDark,
    onSurface = TextOnDark
)

private val LightColorScheme =
  lightColorScheme(
    primary = YellowPrimary,
    onPrimary = TextOnYellow,
    secondary = YellowPrimary,
    onSecondary = TextOnYellow,
    background = LightYellow,
    onBackground = TextOnYellow,
    surface = androidx.compose.ui.graphics.Color.White,
    onSurface = TextOnYellow,
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disabling dynamic colors to enforce the black & yellow brand
  dynamicColor: Boolean = false,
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
