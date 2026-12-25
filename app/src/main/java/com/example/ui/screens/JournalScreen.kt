package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LanguageMode
import com.example.data.PrayerEntryEntity
import com.example.ui.BibleUiState
import com.example.ui.components.CategoryBadge
import com.example.ui.theme.EthiopicSansFamily
import com.example.ui.theme.EthiopicSerifFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun JournalScreen(
  state: BibleUiState,
  onOpenReadingDay: (Int) -> Unit,
  onUpsertPrayer: (PrayerEntryEntity) -> Unit,
  onTogglePrayerAnswered: (PrayerEntryEntity) -> Unit,
  onDeletePrayer: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var editingPrayer by remember { mutableStateOf<PrayerEntryEntity?>(null) }
  var showPrayerDialog by remember { mutableStateOf(false) }
  val languageMode = state.preferences.languageMode

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp),
    ) {
      PrimaryTabRow(selectedTabIndex = selectedTab) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          modifier = Modifier.testTag("journal_tab_prayers"),
          text = {
            Text(
              text = when (languageMode) {
                LanguageMode.BILINGUAL -> "ጸሎት · Prayers (${state.prayers.size})"
                LanguageMode.TIGRINYA -> "ጸሎት (${state.prayers.size})"
                LanguageMode.ENGLISH -> "Prayers (${state.prayers.size})"
              },
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              fontFamily = EthiopicSansFamily,
            )
          },
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          modifier = Modifier.testTag("journal_tab_notes"),
          text = {
            Text(
              text = when (languageMode) {
                LanguageMode.BILINGUAL -> "ማስታወሻ · Notes (${state.noteEntries.size})"
                LanguageMode.TIGRINYA -> "ማስታወሻ (${state.noteEntries.size})"
                LanguageMode.ENGLISH -> "Notes (${state.noteEntries.size})"
              },
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              fontFamily = EthiopicSansFamily,
            )
          },
        )
      }

      if (selectedTab == 0) {
        if (state.prayers.isEmpty()) {
          EmptyJournalState(
            title = "Your Prayer Journal",
            subtitle = "Capture prayer requests, gratitude, and answered prayers privately on your device.",
            tigrinyaHint = "ጸሎትካን ምስጋናኻን ብምስጢር ኣብዚ ኣቐምጥ።",
            actionLabel = "Write First Prayer",
            onAction = {
              editingPrayer = null
              showPrayerDialog = true
            },
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(state.prayers, key = { it.id }) { prayer ->
              PrayerCard(
                entry = prayer,
                onToggleAnswered = { onTogglePrayerAnswered(prayer) },
                onEdit = {
                  editingPrayer = prayer
                  showPrayerDialog = true
                },
                onDelete = { onDeletePrayer(prayer.id) },
              )
            }
          }
        }
      } else {
        if (state.noteEntries.isEmpty()) {
          EmptyJournalState(
            title = "No Saved Reflections Yet",
            subtitle = "When you save a personal note or a verse that touched you on any reading day, it will appear here.",
            tigrinyaHint = "ዝተንከፈካ ጥቕስን ማስታወሻን ምስ እተቐምጥ ኣብዚ ክርአ እዩ።",
            actionLabel = "Open Today's Reading",
            onAction = { onOpenReadingDay(state.todayDayNumber) },
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(state.noteEntries, key = { it.first.dayNumber }) { (day, progress) ->
              Surface(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(18.dp))
                  .clickable { onOpenReadingDay(day.dayNumber) },
                shape = RoundedCornerShape(18.dp),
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
                      text = "Day ${day.dayNumber} · ${day.shortMonthDay()}",
                      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                      color = MaterialTheme.colorScheme.primary,
                    )
                    CategoryBadge(
                      labelTigrinya = day.tigrinyaRef,
                      labelEnglish = day.englishRef,
                      accentColor = day.categoryColor,
                      languageMode = languageMode,
                    )
                  }
                  if (progress.touchedVerse.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                      verticalAlignment = Alignment.Top,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.BookmarkAdded,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                          .padding(top = 2.dp)
                          .size(16.dp),
                      )
                      Text(
                        text = progress.touchedVerse,
                        style = MaterialTheme.typography.bodyMedium.copy(
                          fontFamily = EthiopicSerifFamily,
                          fontStyle = FontStyle.Italic,
                        ),
                        color = MaterialTheme.colorScheme.secondary,
                      )
                    }
                  }
                  if (progress.personalNote.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                      text = progress.personalNote,
                      style = MaterialTheme.typography.bodyMedium.copy(fontFamily = EthiopicSansFamily),
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    if (selectedTab == 0) {
      FloatingActionButton(
        onClick = {
          editingPrayer = null
          showPrayerDialog = true
        },
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(18.dp)
          .testTag("add_prayer_fab"),
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Add prayer entry")
      }
    }
  }

  if (showPrayerDialog) {
    PrayerEditorDialog(
      existing = editingPrayer,
      onDismiss = { showPrayerDialog = false },
      onSave = { entry ->
        onUpsertPrayer(entry)
        showPrayerDialog = false
      },
    )
  }
}

