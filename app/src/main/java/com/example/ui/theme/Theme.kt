package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PerfectTravelColorScheme = lightColorScheme(
  primary = InkPrimary,
  onPrimary = CardSurface,
  primaryContainer = SoftChipBg,
  onPrimaryContainer = InkPrimary,
  secondary = InkSecondary,
  onSecondary = CardSurface,
  secondaryContainer = SoftChipBg,
  onSecondaryContainer = InkPrimary,
  tertiary = EmeraldAccent,
  onTertiary = CardSurface,
  background = CanvasBg,
  onBackground = InkPrimary,
  surface = CardSurface,
  onSurface = InkPrimary,
  surfaceVariant = SoftChipBg,
  onSurfaceVariant = InkSecondary,
  outline = HairlineDivider,
  error = ErrorRed,
  onError = CardSurface,
)

val PerfectTravelShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PerfectTravelTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = PerfectTravelColorScheme,
    typography = PerfectTravelTypography,
    shapes = PerfectTravelShapes,
    content = content,
  )
}
