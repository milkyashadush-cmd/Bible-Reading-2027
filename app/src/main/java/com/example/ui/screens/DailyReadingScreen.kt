package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookDevotional
import com.example.data.DailyInspiration
import com.example.data.DayProgressEntity
import com.example.data.LanguageMode
import com.example.data.ReadingDay
import com.example.ui.BibleUiState
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.CategoryBadge
import com.example.ui.components.DailyQuoteCard
import com.example.ui.theme.DisplaySerifFamily
import com.example.ui.theme.EthiopicSansFamily
import com.example.ui.theme.EthiopicSerifFamily
import com.example.ui.theme.LocalTextScale

@Composable
fun DailyReadingScreen(
  state: BibleUiState,
  onPreviousDay: () -> Unit,
  onNextDay: () -> Unit,
  onJumpToToday: () -> Unit,
  onToggleChapter: (ReadingDay, Int) -> Unit,
  onToggleDayComplete: (ReadingDay) -> Unit,
  onSaveReflection: (Int, String, String) -> Unit,
  onOpenCatchUp: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val day = state.selectedDay ?: return
  val progress = state.selectedProgress
  val devotional = state.selectedDevotional
  val languageMode = state.preferences.languageMode
  val isCompleted = progress?.isCompleted == true
  val checkedChapters = if (isCompleted) day.chapters.toSet() else (progress?.checkedChapters ?: emptySet())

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
      // Gentle Catch-Up Banner when user has missed days before today
      if (state.missedDays.isNotEmpty() && !state.isBeforePlanStart) {
        item(key = "catchup_banner") {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .clickable(onClick = onOpenCatchUp)
              .testTag("today_catchup_banner"),
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = RoundedCornerShape(16.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = when (languageMode) {
                    LanguageMode.BILINGUAL -> "${state.missedDays.size} missed · ዝተረፉ ንባባት"
                    LanguageMode.TIGRINYA -> "${state.missedDays.size} ዝተረፉ ንባባት ኣለዉ"
                    LanguageMode.ENGLISH -> "${state.missedDays.size} reading(s) ready to catch up"
                  },
                  style = MaterialTheme.typography.titleSmall.copy(fontFamily = EthiopicSansFamily),
                  color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
                Text(
                  text = "No pressure — tap to catch up at your pace",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                )
              }
              Text(
                text = "Catch Up →",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.tertiary,
              )
            }
          }
        }
      }

      // Pre-2027 friendly notice
      if (state.isBeforePlanStart && state.selectedDayNumber == 1) {
        item(key = "pre_start_note") {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            shape = RoundedCornerShape(14.dp),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Today,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = when (languageMode) {
                  LanguageMode.BILINGUAL -> "መደብ 2027 ጥሪ 1 ይጅምር · Plan begins Jan 1, 2027 (Previewing Day 1)"
                  LanguageMode.TIGRINYA -> "መደብ ንባብ 2027 ጥሪ 1 (Jan 1) ይጅምር"
                  LanguageMode.ENGLISH -> "Plan begins Friday, Jan 1, 2027 — you can start anytime!"
                },
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = EthiopicSansFamily),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        }
      }

      // Day Navigation Bar (Prev / Day badge / Next)
      item(key = "day_nav") {
        DayNavigationBar(
          day = day,
          isToday = day.dayNumber == state.todayDayNumber,
          onPrevious = onPreviousDay,
          onNext = onNextDay,
          onJumpToToday = onJumpToToday,
        )
      }

      // Hero Reading Card
      item(key = "hero_card") {
        AnimatedContent(
          targetState = day,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "reading_hero_transition",
        ) { targetDay ->
          HeroReadingCard(
            day = targetDay,
            isCompleted = isCompleted,
            checkedCount = checkedChapters.size,
            languageMode = languageMode,
            onToggleComplete = { onToggleDayComplete(targetDay) },
          )
        }
      }

      // Individual Chapter Checkboxes Card
      item(key = "chapters_card") {
        ChapterChecklistCard(
          day = day,
          checkedChapters = checkedChapters,
          isCompleted = isCompleted,
          languageMode = languageMode,
          onToggleChapter = { chapter -> onToggleChapter(day, chapter) },
          onMarkAllComplete = { onToggleDayComplete(day) },
        )
      }

      // Daily Scripture-Inspired Quote Card
      item(key = "daily_quote") {
        DailyQuoteCard(
          quote = DailyInspiration.quoteForDay(day.dayNumber),
          languageMode = languageMode,
        )
      }

      // Chapter Meditation & Devotional Card
      if (devotional != null) {
        item(key = "devotional_card") {
          DevotionalMeditationCard(
            devotional = devotional,
            day = day,
            languageMode = languageMode,
          )
        }
      }

      // Personal Notes & "Verse that touched me"
      item(key = "reflection_card") {
        PersonalReflectionCard(
          dayNumber = day.dayNumber,
          initialVerse = progress?.touchedVerse.orEmpty(),
          initialNote = progress?.personalNote.orEmpty(),
          languageMode = languageMode,
          onSave = { verse, note -> onSaveReflection(day.dayNumber, verse, note) },
        )
      }

      // Gentle Plan Progress Mini Strip
      item(key = "mini_progress") {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "2027 Annual Journey",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${state.stats.totalCompleted} / ${state.stats.totalDays} (${state.stats.completionPercent}%)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
              progress = { state.stats.completionFraction },
              modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
              color = MaterialTheme.colorScheme.primary,
              trackColor = MaterialTheme.colorScheme.primaryContainer,
            )
            Spacer(Modifier.height(6.dp))
            Text(
              text = "Streak: ${state.stats.currentStreak} day(s) · Week ${state.stats.currentWeekNumber}: ${state.stats.currentWeekCompleted}/7",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      item { Spacer(Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun DayNavigationBar(
  day: ReadingDay,
  isToday: Boolean,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onJumpToToday: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      IconButton(
        onClick = onPrevious,
        enabled = day.dayNumber > 1,
        modifier = Modifier.testTag("prev_day_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Previous day",
        )
      }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "DAY ${day.dayNumber} OF 364",
        style = MaterialTheme.typography.labelMedium.copy(
          letterSpacing = 1.4.sp,
          fontWeight = FontWeight.Bold,
        ),
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = day.formattedDate(),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (!isToday) {
        Text(
          text = "Jump to Today",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.secondary,
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onJumpToToday)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag("jump_today_button"),
        )
      }
    }

    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      IconButton(
        onClick = onNext,
        enabled = day.dayNumber < 364,
        modifier = Modifier.testTag("next_day_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = "Next day",
        )
      }
    }
  }
}

