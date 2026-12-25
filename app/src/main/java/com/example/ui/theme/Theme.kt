package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = SanctuaryTeal,
  onPrimary = Color.White,
  primaryContainer = SanctuaryTealContainer,
  onPrimaryContainer = OnSanctuaryTealContainer,
  secondary = SacredGold,
  onSecondary = Color.White,
  secondaryContainer = SacredGoldContainer,
  onSecondaryContainer = OnSacredGoldContainer,
  tertiary = HighlandClay,
  onTertiary = Color.White,
  tertiaryContainer = HighlandClayContainer,
  onTertiaryContainer = OnHighlandClayContainer,
  background = ParchmentBg,
  onBackground = EspressoText,
  surface = AlabasterCard,
  onSurface = EspressoText,
  surfaceVariant = LinenSurfaceVariant,
  onSurfaceVariant = WarmStoneText,
  outline = ParchmentOutline,
  outlineVariant = ParchmentOutlineVariant,
)

private val DarkColorScheme = darkColorScheme(
  primary = LuminousSage,
  onPrimary = Color(0xFF07231D),
  primaryContainer = DeepSageContainer,
  onPrimaryContainer = OnDeepSageContainer,
  secondary = CandleGold,
  onSecondary = Color(0xFF2B1C04),
  secondaryContainer = DarkGoldContainer,
  onSecondaryContainer = OnDarkGoldContainer,
  tertiary = EmberClay,
  onTertiary = Color(0xFF3A130B),
  tertiaryContainer = DarkClayContainer,
  onTertiaryContainer = OnDarkClayContainer,
  background = ObsidianBg,
  onBackground = SoftCreamText,
  surface = CharcoalSurface,
  onSurface = SoftCreamText,
  surfaceVariant = SlateCardVariant,
  onSurfaceVariant = MutedStoneText,
  outline = ObsidianOutline,
  outlineVariant = ObsidianOutlineVariant,
)

val AppShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

val LocalTextScale = staticCompositionLocalOf { 1.0f }

@Composable
fun DailyBibleTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  textScale: Float = 1.0f,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val typography = buildTypography(textScale)

  CompositionLocalProvider(LocalTextScale provides textScale) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typography,
      shapes = AppShapes,
      content = content,
    )
  }
}
