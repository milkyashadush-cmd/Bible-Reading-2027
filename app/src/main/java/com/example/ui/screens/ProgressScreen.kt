package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LanguageMode
import com.example.ui.BibleUiState
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.theme.DisplaySerifFamily
import com.example.ui.theme.EthiopicSansFamily

@Composable
fun ProgressScreen(
  state: BibleUiState,
  onOpenWeek: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val stats = state.stats
  val languageMode = state.preferences.languageMode
  val animatedFraction by animateFloatAsState(
    targetValue = stats.completionFraction,
    animationSpec = spring(dampingRatio = 0.8f, stiffness = 200f),
    label = "annual_ring_progress",
  )

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Hero Annual Ring Card
      item(key = "annual_hero") {
        val primaryColor = MaterialTheme.colorScheme.primary
        val trackColor = MaterialTheme.colorScheme.primaryContainer
        val secondaryColor = MaterialTheme.colorScheme.secondary

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier = Modifier.size(164.dp),
              contentAlignment = Alignment.Center,
            ) {
              Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 14.dp.toPx()
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(stroke / 2f, stroke / 2f)
                drawArc(
                  color = trackColor,
                  startAngle = 0f,
                  sweepAngle = 360f,
                  useCenter = false,
                  topLeft = topLeft,
                  size = arcSize,
                  style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                if (animatedFraction > 0f) {
                  drawArc(
                    color = primaryColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedFraction,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                  )
                }
              }
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = "${stats.completionPercent}%",
                  style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = DisplaySerifFamily,
                    fontWeight = FontWeight.Bold,
                  ),
                  color = primaryColor,
                )
                Text(
                  text = "${stats.totalCompleted} / ${stats.totalDays}",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Spacer(Modifier.height(14.dp))
            Text(
              text = when (languageMode) {
                LanguageMode.BILINGUAL -> "ዓመታዊ ምዕባለ · 2027 Annual Progress"
                LanguageMode.TIGRINYA -> "ዓመታዊ ምዕባለ ንባብ 2027"
                LanguageMode.ENGLISH -> "2027 Annual Progress"
              },
              style = MaterialTheme.typography.titleMedium.copy(fontFamily = EthiopicSansFamily),
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "${stats.totalChaptersCompleted} of ${stats.totalChapters} chapters read",
              style = MaterialTheme.typography.bodySmall,
              color = secondaryColor,
            )
            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
              progress = { animatedFraction },
              modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp)),
              color = primaryColor,
              trackColor = trackColor,
            )
          }
        }
      }

      // 4 KPI Cards Grid
      item(key = "kpi_grid") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            StatTile(
              title = "Completed",
              subtitleTigrinya = "ዝተዛዘመ",
              value = "${stats.totalCompleted}",
              icon = Icons.Rounded.CheckCircle,
              accent = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f),
            )
            StatTile(
              title = "Remaining",
              subtitleTigrinya = "ዝተረፈ",
              value = "${stats.remainingDays}",
              icon = Icons.Rounded.Schedule,
              accent = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            StatTile(
              title = "Current Streak",
              subtitleTigrinya = "ተኸታታሊ መዓልቲ",
              value = "${stats.currentStreak}d",
              icon = Icons.Rounded.LocalFireDepartment,
              accent = MaterialTheme.colorScheme.tertiary,
              modifier = Modifier.weight(1f),
            )
            StatTile(
              title = "Week ${stats.currentWeekNumber}",
              subtitleTigrinya = "ሰሙናዊ ምዕባለ",
              value = "${stats.currentWeekCompleted}/7",
              icon = Icons.Rounded.CalendarMonth,
              accent = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // 7 Biblical Categories Progress Card
      item(key = "category_breakdown") {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            BilingualSectionHeader(
              tigrinyaTitle = "ብዓይነት ንባብ (7 ዓምድታት)",
              englishTitle = "Progress Across the 7 PDF Columns",
              languageMode = languageMode,
            )
            stats.categoryProgress.forEach { cat ->
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Box(
                      modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(cat.color),
                    )
                    Text(
                      text = when (languageMode) {
                        LanguageMode.BILINGUAL -> "${cat.titleTigrinya} · ${cat.titleEnglish}"
                        LanguageMode.TIGRINYA -> cat.titleTigrinya
                        LanguageMode.ENGLISH -> cat.titleEnglish
                      },
                      style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = EthiopicSansFamily,
                        fontWeight = FontWeight.Medium,
                      ),
                    )
                  }
                  Text(
                    text = "${cat.completedDays}/${cat.totalDays}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = cat.color,
                  )
                }
                LinearProgressIndicator(
                  progress = { cat.fraction },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(999.dp)),
                  color = cat.color,
                  trackColor = cat.color.copy(alpha = 0.16f),
                )
              }
            }
          }
        }
      }

      // 52-Week Completion Grid Heatmap
      item(key = "weeks_heatmap") {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            BilingualSectionHeader(
              tigrinyaTitle = "52 ሰሙናት ምልክት",
              englishTitle = "52-Week Reading Map (Best Streak: ${stats.longestStreak} days)",
              languageMode = languageMode,
            )
            Spacer(Modifier.height(12.dp))
            val weekRows = state.weeks.chunked(7)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              weekRows.forEach { rowWeeks ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  rowWeeks.forEach { week ->
                    val ratio = week.fraction
                    val cellColor = when {
                      ratio >= 1f -> MaterialTheme.colorScheme.primary
                      ratio > 0f -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f + ratio * 0.55f)
                      else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val textColor = when {
                      ratio >= 0.7f -> MaterialTheme.colorScheme.onPrimary
                      else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Box(
                      modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(cellColor)
                        .clickable { onOpenWeek(week.weekNumber) }
                        .testTag("heatmap_week_${week.weekNumber}"),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = "${week.weekNumber}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = textColor,
                      )
                    }
                  }
                  repeat(7 - rowWeeks.size) {
                    Spacer(Modifier.weight(1f))
                  }
                }
              }
            }
          }
        }
      }

      item { Spacer(Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun StatTile(
  title: String,
  subtitleTigrinya: String,
  value: String,
  icon: ImageVector,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = value,
          style = MaterialTheme.typography.headlineSmall.copy(
            fontFamily = DisplaySerifFamily,
            fontWeight = FontWeight.Bold,
          ),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp),
          )
        }
      }
      Spacer(Modifier.height(6.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitleTigrinya,
        style = MaterialTheme.typography.labelSmall.copy(fontFamily = EthiopicSansFamily),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
