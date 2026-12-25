package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val DisplaySerifFamily = FontFamily(
  Font(R.font.cormorant_garamond, FontWeight.Normal),
  Font(R.font.cormorant_garamond, FontWeight.Medium),
  Font(R.font.cormorant_garamond, FontWeight.SemiBold),
  Font(R.font.cormorant_garamond, FontWeight.Bold),
)

val EthiopicSerifFamily = FontFamily(
  Font(R.font.noto_serif_ethiopic, FontWeight.Normal),
  Font(R.font.noto_serif_ethiopic, FontWeight.Medium),
  Font(R.font.noto_serif_ethiopic, FontWeight.SemiBold),
  Font(R.font.noto_serif_ethiopic, FontWeight.Bold),
)

val BodySansFamily = FontFamily(
  Font(R.font.plus_jakarta_sans, FontWeight.Normal),
  Font(R.font.plus_jakarta_sans, FontWeight.Medium),
  Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
  Font(R.font.plus_jakarta_sans, FontWeight.Bold),
)

val EthiopicSansFamily = FontFamily(
  Font(R.font.noto_sans_ethiopic, FontWeight.Normal),
  Font(R.font.noto_sans_ethiopic, FontWeight.Medium),
  Font(R.font.noto_sans_ethiopic, FontWeight.SemiBold),
  Font(R.font.noto_sans_ethiopic, FontWeight.Bold),
)

fun buildTypography(scale: Float = 1.0f): Typography {
  val s = scale.coerceIn(0.85f, 1.5f)
  return Typography(
    displaySmall = TextStyle(
      fontFamily = DisplaySerifFamily,
      fontWeight = FontWeight.Bold,
      fontSize = (32f * s).sp,
      lineHeight = (38f * s).sp,
      letterSpacing = (-0.25).sp,
    ),
    headlineMedium = TextStyle(
      fontFamily = DisplaySerifFamily,
      fontWeight = FontWeight.Bold,
      fontSize = (26f * s).sp,
      lineHeight = (32f * s).sp,
    ),
    headlineSmall = TextStyle(
      fontFamily = BodySansFamily,
      fontWeight = FontWeight.Bold,
      fontSize = (22f * s).sp,
      lineHeight = (28f * s).sp,
    ),
    titleLarge = TextStyle(
      fontFamily = BodySansFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = (19f * s).sp,
      lineHeight = (25f * s).sp,
    ),
    titleMedium = TextStyle(
      fontFamily = BodySansFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = (16f * s).sp,
      lineHeight = (22f * s).sp,
    ),
    titleSmall = TextStyle(
      fontFamily = BodySansFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = (14f * s).sp,
      lineHeight = (20f * s).sp,
    ),
    bodyLarge = TextStyle(
      fontFamily = BodySansFamily,
      fontWeight = FontWeight.Normal,
      fontSize = (16f * s).sp,
      lineHeight = (24f * s).sp,
    ),
    bodyMedium = TextStyle(
      fontFamily = BodySansFamily,
      fontWeight = FontWeight.Normal,
      fontSize = (14f * s).sp,
      lineHeight = (21f * s).sp,
    ),
    bodySmall = TextStyle(
      fontFamily = BodySansFamily,
      fontWeight = FontWeight.Normal,
      fontSize = (12.5f * s).sp,
      lineHeight = (18f * s).sp,
    ),
    labelLarge = TextStyle(
      fontFamily = BodySansFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = (14f * s).sp,
      lineHeight = (18f * s).sp,
    ),
    labelMedium = TextStyle(
      fontFamily = BodySansFamily,
      fontWeight = FontWeight.Medium,
      fontSize = (12f * s).sp,
      lineHeight = (16f * s).sp,
    ),
    labelSmall = TextStyle(
      fontFamily = BodySansFamily,
      fontWeight = FontWeight.Medium,
      fontSize = (11f * s).sp,
      lineHeight = (14f * s).sp,
    ),
  )
}

val Typography = buildTypography(1.0f)
