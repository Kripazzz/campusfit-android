package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CampusFitExtendedColors(
  val limeAccent: Color = CampusLime,
  val limePressed: Color = CampusLimePressed,
  val limeSoft: Color = CampusLimeSoft,
  val limeBorder: Color = CampusLimeBorder,
  val track: Color = CampusTrack,
  val cardBorder: Color = CampusBorder,
  val waterInk: Color = CampusWaterInk,
  val waterAccent: Color = CampusWaterAccent,
  val waterSoft: Color = CampusWaterSoft,
  val waterBorder: Color = CampusWaterBorder,
  val errorSoft: Color = CampusErrorSoft,
)

val LocalCampusFitColors = staticCompositionLocalOf { CampusFitExtendedColors() }

private val CampusFitLightColorScheme = lightColorScheme(
  primary = CampusDeepGreen,
  onPrimary = CampusOffWhite,
  primaryContainer = CampusLime,
  onPrimaryContainer = CampusDeepGreen,
  secondary = CampusDeepGreenSoft,
  onSecondary = CampusSurface,
  secondaryContainer = CampusLimeSoft,
  onSecondaryContainer = CampusDeepGreen,
  tertiary = CampusWaterAccent,
  onTertiary = CampusSurface,
  tertiaryContainer = CampusWaterSoft,
  onTertiaryContainer = CampusWaterInk,
  background = CampusOffWhite,
  onBackground = CampusDeepGreen,
  surface = CampusSurface,
  onSurface = CampusDeepGreen,
  surfaceVariant = CampusSurfaceSubtle,
  onSurfaceVariant = CampusSageText,
  outline = CampusBorder,
  outlineVariant = CampusTrack,
  error = CampusError,
  onError = CampusSurface,
  errorContainer = CampusErrorSoft,
  onErrorContainer = CampusError,
)

private val CampusFitShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

object CampusFitThemeDefaults {
  val extendedColors: CampusFitExtendedColors
    @Composable
    get() = LocalCampusFitColors.current
}

@Composable
fun CampusFitTheme(
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(LocalCampusFitColors provides CampusFitExtendedColors()) {
    MaterialTheme(
      colorScheme = CampusFitLightColorScheme,
      typography = CampusFitTypography,
      shapes = CampusFitShapes,
      content = content,
    )
  }
}
