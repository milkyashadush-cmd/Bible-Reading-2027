package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.LanguageMode
import com.example.data.PlanFilter
import com.example.data.ReadingDay
import com.example.data.WeekSummary
import com.example.ui.BibleUiState
import com.example.ui.theme.EthiopicSansFamily
import com.example.ui.theme.EthiopicSerifFamily

@Composable
fun PlanScreen(
  state: BibleUiState,
  onSelectFilter: (PlanFilter) -> Unit,
  onSearchChange: (String) -> Unit,
  onOpenDay: (Int) -> Unit,
  onToggleDayComplete: (ReadingDay) -> Unit,
  modifier: Modifier = Modifier,
) {
  val languageMode = state.preferences.languageMode
  val query = state.planSearchQuery.trim()
  val expandedWeeks = remember(state.stats.currentWeekNumber) {
    mutableStateMapOf(state.stats.currentWeekNumber to true)
  }

  val filteredWeeks = remember(state.weeks, state.planFilter, query, state.progressMap, state.todayDayNumber) {
    state.weeks.mapNotNull { week ->
      val matchingDays = week.days.filter { day ->
        val completed = state.progressMap[day.dayNumber]?.isCompleted == true
        val matchesFilter = when (state.planFilter) {
          PlanFilter.ALL -> true
          PlanFilter.REMAINING -> !completed
          PlanFilter.COMPLETED -> completed
          PlanFilter.CATCH_UP -> day.dayNumber < state.todayDayNumber && !completed
        }
        val matchesQuery = query.isEmpty() ||
          day.englishRef.contains(query, ignoreCase = true) ||
          day.tigrinyaRef.contains(query, ignoreCase = true) ||
          day.englishBook.contains(query, ignoreCase = true) ||
          day.categoryEnglish.contains(query, ignoreCase = true) ||
          day.categoryTigrinya.contains(query, ignoreCase = true) ||
          "day ${day.dayNumber}".contains(query, ignoreCase = true) ||
          "week ${day.weekNumber}".contains(query, ignoreCase = true) ||
          day.dayNumber.toString() == query
        matchesFilter && matchesQuery
      }
      if (matchingDays.isEmpty()) null else week.copy(days = matchingDays)
    }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Search bar
      item(key = "search_bar") {
        OutlinedTextField(
          value = state.planSearchQuery,
          onValueChange = onSearchChange,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("plan_search_input"),
          placeholder = {
            Text(
              text = "Search book, week, day (e.g. ሮሜ, Romans, 52)...",
              fontFamily = EthiopicSansFamily,
            )
          },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = {
            if (state.planSearchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchChange("") }) {
                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
        )
      }

      // Filter Chips
      item(key = "filter_chips") {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          PlanFilter.entries.forEach { filter ->
            val label = when (filter) {
              PlanFilter.CATCH_UP -> {
                val n = state.missedDays.size
                when (languageMode) {
                  LanguageMode.BILINGUAL -> "Catch-Up ($n)"
                  LanguageMode.TIGRINYA -> "${filter.labelTigrinya} ($n)"
                  LanguageMode.ENGLISH -> "Catch-Up ($n)"
                }
              }
              else -> when (languageMode) {
                LanguageMode.BILINGUAL -> "${filter.labelEnglish} · ${filter.labelTigrinya}"
                LanguageMode.TIGRINYA -> filter.labelTigrinya
                LanguageMode.ENGLISH -> filter.labelEnglish
              }
            }
            FilterChip(
              selected = state.planFilter == filter,
              onClick = { onSelectFilter(filter) },
              label = { Text(label, fontFamily = EthiopicSansFamily, maxLines = 1) },
              modifier = Modifier.testTag("plan_filter_${filter.name.lowercase()}"),
            )
          }
        }
      }

      // Catch-Up gentle empty or summary banner
      if (state.planFilter == PlanFilter.CATCH_UP) {
        item(key = "catchup_intro") {
          Surface(
            color = if (state.missedDays.isEmpty()) {
              MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
            } else {
              MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
            },
            shape = RoundedCornerShape(16.dp),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = if (state.missedDays.isEmpty()) {
                  "You are all caught up! · ኩሉ ተዛዚሙ"
                } else {
                  "${state.missedDays.size} Missed Reading(s) Before Day ${state.todayDayNumber}"
                },
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = EthiopicSansFamily),
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = if (state.missedDays.isEmpty()) {
                  "Keep walking peacefully one chapter at a time."
                } else {
                  "እንተ ሓሊፍኩም ከይተጨነቕኩም ብቐጻሊ ቀጽሉ — tap any day below to read or check it off."
                },
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = EthiopicSansFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        item(key = "plan_meta") {
          Text(
            text = "52 Weeks · 364 Daily Readings (PDF Left-to-Right Order · Jan 1 – Dec 30, 2027)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
          )
        }
      }

      if (filteredWeeks.isEmpty()) {
        item(key = "empty_plan") {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              modifier = Modifier.padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text("No matching readings", style = MaterialTheme.typography.titleMedium)
              Spacer(Modifier.height(4.dp))
              Text(
                text = "Try a different book name, day number, or filter.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(filteredWeeks, key = { it.weekNumber }) { week ->
          val forceExpand = query.isNotEmpty() || state.planFilter != PlanFilter.ALL
          val isExpanded = forceExpand || (expandedWeeks[week.weekNumber] == true)
          WeekAccordionCard(
            week = week,
            isExpanded = isExpanded,
            isCurrentWeek = week.weekNumber == state.stats.currentWeekNumber,
            languageMode = languageMode,
            isCompletedLookup = { dayNum -> state.progressMap[dayNum]?.isCompleted == true },
            onToggleExpand = {
              expandedWeeks[week.weekNumber] = !isExpanded
            },
            onOpenDay = onOpenDay,
            onToggleDayComplete = onToggleDayComplete,
          )
        }
      }

      item { Spacer(Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun WeekAccordionCard(
  week: WeekSummary,
  isExpanded: Boolean,
  isCurrentWeek: Boolean,
  languageMode: LanguageMode,
  isCompletedLookup: (Int) -> Boolean,
  onToggleExpand: () -> Unit,
  onOpenDay: (Int) -> Unit,
  onToggleDayComplete: (ReadingDay) -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      width = if (isCurrentWeek) 1.5.dp else 1.dp,
      color = if (isCurrentWeek) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
    ),
  ) {
    Column {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable(onClick = onToggleExpand)
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .testTag("week_card_${week.weekNumber}"),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(
              if (week.isComplete) {
                MaterialTheme.colorScheme.primary
              } else if (isCurrentWeek) {
                MaterialTheme.colorScheme.primaryContainer
              } else {
                MaterialTheme.colorScheme.surfaceVariant
              },
            ),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "${week.weekNumber}",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = if (week.isComplete) {
              MaterialTheme.colorScheme.onPrimary
            } else {
              MaterialTheme.colorScheme.onSurface
            },
          )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = when (languageMode) {
                LanguageMode.BILINGUAL -> "Week ${week.weekNumber} · ሰሙን ${week.weekNumber}"
                LanguageMode.TIGRINYA -> "ሰሙን ${week.weekNumber}"
                LanguageMode.ENGLISH -> "Week ${week.weekNumber}"
              },
              style = MaterialTheme.typography.titleSmall.copy(fontFamily = EthiopicSerifFamily),
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (isCurrentWeek) {
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = "NOW",
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
            }
          }
          Text(
            text = "${week.dateRangeLabel} · ${week.ethWeekRange}",
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = EthiopicSansFamily),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(6.dp))
          LinearProgressIndicator(
            progress = { week.fraction },
            modifier = Modifier
              .fillMaxWidth()
              .height(5.dp)
              .clip(RoundedCornerShape(999.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
          )
        }
        Spacer(Modifier.width(8.dp))
        Text(
          text = "${week.completedCount}/7",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = if (week.isComplete) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Icon(
          imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = if (isExpanded) "Collapse week" else "Expand week",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(start = 4.dp),
        )
      }

      AnimatedVisibility(visible = isExpanded) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp, bottom = 12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          week.days.forEach { day ->
            val completed = isCompletedLookup(day.dayNumber)
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onOpenDay(day.dayNumber) }
                .testTag("plan_day_${day.dayNumber}"),
              color = if (completed) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
              } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
              },
              shape = RoundedCornerShape(12.dp),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                IconButton(
                  onClick = { onToggleDayComplete(day) },
                  modifier = Modifier.testTag("plan_toggle_${day.dayNumber}"),
                ) {
                  Icon(
                    imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (completed) "Completed" else "Mark complete",
                    tint = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = when (languageMode) {
                      LanguageMode.BILINGUAL -> "${day.tigrinyaRef} · ${day.englishRef}"
                      LanguageMode.TIGRINYA -> day.tigrinyaRef
                      LanguageMode.ENGLISH -> day.englishRef
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontFamily = EthiopicSansFamily,
                      fontWeight = FontWeight.SemiBold,
                      textDecoration = if (completed) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    color = if (completed) {
                      MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                      MaterialTheme.colorScheme.onSurface
                    },
                  )
                  Text(
                    text = "Day ${day.dayNumber} · ${day.shortMonthDay()} · ${day.categoryEnglish}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Box(
                  modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(day.categoryColor),
                )
              }
            }
          }
        }
      }
    }
  }
}
