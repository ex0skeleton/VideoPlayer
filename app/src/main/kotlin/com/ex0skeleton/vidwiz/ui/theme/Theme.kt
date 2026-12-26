package com.ex0skeleton.vidwiz.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val VidWizDarkColorScheme = darkColorScheme(
  primary = PureWhite,
  onPrimary = ObsidianBlack,
  primaryContainer = CharcoalElevated,
  onPrimaryContainer = PureWhite,
  secondary = VidWizRed,
  onSecondary = PureWhite,
  secondaryContainer = CarbonSurface,
  onSecondaryContainer = SoftWhite,
  background = ObsidianBlack,
  onBackground = PureWhite,
  surface = CarbonSurface,
  onSurface = PureWhite,
  surfaceVariant = CharcoalElevated,
  onSurfaceVariant = CoolSilver,
  outline = GlassBorderBright,
  outlineVariant = GlassBorderSubtle,
)

@Composable
fun VidWizTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = VidWizDarkColorScheme,
    typography = Typography,
    content = content,
  )
}