@Composable
private fun HeroReadingCard(
  day: ReadingDay,
  isCompleted: Boolean,
  checkedCount: Int,
  languageMode: LanguageMode,
  onToggleComplete: () -> Unit,
) {
  val scale = LocalTextScale.current
  val gradient = Brush.linearGradient(
    colors = listOf(
      MaterialTheme.colorScheme.primary,
      MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
    ),
  )

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(26.dp),
    shadowElevation = 4.dp,
    color = Color.Transparent,
  ) {
    Box(
      modifier = Modifier
        .background(gradient)
        .padding(22.dp),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = Color.White.copy(alpha = 0.16f),
            shape = RoundedCornerShape(999.dp),
          ) {
            Text(
              text = "Week ${day.weekNumber} · ሰሙን ${day.weekNumber}",
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = EthiopicSansFamily,
                fontWeight = FontWeight.SemiBold,
              ),
              color = MaterialTheme.colorScheme.onPrimary,
            )
          }

          Surface(
            color = if (isCompleted) Color(0xFFE3B96D) else Color.White.copy(alpha = 0.16f),
            shape = RoundedCornerShape(999.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.MenuBook,
                contentDescription = null,
                tint = if (isCompleted) Color(0xFF2B1C04) else MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = if (isCompleted) "Completed" else "$checkedCount/${day.chapterCount} ch",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isCompleted) Color(0xFF2B1C04) else MaterialTheme.colorScheme.onPrimary,
              )
            }
          }
        }

        Spacer(Modifier.height(18.dp))

        Text(
          text = when (languageMode) {
            LanguageMode.BILINGUAL -> "${day.categoryTigrinya} · ${day.categoryEnglish}"
            LanguageMode.TIGRINYA -> day.categoryTigrinya
            LanguageMode.ENGLISH -> day.categoryEnglish
          },
          style = MaterialTheme.typography.labelMedium.copy(
            fontFamily = EthiopicSansFamily,
            letterSpacing = 0.6.sp,
          ),
          color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
        )

        Spacer(Modifier.height(6.dp))

        if (languageMode != LanguageMode.ENGLISH) {
          Text(
            text = day.tigrinyaRef,
            style = MaterialTheme.typography.displaySmall.copy(
              fontFamily = EthiopicSerifFamily,
              fontWeight = FontWeight.Bold,
              fontSize = (32f * scale).sp,
              lineHeight = (38f * scale).sp,
            ),
            color = MaterialTheme.colorScheme.onPrimary,
          )
        }
        if (languageMode != LanguageMode.TIGRINYA) {
          Text(
            text = day.englishRef,
            style = MaterialTheme.typography.headlineMedium.copy(
              fontFamily = DisplaySerifFamily,
              fontWeight = FontWeight.Bold,
              fontSize = if (languageMode == LanguageMode.BILINGUAL) (25f * scale).sp else (32f * scale).sp,
            ),
            color = MaterialTheme.colorScheme.onPrimary.copy(
              alpha = if (languageMode == LanguageMode.BILINGUAL) 0.92f else 1f,
            ),
          )
        }

        Spacer(Modifier.height(10.dp))

        Text(
          text = "PDF Ref: ${day.pdfWeekdayTigrinya} · ${day.ethWeekRange} (Day ${day.pdfDayLabel})",
          style = MaterialTheme.typography.bodySmall.copy(fontFamily = EthiopicSansFamily),
          color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
        )

        Spacer(Modifier.height(20.dp))

        Button(
          onClick = onToggleComplete,
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("mark_day_complete_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isCompleted) Color(0xFFE3B96D) else Color.White,
            contentColor = if (isCompleted) Color(0xFF2B1C04) else MaterialTheme.colorScheme.primary,
          ),
        ) {
          Icon(
            imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = if (isCompleted) {
              when (languageMode) {
                LanguageMode.BILINGUAL -> "ተዛዚሙ · Completed"
                LanguageMode.TIGRINYA -> "ናይ ሎሚ ንባብ ተዛዚሙ"
                LanguageMode.ENGLISH -> "Day Completed"
              }
            } else {
              when (languageMode) {
                LanguageMode.BILINGUAL -> "ንባብ ወዲአ · Mark Day Complete"
                LanguageMode.TIGRINYA -> "ናይ ሎሚ ንባብ ወዲአ"
                LanguageMode.ENGLISH -> "Mark Day Complete"
              }
            },
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = EthiopicSansFamily),
          )
        }
      }
    }
  }
}