@Composable
private fun PrayerCard(
  entry: PrayerEntryEntity,
  onToggleAnswered: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val dateLabel = remember(entry.updatedAtMillis) {
    SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH).format(Date(entry.updatedAtMillis))
  }
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = if (entry.isAnswered) {
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    } else {
      MaterialTheme.colorScheme.surface
    },
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onToggleAnswered,
          modifier = Modifier.testTag("toggle_prayer_${entry.id}"),
        ) {
          Icon(
            imageVector = if (entry.isAnswered) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = if (entry.isAnswered) "Mark unanswered" else "Mark answered",
            tint = if (entry.isAnswered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = entry.title,
            style = MaterialTheme.typography.titleMedium.copy(
              fontFamily = EthiopicSansFamily,
              textDecoration = if (entry.isAnswered) TextDecoration.LineThrough else TextDecoration.None,
            ),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${entry.category} · $dateLabel" + if (entry.isAnswered) " · Answered" else "",
            style = MaterialTheme.typography.labelSmall,
            color = if (entry.isAnswered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onEdit) {
          Icon(
            imageVector = Icons.Rounded.Edit,
            contentDescription = "Edit prayer",
            modifier = Modifier.size(19.dp),
          )
        }
        IconButton(onClick = onDelete) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = "Delete prayer",
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
      if (entry.body.isNotBlank()) {
        Text(
          text = entry.body,
          modifier = Modifier.padding(start = 48.dp, end = 10.dp, bottom = 6.dp),
          style = MaterialTheme.typography.bodyMedium.copy(fontFamily = EthiopicSansFamily),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun EmptyJournalState(
  title: String,
  subtitle: String,
  tigrinyaHint: String,
  actionLabel: String,
  onAction: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier = Modifier
        .size(68.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.primaryContainer),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.VolunteerActivism,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(32.dp),
      )
    }
    Spacer(Modifier.height(16.dp))
    Text(text = title, style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(6.dp))
    Text(
      text = tigrinyaHint,
      style = MaterialTheme.typography.bodyMedium.copy(fontFamily = EthiopicSansFamily),
      color = MaterialTheme.colorScheme.primary,
    )
    Spacer(Modifier.height(6.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(20.dp))
    Button(
      onClick = onAction,
      modifier = Modifier.height(48.dp),
      shape = RoundedCornerShape(12.dp),
    ) {
      Text(actionLabel)
    }
  }
}

@Composable
private fun PrayerEditorDialog(
  existing: PrayerEntryEntity?,
  onDismiss: () -> Unit,
  onSave: (PrayerEntryEntity) -> Unit,
) {
  var title by remember { mutableStateOf(existing?.title.orEmpty()) }
  var body by remember { mutableStateOf(existing?.body.orEmpty()) }
  var category by remember { mutableStateOf(existing?.category ?: "Prayer") }
  val categories = listOf("Prayer", "Praise", "Family", "Reflection")

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (existing == null) "New Prayer Entry" else "Edit Prayer") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Title · ርእሲ") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_title_input"),
        )
        OutlinedTextField(
          value = body,
          onValueChange = { body = it },
          label = { Text("Prayer or Reflection · ጸሎት") },
          minLines = 3,
          maxLines = 6,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_body_input"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          categories.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat, maxLines = 1) },
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.isNotBlank()) {
            onSave(
              (existing ?: PrayerEntryEntity(title = title.trim(), body = body.trim(), category = category))
                .copy(title = title.trim(), body = body.trim(), category = category),
            )
          }
        },
        enabled = title.isNotBlank(),
        modifier = Modifier.testTag("save_prayer_button"),
      ) {
        Text("Save")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
