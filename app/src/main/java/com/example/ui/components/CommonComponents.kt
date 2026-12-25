package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyQuote
import com.example.data.LanguageMode
import com.example.ui.theme.EthiopicSansFamily
import com.example.ui.theme.EthiopicSerifFamily
import com.example.ui.theme.LocalTextScale

@Composable
fun CategoryBadge(
  labelTigrinya: String,
  labelEnglish: String,
  accentColor: Color,
  languageMode: LanguageMode,
  modifier: Modifier = Modifier,
) {
  val text = when (languageMode) {
    LanguageMode.BILINGUAL -> "$labelTigrinya · $labelEnglish"
    LanguageMode.TIGRINYA -> labelTigrinya
    LanguageMode.ENGLISH -> labelEnglish
  }
  Surface(
    color = accentColor.copy(alpha = 0.14f),
    shape = RoundedCornerShape(999.dp),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.30f)),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier = Modifier
          .size(7.dp)
          .clip(CircleShape)
          .background(accentColor),
      )
      Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(
          fontFamily = if (languageMode == LanguageMode.ENGLISH) {
            MaterialTheme.typography.labelMedium.fontFamily
          } else {
            EthiopicSansFamily
          },
          fontWeight = FontWeight.SemiBold,
        ),
        color = accentColor,
      )
    }
  }
}

@Composable
fun BilingualSectionHeader(
  tigrinyaTitle: String,
  englishTitle: String,
  languageMode: LanguageMode,
  modifier: Modifier = Modifier,
  trailing: (@Composable () -> Unit)? = null,
) {
  val scale = LocalTextScale.current
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      if (languageMode != LanguageMode.ENGLISH) {
        Text(
          text = tigrinyaTitle,
          style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = EthiopicSerifFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (16f * scale).sp,
          ),
          color = MaterialTheme.colorScheme.onBackground,
        )
      }
      if (languageMode != LanguageMode.TIGRINYA) {
        Text(
          text = englishTitle,
          style = if (languageMode == LanguageMode.BILINGUAL) {
            MaterialTheme.typography.labelMedium
          } else {
            MaterialTheme.typography.titleMedium
          },
          color = if (languageMode == LanguageMode.BILINGUAL) {
            MaterialTheme.colorScheme.onSurfaceVariant
          } else {
            MaterialTheme.colorScheme.onBackground
          },
        )
      }
    }
    if (trailing != null) {
      trailing()
    }
  }
}

@Composable
fun DailyQuoteCard(
  quote: DailyQuote,
  languageMode: LanguageMode,
  modifier: Modifier = Modifier,
) {
  val scale = LocalTextScale.current
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = when (languageMode) {
            LanguageMode.BILINGUAL -> "ዕለታዊ ቃል · Daily Reflection"
            LanguageMode.TIGRINYA -> "ዕለታዊ ቃል"
            LanguageMode.ENGLISH -> "Daily Reflection"
          },
          style = MaterialTheme.typography.labelMedium.copy(
            fontFamily = EthiopicSansFamily,
            fontWeight = FontWeight.SemiBold,
          ),
          color = MaterialTheme.colorScheme.secondary,
        )
      }
      Spacer(Modifier.height(10.dp))
      if (languageMode != LanguageMode.ENGLISH) {
        Text(
          text = quote.tigrinyaText,
          style = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = EthiopicSerifFamily,
            fontSize = (15.5f * scale).sp,
            lineHeight = (24f * scale).sp,
          ),
          color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        if (languageMode == LanguageMode.BILINGUAL) {
          Spacer(Modifier.height(8.dp))
        }
      }
      if (languageMode != LanguageMode.TIGRINYA) {
        Text(
          text = quote.englishText,
          style = MaterialTheme.typography.bodyMedium.copy(
            fontStyle = FontStyle.Italic,
            lineHeight = (22f * scale).sp,
          ),
          color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f),
        )
      }
      Spacer(Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        Text(
          text = when (languageMode) {
            LanguageMode.BILINGUAL -> "${quote.referenceTigrinya} · ${quote.referenceEnglish}"
            LanguageMode.TIGRINYA -> quote.referenceTigrinya
            LanguageMode.ENGLISH -> quote.referenceEnglish
          },
          style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = EthiopicSansFamily,
            fontWeight = FontWeight.SemiBold,
          ),
          color = MaterialTheme.colorScheme.secondary,
        )
      }
    }
  }
}

@Composable
fun EthiopicBodyText(
  text: String,
  modifier: Modifier = Modifier,
  color: Color = MaterialTheme.colorScheme.onSurface,
  fontSize: TextUnit = TextUnit.Unspecified,
  fontWeight: FontWeight = FontWeight.Normal,
  serif: Boolean = false,
) {
  val scale = LocalTextScale.current
  val baseSize = if (fontSize == TextUnit.Unspecified) 15f else fontSize.value
  Text(
    text = text,
    modifier = modifier,
    color = color,
    style = MaterialTheme.typography.bodyLarge.copy(
      fontFamily = if (serif) EthiopicSerifFamily else EthiopicSansFamily,
      fontWeight = fontWeight,
      fontSize = (baseSize * scale).sp,
      lineHeight = (baseSize * 1.55f * scale).sp,
    ),
  )
}

@Composable
fun OrnamentalDivider(modifier: Modifier = Modifier) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Box(
      Modifier
        .weight(1f)
        .height(1.dp)
        .background(MaterialTheme.colorScheme.outlineVariant),
    )
    Spacer(Modifier.width(12.dp))
    Text(
      text = "✦",
      color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
      fontSize = 12.sp,
    )
    Spacer(Modifier.width(12.dp))
    Box(
      Modifier
        .weight(1f)
        .height(1.dp)
        .background(MaterialTheme.colorScheme.outlineVariant),
    )
  }
}