@Composable
private fun ChapterChecklistCard(
  day: ReadingDay,
  checkedChapters: Set<Int>,
  isCompleted: Boolean,
  languageMode: LanguageMode,
  onToggleChapter: (Int) -> Unit,
  onMarkAllComplete: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      BilingualSectionHeader(
        tigrinyaTitle = "ምዕራፋት ንባብ",
        englishTitle = "Chapters to Read (${checkedChapters.size}/${day.chapterCount})",
        languageMode = languageMode,
        trailing = {
          CategoryBadge(
            labelTigrinya = day.categoryTigrinya,
            labelEnglish = day.categoryEnglish,
            accentColor = day.categoryColor,
            languageMode = LanguageMode.ENGLISH,
          )
        },
      )
      Spacer(Modifier.height(12.dp))
      day.chapters.forEachIndexed { idx, chapter ->
        val isChecked = chapter in checkedChapters
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onToggleChapter(chapter) }
            .testTag("chapter_checkbox_${day.dayNumber}_$chapter"),
          color = if (isChecked) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
          } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
          },
          shape = RoundedCornerShape(12.dp),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Checkbox(
              checked = isChecked,
              onCheckedChange = { onToggleChapter(chapter) },
              colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedColor = MaterialTheme.colorScheme.outline,
              ),
            )
            Spacer(Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
              if (languageMode != LanguageMode.ENGLISH) {
                Text(
                  text = day.chapterLabelTigrinya(chapter),
                  style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = EthiopicSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None,
                  ),
                  color = if (isChecked) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  } else {
                    MaterialTheme.colorScheme.onSurface
                  },
                )
              }
              if (languageMode != LanguageMode.TIGRINYA) {
                Text(
                  text = day.chapterLabelEnglish(chapter),
                  style = MaterialTheme.typography.bodySmall.copy(
                    textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None,
                  ),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            if (isChecked) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Read",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                  .padding(end = 10.dp)
                  .size(18.dp),
              )
            }
          }
        }
        if (idx != day.chapters.lastIndex) {
          Spacer(Modifier.height(8.dp))
        }
      }
      if (!isCompleted && day.chapterCount > 1) {
        Spacer(Modifier.height(10.dp))
        FilledTonalButton(
          onClick = onMarkAllComplete,
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("check_all_chapters_button"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text("Check all ${day.chapterCount} chapters complete")
        }
      }
    }
  }
}

