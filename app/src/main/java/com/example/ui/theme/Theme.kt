package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val AceDarkColorScheme = darkColorScheme(
  primary = DiamondCyan,
  onPrimary = ObsidianBg,
  primaryContainer = DiamondCyanDark,
  onPrimaryContainer = DiamondCyanLight,
  secondary = RoyalGold,
  onSecondary = ObsidianBg,
  secondaryContainer = RoyalGoldDark,
  onSecondaryContainer = RoyalGoldLight,
  tertiary = EmeraldAccent,
  onTertiary = ObsidianBg,
  tertiaryContainer = EmeraldDark,
  onTertiaryContainer = TextPrimary,
  background = ObsidianBg,
  onBackground = TextPrimary,
  surface = SlateSurface,
  onSurface = TextPrimary,
  surfaceVariant = SlateElevated,
  onSurfaceVariant = TextSecondary,
  outline = SlateOutline,
  error = RubyError,
  onError = ObsidianBg,
)

private val AceShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
)

@Composable
fun AceMdTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = AceDarkColorScheme,
    typography = AceTypography,
    shapes = AceShapes,
    content = content,
  )
}
