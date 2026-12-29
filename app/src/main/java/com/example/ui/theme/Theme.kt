package com.example.ui.theme

import android.app.Activity
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

// Material Design 3 Shape Scale (Soft Rounded Aesthetic)
val OuterCornerRadius = 20.dp
val InnerCornerRadius = 14.dp
val OuterCornerShape = RoundedCornerShape(20.dp)
val InnerCornerShape = RoundedCornerShape(14.dp)
val FloatingDockShape = RoundedCornerShape(percent = 50)
val PlusButtonShape = RoundedCornerShape(percent = 50)

val AppShapes = Shapes(
  extraSmall = RoundedCornerShape(6.dp),
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(20.dp),
  extraLarge = RoundedCornerShape(28.dp)
)

private val AppDarkColorScheme = darkColorScheme(
  primary = M3DarkPrimary,
  onPrimary = M3DarkOnPrimary,
  primaryContainer = M3DarkPrimaryContainer,
  onPrimaryContainer = M3DarkOnPrimaryContainer,
  secondary = M3DarkSecondary,
  onSecondary = M3DarkOnSecondary,
  secondaryContainer = M3DarkSecondaryContainer,
  onSecondaryContainer = M3DarkOnSecondaryContainer,
  tertiary = M3DarkTertiary,
  onTertiary = M3DarkOnTertiary,
  tertiaryContainer = M3DarkTertiaryContainer,
  onTertiaryContainer = M3DarkOnTertiaryContainer,
  error = M3DarkError,
  onError = M3DarkOnError,
  errorContainer = M3DarkErrorContainer,
  onErrorContainer = M3DarkOnErrorContainer,
  background = M3DarkBackground,
  onBackground = M3DarkOnSurface,
  surface = M3DarkSurface,
  onSurface = M3DarkOnSurface,
  surfaceVariant = M3DarkSurfaceContainerHigh,
  onSurfaceVariant = M3DarkOnSurfaceVariant,
  surfaceTint = Color.Transparent,
  surfaceDim = M3DarkSurfaceDim,
  surfaceBright = M3DarkSurfaceBright,
  surfaceContainerLowest = M3DarkSurfaceContainerLowest,
  surfaceContainerLow = M3DarkSurfaceContainerLow,
  surfaceContainer = M3DarkSurfaceContainer,
  surfaceContainerHigh = M3DarkSurfaceContainerHigh,
  surfaceContainerHighest = M3DarkSurfaceContainerHighest,
  outline = M3DarkOutline,
  outlineVariant = M3DarkOutlineVariant,
  inverseSurface = M3LightSurface,
  inverseOnSurface = M3LightOnSurface,
  inversePrimary = M3LightPrimary,
  scrim = Color.Black
)

private val AppLightColorScheme = lightColorScheme(
  primary = M3LightPrimary,
  onPrimary = M3LightOnPrimary,
  primaryContainer = M3LightPrimaryContainer,
  onPrimaryContainer = M3LightOnPrimaryContainer,
  secondary = M3LightSecondary,
  onSecondary = M3LightOnSecondary,
  secondaryContainer = M3LightSecondaryContainer,
  onSecondaryContainer = M3LightOnSecondaryContainer,
  tertiary = M3LightTertiary,
  onTertiary = M3LightOnTertiary,
  tertiaryContainer = M3LightTertiaryContainer,
  onTertiaryContainer = M3LightOnTertiaryContainer,
  error = M3LightError,
  onError = M3LightOnError,
  errorContainer = M3LightErrorContainer,
  onErrorContainer = M3LightOnErrorContainer,
  background = M3LightBackground,
  onBackground = M3LightOnSurface,
  surface = M3LightSurface,
  onSurface = M3LightOnSurface,
  surfaceVariant = M3LightSurfaceContainerHigh,
  onSurfaceVariant = M3LightOnSurfaceVariant,
  surfaceTint = Color.Transparent,
  surfaceDim = M3LightSurfaceDim,
  surfaceBright = M3LightSurfaceBright,
  surfaceContainerLowest = M3LightSurfaceContainerLowest,
  surfaceContainerLow = M3LightSurfaceContainerLow,
  surfaceContainer = M3LightSurfaceContainer,
  surfaceContainerHigh = M3LightSurfaceContainerHigh,
  surfaceContainerHighest = M3LightSurfaceContainerHighest,
  outline = M3LightOutline,
  outlineVariant = M3LightOutlineVariant,
  inverseSurface = M3DarkSurfaceContainerHigh,
  inverseOnSurface = M3DarkOnSurface,
  inversePrimary = M3DarkPrimary,
  scrim = Color.Black
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val appColors = if (darkTheme) DarkColors else LightColors
  val colorScheme = if (darkTheme) AppDarkColorScheme else AppLightColorScheme

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      var ctx = view.context
      while (ctx is ContextWrapper) {
        if (ctx is Activity) break
        ctx = ctx.baseContext
      }
      val activity = ctx as? Activity
      activity?.window?.let { window ->
        val insetsController = WindowCompat.getInsetsController(window, view)
        insetsController.isAppearanceLightStatusBars = !darkTheme
        insetsController.isAppearanceLightNavigationBars = !darkTheme
      }
    }
  }

  CompositionLocalProvider(LocalAppColors provides appColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = AppShapes,
      content = content
    )
  }
}