@Composable
private fun DevotionalMeditationCard(
  devotional: BookDevotional,
  day: ReadingDay,
  languageMode: LanguageMode,
) {
  val scale = LocalTextScale.current
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.SelfImprovement,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
        Column {
          Text(
            text = when (languageMode) {
              LanguageMode.BILINGUAL -> "ምስትንታን ምዕራፍ · Chapter Meditation"
              LanguageMode.TIGRINYA -> "ምስትንታን ምዕራፍ"
              LanguageMode.ENGLISH -> "Chapter Meditation"
            },
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = EthiopicSerifFamily),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = when (languageMode) {
              LanguageMode.BILINGUAL -> "${devotional.themeTigrinya} · ${devotional.themeEnglish}"
              LanguageMode.TIGRINYA -> devotional.themeTigrinya
              LanguageMode.ENGLISH -> devotional.themeEnglish
            },
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = EthiopicSansFamily),
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }

      Spacer(Modifier.height(14.dp))

      // Theme overview
      if (languageMode != LanguageMode.ENGLISH) {
        Text(
          text = devotional.summaryTigrinya,
          style = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = EthiopicSansFamily,
            fontSize = (15f * scale).sp,
            lineHeight = (23f * scale).sp,
          ),
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (languageMode == LanguageMode.BILINGUAL) Spacer(Modifier.height(6.dp))
      }
      if (languageMode != LanguageMode.TIGRINYA) {
        Text(
          text = devotional.summaryEnglish,
          style = MaterialTheme.typography.bodyMedium.copy(lineHeight = (21f * scale).sp),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(Modifier.height(14.dp))

      // Reflection prompt box
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text(
            text = when (languageMode) {
              LanguageMode.BILINGUAL -> "ንምሕሳብ · Pause & Reflect (${day.englishRef})"
              LanguageMode.TIGRINYA -> "ንምሕሳብን ምስትንታንን"
              LanguageMode.ENGLISH -> "Pause & Reflect"
            },
            style = MaterialTheme.typography.labelMedium.copy(
              fontFamily = EthiopicSansFamily,
              fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.primary,
          )
          Spacer(Modifier.height(6.dp))
          if (languageMode != LanguageMode.ENGLISH) {
            Text(
              text = devotional.reflectionTigrinya,
              style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = EthiopicSansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = (14.5f * scale).sp,
                lineHeight = (22f * scale).sp,
              ),
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            if (languageMode == LanguageMode.BILINGUAL) Spacer(Modifier.height(4.dp))
          }
          if (languageMode != LanguageMode.TIGRINYA) {
            Text(
              text = devotional.reflectionEnglish,
              style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
            )
          }
        }
      }

      Spacer(Modifier.height(12.dp))

      // Closing prayer
      Text(
        text = when (languageMode) {
          LanguageMode.BILINGUAL -> "ሓጺር ጸሎት · Short Prayer"
          LanguageMode.TIGRINYA -> "ሓጺር ጸሎት"
          LanguageMode.ENGLISH -> "Short Prayer"
        },
        style = MaterialTheme.typography.labelMedium.copy(
          fontFamily = EthiopicSansFamily,
          fontWeight = FontWeight.SemiBold,
        ),
        color = MaterialTheme.colorScheme.secondary,
      )
      Spacer(Modifier.height(4.dp))
      if (languageMode != LanguageMode.ENGLISH) {
        Text(
          text = devotional.prayerTigrinya,
          style = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = EthiopicSerifFamily,
            fontSize = (14.5f * scale).sp,
            lineHeight = (22f * scale).sp,
          ),
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (languageMode == LanguageMode.BILINGUAL) Spacer(Modifier.height(4.dp))
      }
      if (languageMode != LanguageMode.TIGRINYA) {
        Text(
          text = devotional.prayerEnglish,
          style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun PersonalReflectionCard(
  dayNumber: Int,
  initialVerse: String,
  initialNote: String,
  languageMode: LanguageMode,
  onSave: (String, String) -> Unit,
) {
  var verseText by remember(dayNumber, initialVerse) { mutableStateOf(initialVerse) }
  var noteText by remember(dayNumber, initialNote) { mutableStateOf(initialNote) }
  val isDirty = verseText != initialVerse || noteText != initialNote

  LaunchedEffect(dayNumber) {
    verseText = initialVerse
    noteText = initialNote
  }

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.EditNote,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
        BilingualSectionHeader(
          tigrinyaTitle = "ዝተንከፈኒ ጥቕስን ማስታወሻን",
          englishTitle = "Personal Notes & Verse That Touched Me",
          languageMode = languageMode,
        )
      }
      Spacer(Modifier.height(12.dp))
      OutlinedTextField(
        value = verseText,
        onValueChange = { verseText = it },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("touched_verse_input"),
        label = {
          Text(
            text = when (languageMode) {
              LanguageMode.BILINGUAL -> "ዝተንከፈኒ ጥቕሲ · Verse that touched me"
              LanguageMode.TIGRINYA -> "ዝተንከፈኒ ጥቕሲ"
              LanguageMode.ENGLISH -> "Verse that touched me"
            },
            fontFamily = EthiopicSansFamily,
          )
        },
        placeholder = { Text("e.g., Romans 1:16 — or paste a verse in Tigrinya/English") },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.BookmarkAdded,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
          )
        },
        shape = RoundedCornerShape(14.dp),
        minLines = 2,
        maxLines = 4,
      )
      Spacer(Modifier.height(12.dp))
      OutlinedTextField(
        value = noteText,
        onValueChange = { noteText = it },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("personal_note_input"),
        label = {
          Text(
            text = when (languageMode) {
              LanguageMode.BILINGUAL -> "ግላዊ ማስታወሻ · Personal reflection & prayer"
              LanguageMode.TIGRINYA -> "ግላዊ ማስታወሻ"
              LanguageMode.ENGLISH -> "Personal reflection & prayer"
            },
            fontFamily = EthiopicSansFamily,
          )
        },
        placeholder = { Text("Write what God is teaching you today...") },
        shape = RoundedCornerShape(14.dp),
        minLines = 3,
        maxLines = 7,
      )
      Spacer(Modifier.height(12.dp))
      Button(
        onClick = { onSave(verseText, noteText) },
        enabled = isDirty || (verseText.isNotBlank() || noteText.isNotBlank()),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("save_reflection_button"),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Save,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = if (isDirty) "Save Notes Offline · ኣቐምጥ" else "Saved on Device · ተቐሚጡ",
          style = MaterialTheme.typography.labelLarge.copy(fontFamily = EthiopicSansFamily),
        )
      }
    }
  }
}
